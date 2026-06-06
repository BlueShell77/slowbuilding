package com.bluephantom.slowbuilding.config;

import java.util.List;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

public class SlowBuildingConfig {

    private static final List<String> DEFAULT_BLOCK_HOLD_TICKS = List.of(
        "minecraft:scaffolding=60",
        "minecraft:ladder=20"
    );

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCK_HOLD_TICKS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        BLOCK_HOLD_TICKS = builder
            .comment(
                "Blocks that require holding right-click to place, each with its own hold duration.",
                "Format: namespace:block_id=ticks (20 ticks = 1 second, range 1-100).",
                "Example: minecraft:dirt=40"
            )
            .defineList(
                "blockHoldTicks",
                () -> DEFAULT_BLOCK_HOLD_TICKS,
                () -> "minecraft:dirt=40",
                BlockHoldTicks::isValidEntry
            );

        SPEC = builder.build();
    }

    public static Map<String, Integer> getBlockHoldTicks() {
        return BlockHoldTicks.parse(BLOCK_HOLD_TICKS.get());
    }
}
