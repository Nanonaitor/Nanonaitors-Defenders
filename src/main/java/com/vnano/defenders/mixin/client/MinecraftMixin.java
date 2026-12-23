package com.vnano.defenders.mixin.client;

import com.vnano.defenders.item.ItemDefender;
import com.vnano.defenders.config.DefenderConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    private static boolean defenders$isActivelyGuarding(LocalPlayer player) {
        return player != null && player.isUsingItem()
            && DefenderConfig.ALLOW_ATTACKING_WHILE_BLOCKING.get()
            && player.getUsedItemHand() == InteractionHand.OFF_HAND
            && player.getOffhandItem().getItem() instanceof ItemDefender;
    }

    // Only while mining does the guard come first: the held tool would otherwise use
    // the block being mined (an axe strips the log). In every other case vanilla must
    // try entity/block interactions and main-hand item use before the offhand guard.

    @Redirect(method = "handleKeybinds", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", ordinal = 0))
    private boolean defenders$processAttackClicksWhileGuarding(LocalPlayer player) {
        if (!defenders$isActivelyGuarding(player)) return player.isUsingItem();

        // Preserve vanilla's release branch when the use key is released. Only
        // enter the normal attack-click branch while the Defender is held up.
        return !Minecraft.getInstance().options.keyUse.isDown();
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void defenders$raiseGuardWhileMining(CallbackInfo callback) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gameMode == null || !minecraft.gameMode.isDestroying()
            || !DefenderConfig.ALLOW_ATTACKING_WHILE_BLOCKING.get()
            || !(player.getOffhandItem().getItem() instanceof ItemDefender)) return;
        callback.cancel();
        if (ForgeHooksClient.onClickInput(1, minecraft.options.keyUse, InteractionHand.OFF_HAND).isCanceled()) return;
        minecraft.gameMode.useItem(player, InteractionHand.OFF_HAND);
    }

    @Redirect(method = "startAttack", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;isHandsBusy()Z"))
    private boolean defenders$allowAttackWhileGuarding(LocalPlayer player) {
        return player.isHandsBusy() && !defenders$isActivelyGuarding(player);
    }

    @Redirect(method = "continueAttack", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean defenders$allowMiningWhileGuarding(LocalPlayer player) {
        return player.isUsingItem() && !defenders$isActivelyGuarding(player);
    }
}
