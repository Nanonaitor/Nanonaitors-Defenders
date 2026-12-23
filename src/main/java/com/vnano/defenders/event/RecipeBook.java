package com.vnano.defenders.event;

import com.vnano.defenders.config.DefenderConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** Optional: all of this mod's recipes in the vanilla recipe book. */
public final class RecipeBook {
    private RecipeBook() {}

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!DefenderConfig.UNLOCK_RECIPES.get() || !(event.getEntity() instanceof ServerPlayer player)) return;
        player.awardRecipes(player.level().getServer().getRecipeManager().getRecipes().stream()
            .filter(recipe -> recipe.id().identifier().getNamespace().equals("defenders")).toList());
    }
}
