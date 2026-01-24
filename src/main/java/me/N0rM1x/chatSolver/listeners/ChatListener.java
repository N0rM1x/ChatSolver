package me.N0rM1x.chatSolver.listeners;

import me.N0rM1x.chatSolver.additional.ChatManager;
import me.N0rM1x.chatSolver.additional.EmojiManager;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;

public class ChatListener {

    private final ChatManager chatManager;
    private final EmojiManager emojiManager;
    private final MinecraftServer server;

    public ChatListener(EmojiManager emojiManager, ChatManager chatManager, MinecraftServer server) {
        this.chatManager = chatManager;
        this.server = server;
        this.emojiManager = emojiManager;
    }

    public void registerChatListener() {
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {

            String messageContent = message.getContent().getString();
            String emojiMessage = emojiManager.replaceEmojis(messageContent);
            Text formattedMessage = chatManager.getFormattedMessage(sender, emojiMessage);

            server.getPlayerManager().broadcast(formattedMessage, false);

            return false;
        });
    }
}