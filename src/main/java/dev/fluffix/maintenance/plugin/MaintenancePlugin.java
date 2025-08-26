package dev.fluffix.maintenance.plugin;

import dev.fluffix.maintenance.commands.WartungCommand;
import dev.fluffix.maintenance.commands.completer.WartungTabCompleter;
import dev.fluffix.maintenance.listener.PlayerJoinListener;
import dev.fluffix.maintenance.listener.ServerListPingListener;
import dev.fluffix.maintenance.logger.PluginLogger;
import dev.fluffix.maintenance.manager.MaintenanceManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Files;

public class MaintenancePlugin extends JavaPlugin {

    private static MaintenancePlugin instance;
    private MaintenanceManager maintenanceManager;

    public static MaintenancePlugin getInstance() {
        return instance != null ? instance : JavaPlugin.getPlugin(MaintenancePlugin.class);
    }

    @Override
    public void onEnable() {
        instance = this;

        try {
            Files.createDirectories(getDataFolder().toPath());
        } catch (IOException e) {
            PluginLogger.print("Konnte den Datenordner nicht erstellen: " + e.getMessage(), "BLUE");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        try {
            maintenanceManager = new MaintenanceManager(getDataFolder().toPath());
        } catch (Exception e) {
            PluginLogger.print("MaintenanceManager konnte nicht geladen werden: " + e.getMessage(), "RED");
            e.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        PluginLogger.print("Maintenance wurde erfolgreich geladen", "BLUE");
        PluginLogger.print("Version » " + getDescription().getVersion(), "BLUE");
        PluginLogger.print("Author » FluffixYT", "RED");
        PluginLogger.print("GitHub » https://github.com/FluffixYT", "RED");
        PluginLogger.print("Maintenance » " + (maintenanceManager.isActive() ? "Aktiviert" : "Deaktiviert"), "RED");

        if (getCommand("wartungen") != null) {
            getCommand("wartungen").setExecutor(new WartungCommand());
            getCommand("wartungen").setTabCompleter(new WartungTabCompleter());
        } else {
            getLogger().warning("Command 'wartungen' nicht in plugin.yml definiert!");
        }

        new ServerListPingListener();
        new PlayerJoinListener();
    }

    @Override
    public void onDisable() {
        PluginLogger.print("Maintenance Plugin wird heruntergefahren...", "RED");
        instance = null;
    }

    public MaintenanceManager getMaintenanceManager() {
        return maintenanceManager;
    }
}
