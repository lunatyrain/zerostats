package me.zerostats;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * /zerostats confirm - runs the configured stat-reset command (default "setstat %player% %stat% 0")
 * for every stat in "stats" and for every player on the whitelist right now. The whitelist is read
 * each time the command runs, so players added or removed later are always included.
 */
public final class ZeroStatsPlugin extends JavaPlugin implements TabExecutor {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        PluginCommand command = getCommand("zerostats");
        if (command != null) {
            command.setExecutor(this);
            command.setTabCompleter(this);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("zerostats.use")) {
            sender.sendMessage(msg("no-permission"));
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage(msg("reloaded"));
            return true;
        }

        List<String> names = whitelistedNames();
        List<String> stats = getConfig().getStringList("stats");
        String template = getConfig().getString("command", "setstat %player% %stat% 0");

        if (names.isEmpty() || stats.isEmpty()) {
            sender.sendMessage(msg("empty"));
            return true;
        }

        String players = String.valueOf(names.size());
        String commands = String.valueOf(names.size() * stats.size());

        boolean confirmed = args.length > 0 && args[0].equalsIgnoreCase("confirm");
        if (!confirmed) {
            sender.sendMessage(msg("preview",
                    "%stats%", String.join(", ", stats), "%players%", players, "%commands%", commands));
            return true;
        }

        // The global region scheduler runs on the main thread on Paper and on Folia's global region.
        getServer().getGlobalRegionScheduler().run(this, task -> {
            ConsoleCommandSender console = getServer().getConsoleSender();
            for (String name : names) {
                for (String stat : stats) {
                    getServer().dispatchCommand(console, apply(template, "%player%", name, "%stat%", stat));
                }
            }
            sender.sendMessage(msg("done", "%players%", players, "%commands%", commands));
        });
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || !sender.hasPermission("zerostats.use")) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (String option : List.of("confirm", "reload")) {
            if (option.startsWith(args[0].toLowerCase())) {
                out.add(option);
            }
        }
        return out;
    }

    /** Names of everyone on the whitelist right now, A-Z. */
    private List<String> whitelistedNames() {
        List<String> names = new ArrayList<>();
        for (OfflinePlayer player : getServer().getWhitelistedPlayers()) {
            String name = player.getName();
            if (name != null && !name.isBlank()) {
                names.add(name);
            }
        }
        names.sort(Comparator.comparing(String::toLowerCase));
        return names;
    }

    private Component msg(String key, String... replacements) {
        String prefix = getConfig().getString("messages.prefix", "");
        String text = getConfig().getString("messages." + key, "&cMissing message: " + key);
        return LEGACY.deserialize(prefix + apply(text, replacements));
    }

    private static String apply(String text, String... pairs) {
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            text = text.replace(pairs[i], pairs[i + 1]);
        }
        return text;
    }
}
