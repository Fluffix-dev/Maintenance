package dev.fluffix.maintenance.commands;

import dev.fluffix.maintenance.manager.MaintenanceManager;
import dev.fluffix.maintenance.plugin.MaintenancePlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

import static dev.fluffix.maintenance.manager.MessageManager.placeholder;

public class WartungCommand implements CommandExecutor {

    private final MaintenanceManager manager;

    public WartungCommand() {
        this.manager = MaintenancePlugin.getInstance().getMaintenanceManager();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender,
                             @NotNull Command command,
                             @NotNull String label,
                             @NotNull String[] args) {

        if (sender instanceof Player player && !player.hasPermission("maintenance.admin")) {
            send(sender, "cmd_no_permission");
            return true;
        }

        if (args.length == 0) {
            send(sender, "cmd_usage", placeholder("label", "/" + label));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "on" -> {
                try {
                    manager.enable();
                    Bukkit.broadcast(manager.messages().prefix()
                            .append(manager.messages().message("maintenance_on")));
                } catch (IOException e) {
                    send(sender, "cmd_error_enable");
                }
            }

            case "off" -> {
                try {
                    manager.disable();
                    Bukkit.broadcast(manager.messages().prefix()
                            .append(manager.messages().message("maintenance_off")));
                } catch (IOException e) {
                    send(sender, "cmd_error_disable");
                }
            }

            case "add" -> {
                if (args.length < 2) {
                    send(sender, "cmd_usage_add", placeholder("label", "/" + label));
                    return true;
                }

                String nameArg = args[1];

                Player target = Bukkit.getPlayerExact(nameArg);
                if (target != null) {
                    try {
                        manager.addWhitelist(target.getUniqueId().toString(), target.getName());
                        send(sender, "cmd_whitelist_added",
                                placeholder("target", target.getName()),
                                placeholder("uuid", target.getUniqueId().toString()));
                    } catch (IOException e) {
                        send(sender, "cmd_error_whitelist_add");
                    }
                    return true;
                }

                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayerIfCached(nameArg);
                if (offlinePlayer == null) {
                    offlinePlayer = Bukkit.getOfflinePlayer(nameArg);
                }
                UUID uuid = offlinePlayer.getUniqueId();

                if (uuid == null) {
                    send(sender, "cmd_player_offline", placeholder("target", nameArg));
                    return true;
                }

                try {
                    manager.addWhitelist(uuid.toString(),
                            offlinePlayer.getName() != null ? offlinePlayer.getName() : nameArg);
                    send(sender, "cmd_whitelist_added",
                            placeholder("target", offlinePlayer.getName() != null ? offlinePlayer.getName() : nameArg),
                            placeholder("uuid", uuid.toString()));
                } catch (IOException e) {
                    send(sender, "cmd_error_whitelist_add");
                }
            }

            case "remove" -> {
                if (args.length < 2) {
                    send(sender, "cmd_usage_remove", placeholder("label", "/" + label));
                    return true;
                }

                String nameArg = args[1];

                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayerIfCached(nameArg);
                if (offlinePlayer == null) {
                    Player online = Bukkit.getPlayerExact(nameArg);
                    if (online != null) {
                        offlinePlayer = online;
                    } else {
                        offlinePlayer = Bukkit.getOfflinePlayer(nameArg);
                    }
                }

                UUID uuid = offlinePlayer.getUniqueId();
                if (uuid == null) {
                    send(sender, "cmd_player_offline", placeholder("target", nameArg));
                    return true;
                }

                if (!manager.isWhitelisted(uuid.toString())) {
                    send(sender, "cmd_not_whitelisted",
                            placeholder("target", offlinePlayer.getName() != null ? offlinePlayer.getName() : nameArg));
                    return true;
                }

                try {
                    manager.removeWhitelist(uuid.toString());
                    send(sender, "cmd_whitelist_removed",
                            placeholder("target", offlinePlayer.getName() != null ? offlinePlayer.getName() : nameArg),
                            placeholder("uuid", uuid.toString()));
                } catch (IOException e) {
                    send(sender, "cmd_error_whitelist_remove");
                }
            }

            case "list" -> {
                sendLine(sender, manager.messages().prefix()
                        .append(manager.messages().message("cmd_whitelist_header")));

                for (Map<String, String> entry : manager.listWhitelist()) {
                    TagResolver r = TagResolver.resolver(
                            placeholder("name", entry.getOrDefault("Name", "unknown")),
                            placeholder("uuid", entry.getOrDefault("UniqueID", "unknown"))
                    );
                    sendLine(sender, manager.messages().message("cmd_whitelist_entry", r));
                }
            }

            default -> send(sender, "cmd_usage", placeholder("label", "/" + label));
        }

        return true;
    }

    private void send(CommandSender sender, String key, TagResolver... resolvers) {
        Component comp = manager.messages().prefix().append(manager.messages().message(key, resolvers));
        sender.sendMessage(comp);
    }

    private void sendLine(CommandSender sender, Component comp) {
        sender.sendMessage(comp);
    }
}
