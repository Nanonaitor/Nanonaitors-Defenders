package com.vnano.defenders.compat;

import com.vnano.defenders.config.DefenderConfig;
import com.vnano.defenders.item.DefenderTier;
import com.vnano.defenders.item.ItemDefender;
import com.vnano.defenders.registry.ModContent;
import java.lang.reflect.Method;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Optional Reskillable integration without making it a required dependency. */
public final class ReskillableCompat {
    private static final Logger LOGGER = LogManager.getLogger("Defenders/Reskillable");

    private ReskillableCompat() {}

    public static void registerDefenderRequirements() {
        if (!Loader.isModLoaded("reskillable")) return;

        try {
            Class<?> holderClass = Class.forName("codersafterdark.reskillable.api.data.RequirementHolder");
            Class<?> handlerClass = Class.forName("codersafterdark.reskillable.base.LevelLockHandler");
            Method fromString = holderClass.getMethod("fromString", String.class);
            Method addLock = handlerClass.getMethod("addLock", ItemStack.class, holderClass);

            int registered = 0;
            for (DefenderTier tier : DefenderTier.values()) {
                ItemDefender defender = ModContent.DEFENDERS.get(tier);
                if (defender == null) continue;

                StringBuilder requirements = new StringBuilder();
                append(requirements, "attack", DefenderConfig.getSkillRequirement(tier, "attack"));
                append(requirements, "defense", DefenderConfig.getSkillRequirement(tier, "defense"));
                append(requirements, "magic", DefenderConfig.getSkillRequirement(tier, "magic"));
                if (requirements.length() == 0) continue;
                Object holder = fromString.invoke(null, requirements.toString());
                addLock.invoke(null, new ItemStack(defender), holder);
                registered++;
            }
            LOGGER.info("Registered optional skill requirements for {} Defenders.", registered);
        } catch (ReflectiveOperationException | LinkageError exception) {
            LOGGER.error("Could not register optional Reskillable Defender requirements.", exception);
        }
    }

    private static void append(StringBuilder requirements, String skill, int level) {
        if (level <= 0) return;
        if (requirements.length() > 0) requirements.append(',');
        requirements.append("reskillable:").append(skill).append('|').append(level);
    }
}
