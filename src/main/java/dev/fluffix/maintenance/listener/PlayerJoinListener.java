package dev.fluffix.maintenance.listener;

import dev.fluffix.maintenance.manager.MaintenanceManager;
import dev.fluffix.maintenance.plugin.MaintenancePlugin;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final MaintenanceManager manager;

    public PlayerJoinListener() {
        Bukkit.getPluginManager().registerEvents(this, MaintenancePlugin.getInstance());
        this.manager = MaintenancePlugin.getInstance().getMaintenanceManager();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!manager.isActive()) return;

        String uuid = event.getPlayer().getUniqueId().toString();
        if (manager.isWhitelisted(uuid)) return;

        Component kickMessage = manager.messages().kickNotWhitelistedMessage(
                dev.fluffix.maintenance.manager.MessageManager.placeholder("player", event.getPlayer().getName())
        );

        event.getPlayer().kick(kickMessage);
    }
}
