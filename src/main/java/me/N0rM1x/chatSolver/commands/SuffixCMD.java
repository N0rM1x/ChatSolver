package me.N0rM1x.chatSolver.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import me.N0rM1x.chatSolver.ChatSolver;
import me.N0rM1x.chatSolver.additional.ChatManager;
import me.N0rM1x.chatSolver.additional.TabListManager;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;

import static me.N0rM1x.chatSolver.additional.ChatManager.MessageType.SUFFIX;

public class SuffixCMD {

    private final ChatSolver chatSolver;

    public SuffixCMD(ChatSolver chatSolver) {
        this.chatSolver = chatSolver;
    }

    public void register(CommandDispatcher<ServerCommandSource> dispatcher) {

        dispatcher.register(CommandManager.literal("suffix")
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .then(CommandManager.argument("suffix", StringArgumentType.greedyString())
                                        .requires(Permissions.require("chatsolver.suffix.*", 2))
                                        .executes(this::executeSetOthers)
                                )
                        )
                        .then(CommandManager.argument("suffix", StringArgumentType.greedyString())
                                .requires(Permissions.require("chatsolver.suffix.self", false))
                                .executes(this::executeSetSelf)
                        )
                )
                .then(CommandManager.literal("clear")
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .requires(Permissions.require("chatsolver.suffix.*", 2))
                                .executes(this::executeClearOthers)
                        )
                        .requires(Permissions.require("chatsolver.suffix.self", false))
                        .executes(this::executeClearSelf)
                )
        );
    }

    private int executeSetSelf(CommandContext<ServerCommandSource> context) {
        ChatManager chatManager = chatSolver.getChatManager();
        TabListManager tabListManager = chatSolver.getTabListManager();

        ServerCommandSource source = context.getSource();
        Map<String, Object> messages = chatManager.getLangYaml("suffix_command");

        if (!source.isExecutedByPlayer()) {
            source.sendError(chatManager.getMessage(messages, "only_players"));
            return 0;
        }

        try {
            String suffix = StringArgumentType.getString(context, "suffix");
            String playerName = source.getPlayer().getName().getString();

            boolean success = chatManager.setPlayerSuffix(playerName, suffix);
            String messageKey = success ? "set_success" : "set_failed";

            if (success) {
                chatManager.saveStylesConfig();
                tabListManager.update(source.getPlayer());
            }

            String finalMessage = ChatManager.placeHolder(
                    chatManager.getMessageString(messages, messageKey), SUFFIX, playerName, suffix);

            source.sendFeedback(() -> chatManager.color(finalMessage), false);

            return success ? 1 : 0;

        } catch (Exception e) {
            source.sendError(chatManager.getMessage(messages, "set_failed"));
            return 0;
        }
    }

    private int executeSetOthers(CommandContext<ServerCommandSource> context) {
        ChatManager chatManager = chatSolver.getChatManager();
        TabListManager tabListManager = chatSolver.getTabListManager();

        ServerCommandSource source = context.getSource();
        Map<String, Object> messages = chatManager.getLangYaml("suffix_command");

        try {
            ServerPlayerEntity targetPlayer = EntityArgumentType.getPlayer(context, "player");
            String suffix = StringArgumentType.getString(context, "suffix");
            String targetPlayerName = targetPlayer.getName().getString();

            boolean success = chatManager.setPlayerSuffix(targetPlayerName, suffix);
            String messageKey = success ? "set_success" : "set_failed";

            if (success) {
                chatManager.saveStylesConfig();
                tabListManager.update(targetPlayer);
            }

            String finalMessage = ChatManager.placeHolder(
                    chatManager.getMessageString(messages, messageKey), SUFFIX, targetPlayerName, suffix);

            source.sendFeedback(() -> chatManager.color(finalMessage), false);

            return success ? 1 : 0;

        } catch (Exception e) {
            source.sendError(chatManager.getMessage(messages, "set_failed"));
            return 0;
        }
    }

    private int executeClearSelf(CommandContext<ServerCommandSource> context) {
        ChatManager chatManager = chatSolver.getChatManager();
        TabListManager tabListManager = chatSolver.getTabListManager();

        ServerCommandSource source = context.getSource();
        Map<String, Object> messages = chatManager.getLangYaml("suffix_command");

        if (!source.isExecutedByPlayer()) {
            source.sendError(chatManager.getMessage(messages, "only_players"));
            return 0;
        }

        try {
            String playerName = source.getPlayer().getName().getString();

            boolean success = chatManager.clearPlayerSuffix(playerName);
            String messageKey = success ? "clear_success" : "clear_failed";

            if (success) {
                chatManager.saveStylesConfig();
                tabListManager.update(source.getPlayer());
            }

            String finalMessage = ChatManager.placeHolder(
                    chatManager.getMessageString(messages, messageKey), SUFFIX, playerName, "");

            source.sendFeedback(() -> chatManager.color(finalMessage), false);

            return success ? 1 : 0;

        } catch (Exception e) {
            source.sendError(chatManager.getMessage(messages, "clear_failed"));
            return 0;
        }
    }

    private int executeClearOthers(CommandContext<ServerCommandSource> context) {
        ChatManager chatManager = chatSolver.getChatManager();
        TabListManager tabListManager = chatSolver.getTabListManager();

        ServerCommandSource source = context.getSource();
        Map<String, Object> messages = chatManager.getLangYaml("suffix_command");

        try {
            ServerPlayerEntity targetPlayer = EntityArgumentType.getPlayer(context, "player");
            String targetPlayerName = targetPlayer.getName().getString();

            boolean success = chatManager.clearPlayerSuffix(targetPlayerName);
            String messageKey = success ? "clear_success" : "clear_failed";

            if (success) {
                chatManager.saveStylesConfig();
                tabListManager.update(targetPlayer);
            }

            String finalMessage = ChatManager.placeHolder(
                    chatManager.getMessageString(messages, messageKey), SUFFIX, targetPlayerName, "");

            source.sendFeedback(() -> chatManager.color(finalMessage), false);

            return success ? 1 : 0;

        } catch (Exception e) {
            source.sendError(chatManager.getMessage(messages, "clear_failed"));
            return 0;
        }
    }
}