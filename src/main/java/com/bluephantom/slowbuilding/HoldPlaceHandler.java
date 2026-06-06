package com.bluephantom.slowbuilding;

import com.bluephantom.slowbuilding.config.SlowBuildingConfig;
import com.bluephantom.slowbuilding.network.HoldCompletePayload;
import com.bluephantom.slowbuilding.network.HoldProgressPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@EventBusSubscriber(modid = SlowBuildingMod.MODID)
public final class HoldPlaceHandler {

    private static final double MAX_HOLD_DISTANCE_SQR = 6.0 * 6.0;

    private static final Map<UUID, HoldState> holdStates = new HashMap<>();

    private record HoldState(
        long startGameTime,
        BlockHitResult hitResult,
        InteractionHand hand,
        int holdTicksRequired,
        int lastHitSoundAt
    ) {}

    private HoldPlaceHandler() {}

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        Map<String, Integer> blockHoldTicks = SlowBuildingConfig.getBlockHoldTicks();
        if (!SlowPlaceBlocks.isSlowPlaceAttempt(
            event.getHand(),
            event.getItemStack(),
            event.getHitVec(),
            blockHoldTicks
        )) {
            return;
        }

        Player player = event.getEntity();
        if (player.isSpectator() || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        int holdTicksRequired = SlowPlaceBlocks.getHoldTicks(blockItem, blockHoldTicks);
        if (holdTicksRequired <= 0) {
            return;
        }

        UUID uuid = player.getUUID();
        if (holdStates.containsKey(uuid)) {
            event.setCanceled(true);
            return;
        }

        event.setCanceled(true);
        holdStates.put(uuid, new HoldState(
            event.getLevel().getGameTime(),
            event.getHitVec(),
            event.getHand(),
            holdTicksRequired,
            0
        ));
        HoldPlaceSounds.playHit(event.getLevel(), event.getHitVec());
        syncProgress(serverPlayer, 0, holdTicksRequired);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            ConfigSync.sendTo(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            cancelHold(serverPlayer);
        } else {
            holdStates.remove(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        HoldState state = holdStates.get(player.getUUID());
        if (state == null) {
            return;
        }

        if (!isValidHold(player, state)) {
            cancelHold(serverPlayer);
            return;
        }

        Level level = player.level();
        long elapsedTicks = level.getGameTime() - state.startGameTime();
        int holdTicks = state.holdTicksRequired();
        int progressTicks = (int) Math.min(elapsedTicks, holdTicks);

        HoldState stateForSounds = state;
        if (progressTicks > 0
            && progressTicks - state.lastHitSoundAt() >= HoldPlaceSounds.HIT_SOUND_INTERVAL) {
            HoldPlaceSounds.playHit(level, state.hitResult());
            stateForSounds = new HoldState(
                state.startGameTime(),
                state.hitResult(),
                state.hand(),
                state.holdTicksRequired(),
                progressTicks
            );
            holdStates.put(player.getUUID(), stateForSounds);
        }

        syncProgress(serverPlayer, progressTicks, holdTicks);

        if (elapsedTicks >= holdTicks) {
            syncProgress(serverPlayer, holdTicks, holdTicks);
            placeBlock(player, stateForSounds);
            cancelHold(serverPlayer);
        }
    }

    public static void cancelHold(ServerPlayer player) {
        if (holdStates.remove(player.getUUID()) != null) {
            PacketDistributor.sendToPlayer(player, new HoldCompletePayload());
        }
    }

    private static void syncProgress(ServerPlayer player, int ticksHeld, int holdTicks) {
        PacketDistributor.sendToPlayer(player, new HoldProgressPayload(ticksHeld, holdTicks));
    }

    private static boolean isValidHold(Player player, HoldState state) {
        ItemStack stack = player.getItemInHand(state.hand());
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return false;
        }
        if (!SlowPlaceBlocks.isSlowPlaceBlock(blockItem, SlowBuildingConfig.getBlockHoldTicks())) {
            return false;
        }
        if (player.distanceToSqr(state.hitResult().getLocation()) > MAX_HOLD_DISTANCE_SQR) {
            return false;
        }
        return HoldPlaceTargeting.isLookingAtTarget(player, state.hitResult());
    }

    private static void placeBlock(Player player, HoldState state) {
        Level level = Objects.requireNonNull(player.level());
        ItemStack stack = player.getItemInHand(state.hand());
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        if (state.hitResult().getType() != BlockHitResult.Type.BLOCK) {
            return;
        }

        BlockPlaceContext context = new BlockPlaceContext(
            level, player, state.hand(), stack, state.hitResult()
        );
        if (blockItem.place(context).consumesAction()) {
            HoldPlaceSounds.playPlace(level, state.hitResult());
        }
    }
}
