package me.dropxpmobs;

import io.papermc.paper.entity.Leashable;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HappyGhast;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityUnleashEvent;
import org.bukkit.event.vehicle.VehicleUpdateEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Исправляет «локомотив» из лодок на поводке у счастливого гаста, когда в лодке сидит игрок.
 *
 * Причина бага: лодкой с игроком управляет клиент. Ванильная сила поводка считается на сервере,
 * но сервер сразу обнуляет скорость такой лодки и не отправляет её клиенту — поэтому гаст
 * не может поднять лодку, она отстаёт и поводок рвётся по расстоянию.
 *
 * Решение: после тика лодки (VehicleUpdateEvent) сами считаем натяжение поводка и отправляем
 * скорость клиенту через setVelocity. Пока лодку несёт гаст, у неё отключена гравитация
 * (иначе сервер кикнет игрока «за полёт на транспорте»), а «гравитацию» мы добавляем сами.
 */
public final class GhastBoatListener implements Listener {

    /** Длина провисания поводка (как ванильный LEASH_ELASTIC_DIST). */
    private static final double SLACK = 6.0;
    /** Дальше этого расстояния поводок всё-таки рвётся. */
    private static final double HARD_BREAK = 28.0;
    private static final double STIFFNESS = 0.12;
    private static final double DAMPING = 0.35;
    private static final double GRAVITY = 0.04;
    private static final double AIR_DRAG = 0.98;
    private static final double MAX_SPEED = 2.0;
    /** Клиентская лодка в воздухе умножает горизонтальную скорость на 0.9 — компенсируем. */
    private static final double CLIENT_AIR_FRICTION = 0.9;
    private static final int MAX_CHAIN = 32;

    private static final class State {
        Vector lastBoatPos;
        Vector lastHolderPos;
        Vector boatVel = new Vector();
        Vector holderVel = new Vector();
    }

    private final DropXpMobsPlugin plugin;
    private final NamespacedKey noGravityKey;
    private final Map<UUID, State> states = new HashMap<>();

    public GhastBoatListener(DropXpMobsPlugin plugin) {
        this.plugin = plugin;
        this.noGravityKey = new NamespacedKey(plugin, "ghast_nogravity");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onVehicleUpdate(VehicleUpdateEvent event) {
        if (!(event.getVehicle() instanceof Boat boat)) {
            return;
        }
        Entity holder = carrierHolder(boat);
        if (holder == null) {
            release(boat);
            return;
        }

        State st = states.computeIfAbsent(boat.getUniqueId(), id -> new State());
        Vector boatPos = boat.getLocation().toVector();
        Vector holderPos = holder.getLocation().toVector();
        if (st.lastBoatPos != null) {
            st.boatVel = st.boatVel.multiply(0.5).add(boatPos.clone().subtract(st.lastBoatPos).multiply(0.5));
            st.holderVel = st.holderVel.multiply(0.5).add(holderPos.clone().subtract(st.lastHolderPos).multiply(0.5));
        }
        st.lastBoatPos = boatPos;
        st.lastHolderPos = holderPos;

        Vector delta = holderPos.clone().subtract(boatPos);
        double dist = delta.length();
        boolean taut = dist > SLACK;
        boolean supported = boat.isOnGround() || boat.isInWater();

        if (!taut && supported) {
            // Поводок провис, лодка стоит на земле/воде — пусть игрок управляет сам.
            release(boat);
            return;
        }

        if (boat.hasGravity()) {
            boat.setGravity(false);
            boat.getPersistentDataContainer().set(noGravityKey, PersistentDataType.BYTE, (byte) 1);
        }

        Vector v = st.boatVel.clone().multiply(AIR_DRAG);
        if (!supported) {
            v.setY(v.getY() - GRAVITY);
        }
        if (taut) {
            Vector n = delta.clone().multiply(1.0 / dist);
            v.add(n.clone().multiply((dist - SLACK) * STIFFNESS));
            double relAlongRope = st.holderVel.clone().subtract(st.boatVel).dot(n);
            v.add(n.clone().multiply(relAlongRope * DAMPING));
        }
        if (v.length() > MAX_SPEED) {
            v.normalize().multiply(MAX_SPEED);
        }
        if (!supported) {
            v.setX(v.getX() / CLIENT_AIR_FRICTION);
            v.setZ(v.getZ() / CLIENT_AIR_FRICTION);
        }
        boat.setVelocity(v);
    }

    /** Не даём поводку порваться из-за отставания лодки с игроком. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onUnleash(EntityUnleashEvent event) {
        if (event.getReason() != EntityUnleashEvent.UnleashReason.DISTANCE) {
            return;
        }
        if (!(event.getEntity() instanceof Boat boat)) {
            return;
        }
        Entity holder = carrierHolder(boat);
        if (holder == null) {
            return;
        }
        if (holder.getWorld().equals(boat.getWorld())
                && holder.getLocation().distance(boat.getLocation()) < HARD_BREAK) {
            event.setCancelled(true);
        }
    }

    /**
     * Возвращает держателя поводка, если лодкой управляет игрок и цепочка поводков
     * (лодка → лодка → ... ) заканчивается счастливым гастом. Иначе null.
     */
    private Entity carrierHolder(Boat boat) {
        if (!plugin.isGhastBoatsEnabled() || !boat.isValid() || !boat.isLeashed()) {
            return null;
        }
        List<Entity> passengers = boat.getPassengers();
        if (passengers.isEmpty() || !(passengers.getFirst() instanceof Player)) {
            return null;
        }
        Entity holder = boat.getLeashHolder();
        Entity current = holder;
        for (int i = 0; i < MAX_CHAIN; i++) {
            if (current instanceof HappyGhast) {
                return holder;
            }
            if (current instanceof Leashable leashable && leashable.isLeashed()) {
                current = leashable.getLeashHolder();
            } else {
                return null;
            }
        }
        return null;
    }

    /** Возвращаем лодке гравитацию, если мы её отключали. */
    private void release(Boat boat) {
        states.remove(boat.getUniqueId());
        if (boat.getPersistentDataContainer().has(noGravityKey)) {
            boat.getPersistentDataContainer().remove(noGravityKey);
            boat.setGravity(true);
        }
    }

    /** Вызывается при выключении функции/плагина: возвращаем гравитацию всем лодкам. */
    public void releaseAll() {
        states.clear();
        for (var world : plugin.getServer().getWorlds()) {
            for (Boat boat : world.getEntitiesByClass(Boat.class)) {
                release(boat);
            }
        }
    }

    /** Сколько лодок с игроками сейчас несут гасты. */
    public int carriedBoats() {
        return states.size();
    }
}
