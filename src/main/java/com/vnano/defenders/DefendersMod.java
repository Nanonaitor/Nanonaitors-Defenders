package com.vnano.defenders;

import com.vnano.defenders.config.DefenderConfig;
import com.vnano.defenders.client.DefenderCreativeTab;
import com.vnano.defenders.compat.ReskillableCompat;
import com.vnano.defenders.network.ModNetwork;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraft.creativetab.CreativeTabs;

@Mod(
    modid = DefendersMod.MOD_ID,
    name = DefendersMod.NAME,
    version = DefendersMod.VERSION,
    acceptedMinecraftVersions = "[1.12.2]",
    dependencies = "after:reskillable;after:spartanweaponry;after:spartanfire"
)
public final class DefendersMod {
    public static final String MOD_ID = "defenders";
    public static final String NAME = "Defenders";
    public static final String VERSION = "1.1.4";
    public static final CreativeTabs CREATIVE_TAB = new DefenderCreativeTab();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        DefenderConfig.load(event.getSuggestedConfigurationFile());
        ModNetwork.init();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ReskillableCompat.registerDefenderRequirements();
    }
}
