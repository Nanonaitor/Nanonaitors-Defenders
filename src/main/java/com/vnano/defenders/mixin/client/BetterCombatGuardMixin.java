package com.vnano.defenders.mixin.client;

import com.vnano.defenders.config.DefenderConfig;
import com.vnano.defenders.event.CombatEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Better Combat adds startUpswing to Minecraft and refuses to swing while any item is in use.
 * A raised Defender is the exception. Without Better Combat the method is missing and nothing
 * here applies. The priority puts this after Better Combat's own mixin.
 */
@Mixin(value = Minecraft.class, priority = 1500)
public abstract class BetterCombatGuardMixin {
    private static boolean defenders$guardStaysUp(LocalPlayer player) {
        return DefenderConfig.ALLOW_ATTACKING_WHILE_BLOCKING.get() && CombatEvents.isBlocking(player);
    }

    @Redirect(method = "startUpswing", remap = false, require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", remap = true))
    private boolean defenders$swingWhileGuarding(LocalPlayer player) {
        return player.isUsingItem() && !defenders$guardStaysUp(player);
    }

    @Redirect(method = "startUpswing", remap = false, require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;releaseUsingItem()V", remap = true))
    private void defenders$keepGuardWhenSwinging(LocalPlayer player) {
        if (!defenders$guardStaysUp(player)) player.releaseUsingItem();
    }
}
