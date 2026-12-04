package com.vnano.defenders.compat;

import com.vnano.defenders.config.DefenderConfig;
import java.lang.reflect.Method;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Level requirements from the config, added after Reskillable has read its own
 * config so that a pack's lock for the same item always wins.
 */
public final class ReskillableLocks {
    private static final Logger LOGGER = LogManager.getLogger("Defenders/Reskillable");

    private ReskillableLocks() {}

    public static void register() {
        if (!DefenderConfig.enableReskillableLevels || !Loader.isModLoaded("reskillable")) return;
        int added = 0, kept = 0;
        try {
            Class<?> handler = Class.forName("codersafterdark.reskillable.base.LevelLockHandler");
            Class<?> holder = Class.forName("codersafterdark.reskillable.api.data.RequirementHolder");
            Method fromString = holder.getMethod("fromString", String.class);
            Method isRealLock = holder.getMethod("isRealLock");
            Method addLock = handler.getMethod("addLock", ItemStack.class, holder);
            Method getSkillLock = handler.getMethod("getSkillLock", ItemStack.class);
            for (String line : DefenderConfig.reskillableLevels) {
                String[] sides = line.trim().split("=", 2);
                String[] id = sides[0].trim().split(":");
                if (line.trim().isEmpty() || line.trim().startsWith("#")) continue;
                Item item = id.length < 2 ? null : Item.getByNameOrId(id[0] + ":" + id[1]);
                if (sides.length != 2 || item == null) {
                    LOGGER.warn("Skipping level requirement '{}'", line);
                    continue;
                }
                ItemStack stack = new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE);
                Object existing = getSkillLock.invoke(null, stack);
                if (existing != null && Boolean.TRUE.equals(isRealLock.invoke(existing))) {
                    kept++;
                    continue;
                }
                addLock.invoke(null, stack, fromString.invoke(null, sides[1].trim()));
                added++;
            }
            LOGGER.info("Level requirements: {} added, {} left to the pack's own locks", added, kept);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
            LOGGER.error("Could not add level requirements", exception);
        }
    }
}
