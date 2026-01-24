package me.N0rM1x.chatSolver;

import me.N0rM1x.chatSolver.additional.ChatManager;
import me.N0rM1x.chatSolver.additional.EmojiManager;
import me.N0rM1x.chatSolver.additional.PingUpdate;
import me.N0rM1x.chatSolver.additional.TabListManager;
import me.N0rM1x.chatSolver.commands.ChatColorCMD;
import me.N0rM1x.chatSolver.commands.PrefixCMD;
import me.N0rM1x.chatSolver.commands.SuffixCMD;
import me.N0rM1x.chatSolver.listeners.ChatListener;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class ChatSolver implements DedicatedServerModInitializer {

    public static final String MOD_ID = "chatsolver";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ChatSolver instance;

    private ChatManager chatManager;
    private EmojiManager emojiManager;
    private PingUpdate pingUpdate;
    private TabListManager tabListManager;

    private Path dataFolder;
    private Map<String, Object> config;

    @Override
    public void onInitializeServer() {
        instance = this;

        dataFolder = FabricLoader.getInstance().getConfigDir().resolve("ChatSolver");
        try {
            Files.createDirectories(dataFolder);
            loadConfig();
        } catch (IOException e) {
            LOGGER.error("Failed to initialize config", e);
            return;
        }

        String langRaw = config.getOrDefault("lang", "en-US").toString();
        final String lang = langRaw.endsWith(".yml") ? langRaw : langRaw + ".yml";

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            new PrefixCMD(this).register(dispatcher);
            new SuffixCMD(this).register(dispatcher);
            new ChatColorCMD(this).register(dispatcher);
        });

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            chatManager = new ChatManager(dataFolder, lang);
            tabListManager = new TabListManager(chatManager, server);

            emojiManager = new EmojiManager(dataFolder);
            pingUpdate = new PingUpdate();

            new ChatListener(emojiManager, chatManager, server).registerChatListener();
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            pingUpdate.startPingUpdater(tabListManager, server);
            ServerPlayConnectionEvents.JOIN.register((handler, sender, srv) -> {
                tabListManager.update(handler.player);
            });
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            chatManager.saveStylesConfig();
            pingUpdate.stopPingUpdater();
            LOGGER.info("Mod disabled successfully!");
        });

        LOGGER.info("Mod enabled successfully!");
    }

    private void loadConfig() throws IOException {
        Path configFile = dataFolder.resolve("config.yml");

        if (!Files.exists(configFile)) {
            try (InputStream in = getClass().getResourceAsStream("/config.yml")) {
                if (in != null) {
                    Files.copy(in, configFile);
                    LOGGER.info("Created default config.yml");
                }
            }
        }

        if (Files.exists(configFile)) {
            Yaml yaml = new Yaml();
            try (InputStream in = Files.newInputStream(configFile)) {
                config = yaml.load(in);
                if (config == null) config = new HashMap<>();
            }
        } else {
            config = new HashMap<>();
            config.put("lang", "en-US");
        }
    }

    public static ChatSolver getInstance() {
        return instance;
    }

    public ChatManager getChatManager() {
        return chatManager;
    }

    public TabListManager getTabListManager() {
        return tabListManager;
    }

    public EmojiManager getEmojiManager() {
        return emojiManager;
    }

    public Path getDataFolder() {
        return dataFolder;
    }

    public Path getConfigFile() {
        return dataFolder.resolve("config.yml");
    }
}