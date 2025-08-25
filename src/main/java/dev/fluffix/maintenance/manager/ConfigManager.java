package dev.fluffix.maintenance.manager;

import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.fluffix.maintenance.configuration.JsonFileBuilder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private final File file;
    private final JsonFileBuilder builder;

    public ConfigManager(Path dataFolder) throws IOException {
        Files.createDirectories(dataFolder);
        this.file = dataFolder.resolve("config.json").toFile();
        this.builder = new JsonFileBuilder();
        loadOrInit();
    }

    private void loadOrInit() throws IOException {
        if (file.exists()) {
            builder.loadFromFile(file);
        } else {
            builder.add("isActive", false);
            save();
        }
    }

    public boolean isActive() {
        return builder.getBoolean("isActive");
    }

    public void setActive(boolean active) throws IOException {
        builder.add("isActive", active);
        save();
    }

    public void toggle() throws IOException {
        setActive(!isActive());
    }

    public ObjectNode asObject() {
        return builder.getRootNode();
    }

    private void save() throws IOException {
        builder.build(file.getAbsolutePath());
    }
}
