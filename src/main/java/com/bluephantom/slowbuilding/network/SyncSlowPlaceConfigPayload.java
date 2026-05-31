package com.bluephantom.slowbuilding.network;

import com.bluephantom.slowbuilding.SlowBuildingMod;
import com.bluephantom.slowbuilding.config.SlowBuildingConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public record SyncSlowPlaceConfigPayload(List<String> slowPlaceBlocks, int holdTicks) implements CustomPacketPayload {

    public static final Type<SyncSlowPlaceConfigPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(SlowBuildingMod.MODID, "sync_config")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSlowPlaceConfigPayload> STREAM_CODEC = StreamCodec.of(
        (buf, payload) -> {
            buf.writeVarInt(payload.slowPlaceBlocks().size());
            for (String blockId : payload.slowPlaceBlocks()) {
                buf.writeUtf(blockId);
            }
            buf.writeVarInt(payload.holdTicks());
        },
        buf -> {
            int count = buf.readVarInt();
            List<String> blocks = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                blocks.add(buf.readUtf());
            }
            return new SyncSlowPlaceConfigPayload(blocks, buf.readVarInt());
        }
    );

    public static SyncSlowPlaceConfigPayload fromServerConfig() {
        return new SyncSlowPlaceConfigPayload(
            List.copyOf(SlowBuildingConfig.SLOW_PLACE_BLOCKS.get()),
            SlowBuildingConfig.HOLD_TICKS.get()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
