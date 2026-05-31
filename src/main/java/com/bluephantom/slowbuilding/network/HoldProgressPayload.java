package com.bluephantom.slowbuilding.network;

import com.bluephantom.slowbuilding.SlowBuildingMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record HoldProgressPayload(int ticksHeld, int holdTicks) implements CustomPacketPayload {

    public static final Type<HoldProgressPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(SlowBuildingMod.MODID, "hold_progress")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, HoldProgressPayload> STREAM_CODEC = StreamCodec.of(
        (buf, payload) -> {
            buf.writeVarInt(payload.ticksHeld());
            buf.writeVarInt(payload.holdTicks());
        },
        buf -> new HoldProgressPayload(buf.readVarInt(), buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
