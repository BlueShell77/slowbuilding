package com.bluephantom.slowbuilding;

import com.bluephantom.slowbuilding.config.SlowBuildingConfig;
import com.bluephantom.slowbuilding.network.SlowBuildingNetworking;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(SlowBuildingMod.MODID)
public class SlowBuildingMod {

    public static final String MODID = "slowbuilding";

    public SlowBuildingMod(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, SlowBuildingConfig.SPEC);
        modContainer.getEventBus().addListener(SlowBuildingNetworking::register);
    }
}
