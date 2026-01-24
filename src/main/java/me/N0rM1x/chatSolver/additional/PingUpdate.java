package me.N0rM1x.chatSolver.additional;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public class PingUpdate {

    private int tickCounter = 0;
    private boolean running = false;

    public void startPingUpdater(TabListManager tabListManager, MinecraftServer server) {
        if (running) return;
        running = true;

        ServerTickEvents.END_SERVER_TICK.register(minecraftServer -> {
            if (++tickCounter >= 10) {
                tickCounter = 0;

                for (ServerPlayerEntity player : minecraftServer.getPlayerManager().getPlayerList()) {

                    int ping = player.networkHandler.getLatency();

                    double normalizedPing = Math.min(Math.max((ping - 50.0) / (1000.0 - 50.0), 0.0), 1.0);
                    normalizedPing = Math.pow(normalizedPing, 0.5);

                    int red, green = 255;
                    if (normalizedPing <= 0.5) {
                        red = (int) (normalizedPing * 2 * 255);
                    } else {
                        red = 255;
                        green = (int) ((1 - normalizedPing) * 2 * 255);
                    }

                    String hexColor = String.format("#%02X%02X%02X", red, green, 0);

                    String coloredPing = " &r&#" + hexColor.substring(1) + ping + "&#ccccccms";

                    tabListManager.setPlayerPingColor(player.getName().getString(), coloredPing);

                    tabListManager.update(player);
                }
            }
        });
    }

    public void stopPingUpdater() {
        running = false;
        tickCounter = 0;
    }
}