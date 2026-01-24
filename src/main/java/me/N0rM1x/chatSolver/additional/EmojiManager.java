package me.N0rM1x.chatSolver.additional;

import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class EmojiManager {
    private final Map<String, String> emojiMap = new HashMap<>();
    private final Path configDir;
    private final Yaml yaml = new Yaml();

    public EmojiManager(Path configDir) {
        this.configDir = configDir;
        loadEmojis();
    }

    private void loadEmojis() {
        File emojisFile = configDir.resolve("emojis.yml").toFile();

        if (!emojisFile.exists()) {
            System.err.println("emojis.yml not found, no emojis loaded");
            return;
        }

        try (FileInputStream fis = new FileInputStream(emojisFile)) {
            Map<String, Object> emojis = yaml.load(fis);
            if (emojis != null) {
                for (Map.Entry<String, Object> entry : emojis.entrySet()) {
                    emojiMap.put(":" + entry.getKey() + ":", entry.getValue().toString());
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load emojis.yml: " + e.getMessage());
        }
    }

    public String replaceEmojis(String message) {
        for (Map.Entry<String, String> entry : emojiMap.entrySet()) {
            message = message.replace(entry.getKey(), entry.getValue());
        }
        return message;
    }
}