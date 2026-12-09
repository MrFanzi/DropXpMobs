package me.dropxpmobs;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * DropXpMobs by MrFanzi.
 * Mobs killed by entity cramming or by a wither rose drop experience again.
 */
public final class DropXpMobsPlugin extends JavaPlugin {

    public static final String AUTHOR = "MrFanzi";
    public static final String REPO = "MrFanzi/DropXpMobs";

    private boolean enabledFeature;
    private NamespacedKey witherRoseKey;
    private Lang lang;
    private UpdateChecker updates;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();
        lang = new Lang(this);
        loadSettings();
        witherRoseKey = new NamespacedKey(this, "wither_rose");

        getServer().getPluginManager().registerEvents(new MobXpListener(this), this);

        DropXpMobsCommand command = new DropXpMobsCommand(this);
        var pluginCommand = getCommand("dropxpmobs");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }
        updates = new UpdateChecker(this, lang, REPO, "dropxpmobs.admin");
        updates.start();
        getLogger().info("DropXpMobs by " + AUTHOR + " enabled. XP fix: " + (enabledFeature ? "ON" : "OFF"));
    }

    public void loadSettings() {
        reloadConfig();
        enabledFeature = getConfig().getBoolean("enabled", true);
        lang.reload();
    }

    public boolean isFeatureEnabled() { return enabledFeature; }

    public void setFeatureEnabled(boolean value) {
        enabledFeature = value;
        getConfig().set("enabled", value);
        saveConfig();
    }

    public NamespacedKey witherRoseKey() { return witherRoseKey; }
    public Lang lang() { return lang; }
    public UpdateChecker updates() { return updates; }
}
