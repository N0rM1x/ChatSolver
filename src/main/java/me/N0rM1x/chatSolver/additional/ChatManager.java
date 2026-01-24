package me.N0rM1x.chatSolver.additional;

import me.N0rM1x.chatSolver.utils.MiniLite;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatManager {
    private static Path configDir;
    private Map<String, Object> config;
    private Map<String, Object> stylesConfig;
    private Map<String, Object> messageConfig;
    private Map<String, String> colorMap = new HashMap<>();

    private String chatConfigStyle;
    private String defaultPrefixStyle;
    private String defaultSuffixStyle;
    private String defaultChatColorStyle;

    private final Yaml yaml = new Yaml();

    public ChatManager(Path configDir, String lang) {
        ChatManager.configDir = configDir;

        try {
            Files.createDirectories(configDir);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create config directory", e);
        }

        loadConfig();
        loadStylesConfig();
        loadColorsConfig();
        loadMessageConfig(lang);

        chatConfigStyle = getConfigString("chats.default.style");
        defaultPrefixStyle = getConfigString("prefixes.default.prefix");
        defaultSuffixStyle = getConfigString("suffixes.default.suffix");
        defaultChatColorStyle = getConfigString("chatcolor.default.color");
    }

    public enum MessageType {
        CHATCOLOR,
        PREFIX,
        SUFFIX,
        CONSOLE
    }

    private void loadConfig() {
        File configFile = configDir.resolve("config.yml").toFile();

        try {
            if (!configFile.exists()) {
                copyResourceToFile("/config.yml", configFile);
            }

            try (FileInputStream fis = new FileInputStream(configFile)) {
                config = yaml.load(fis);
                if (config == null || config.isEmpty()) {
                    throw new RuntimeException("config.yml is empty or corrupted");
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load config.yml: " + e.getMessage() + ", restoring from resources");
            backupAndRestore("/config.yml", configFile);
            loadConfig(); // Retry
        }
    }

    private void loadStylesConfig() {
        File stylesFile = configDir.resolve("player-styles.yml").toFile();
        if (!stylesFile.exists()) {
            stylesConfig = new HashMap<>();
            stylesConfig.put("player-prefixes", new HashMap<>());
            stylesConfig.put("player-suffixes", new HashMap<>());
            stylesConfig.put("player-chat-color", new HashMap<>());
            saveStylesConfig();
            return;
        }

        try (FileInputStream fis = new FileInputStream(stylesFile)) {
            stylesConfig = yaml.load(fis);
            if (stylesConfig == null) {
                stylesConfig = new HashMap<>();
            }
        } catch (Exception e) {
            System.err.println("Failed to load player-styles.yml: " + e.getMessage());
            stylesConfig = new HashMap<>();
        }
    }

    private void loadColorsConfig() {
        File colorsFile = configDir.resolve("colors_config.yml").toFile();

        try {
            if (!colorsFile.exists()) {
                copyResourceToFile("/colors_config.yml", colorsFile);
            }

            try (FileInputStream fis = new FileInputStream(colorsFile)) {
                Map<Object, Object> colors = yaml.load(fis);
                if (colors == null || colors.isEmpty()) {
                    throw new RuntimeException("colors_config.yml is empty or corrupted");
                }
                for (Map.Entry<Object, Object> entry : colors.entrySet()) {
                    String key = entry.getKey().toString();
                    if (key.length() == 1) {
                        colorMap.put(key, entry.getValue().toString());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load colors_config.yml: " + e.getMessage() + ", restoring from resources");
            backupAndRestore("/colors_config.yml", colorsFile);

            try (FileInputStream fis = new FileInputStream(colorsFile)) {
                Map<Object, Object> colors = yaml.load(fis);
                if (colors != null && !colors.isEmpty()) {
                    for (Map.Entry<Object, Object> entry : colors.entrySet()) {
                        String key = entry.getKey().toString();
                        if (key.length() == 1) {
                            colorMap.put(key, entry.getValue().toString());
                        }
                    }
                }
            } catch (Exception ex) {
                throw new RuntimeException("Failed to restore colors_config.yml even from resources", ex);
            }
        }
    }

    private void loadMessageConfig(String lang) {
        File messagesFile = configDir.resolve("message_lang").resolve(lang).toFile();

        try {
            if (!messagesFile.exists()) {
                messagesFile.getParentFile().mkdirs();
                copyResourceToFile("/message_lang/" + lang, messagesFile);
            }

            try (FileInputStream fis = new FileInputStream(messagesFile)) {
                messageConfig = yaml.load(fis);
                if (messageConfig == null || messageConfig.isEmpty()) {
                    throw new RuntimeException("Message config is empty or corrupted");
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load " + lang + ": " + e.getMessage() + ", trying en-US.yml");
            messagesFile = configDir.resolve("message_lang/en-US.yml").toFile();

            try {
                if (!messagesFile.exists()) {
                    copyResourceToFile("/message_lang/en-US.yml", messagesFile);
                }

                try (FileInputStream fis = new FileInputStream(messagesFile)) {
                    messageConfig = yaml.load(fis);
                    if (messageConfig == null || messageConfig.isEmpty()) {
                        throw new RuntimeException("en-US.yml is corrupted");
                    }
                }
            } catch (Exception ex) {
                System.err.println("Failed to load en-US.yml: " + ex.getMessage() + ", restoring from resources");
                backupAndRestore("/message_lang/en-US.yml", messagesFile);
                loadMessageConfig("en-US.yml");
            }
        }
    }

    private void copyResourceToFile(String resourcePath, File targetFile) throws IOException {
        try (InputStream in = getClass().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("Resource not found: " + resourcePath);
            }
            Files.copy(in, targetFile.toPath());
            System.out.println("Copied " + resourcePath + " to " + targetFile.getName());
        }
    }

    private void backupAndRestore(String resourcePath, File targetFile) {
        try {
            if (targetFile.exists()) {
                File backup = new File(targetFile.getParent(), targetFile.getName() + ".broken");
                if (backup.exists()) backup.delete();
                Files.move(targetFile.toPath(), backup.toPath());
                System.out.println("Backed up broken config to " + backup.getName());
            }
            copyResourceToFile(resourcePath, targetFile);
        } catch (Exception e) {
            throw new RuntimeException("Failed to restore config from resources", e);
        }
    }

    public void saveStylesConfig() {
        File stylesFile = configDir.resolve("player-styles.yml").toFile();
        try (FileWriter writer = new FileWriter(stylesFile)) {
            DumperOptions options = new DumperOptions();
            options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
            options.setPrettyFlow(true);
            options.setIndent(2);

            Yaml blockYaml = new Yaml(options);
            blockYaml.dump(stylesConfig, writer);
        } catch (IOException e) {
            System.err.println("Failed to save player-styles.yml: " + e.getMessage());
        }
    }

    public void reloadStylesConfig() {
        loadStylesConfig();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getLangYaml(String target) {
        Object section = messageConfig.get(target);
        if (section instanceof Map) {
            return (Map<String, Object>) section;
        }
        System.err.println("Missing language section: " + target);
        return new HashMap<>();
    }

    public String getMessageString(Map<String, Object> messages, String key) {
        Object value = messages.get(key);
        if (value != null) {
            return value.toString();
        }
        System.err.println("Missing message key: " + key);
        return "Missing: " + key;
    }

    public Text getMessage(Map<String, Object> messages, String key) {
        return color(getMessageString(messages, key));
    }

    public Text color(String from) {

        from = from.replace("<", "§§LT§§").replace(">", "§§GT§§");

        Pattern hexPattern = Pattern.compile("&#([0-9A-Fa-f]{6})");
        Pattern oldPattern = Pattern.compile("&(.)");

        Matcher hexMatcher = hexPattern.matcher(from);
        StringBuilder buffer = new StringBuilder();

        while (hexMatcher.find()) {
            String hexCode = hexMatcher.group(1);
            hexMatcher.appendReplacement(buffer, "<#" + hexCode + ">");
        }
        hexMatcher.appendTail(buffer);
        from = buffer.toString();

        Matcher oldMatcher = oldPattern.matcher(from);
        buffer.setLength(0);

        while (oldMatcher.find()) {
            String colorCode = oldMatcher.group(1);
            String replacement = colorMap.getOrDefault(colorCode, "&" + colorCode);
            oldMatcher.appendReplacement(buffer, replacement);
        }
        oldMatcher.appendTail(buffer);
        from = buffer.toString();

        Text parsed = MiniLite.parse(from);

        return MiniLite.restoreEscaped(parsed);
    }

    public static String placeHolder(String from, MessageType type, String playerName, String placeHolder) {
        return switch (type) {
            case CHATCOLOR -> from.replace("%chatColor%", placeHolder).replace("%playerName%", playerName);
            case PREFIX -> from.replace("%prefix%", placeHolder).replace("%playerName%", playerName);
            case SUFFIX -> from.replace("%suffix%", placeHolder).replace("%playerName%", playerName);
            default -> from;
        };
    }

    public Text getFormattedMessage(ServerPlayerEntity player, String message) {
        reloadStylesConfig();
        String playerName = player.getName().getString();

        String prefix = getPlayerPrefix(playerName);
        String suffix = getPlayerSuffix(playerName);
        String chatColor = getPlayerChatColor(playerName);

        String formattedMessage = chatConfigStyle
                .replace("%prefix%", prefix)
                .replace("%player%", playerName)
                .replace("%suffix%", suffix)
                .replace("%message%", message)
                .replace("%chatcolor%", chatColor);

        return color(formattedMessage);
    }

    @SuppressWarnings("unchecked")
    public String getPlayerPrefix(String playerName) {
        Map<String, Object> prefixes = (Map<String, Object>) stylesConfig.get("player-prefixes");
        if (prefixes != null && prefixes.containsKey(playerName)) {
            return prefixes.get(playerName).toString();
        }
        return defaultPrefixStyle;
    }

    @SuppressWarnings("unchecked")
    public String getPlayerSuffix(String playerName) {
        Map<String, Object> suffixes = (Map<String, Object>) stylesConfig.get("player-suffixes");
        if (suffixes != null && suffixes.containsKey(playerName)) {
            return suffixes.get(playerName).toString();
        }
        return defaultSuffixStyle;
    }

    @SuppressWarnings("unchecked")
    public String getPlayerChatColor(String playerName) {
        Map<String, Object> chatColors = (Map<String, Object>) stylesConfig.get("player-chat-color");
        if (chatColors != null && chatColors.containsKey(playerName)) {
            return chatColors.get(playerName).toString();
        }
        return defaultChatColorStyle;
    }

    @SuppressWarnings("unchecked")
    public boolean setPlayerPrefix(String playerName, String prefix) {
        if (prefix == null || playerName == null) return false;
        Map<String, Object> prefixes = (Map<String, Object>) stylesConfig.computeIfAbsent("player-prefixes", k -> new HashMap<>());
        prefixes.put(playerName, prefix);
        return true;
    }

    @SuppressWarnings("unchecked")
    public boolean clearPlayerPrefix(String playerName) {
        if (playerName == null) return false;
        Map<String, Object> prefixes = (Map<String, Object>) stylesConfig.computeIfAbsent("player-prefixes", k -> new HashMap<>());
        prefixes.put(playerName, defaultPrefixStyle);
        return true;
    }

    @SuppressWarnings("unchecked")
    public boolean setPlayerSuffix(String playerName, String suffix) {
        if (suffix == null || playerName == null) return false;
        Map<String, Object> suffixes = (Map<String, Object>) stylesConfig.computeIfAbsent("player-suffixes", k -> new HashMap<>());
        suffixes.put(playerName, suffix);
        return true;
    }

    @SuppressWarnings("unchecked")
    public boolean clearPlayerSuffix(String playerName) {
        if (playerName == null) return false;
        Map<String, Object> suffixes = (Map<String, Object>) stylesConfig.computeIfAbsent("player-suffixes", k -> new HashMap<>());
        suffixes.put(playerName, defaultSuffixStyle);
        return true;
    }

    @SuppressWarnings("unchecked")
    public boolean setPlayerChatColor(String playerName, String chatColor) {
        if (chatColor == null || playerName == null) return false;
        Map<String, Object> chatColors = (Map<String, Object>) stylesConfig.computeIfAbsent("player-chat-color", k -> new HashMap<>());
        chatColors.put(playerName, chatColor);
        return true;
    }

    @SuppressWarnings("unchecked")
    public boolean clearPlayerChatColor(String playerName) {
        if (playerName == null) return false;
        Map<String, Object> chatColors = (Map<String, Object>) stylesConfig.computeIfAbsent("player-chat-color", k -> new HashMap<>());
        chatColors.put(playerName, defaultChatColorStyle);
        return true;
    }

    @SuppressWarnings("unchecked")
    private String getConfigString(String path) {
        String[] keys = path.split("\\.");
        Map<String, Object> current = config;

        for (int i = 0; i < keys.length - 1; i++) {
            Object next = current.get(keys[i]);
            if (next instanceof Map) {
                current = (Map<String, Object>) next;
            } else {
                throw new RuntimeException("Invalid config path: " + path);
            }
        }

        Object value = current.get(keys[keys.length - 1]);
        if (value == null) {
            throw new RuntimeException("Missing config value: " + path);
        }
        return value.toString();
    }
}