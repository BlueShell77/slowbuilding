package com.bluephantom.slowbuilding.network;

import com.bluephantom.slowbuilding.SlowBuildingMod;
import com.bluephantom.slowbuilding.config.SlowBuildingConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

public record SyncSlowPlaceConfigPayload(Map<String, Integer> blockHoldTicks) implements CustomPacketPayload {

    public static final Type<SyncSlowPlaceConfigPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(SlowBuildingMod.MODID, "sync_config")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSlowPlaceConfigPayload> STREAM_CODEC = StreamCodec.of(
        (buf, payload) -> {
            buf.writeVarInt(payload.blockHoldTicks().size());
            for (Map.Entry<String, Integer> entry : payload.blockHoldTicks().entrySet()) {
                buf.writeUtf(entry.getKey());
                buf.writeVarInt(entry.getValue());
            }
        },
        buf -> {
            int count = buf.readVarInt();
            Map<String, Integer> blockHoldTicks = new LinkedHashMap<>(count);
            for (int i = 0; i < count; i++) {
                blockHoldTicks.put(buf.readUtf(), buf.readVarInt());
            }
            return new SyncSlowPlaceConfigPayload(Map.copyOf(blockHoldTicks));
        }
    );

    public static SyncSlowPlaceConfigPayload fromServerConfig() {
        return new SyncSlowPlaceConfigPayload(SlowBuildingConfig.getBlockHoldTicks());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
