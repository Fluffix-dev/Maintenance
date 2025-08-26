package dev.fluffix.maintenance.manager;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.fluffix.maintenance.configuration.JsonFileBuilder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class MessageManager {
    private static final String KEY_PREFIX = "prefix";
    private static final String KEY_MESSAGES = "messages";
    private static final String KEY_KICK_NOT_WHITELISTED = "kick_not_whitelisted";
    private static final String KEY_MOTD = "motd";

    private final File file;
    private final JsonFileBuilder builder;
    private final ObjectMapper mapper = new ObjectMapper();
    private final MiniMessage mini = MiniMessage.miniMessage();

    public MessageManager(Path dataFolder) throws IOException {
        Files.createDirectories(dataFolder);
        this.file = dataFolder.resolve("message.json").toFile();
        this.builder = new JsonFileBuilder();
        loadOrInit();
    }

    private void loadOrInit() throws IOException {
        if (file.exists()) {
            builder.loadFromFile(file);
            ensureShapeAndDefaults();
        } else {
            builder.add(KEY_PREFIX, "<gray>[<gradient:#00E5FF:#00FFA3>Maintenance</gradient>]</gray> ");
            builder.addObject(KEY_MESSAGES, createDefaultMessages());
            save();
        }
    }

    private void ensureShapeAndDefaults() throws IOException {
        ObjectNode root = builder.getRootNode();
        if (!root.has(KEY_PREFIX)) root.put(KEY_PREFIX, "<gray>[Maintenance]</gray> ");
        if (!root.has(KEY_MESSAGES) || !root.get(KEY_MESSAGES).isObject()) {
            root.set(KEY_MESSAGES, createDefaultMessages());
        } else {
            ObjectNode msgs = (ObjectNode) root.get(KEY_MESSAGES);
            createDefaultMessages().fields().forEachRemaining(entry -> {
                if (!msgs.has(entry.getKey())) {
                    msgs.put(entry.getKey(), entry.getValue().asText());
                }
            });
        }
        save();
    }

    private ObjectNode createDefaultMessages() {
        ObjectNode msgs = mapper.createObjectNode();

        msgs.put("maintenance_on", "<green>Wartungsmodus wurde aktiviert.</green>");
        msgs.put("maintenance_off", "<red>Wartungsmodus wurde deaktiviert.</red>");
        msgs.put(KEY_KICK_NOT_WHITELISTED,
                "<red>Du bist nicht auf der Whitelist!</red>\n<gray>Beantrage Zugang bei einem Teammitglied.</gray>");

        msgs.put(KEY_MOTD, "<gradient:#00E5FF:#00FFA3>Willkommen!</gradient> <gray>| Wartungsmodus: <state></gray>");

        msgs.put("cmd_no_permission", "<red>Du hast keine Berechtigung.</red>");
        msgs.put("cmd_usage", "<yellow>Verwendung: <white><label> &lt;on|off|add|remove|list></white></yellow>");
        msgs.put("cmd_usage_add", "<yellow>Verwendung: <white><label> add &lt;Spielername></white></yellow>");
        msgs.put("cmd_usage_remove", "<yellow>Verwendung: <white><label> remove &lt;Spielername></white></yellow>");
        msgs.put("cmd_player_offline", "<red>Spieler <white><target></white> ist nicht online.</red>");
        msgs.put("cmd_error_enable", "<red>Fehler beim Aktivieren des Wartungsmodus.</red>");
        msgs.put("cmd_error_disable", "<red>Fehler beim Deaktivieren des Wartungsmodus.</red>");
        msgs.put("cmd_error_whitelist_add", "<red>Fehler beim Hinzufügen zur Whitelist.</red>");
        msgs.put("cmd_error_whitelist_remove", "<red>Fehler beim Entfernen aus der Whitelist.</red>");
        msgs.put("cmd_whitelist_added", "<green><target></green> (<gray><uuid></gray>) wurde zur Whitelist hinzugefügt.");
        msgs.put("cmd_whitelist_removed", "<red><target></red> (<gray><uuid></gray>) wurde von der Whitelist entfernt.");
        msgs.put("cmd_not_whitelisted", "<red><target></red> ist nicht auf der Whitelist.");
        msgs.put("cmd_whitelist_header", "<yellow>Whitelist:</yellow>");
        msgs.put("cmd_whitelist_entry", "<gray>-</gray> <white><name></white> <dark_gray>(<gray><uuid></gray>)</dark_gray>");

        return msgs;
    }

    private void save() throws IOException {
        builder.build(file.getAbsolutePath());
    }

    public String getPrefixRaw() { return builder.getString(KEY_PREFIX); }
    public void setPrefixRaw(String prefix) throws IOException { builder.add(KEY_PREFIX, prefix); save(); }

    public String getMessageRaw(String key) {
        JsonNode msgs = builder.getRootNode().get(KEY_MESSAGES);
        if (msgs != null && msgs.isObject()) {
            JsonNode n = msgs.get(key);
            return n != null ? n.asText() : null;
        }
        return null;
    }

    public void setMessageRaw(String key, String value) throws IOException {
        ObjectNode msgs = (ObjectNode) builder.getRootNode().get(KEY_MESSAGES);
        msgs.put(key, value);
        save();
    }

    public Map<String, String> allMessagesRaw() {
        Map<String, String> map = new LinkedHashMap<>();
        JsonNode msgs = builder.getRootNode().get(KEY_MESSAGES);
        if (msgs != null && msgs.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> it = msgs.fields();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> e = it.next();
                map.put(e.getKey(), e.getValue().asText());
            }
        }
        return map;
    }

    public Component prefix() {
        String raw = getPrefixRaw();
        return raw != null ? mini.deserialize(raw) : Component.empty();
    }

    public Component message(String key, TagResolver... resolvers) {
        String raw = getMessageRaw(key);
        if (raw == null) return Component.empty();
        return resolvers != null && resolvers.length > 0
                ? mini.deserialize(raw, TagResolver.resolver(resolvers))
                : mini.deserialize(raw);
    }

    public Component kickNotWhitelistedMessage(TagResolver... resolvers) {
        return message(KEY_KICK_NOT_WHITELISTED, resolvers);
    }

    public Component motd(TagResolver... resolvers) {
        return message(KEY_MOTD, resolvers);
    }

    public static TagResolver placeholder(String key, String value) {
        return Placeholder.parsed(key, value);
    }
}
