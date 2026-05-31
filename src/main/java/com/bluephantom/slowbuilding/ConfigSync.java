package com.bluephantom.slowbuilding;

import com.bluephantom.slowbuilding.network.SyncSlowPlaceConfigPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class ConfigSync {

    private ConfigSync() {}

    public static void sendTo(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, SyncSlowPlaceConfigPayload.fromServerConfig());
    }

    public static void broadcastToAllPlayers() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }

        SyncSlowPlaceConfigPayload payload = SyncSlowPlaceConfigPayload.fromServerConfig();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }
}
