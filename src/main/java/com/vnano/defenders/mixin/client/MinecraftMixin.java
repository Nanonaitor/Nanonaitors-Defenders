package com.vnano.defenders.mixin.client;

import com.vnano.defenders.config.DefenderConfig;
import com.vnano.defenders.event.CombatEvents;
import com.vnano.defenders.item.ItemDefender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.client.event.InputEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla ignores the attack key while an item is in use. These hooks let a raised Defender through,
 * so attacks and mining take the normal vanilla path: cooldowns, reach, spears and other mods' input events.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    private static boolean defenders$attacksWhileGuarding(LocalPlayer player) {
        return player != null && DefenderConfig.ALLOW_ATTACKING.get() && CombatEvents.isBlocking(player);
    }

    @Redirect(method = "handleKeybinds", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", ordinal = 0))
    private boolean defenders$processClicksWhileGuarding(LocalPlayer player) {
        // With the use key released, vanilla must still run its release branch.
        return player.isUsingItem() && !(defenders$attacksWhileGuarding(player)
            && Minecraft.getInstance().options.keyUse.isDown());
    }

    @Redirect(method = "continueAttack", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean defenders$allowMiningWhileGuarding(LocalPlayer player) {
        return player.isUsingItem() && !defenders$attacksWhileGuarding(player);
    }

    /**
     * Vanilla ignores the use key while a block is being mined. Only then does the guard come first:
     * the held tool would otherwise use the block being mined, such as an axe stripping a log.
     */
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void defenders$raiseGuardWhileMining(CallbackInfo callback) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gameMode == null || !minecraft.gameMode.isDestroying()
            || !DefenderConfig.ALLOW_ATTACKING.get()
            || !(player.getOffhandItem().getItem() instanceof ItemDefender)) return;
        callback.cancel();
        if (InputEvent.InteractionKeyMappingTriggered.BUS.post(new InputEvent.InteractionKeyMappingTriggered(
            1, minecraft.options.keyUse, InteractionHand.OFF_HAND))) return;
        minecraft.gameMode.useItem(player, InteractionHand.OFF_HAND);
    }
}
