package com.bluephantom.slowbuilding.network;

import com.bluephantom.slowbuilding.SlowBuildingMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record HoldCompletePayload() implements CustomPacketPayload {

    public static final Type<HoldCompletePayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(SlowBuildingMod.MODID, "hold_complete")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, HoldCompletePayload> STREAM_CODEC =
        StreamCodec.unit(new HoldCompletePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
