package com.bluephantom.slowbuilding;

import com.bluephantom.slowbuilding.config.BlockHoldTicks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Map;

public final class SlowPlaceBlocks {

    private SlowPlaceBlocks() {}

    public static String getBlockId(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
    }

    public static boolean isSlowPlaceBlock(BlockItem blockItem, Map<String, Integer> blockHoldTicks) {
        return blockHoldTicks.containsKey(getBlockId(blockItem.getBlock()));
    }

    public static boolean isSlowPlaceAttempt(
        InteractionHand hand,
        ItemStack stack,
        BlockHitResult hitResult,
        Map<String, Integer> blockHoldTicks
    ) {
        if (hand != InteractionHand.MAIN_HAND) {
            return false;
        }
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return false;
        }
        if (hitResult.getType() != BlockHitResult.Type.BLOCK) {
            return false;
        }
        return isSlowPlaceBlock(blockItem, blockHoldTicks);
    }

    public static int getHoldTicks(BlockItem blockItem, Map<String, Integer> blockHoldTicks) {
        Integer holdTicks = BlockHoldTicks.getHoldTicks(blockItem, blockHoldTicks);
        return holdTicks == null ? 0 : holdTicks;
    }
}
