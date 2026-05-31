package com.bluephantom.slowbuilding;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = SlowBuildingMod.MODID, value = Dist.CLIENT)
public final class HoldPlaceProgressOverlay {

    private static final int BAR_WIDTH = 18;
    private static final int BAR_HEIGHT = 2;
    private static final int BAR_OFFSET_Y = 6;
    private static final int COLOR_TRACK = 0xA03A3A3A;
    private static final int COLOR_FILL = 0xFFC8C8C8;

    private HoldPlaceProgressOverlay() {}

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || minecraft.screen != null) {
            return;
        }
        if (!HoldPlaceClient.isHoldingPlace()) {
            return;
        }

        float progress = HoldPlaceClient.getPlaceProgress(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        if (progress <= 0.0F) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();
        int x = (screenWidth - BAR_WIDTH) / 2;
        int y = screenHeight / 2 + BAR_OFFSET_Y;
        int filledWidth = Mth.ceil(BAR_WIDTH * progress);

        graphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, COLOR_TRACK);
        if (filledWidth > 0) {
            graphics.fill(x, y, x + filledWidth, y + BAR_HEIGHT, COLOR_FILL);
        }
    }
}
