package dev.fluffix.maintenance.manager;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.fluffix.maintenance.configuration.JsonFileBuilder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class WhitelistManager {
    private static final String KEY_ROOT = "whitelist";

    private final File file;
    private final JsonFileBuilder builder;
    private final ObjectMapper mapper = new ObjectMapper();

    public WhitelistManager(Path dataFolder) throws IOException {
        Files.createDirectories(dataFolder);
        this.file = dataFolder.resolve("whitelist.json").toFile();
        this.builder = new JsonFileBuilder();
        loadOrInit();
    }

    private void loadOrInit() throws IOException {
        if (file.exists()) {
            builder.loadFromFile(file);
            if (!builder.contains(KEY_ROOT)) {
                builder.getRootNode().set(KEY_ROOT, mapper.createArrayNode());
                save();
            }
        } else {
            builder.getRootNode().set(KEY_ROOT, mapper.createArrayNode());
            save();
        }
    }

    public boolean isWhitelisted(String uniqueId) {
        return streamArray().anyMatch(node -> uniqueId.equalsIgnoreCase(node.path("UniqueID").asText()));
    }

    public void add(String uniqueId, String name) throws IOException {
        if (isWhitelisted(uniqueId)) return;
        ArrayNode array = getArray();
        ObjectNode entry = mapper.createObjectNode();
        entry.put("UniqueID", uniqueId);
        entry.put("Name", name);
        array.add(entry);
        save();
    }

    public boolean removeById(String uniqueId) throws IOException {
        ArrayNode array = getArray();
        boolean removed = false;
        for (int i = 0; i < array.size(); i++) {
            JsonNode node = array.get(i);
            if (uniqueId.equalsIgnoreCase(node.path("UniqueID").asText())) {
                array.remove(i);
                removed = true;
                break;
            }
        }
        if (removed) save();
        return removed;
    }

    public List<Map<String, String>> list() {
        List<Map<String, String>> out = new ArrayList<>();
        streamArray().forEach(node -> {
            Map<String, String> m = new LinkedHashMap<>();
            m.put("UniqueID", node.path("UniqueID").asText());
            m.put("Name", node.path("Name").asText());
            out.add(m);
        });
        return out;
    }

    private ArrayNode getArray() {
        JsonNode node = builder.getRootNode().get(KEY_ROOT);
        if (node instanceof ArrayNode) {
            return (ArrayNode) node;
        }
        ArrayNode fresh = mapper.createArrayNode();
        builder.getRootNode().set(KEY_ROOT, fresh);
        return fresh;
    }

    private java.util.stream.Stream<ObjectNode> streamArray() {
        ArrayNode array = getArray();
        List<ObjectNode> list = new ArrayList<>();
        array.forEach(n -> { if (n instanceof ObjectNode) list.add((ObjectNode) n); });
        return list.stream();
    }

    private void save() throws IOException {
        builder.build(file.getAbsolutePath());
    }
}
