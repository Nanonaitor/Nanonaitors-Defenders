package com.vnano.defenders.client;

import com.vnano.defenders.DefendersMod;
import com.vnano.defenders.registry.ModEnchantments;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.ModList;

/** Explains Defender enchantments on enchanted books. */
public final class EnchantmentTooltipEvents {
    public static void tooltip(ItemTooltipEvent event) {
        if (ModList.isLoaded("enchdesc")) return;
        ItemEnchantments stored = event.getItemStack().get(DataComponents.STORED_ENCHANTMENTS);
        if (stored == null) return;
        for (var enchantment : stored.keySet()) enchantment.unwrapKey().ifPresent(key -> {
            String id = key.identifier().getPath();
            if (key.identifier().getNamespace().equals(DefendersMod.MOD_ID) && ModEnchantments.enabled(id))
                event.getToolTip().add(Component.translatable("enchantment.defenders." + id + ".desc")
                    .withStyle(ChatFormatting.DARK_GRAY));
        });
    }

    private EnchantmentTooltipEvents() {}
}
