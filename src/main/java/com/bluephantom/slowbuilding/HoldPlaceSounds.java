package com.bluephantom.slowbuilding;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Scaffolding block sounds while holding to place and when placement completes.
 */
public final class HoldPlaceSounds {

    private static final SoundType SCAFFOLDING_SOUNDS = Blocks.SCAFFOLDING.defaultBlockState().getSoundType();
    /** Ticks between hit sounds while holding (similar cadence to mining feedback). */
    public static final int HIT_SOUND_INTERVAL = 5;

    private HoldPlaceSounds() {}

    public static BlockPos placementPos(BlockHitResult hitResult) {
        return hitResult.getBlockPos().relative(hitResult.getDirection());
    }

    public static void playHit(Level level, BlockHitResult hitResult) {
        playAt(level, placementPos(hitResult), SCAFFOLDING_SOUNDS.getHitSound(), hitVolume(), hitPitch(level.random));
    }

    public static void playPlace(Level level, BlockHitResult hitResult) {
        playAt(level, placementPos(hitResult), SCAFFOLDING_SOUNDS.getPlaceSound(), placeVolume(), placePitch(level.random));
    }

    private static void playAt(Level level, BlockPos pos, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        if (level.isClientSide()) {
            return;
        }
        Vec3 at = Vec3.atCenterOf(pos);
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.BLOCKS, volume, pitch);
    }

    private static float hitVolume() {
        return SCAFFOLDING_SOUNDS.getVolume() * 0.35F;
    }

    private static float hitPitch(RandomSource random) {
        return SCAFFOLDING_SOUNDS.getPitch() * (0.85F + random.nextFloat() * 0.3F);
    }

    private static float placeVolume() {
        return SCAFFOLDING_SOUNDS.getVolume() * 0.9F;
    }

    private static float placePitch(RandomSource random) {
        return SCAFFOLDING_SOUNDS.getPitch() * (0.9F + random.nextFloat() * 0.2F);
    }
}
