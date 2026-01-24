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

import static me.N0rM1x.chatSolver.additional.ChatManager.MessageType.PREFIX;

public class PrefixCMD {

    private final ChatSolver chatSolver;

    public PrefixCMD(ChatSolver chatSolver) {
        this.chatSolver = chatSolver;
    }

    public void register(CommandDispatcher<ServerCommandSource> dispatcher) {

        dispatcher.register(CommandManager.literal("prefix")
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .then(CommandManager.argument("prefix", StringArgumentType.greedyString())
                                        .requires(Permissions.require("chatsolver.prefix.*", 2))
                                        .executes(this::executeSetOthers)
                                )
                        )
                        .then(CommandManager.argument("prefix", StringArgumentType.greedyString())
                                .requires(Permissions.require("chatsolver.prefix.self", false))
                                .executes(this::executeSetSelf)
                        )
                )
                .then(CommandManager.literal("clear")
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .requires(Permissions.require("chatsolver.prefix.*", 2))
                                .executes(this::executeClearOthers)
                        )
                        .requires(Permissions.require("chatsolver.prefix.self", false))
                        .executes(this::executeClearSelf)
                )
        );
    }

    private int executeSetSelf(CommandContext<ServerCommandSource> context) {
        ChatManager chatManager = chatSolver.getChatManager();
        TabListManager tabListManager = chatSolver.getTabListManager();

        ServerCommandSource source = context.getSource();
        Map<String, Object> messages = chatManager.getLangYaml("prefix_command");

        if (!source.isExecutedByPlayer()) {
            source.sendError(chatManager.getMessage(messages, "only_players"));
            return 0;
        }

        try {
            String prefix = StringArgumentType.getString(context, "prefix");
            String playerName = source.getPlayer().getName().getString();

            boolean success = chatManager.setPlayerPrefix(playerName, prefix);
            String messageKey = success ? "set_success" : "set_failed";

            if (success) {
                chatManager.saveStylesConfig();
                tabListManager.update(source.getPlayer());
            }

            String finalMessage = ChatManager.placeHolder(
                    chatManager.getMessageString(messages, messageKey), PREFIX, playerName, prefix);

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
        Map<String, Object> messages = chatManager.getLangYaml("prefix_command");

        try {
            ServerPlayerEntity targetPlayer = EntityArgumentType.getPlayer(context, "player");
            String prefix = StringArgumentType.getString(context, "prefix");
            String targetPlayerName = targetPlayer.getName().getString();

            boolean success = chatManager.setPlayerPrefix(targetPlayerName, prefix);
            String messageKey = success ? "set_success" : "set_failed";

            if (success) {
                chatManager.saveStylesConfig();
                tabListManager.update(targetPlayer);
            }

            String finalMessage = ChatManager.placeHolder(
                    chatManager.getMessageString(messages, messageKey), PREFIX, targetPlayerName, prefix);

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
        Map<String, Object> messages = chatManager.getLangYaml("prefix_command");

        if (!source.isExecutedByPlayer()) {
            source.sendError(chatManager.getMessage(messages, "only_players"));
            return 0;
        }

        try {
            String playerName = source.getPlayer().getName().getString();

            boolean success = chatManager.clearPlayerPrefix(playerName);
            String messageKey = success ? "clear_success" : "clear_failed";

            if (success) {
                chatManager.saveStylesConfig();
                tabListManager.update(source.getPlayer());
            }

            String finalMessage = ChatManager.placeHolder(
                    chatManager.getMessageString(messages, messageKey), PREFIX, playerName, "");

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
        Map<String, Object> messages = chatManager.getLangYaml("prefix_command");

        try {
            ServerPlayerEntity targetPlayer = EntityArgumentType.getPlayer(context, "player");
            String targetPlayerName = targetPlayer.getName().getString();

            boolean success = chatManager.clearPlayerPrefix(targetPlayerName);
            String messageKey = success ? "clear_success" : "clear_failed";

            if (success) {
                chatManager.saveStylesConfig();
                tabListManager.update(targetPlayer);
            }

            String finalMessage = ChatManager.placeHolder(
                    chatManager.getMessageString(messages, messageKey), PREFIX, targetPlayerName, "");

            source.sendFeedback(() -> chatManager.color(finalMessage), false);

            return success ? 1 : 0;

        } catch (Exception e) {
            source.sendError(chatManager.getMessage(messages, "clear_failed"));
            return 0;
        }
    }
}