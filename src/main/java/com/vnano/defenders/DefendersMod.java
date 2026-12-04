package com.vnano.defenders;

import com.vnano.defenders.compat.LibrarianTrades;
import com.vnano.defenders.compat.ReskillableLocks;
import com.vnano.defenders.config.DefenderConfig;
import com.vnano.defenders.client.DefenderCreativeTab;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraft.creativetab.CreativeTabs;

@Mod(
    modid = DefendersMod.MOD_ID,
    name = DefendersMod.NAME,
    version = DefendersMod.VERSION,
    acceptedMinecraftVersions = "[1.12.2]",
    guiFactory = "com.vnano.defenders.client.DefenderGuiFactory",
    dependencies = "after:reskillable;after:spartanweaponry;after:spartanfire"
)
public final class DefendersMod {
    public static final String MOD_ID = "defenders";
    public static final String NAME = "Defenders";
    public static final String VERSION = "1.1.6";
    public static final CreativeTabs CREATIVE_TAB = new DefenderCreativeTab();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        DefenderConfig.load(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        ReskillableLocks.register();
        LibrarianTrades.register();
    }
}
