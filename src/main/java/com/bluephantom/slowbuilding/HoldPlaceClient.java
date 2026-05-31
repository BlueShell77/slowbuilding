package com.bluephantom.slowbuilding;

import com.bluephantom.slowbuilding.network.CancelHoldPayload;
import com.bluephantom.slowbuilding.network.HoldProgressPayload;
import com.bluephantom.slowbuilding.network.SyncSlowPlaceConfigPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

@EventBusSubscriber(modid = SlowBuildingMod.MODID, value = Dist.CLIENT)
public final class HoldPlaceClient {

    private static List<String> syncedSlowPlaceBlocks = List.of();

    private static boolean activeHold;
    private static int serverTicksHeld;
    private static int serverHoldTicks = 20;
    private static boolean suppressAttackIndicatorUntilRelease;
    private static BlockHitResult holdTarget;

    private HoldPlaceClient() {}

    public static void applySync(SyncSlowPlaceConfigPayload payload) {
        syncedSlowPlaceBlocks = List.copyOf(payload.slowPlaceBlocks());
        applyLocalHoldTicks(payload.holdTicks());
    }

    public static void applyLocalHoldTicks(int holdTicks) {
        serverHoldTicks = Math.max(1, holdTicks);
    }

    public static void applyHoldProgress(HoldProgressPayload payload) {
        activeHold = true;
        serverTicksHeld = payload.ticksHeld();
        serverHoldTicks = Math.max(1, payload.holdTicks());
        beginAttackIndicatorSuppression();
    }

    public static void applyHoldComplete() {
        activeHold = false;
        serverTicksHeld = 0;
        holdTarget = null;
        tryRestoreAttackIndicator();
    }

    public static boolean isHoldingPlace() {
        return activeHold;
    }

    public static float getPlaceProgress(float partialTick) {
        if (!activeHold) {
            return 0.0F;
        }
        return Mth.clamp((serverTicksHeld + partialTick) / (float) serverHoldTicks, 0.0F, 1.0F);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide()) {
            return;
        }
        if (!SlowPlaceBlocks.isSlowPlaceAttempt(
            event.getHand(),
            event.getItemStack(),
            event.getHitVec(),
            syncedSlowPlaceBlocks
        )) {
            return;
        }

        // Cancel every repeat while holding use, not only the first click.
        event.setCanceled(true);
        holdTarget = event.getHitVec();
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        reset();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!activeHold) {
            tryRestoreAttackIndicator();
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.options.keyUse.isDown()) {
            cancelLocalHold();
            return;
        }

        LocalPlayer player = minecraft.player;
        if (player != null && holdTarget != null && !HoldPlaceTargeting.isLookingAtTarget(player, holdTarget)) {
            cancelLocalHold();
            return;
        }

        tryRestoreAttackIndicator();
    }

    private static void cancelLocalHold() {
        activeHold = false;
        serverTicksHeld = 0;
        holdTarget = null;
        tryRestoreAttackIndicator();
        PacketDistributor.sendToServer(new CancelHoldPayload());
    }

    private static void beginAttackIndicatorSuppression() {
        if (!suppressAttackIndicatorUntilRelease) {
            VanillaAttackIndicatorGuard.hideWhilePlacing();
            suppressAttackIndicatorUntilRelease = true;
        }
    }

    private static void tryRestoreAttackIndicator() {
        if (suppressAttackIndicatorUntilRelease && !Minecraft.getInstance().options.keyUse.isDown()) {
            VanillaAttackIndicatorGuard.restore();
            suppressAttackIndicatorUntilRelease = false;
        }
    }

    private static void reset() {
        activeHold = false;
        serverTicksHeld = 0;
        serverHoldTicks = 20;
        holdTarget = null;
        suppressAttackIndicatorUntilRelease = false;
        VanillaAttackIndicatorGuard.restore();
        syncedSlowPlaceBlocks = List.of();
    }
}
