package com.vnano.defenders.config;

import com.vnano.defenders.DefendersMod;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = DefendersMod.MOD_ID)
public final class DefenderConfigEvents {
    private DefenderConfigEvents() {}

    @SubscribeEvent
    public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (!DefendersMod.MOD_ID.equals(event.getModID())) return;
        DefenderConfig.reload();
    }
}
