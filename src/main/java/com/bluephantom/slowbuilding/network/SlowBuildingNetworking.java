package com.bluephantom.slowbuilding.network;

import com.bluephantom.slowbuilding.HoldPlaceClient;
import com.bluephantom.slowbuilding.HoldPlaceHandler;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class SlowBuildingNetworking {

    private SlowBuildingNetworking() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
            .playToServer(
                CancelHoldPayload.TYPE,
                CancelHoldPayload.STREAM_CODEC,
                (payload, context) -> {
                    if (context.player() instanceof ServerPlayer serverPlayer) {
                        HoldPlaceHandler.cancelHold(serverPlayer);
                    }
                }
            )
            .playToClient(
                SyncSlowPlaceConfigPayload.TYPE,
                SyncSlowPlaceConfigPayload.STREAM_CODEC,
                (payload, context) -> HoldPlaceClient.applySync(payload)
            )
            .playToClient(
                HoldProgressPayload.TYPE,
                HoldProgressPayload.STREAM_CODEC,
                (payload, context) -> HoldPlaceClient.applyHoldProgress(payload)
            )
            .playToClient(
                HoldCompletePayload.TYPE,
                HoldCompletePayload.STREAM_CODEC,
                (payload, context) -> HoldPlaceClient.applyHoldComplete()
            );
    }
}
