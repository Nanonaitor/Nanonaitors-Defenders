package com.vnano.defenders.compat;

import com.vnano.defenders.DefendersMod;
import com.vnano.defenders.config.DefenderConfig;
import java.util.List;
import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityVillager.ITradeList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.VillagerRegistry.VillagerCareer;
import net.minecraftforge.fml.common.registry.VillagerRegistry.VillagerProfession;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/**
 * Lets the config keep Defender enchantments out of librarians' enchanted book
 * trades. The original trade still makes every offer, so other mods' changes to
 * it keep working; an unwanted book is only rolled again.
 */
public final class LibrarianTrades extends EntityVillager.ListEnchantedBookForEmeralds {
    private static final int MAX_ROLLS = 200;
    private final ITradeList original;

    private LibrarianTrades(ITradeList original) {
        this.original = original;
    }

    public static void register() {
        VillagerProfession librarian = ForgeRegistries.VILLAGER_PROFESSIONS
            .getValue(new ResourceLocation("minecraft:librarian"));
        if (librarian == null) return;
        List<VillagerCareer> careers = ReflectionHelper.getPrivateValue(VillagerProfession.class, librarian, "careers");
        for (VillagerCareer career : careers) {
            List<List<ITradeList>> levels = ReflectionHelper.getPrivateValue(VillagerCareer.class, career, "trades");
            for (List<ITradeList> trades : levels) {
                trades.replaceAll(trade -> sellsEnchantedBooks(trade) ? new LibrarianTrades(trade) : trade);
            }
        }
    }

    private static boolean sellsEnchantedBooks(ITradeList trade) {
        return trade instanceof EntityVillager.ListEnchantedBookForEmeralds
            || trade.getClass().getName().contains("EnchantedBook");
    }

    @Override
    public void addMerchantRecipe(IMerchant merchant, MerchantRecipeList offers, Random random) {
        int before = offers.size();
        for (int roll = 0; roll < MAX_ROLLS; roll++) {
            original.addMerchantRecipe(merchant, offers, random);
            if (DefenderConfig.librarianTrades) return;
            List<MerchantRecipe> added = offers.subList(Math.min(before, offers.size()), offers.size());
            if (added.stream().noneMatch(LibrarianTrades::sellsDefenderBook)) return;
            added.clear();
        }
    }

    private static boolean sellsDefenderBook(MerchantRecipe offer) {
        for (Enchantment enchantment : EnchantmentHelper.getEnchantments(offer.getItemToSell()).keySet()) {
            ResourceLocation id = enchantment.getRegistryName();
            if (id != null && DefendersMod.MOD_ID.equals(id.getResourceDomain())) return true;
        }
        return false;
    }
}
