package me.dropxpmobs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;

public final class DropXpMobsCommand implements TabExecutor {

    private static final List<String> OPTIONS = List.of("true", "false", "status", "reload", "help");

    private final DropXpMobsPlugin plugin;

    public DropXpMobsCommand(DropXpMobsPlugin plugin) {
        this.plugin = plugin;
    }

    private String t(CommandSender s, String en, String ru) {
        return plugin.lang().t(s, en, ru);
    }

    private static Component prefix() {
        return Component.text("[DropXpMobs] ", NamedTextColor.GOLD);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        String sub = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "true" -> {
                plugin.setFeatureEnabled(true);
                sender.sendMessage(prefix().append(Component.text(t(sender,
                        "XP from cramming and wither rose deaths is ON.",
                        "Опыт с мобов от давки и визер-розы включён."), NamedTextColor.GREEN)));
            }
            case "false" -> {
                plugin.setFeatureEnabled(false);
                sender.sendMessage(prefix().append(Component.text(t(sender,
                        "XP from cramming and wither rose deaths is OFF (vanilla behaviour).",
                        "Опыт с мобов от давки и визер-розы выключен (ванильное поведение)."), NamedTextColor.RED)));
            }
            case "status" -> sendStatus(sender);
            case "reload" -> {
                plugin.loadSettings();
                sender.sendMessage(prefix().append(Component.text(t(sender, "Config reloaded.", "Конфиг перезагружен."), NamedTextColor.GREEN)));
            }
            default -> sendHelp(sender, label);
        }
        return true;
    }

    private Component onOff(CommandSender s, boolean on) {
        return on ? Component.text(t(s, "ON", "ВКЛЮЧЁН"), NamedTextColor.GREEN)
                : Component.text(t(s, "OFF", "ВЫКЛЮЧЕН"), NamedTextColor.RED);
    }

    private Component author(CommandSender s) {
        return prefix().append(Component.text(t(s, "Plugin by ", "Плагин от игрока "), NamedTextColor.GRAY))
                .append(Component.text(DropXpMobsPlugin.AUTHOR, NamedTextColor.AQUA));
    }

    private void sendStatus(CommandSender s) {
        s.sendMessage(author(s));
        s.sendMessage(Component.text(t(s, " XP from cramming and wither roses: ", " Опыт от давки и визер-розы: "), NamedTextColor.YELLOW)
                .append(onOff(s, plugin.isFeatureEnabled())));
        s.sendMessage(Component.text(t(s, " Cramming deaths with XP: ", " Смертей от давки с опытом: ") + MobXpListener.crammingKills(), NamedTextColor.GRAY));
        s.sendMessage(Component.text(t(s, " Wither rose deaths with XP: ", " Смертей от визер-розы с опытом: ") + MobXpListener.witherRoseKills(), NamedTextColor.GRAY));
        s.sendMessage(Component.text(t(s, " Total XP dropped: ", " Всего выдано опыта: ") + MobXpListener.xpDropped(), NamedTextColor.GRAY));
        s.sendMessage(plugin.updates().statusLine(s));
    }

    private void sendHelp(CommandSender s, String label) {
        s.sendMessage(author(s).append(Component.text(t(s, " — commands:", " — команды:"), NamedTextColor.GRAY)));
        line(s, "/" + label + " true", t(s, "turn on XP from cramming and wither roses", "включить опыт с мобов от давки и визер-розы"));
        line(s, "/" + label + " false", t(s, "turn it off (vanilla)", "выключить (ванильное поведение)"));
        line(s, "/" + label + " status", t(s, "plugin status", "статус плагина"));
        line(s, "/" + label + " reload", t(s, "reload config.yml", "перезагрузить config.yml"));
        line(s, "/" + label + " help", t(s, "this list", "этот список"));
    }

    private static void line(CommandSender sender, String cmd, String desc) {
        sender.sendMessage(Component.text(" " + cmd, NamedTextColor.YELLOW)
                .append(Component.text(" — " + desc, NamedTextColor.WHITE)));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            String p = args[0].toLowerCase(Locale.ROOT);
            return OPTIONS.stream().filter(o -> o.startsWith(p)).toList();
        }
        return List.of();
    }
}
