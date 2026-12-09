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

    private static final List<String> OPTIONS = List.of("true", "false", "ghast", "status", "help");
    private static final List<String> BOOL = List.of("true", "false");

    private final DropXpMobsPlugin plugin;

    public DropXpMobsCommand(DropXpMobsPlugin plugin) {
        this.plugin = plugin;
    }

    private static Component prefix() {
        return Component.text("[DropXpMobs] ", NamedTextColor.GOLD);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sendHelp(sender, label);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "true" -> {
                plugin.setFeatureEnabled(true);
                sender.sendMessage(prefix().append(Component.text(
                        "Опыт с мобов от давки и визер-розы включён.", NamedTextColor.GREEN)));
            }
            case "false" -> {
                plugin.setFeatureEnabled(false);
                sender.sendMessage(prefix().append(Component.text(
                        "Опыт с мобов от давки и визер-розы выключен (ванильное поведение).", NamedTextColor.RED)));
            }
            case "ghast" -> {
                if (args.length != 2 || !BOOL.contains(args[1].toLowerCase(Locale.ROOT))) {
                    sender.sendMessage(Component.text("Использование: /" + label + " ghast <true|false>", NamedTextColor.YELLOW));
                    return true;
                }
                boolean on = args[1].equalsIgnoreCase("true");
                plugin.setGhastBoatsEnabled(on);
                sender.sendMessage(prefix().append(on
                        ? Component.text("Гаст теперь поднимает лодки с игроками на поводке.", NamedTextColor.GREEN)
                        : Component.text("Подъём лодок с игроками гастом выключен (ванильное поведение).", NamedTextColor.RED)));
            }
            case "status" -> sendStatus(sender);
            case "help" -> sendHelp(sender, label);
            default -> sendHelp(sender, label);
        }
        return true;
    }

    private static Component onOff(boolean on) {
        return on ? Component.text("ВКЛЮЧЁН", NamedTextColor.GREEN) : Component.text("ВЫКЛЮЧЕН", NamedTextColor.RED);
    }

    private void sendStatus(CommandSender sender) {
        sender.sendMessage(prefix().append(Component.text("Плагин от игрока ", NamedTextColor.GRAY))
                .append(Component.text(DropXpMobsPlugin.AUTHOR, NamedTextColor.AQUA)));
        sender.sendMessage(Component.text(" Опыт от давки и визер-розы: ", NamedTextColor.YELLOW)
                .append(onOff(plugin.isFeatureEnabled())));
        sender.sendMessage(Component.text(" Лодки с игроками у гаста: ", NamedTextColor.YELLOW)
                .append(onOff(plugin.isGhastBoatsEnabled())));
        sender.sendMessage(Component.text(" Смертей от давки с опытом: " + MobXpListener.crammingKills(), NamedTextColor.GRAY));
        sender.sendMessage(Component.text(" Смертей от визер-розы с опытом: " + MobXpListener.witherRoseKills(), NamedTextColor.GRAY));
        sender.sendMessage(Component.text(" Всего выдано опыта: " + MobXpListener.xpDropped(), NamedTextColor.GRAY));
        sender.sendMessage(Component.text(" Лодок с игроками сейчас несут гасты: " + plugin.ghastBoats().carriedBoats(), NamedTextColor.GRAY));
    }

    private void sendHelp(CommandSender sender, String label) {
        sender.sendMessage(prefix().append(Component.text("Плагин от игрока ", NamedTextColor.GRAY))
                .append(Component.text(DropXpMobsPlugin.AUTHOR, NamedTextColor.AQUA))
                .append(Component.text(" — команды:", NamedTextColor.GRAY)));
        line(sender, "/" + label + " true", "включить опыт с мобов от давки и визер-розы");
        line(sender, "/" + label + " false", "выключить опыт с мобов от давки и визер-розы");
        line(sender, "/" + label + " ghast true", "гаст поднимает лодки с игроками на поводке");
        line(sender, "/" + label + " ghast false", "выключить подъём лодок гастом");
        line(sender, "/" + label + " status", "статус плагина");
        line(sender, "/" + label + " help", "этот список");
    }

    private static void line(CommandSender sender, String cmd, String desc) {
        sender.sendMessage(Component.text(" " + cmd, NamedTextColor.YELLOW)
                .append(Component.text(" — " + desc, NamedTextColor.WHITE)));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return filter(OPTIONS, args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("ghast")) {
            return filter(BOOL, args[1]);
        }
        return List.of();
    }

    private static List<String> filter(List<String> options, String input) {
        String p = input.toLowerCase(Locale.ROOT);
        return options.stream().filter(o -> o.startsWith(p)).toList();
    }
}
