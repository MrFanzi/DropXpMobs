package me.dropxpmobs;

import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Возвращает выпадение опыта с мобов, которые умерли:
 *  - от давки (entity cramming, например 24+ вагонеток в одном блоке);
 *  - от эффекта иссушения, наложенного визер-розой.
 */
public final class MobXpListener implements Listener {

    private static final AtomicLong CRAMMING_KILLS = new AtomicLong();
    private static final AtomicLong WITHER_ROSE_KILLS = new AtomicLong();
    private static final AtomicLong XP_DROPPED = new AtomicLong();

    private final DropXpMobsPlugin plugin;

    public MobXpListener(DropXpMobsPlugin plugin) {
        this.plugin = plugin;
    }

    /** Помечаем моба, если иссушение на него наложила именно визер-роза. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPotionEffect(EntityPotionEffectEvent event) {
        if (event.getModifiedType() != PotionEffectType.WITHER) {
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        var pdc = entity.getPersistentDataContainer();
        switch (event.getAction()) {
            case ADDED, CHANGED -> {
                if (event.getCause() == EntityPotionEffectEvent.Cause.WITHER_ROSE) {
                    pdc.set(plugin.witherRoseKey(), PersistentDataType.BYTE, (byte) 1);
                } else {
                    // Иссушение пришло из другого источника (визер-скелет, визер и т.п.)
                    pdc.remove(plugin.witherRoseKey());
                }
            }
            case REMOVED, CLEARED -> pdc.remove(plugin.witherRoseKey());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Mob mob)) {
            return;
        }
        boolean witherRoseMarked = entity.getPersistentDataContainer().has(plugin.witherRoseKey());
        entity.getPersistentDataContainer().remove(plugin.witherRoseKey());

        if (!plugin.isFeatureEnabled() || event.getDroppedExp() > 0) {
            return;
        }

        DamageType type = event.getDamageSource().getDamageType();
        boolean cramming = type == DamageType.CRAMMING;
        boolean witherRose = type == DamageType.WITHER && witherRoseMarked;
        if (!cramming && !witherRose) {
            return;
        }

        int xp = mob.getPossibleExperienceReward();
        if (xp <= 0) {
            return;
        }
        event.setDroppedExp(xp);
        XP_DROPPED.addAndGet(xp);
        (cramming ? CRAMMING_KILLS : WITHER_ROSE_KILLS).incrementAndGet();
    }

    public static long crammingKills() {
        return CRAMMING_KILLS.get();
    }

    public static long witherRoseKills() {
        return WITHER_ROSE_KILLS.get();
    }

    public static long xpDropped() {
        return XP_DROPPED.get();
    }
}
