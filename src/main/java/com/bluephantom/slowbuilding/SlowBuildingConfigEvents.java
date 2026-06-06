package com.bluephantom.slowbuilding;

import com.bluephantom.slowbuilding.config.SlowBuildingConfig;
import com.bluephantom.slowbuilding.network.SyncSlowPlaceConfigPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@EventBusSubscriber(modid = SlowBuildingMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class SlowBuildingConfigEvents {

    private SlowBuildingConfigEvents() {}

    @SubscribeEvent
    public static void onModConfig(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SlowBuildingConfig.SPEC) {
            return;
        }
        if (!(event instanceof ModConfigEvent.Reloading)) {
            return;
        }
        if (event.getConfig().getType() != ModConfig.Type.COMMON) {
            return;
        }

        ConfigSync.broadcastToAllPlayers();

        if (FMLEnvironment.dist.isClient()) {
            HoldPlaceClient.applySync(SyncSlowPlaceConfigPayload.fromServerConfig());
        }
    }
}
