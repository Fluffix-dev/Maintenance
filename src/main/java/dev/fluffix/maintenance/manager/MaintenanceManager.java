package dev.fluffix.maintenance.manager;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class MaintenanceManager {
    private final ConfigManager config;
    private final WhitelistManager whitelist;
    private final MessageManager messages;

    public MaintenanceManager(Path dataFolder) throws IOException {
        this.config = new ConfigManager(dataFolder);
        this.whitelist = new WhitelistManager(dataFolder);
        this.messages = new MessageManager(dataFolder);
    }

    // --- Wartungsmodus ---
    public boolean isActive() { return config.isActive(); }
    public void enable() throws IOException { config.setActive(true); }
    public void disable() throws IOException { config.setActive(false); }
    public void toggle() throws IOException { config.toggle(); }

    // --- Whitelist ---
    public boolean isWhitelisted(String uniqueId) { return whitelist.isWhitelisted(uniqueId); }
    public void addWhitelist(String uniqueId, String name) throws IOException { whitelist.add(uniqueId, name); }
    public boolean removeWhitelist(String uniqueId) throws IOException { return whitelist.removeById(uniqueId); }
    public List<Map<String, String>> listWhitelist() { return whitelist.list(); }

    // --- Messages ---
    public MessageManager messages() { return messages; }

    // --- Kick Helper (Paper API) ---
    public void kickNotWhitelisted(Player player) {
        Component msg = messages.kickNotWhitelistedMessage(
                MessageManager.placeholder("player", player.getName())
        );
        player.kick(msg); // Paper API (1.20+). Für Spigot <1.20: msg.toString()
    }
}
