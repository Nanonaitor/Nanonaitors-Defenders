package com.vnano.defenders.client;

import com.vnano.defenders.enchantment.ModEnchantments;
import com.vnano.defenders.item.DefenderTier;
import com.vnano.defenders.item.ItemDefender;
import com.vnano.defenders.registry.ModContent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.NonNullList;

public final class DefenderCreativeTab extends CreativeTabs {
    public DefenderCreativeTab() {
        super("defenders");
    }

    @Override
    public ItemStack getTabIconItem() {
        ItemDefender iron = ModContent.DEFENDERS.get(DefenderTier.IRON);
        return iron == null ? new ItemStack(Items.SHIELD) : new ItemStack(iron);
    }

    @Override
    public void displayAllRelevantItems(NonNullList<ItemStack> items) {
        super.displayAllRelevantItems(items);
        addBook(items, ModEnchantments.FOOTWORK);
        addBook(items, ModEnchantments.FORTIFICATION);
        addBook(items, ModEnchantments.REPRISAL);
        addBook(items, ModEnchantments.FINESSE);
        addBook(items, ModEnchantments.REFLEXES);
        addBook(items, ModEnchantments.DEFLECTION);
        addBook(items, ModEnchantments.SIXTH_SENSE);
    }

    private static void addBook(NonNullList<ItemStack> items, Enchantment enchantment) {
        if (enchantment != null) {
            items.add(ItemEnchantedBook.getEnchantedItemStack(
                new EnchantmentData(enchantment, enchantment.getMaxLevel())));
        }
    }
}
