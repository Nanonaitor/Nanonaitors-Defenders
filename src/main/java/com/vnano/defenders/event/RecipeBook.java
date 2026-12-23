package com.vnano.defenders.event;

import com.vnano.defenders.config.DefenderConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Optional: all of this mod's recipes in the vanilla recipe book. */
@Mod.EventBusSubscriber(modid = "defenders")
public final class RecipeBook {
    private RecipeBook() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!DefenderConfig.UNLOCK_RECIPES.get() || !(event.getEntity() instanceof ServerPlayer player)) return;
        player.awardRecipes(player.server.getRecipeManager().getRecipes().stream()
            .filter(recipe -> recipe.getId().getNamespace().equals("defenders")).toList());
    }
}
