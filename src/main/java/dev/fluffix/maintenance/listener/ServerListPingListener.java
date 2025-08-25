package dev.fluffix.maintenance.listener;

import dev.fluffix.maintenance.manager.MessageManager;
import dev.fluffix.maintenance.plugin.MaintenancePlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;

public class ServerListPingListener implements Listener {

    public ServerListPingListener() {
        Bukkit.getPluginManager().registerEvents(this, MaintenancePlugin.getInstance());
    }

    @EventHandler
    public void handlePing(ServerListPingEvent event) {
        // Nur wenn Wartungsmodus aktiv ist → MOTD setzen
        if (!MaintenancePlugin.getInstance().getMaintenanceManager().isActive()) {
            return; // sonst Standard-MOTD lassen
        }

        // <state> als Component einsetzen
        Component state = Component.text("Aktiviert", NamedTextColor.RED);

        Component motd = MaintenancePlugin.getInstance().getMaintenanceManager().messages().motd(
                Placeholder.component("state", state)
        );

        event.motd(motd);
    }
}
