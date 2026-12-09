package me.dropxpmobs;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * DropXpMobs — плагин от игрока MrFanzi.
 */
public final class DropXpMobsPlugin extends JavaPlugin {

    public static final String AUTHOR = "MrFanzi";

    private boolean enabledFeature;
    private boolean ghastBoatsEnabled;
    private NamespacedKey witherRoseKey;
    private GhastBoatListener ghastBoatListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        enabledFeature = getConfig().getBoolean("enabled", true);
        ghastBoatsEnabled = getConfig().getBoolean("ghast-boats", true);
        witherRoseKey = new NamespacedKey(this, "wither_rose");

        getServer().getPluginManager().registerEvents(new MobXpListener(this), this);
        ghastBoatListener = new GhastBoatListener(this);
        getServer().getPluginManager().registerEvents(ghastBoatListener, this);

        DropXpMobsCommand command = new DropXpMobsCommand(this);
        var pluginCommand = getCommand("dropxpmobs");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }
        getLogger().info("DropXpMobs by " + AUTHOR + " enabled. XP fix: " + (enabledFeature ? "ON" : "OFF")
                + ", ghast boats fix: " + (ghastBoatsEnabled ? "ON" : "OFF"));
    }

    @Override
    public void onDisable() {
        if (ghastBoatListener != null) {
            ghastBoatListener.releaseAll();
        }
    }

    public boolean isFeatureEnabled() {
        return enabledFeature;
    }

    public void setFeatureEnabled(boolean value) {
        enabledFeature = value;
        getConfig().set("enabled", value);
        saveConfig();
    }

    public boolean isGhastBoatsEnabled() {
        return ghastBoatsEnabled;
    }

    public void setGhastBoatsEnabled(boolean value) {
        ghastBoatsEnabled = value;
        getConfig().set("ghast-boats", value);
        saveConfig();
        if (!value) {
            ghastBoatListener.releaseAll();
        }
    }

    public GhastBoatListener ghastBoats() {
        return ghastBoatListener;
    }

    public NamespacedKey witherRoseKey() {
        return witherRoseKey;
    }
}
