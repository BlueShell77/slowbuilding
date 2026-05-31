package com.bluephantom.slowbuilding;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class HoldPlaceTargeting {

    private HoldPlaceTargeting() {}

    public static boolean isLookingAtTarget(Player player, BlockHitResult target) {
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (!(hit instanceof BlockHitResult current) || hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        return targetsMatch(current, target);
    }

    public static boolean targetsMatch(BlockHitResult current, BlockHitResult target) {
        return current.getBlockPos().equals(target.getBlockPos())
            && current.getDirection() == target.getDirection();
    }
}
