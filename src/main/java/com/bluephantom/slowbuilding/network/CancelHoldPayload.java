package com.bluephantom.slowbuilding.network;

import com.bluephantom.slowbuilding.SlowBuildingMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CancelHoldPayload() implements CustomPacketPayload {

    public static final Type<CancelHoldPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(SlowBuildingMod.MODID, "cancel_hold")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, CancelHoldPayload> STREAM_CODEC =
        StreamCodec.unit(new CancelHoldPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
