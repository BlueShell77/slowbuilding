package com.bluephantom.slowbuilding.config;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

public class SlowBuildingConfig {

    private static final List<String> DEFAULT_SLOW_PLACE_BLOCKS = List.of(
        "minecraft:scaffolding",
        "minecraft:ladder"
    );

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue HOLD_TICKS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SLOW_PLACE_BLOCKS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        HOLD_TICKS = builder
            .comment("How many ticks the player must hold right-click to place a block (20 ticks = 1 second)")
            .defineInRange("holdTicks", 60, 1, 100);

        SLOW_PLACE_BLOCKS = builder
            .comment("Blocks that require holding right-click to place. Use resource location format (e.g. minecraft:dirt)")
            .defineList("slowPlaceBlocks",
                () -> DEFAULT_SLOW_PLACE_BLOCKS,
                () -> "",
                s -> s instanceof String);

        SPEC = builder.build();
    }
}