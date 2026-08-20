package com.vnano.defenders.compat;

import com.mojang.logging.LogUtils;
import com.vnano.defenders.config.DefenderConfig;
import com.vnano.defenders.item.DefenderTier;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

/** Optional Reskillable Reimagined integration with no required dependency. */
public final class ReskillableCompat {
    private static final Logger LOGGER = LogUtils.getLogger();

    private ReskillableCompat() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void registerDefenderRequirements() {
        if (!ModList.get().isLoaded("reskillable") || !DefenderConfig.ENABLE_SKILL_REQUIREMENTS.get()) return;

        try {
            Class<?> configurationClass = Class.forName("net.bandit.reskillable.Configuration");
            Class<?> requirementClass = Class.forName("net.bandit.reskillable.common.commands.skills.Requirement");
            Class<? extends Enum> skillClass = (Class<? extends Enum>) Class.forName(
                "net.bandit.reskillable.common.commands.skills.Skill");
            Constructor<?> requirementConstructor = requirementClass.getConstructor(skillClass, int.class);
            Method setSkillLocks = configurationClass.getMethod("setSkillLocks", Map.class);

            Map<String, Object> locks = new HashMap<>();
            for (DefenderTier tier : DefenderTier.values()) {
                List<Object> requirements = new ArrayList<>();
                add(requirements, requirementConstructor, skillClass, tier, "attack");
                add(requirements, requirementConstructor, skillClass, tier, "defense");
                add(requirements, requirementConstructor, skillClass, tier, "magic");
                if (requirements.isEmpty()) continue;

                Object array = Array.newInstance(requirementClass, requirements.size());
                for (int i = 0; i < requirements.size(); i++) Array.set(array, i, requirements.get(i));
                locks.put("defenders:defender_" + tier.id, array);
            }

            setSkillLocks.invoke(null, locks);
            LOGGER.info("Registered optional Reskillable requirements for {} Defenders.", locks.size());
        } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
            LOGGER.warn("Could not register optional Reskillable Defender requirements.", exception);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void add(List<Object> requirements, Constructor<?> constructor,
                            Class<? extends Enum> skillClass, DefenderTier tier, String skill)
        throws ReflectiveOperationException {
        int level = DefenderConfig.skillRequirement(tier, skill);
        if (level <= 0) return;
        Enum<?> skillValue = Enum.valueOf(skillClass, skill.toUpperCase(Locale.ROOT));
        requirements.add(constructor.newInstance(skillValue, level));
    }
}
