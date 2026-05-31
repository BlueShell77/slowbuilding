package com.bluephantom.slowbuilding;

import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class VanillaAttackIndicatorGuard {

    private static AttackIndicatorStatus savedStatus;

    private VanillaAttackIndicatorGuard() {}

    public static void hideWhilePlacing() {
        if (savedStatus != null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        savedStatus = minecraft.options.attackIndicator().get();
        minecraft.options.attackIndicator().set(AttackIndicatorStatus.OFF);
    }

    public static void restore() {
        if (savedStatus == null) {
            return;
        }
        Minecraft.getInstance().options.attackIndicator().set(savedStatus);
        savedStatus = null;
    }
}
