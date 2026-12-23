package com.vnano.defenders.event;

import com.vnano.defenders.config.DefenderConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

/** Optional: all of this mod's recipes in the vanilla recipe book. */
@Mod.EventBusSubscriber(modid = "defenders")
public final class RecipeBook {
    private RecipeBook() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!DefenderConfig.unlockRecipesInBook) return;
        List<IRecipe> own = new ArrayList<>();
        for (IRecipe recipe : CraftingManager.REGISTRY)
            if (recipe.getRegistryName().getResourceDomain().equals("defenders")) own.add(recipe);
        event.player.unlockRecipes(own);
    }
}
