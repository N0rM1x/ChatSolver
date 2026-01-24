package me.N0rM1x.chatSolver.additional;

import me.N0rM1x.chatSolver.ChatSolver;
import net.minecraft.network.packet.s2c.play.PlayerListHeaderS2CPacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TabListManager {

    private final ChatManager chatManager;
    private final MinecraftServer server;
    private Map<String, Object> config;

    private final Map<String, String> pingColors = new HashMap<>();

    public TabListManager(ChatManager chatManager, MinecraftServer server) {
        this.chatManager = chatManager;
        this.server = server;
        loadConfig();
    }

    public void setPlayerPingColor(String playerName, String coloredPing) {
        pingColors.put(playerName, coloredPing);
    }

    @SuppressWarnings("unchecked")
    private void loadConfig() {
        try {
            Path file = ChatSolver.getInstance().getDataFolder().resolve("tablist.yml");

            if (!Files.exists(file)) {
                try (InputStream in = getClass().getResourceAsStream("/tablist.yml")) {
                    if (in != null) Files.copy(in, file);
                }
            }

            try (InputStream in = Files.newInputStream(file)) {
                config = new Yaml().load(in);
            }

        } catch (Exception e) {
            ChatSolver.LOGGER.error("Failed to load tablist.yml", e);
        }
    }

    public void update(ServerPlayerEntity player) {
        if (!getBool("tablist.enabled")) return;

        String playerName = player.getName().getString();

        String prefix = chatManager.getPlayerPrefix(playerName);
        String suffix = chatManager.getPlayerSuffix(playerName);
        String pingColor = pingColors.getOrDefault(playerName, "");

        if (getBool("tablist.scoreboard.enabled")) {
            applyScoreboard(player, prefix, suffix + pingColor);
        }

        String header = "";
        String footer = "";

        if (getBool("tablist.header.enabled")) {
            Object rawHeader = get("tablist.header.text");

            if (rawHeader instanceof List<?> listHeader) {
                String joined = String.join("\n", listHeader.stream().map(Object::toString).toList());
                header = format(joined, player, prefix, suffix, pingColor);
            }
        }

        if (getBool("tablist.footer.enabled")) {
            Object rawFooter = get("tablist.footer.text");

            if (rawFooter instanceof List<?> listFooter) {
                String joined = String.join("\n", listFooter.stream().map(Object::toString).toList());
                footer = format(joined, player, prefix, suffix, pingColor);
            }
        }

        player.networkHandler.sendPacket(
                new PlayerListHeaderS2CPacket(
                        chatManager.color(header),
                        chatManager.color(footer)
                )
        );
    }

    private void applyScoreboard(ServerPlayerEntity player, String prefix, String suffix) {
        Scoreboard sb = server.getScoreboard();
        String teamName = "cs_" + player.getUuidAsString().substring(0, 8);

        Team team = sb.getTeam(teamName);
        if (team == null) {
            team = sb.addTeam(teamName);
        }

        team.setPrefix(chatManager.color(prefix));
        team.setSuffix(chatManager.color(suffix));

        sb.addScoreHolderToTeam(player.getName().getString(), team);
    }

    private String format(String text, ServerPlayerEntity player, String prefix, String suffix , String pingColor) {
        if (text == null) return "";

        int ping = player.networkHandler.getLatency();

        ServerWorld world = server.getWorld(World.OVERWORLD);
        assert world != null;
        long worldTime = world.getTimeOfDay() % 24000;

        int hours = (int)((worldTime / 1000 + 6) % 24);
        int minutes = (int)((worldTime % 1000) * 60 / 1000);

        String mcTime = String.format("%02d:%02d", hours, minutes);

        long serverTime = System.currentTimeMillis();
        LocalTime time = Instant.ofEpochMilli(serverTime)
                .atZone(ZoneId.systemDefault())
                .toLocalTime();

        String formattedTime = time.format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        double mspt = server.getAverageTickTime();
        double tps = Math.min(20.0, 1000.0 / mspt);

        return text
                .replace("%player%", player.getName().getString())
                .replace("%prefix%", prefix)
                .replace("%suffix%", suffix)
                .replace("%ping%", String.valueOf(ping))
                .replace("%pingcolor%", pingColor)
                .replace("%online%", String.valueOf(server.getCurrentPlayerCount()))
                .replace("%max%", String.valueOf(server.getMaxPlayerCount()))
                .replace("%worldtime%", mcTime)
                .replace("%servertime%", formattedTime)
                .replace("%tps%", String.format("%.1f", tps))
                .replace("%mspt%", String.format("%.1f", mspt));
    }

    private boolean getBool(String path) {
        Object o = get(path);
        return o instanceof Boolean b && b;
    }

    private String getString(String path) {
        Object o = get(path);
        return o == null ? "" : o.toString();
    }

    @SuppressWarnings("unchecked")
    private Object get(String path) {
        String[] split = path.split("\\.");
        Map<String, Object> section = config;

        for (int i = 0; i < split.length - 1; i++) {
            Object next = section.get(split[i]);
            if (!(next instanceof Map)) return null;
            section = (Map<String, Object>) next;
        }

        return section.get(split[split.length - 1]);
    }
}