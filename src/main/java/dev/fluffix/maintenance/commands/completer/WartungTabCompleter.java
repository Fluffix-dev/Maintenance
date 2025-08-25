package dev.fluffix.maintenance.commands.completer;

import dev.fluffix.maintenance.manager.MaintenanceManager;
import dev.fluffix.maintenance.plugin.MaintenancePlugin;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class WartungTabCompleter implements TabCompleter {

    private static final List<String> ROOT_SUBS = Arrays.asList("on", "off", "add", "list");
    private final MaintenanceManager manager;

    public WartungTabCompleter() {
        this.manager = MaintenancePlugin.getInstance().getMaintenanceManager();
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender,
                                                @NotNull Command command,
                                                @NotNull String alias,
                                                @NotNull String[] args) {
        // Spieler brauchen Permission; Konsole darf immer
        if (sender instanceof Player player && !player.hasPermission("maintenance.admin")) {
            return List.of();
        }

        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            List<String> out = new ArrayList<>();
            for (String s : ROOT_SUBS) {
                if (s.startsWith(prefix)) out.add(s);
            }
            return out;
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            String prefix = args[1].toLowerCase(Locale.ROOT);

            // Nur bei /wartungen add <name>
            if (sub.equals("add")) {
                List<String> names = new ArrayList<>();
                for (Player online : Bukkit.getOnlinePlayers()) {
                    String name = online.getName();
                    if (!name.toLowerCase(Locale.ROOT).startsWith(prefix)) continue;
                    // Optional: bereits whitelisted nicht vorschlagen
                    if (manager.isWhitelisted(online.getUniqueId().toString())) continue;
                    names.add(name);
                }
                return names;
            }
        }

        return List.of();
    }
}
