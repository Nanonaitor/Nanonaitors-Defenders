package com.vnano.defenders.client;

import com.vnano.defenders.DefendersMod;
import com.vnano.defenders.config.DefenderConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;

public final class DefenderConfigScreen extends GuiConfig {
    public DefenderConfigScreen(GuiScreen parent) {
        super(parent, elements(), DefendersMod.MOD_ID, false, false,
            "Defenders - some changes require a restart");
    }

    private static List<IConfigElement> elements() {
        Configuration config = DefenderConfig.getConfiguration();
        List<IConfigElement> elements = new ArrayList<>();
        if (config == null) return elements;
        for (String category : config.getCategoryNames()) {
            elements.add(new ConfigElement(config.getCategory(category)));
        }
        return elements;
    }
}
