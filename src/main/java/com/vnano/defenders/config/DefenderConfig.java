package com.vnano.defenders.config;

import com.vnano.defenders.item.DefenderTier;
import java.io.File;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraftforge.common.config.Configuration;

public final class DefenderConfig {
    private static final Map<DefenderTier, Double> MAIN_DAMAGE = new EnumMap<>(DefenderTier.class);
    private static final Map<DefenderTier, Double> OFFHAND_DAMAGE = new EnumMap<>(DefenderTier.class);
    private static final Map<DefenderTier, Double> OFFHAND_ATTACK_SPEED = new EnumMap<>(DefenderTier.class);
    private static final Map<DefenderTier, Integer> ATTACK_LEVEL = new EnumMap<>(DefenderTier.class);
    private static final Map<DefenderTier, Integer> DEFENSE_LEVEL = new EnumMap<>(DefenderTier.class);
    private static final Map<DefenderTier, Integer> MAGIC_LEVEL = new EnumMap<>(DefenderTier.class);
    private static final Set<String> ENABLED_REQUIREMENT_SKILLS = new HashSet<>();

    public static boolean enableSkillRequirements = true;

    public static int parryWindowTicks = 20, parryRecoveryTicks = 10, debuffDurationTicks = 40;
    public static int perfectParryDurabilityCost = 2, guardedHitDurabilityCost = 1, mainHandHitDurabilityCost = 1;
    public static float guardedReduction = .30F, maximumGuardedReduction = .95F;
    public static float fortificationReductionPerLevel = .05F, movementPenalty = .50F;
    public static float vulnerabilityMultiplier = 2F, parryKnockbackStrength = .8F;
    public static float finesseDamagePerLevel = .5F;
    public static float deflectionReductionPerLevel = .10F;
    public static float deflectionMeleeReductionPerLevel = .05F;
    public static float sixthSenseAutoParryChance = .10F;
    public static int reflexesWindowTicksPerLevel = 2;
    public static int sixthSenseGlowDurationTicks = 100;
    public static double mainHandAttackSpeed = 1.8D;
    public static boolean allowAttackingWhileBlocking = true;
    public static boolean allowContinuousAttacksWhileBlocking = true;

    public static boolean blockAllDamage, blockProjectiles, blockMagic, blockExplosions;
    public static boolean blockFire, blockFall, blockDrowning, blockEnvironmental, blockArmorBypassing;
    public static boolean blockDirectMelee = true, retaliateAgainstIndirectAttacker;

    public static boolean enableSpartanMaterials = true, enableDefiledLands = true;
    public static boolean enableIceAndFire = true, enableSRParasites = true;
    public static boolean enableSilverUndeadDamage = true, enableSteelNetherBane = true;
    public static boolean enableMyrmexCreatureDamage = true;
    public static boolean enableVenomParryPoison = true, enableElementalMainHandEffects = true;
    public static boolean enableElementalParryEffects = true, enableLivingParryEffects = true;
    public static boolean followSrpEvolutionThreshold = true, requireParasiteKills = true;
    public static boolean showEvolutionProgress = true;
    public static int evolutionHealthOverride = 50000;

    public static float silverUndeadMainHandBonus = 2F, silverUndeadParryDamage = 1F;
    public static float steelNetherBaneParryDamage = 2F;
    public static float myrmexNonArthropodBonus = 4F, myrmexDeathWormBonus = 4F;
    public static int venomDurationTicks = 200, venomAmplifier = 2;
    public static int flameDurationSeconds = 5, frozenDurationTicks = 200;
    public static int iceDebuffDurationTicks = 100, iceDebuffAmplifier = 2;
    public static float dragonOpposedElementBonus = 13.5F, lightningDragonBonus = 6.75F;
    public static float elementalMainHandKnockback = 1F;
    public static int livingEffectDurationTicks = 100, immalleableAmplifier = 0, viralAmplifier = 0;

    private DefenderConfig() {}

    public static double getMainHandDamage(DefenderTier tier) {
        return MAIN_DAMAGE.containsKey(tier) ? MAIN_DAMAGE.get(tier) : tier.defaultMainHandDamage();
    }

    public static double getOffhandDamage(DefenderTier tier) {
        return OFFHAND_DAMAGE.containsKey(tier) ? OFFHAND_DAMAGE.get(tier) : tier.offhandBonus;
    }

    public static double getOffhandAttackSpeed(DefenderTier tier) {
        return OFFHAND_ATTACK_SPEED.containsKey(tier)
            ? OFFHAND_ATTACK_SPEED.get(tier) : tier.defaultOffhandAttackSpeed();
    }

    public static int getSkillRequirement(DefenderTier tier, String skill) {
        if (!enableSkillRequirements || skill == null
            || !ENABLED_REQUIREMENT_SKILLS.contains(skill.toLowerCase(Locale.ROOT))) return 0;
        Map<DefenderTier, Integer> values;
        switch (skill.toLowerCase(Locale.ROOT)) {
            case "attack": values = ATTACK_LEVEL; break;
            case "defense": values = DEFENSE_LEVEL; break;
            case "magic": values = MAGIC_LEVEL; break;
            default: return 0;
        }
        Integer value = values.get(tier);
        return value == null ? 0 : value;
    }

    public static void load(File file) {
        Configuration c = new Configuration(file);
        c.load();

        String skillCategory = "skill_requirements";
        c.setCategoryComment(skillCategory,
            "Optional Reskillable requirements. These settings do nothing when Reskillable is absent. "
                + "Set a level to 0 or remove a skill from enabledSkills to disable that requirement.");
        enableSkillRequirements = c.getBoolean("enableSkillRequirements", skillCategory, true,
            "Apply the configured Defender requirements when Reskillable is installed.");
        ENABLED_REQUIREMENT_SKILLS.clear();
        for (String skill : c.getStringList("enabledSkills", skillCategory,
            new String[] {"attack", "defense", "magic"},
            "Skills Defenders may require. Supported values: attack, defense, magic.")) {
            if (skill != null) ENABLED_REQUIREMENT_SKILLS.add(skill.trim().toLowerCase(Locale.ROOT));
        }
        ATTACK_LEVEL.clear();
        DEFENSE_LEVEL.clear();
        MAGIC_LEVEL.clear();
        for (DefenderTier tier : DefenderTier.values()) {
            int defaultLevel = tier.skillRequirement();
            ATTACK_LEVEL.put(tier, c.getInt(tier.id + "AttackLevel", skillCategory,
                defaultLevel, 0, 32767, "Attack level required for the " + tier.id + " Defender."));
            DEFENSE_LEVEL.put(tier, c.getInt(tier.id + "DefenseLevel", skillCategory,
                defaultLevel, 0, 32767, "Defense level required for the " + tier.id + " Defender."));
            int defaultMagic = tier == DefenderTier.GOLD ? 4 : 0;
            MAGIC_LEVEL.put(tier, c.getInt(tier.id + "MagicLevel", skillCategory,
                defaultMagic, 0, 32767, "Magic level required for the " + tier.id + " Defender."));
        }

        parryWindowTicks = c.getInt("parryWindowTicks", "combat", 20, 1, 200, "Perfect-parry window in ticks.");
        parryRecoveryTicks = c.getInt("parryRecoveryTicks", "combat", 10, 0, 200, "Cooldown before another perfect parry.");
        debuffDurationTicks = c.getInt("debuffDurationTicks", "combat", 40, 1, 1200, "Slowness and Vulnerable duration.");
        guardedReduction = c.getFloat("guardedDamageReduction", "combat", .30F, 0F, 1F, "Base reduction after the parry window.");
        maximumGuardedReduction = c.getFloat("maximumGuardedReduction", "combat", .95F, 0F, 1F, "Maximum guarded reduction.");
        fortificationReductionPerLevel = c.getFloat("fortificationReductionPerLevel", "combat", .05F, 0F, 1F, "Reduction added per Fortification level.");
        movementPenalty = c.getFloat("movementSpeedPenalty", "combat", .50F, 0F, .95F, "Movement penalty while blocking.");
        vulnerabilityMultiplier = c.getFloat("vulnerabilityMultiplier", "combat", 2F, 1F, 20F, "Personal Vulnerable damage multiplier.");
        parryKnockbackStrength = c.getFloat("parryKnockbackStrength", "combat", .8F, 0F, 5F, "Perfect-parry knockback.");
        allowAttackingWhileBlocking = c.getBoolean("allowAttackingWhileBlocking", "combat", true, "Allow attacks while blocking.");
        allowContinuousAttacksWhileBlocking = c.getBoolean("allowContinuousAttacksWhileBlocking", "compatibility", true,
            "Keep supported held attacks active while blocking and preserve continuous mining input.");
        finesseDamagePerLevel = c.getFloat("finesseDamagePerLevel", "combat", .5F, 0F, 1024F,
            "Flat melee damage added per Finesse level while its Defender is equipped off hand.");
        reflexesWindowTicksPerLevel = c.getInt("reflexesWindowTicksPerLevel", "enchantments", 2, 0, 100,
            "Ticks added to the perfect-parry window per Reflexes level.");
        deflectionReductionPerLevel = c.getFloat("deflectionReductionPerLevel", "enchantments", .10F, 0F, 1F,
            "Guarded reduction per Deflection level for non-melee damage.");
        deflectionMeleeReductionPerLevel = c.getFloat("deflectionMeleeReductionPerLevel", "enchantments", .05F, 0F, 1F,
            "Extra guarded reduction per Deflection level for melee damage.");
        sixthSenseAutoParryChance = c.getFloat("sixthSenseAutoParryChance", "enchantments", .10F, 0F, 1F,
            "Chance for 6th Sense to auto-parry a direct melee attack.");
        sixthSenseGlowDurationTicks = c.getInt("sixthSenseGlowDurationTicks", "enchantments", 100, 1, 72000,
            "Glowing duration applied on a 6th Sense parry.");
        mainHandAttackSpeed = Math.round(c.get("weapon_stats", "mainHandAttackSpeed", 1.8D,
            "Main-hand Defender attack speed.", .1D, 20D).getDouble() * 100D) / 100D;

        perfectParryDurabilityCost = c.getInt("perfectParryCost", "durability", 2, 0, 100, "Perfect-parry durability cost.");
        guardedHitDurabilityCost = c.getInt("guardedHitCost", "durability", 1, 0, 100, "Guarded-hit durability cost.");
        mainHandHitDurabilityCost = c.getInt("mainHandHitCost", "durability", 1, 0, 100, "Main-hand hit durability cost.");

        blockAllDamage = c.getBoolean("blockAllDamage", "damage_types", false, "Enable Defender logic for everything except void.");
        blockDirectMelee = c.getBoolean("blockDirectMelee", "damage_types", true, "Enable direct melee.");
        blockProjectiles = c.getBoolean("blockProjectiles", "damage_types", false, "Enable projectiles.");
        blockMagic = c.getBoolean("blockMagic", "damage_types", false, "Enable magic.");
        blockExplosions = c.getBoolean("blockExplosions", "damage_types", false, "Enable explosions.");
        blockFire = c.getBoolean("blockFire", "damage_types", false, "Enable fire and lava.");
        blockFall = c.getBoolean("blockFall", "damage_types", false, "Enable fall damage.");
        blockDrowning = c.getBoolean("blockDrowning", "damage_types", false, "Enable drowning.");
        blockEnvironmental = c.getBoolean("blockEnvironmental", "damage_types", false, "Enable other environmental damage.");
        blockArmorBypassing = c.getBoolean("blockArmorBypassing", "damage_types", false, "Enable armor-bypassing sources.");
        retaliateAgainstIndirectAttacker = c.getBoolean("retaliateAgainstIndirectAttacker", "damage_types", false, "Debuff a projectile owner's living source.");

        enableSpartanMaterials = c.getBoolean("enableSpartanMaterials", "compatibility", true, "Enable Bronze, Silver and Steel when available.");
        enableDefiledLands = c.getBoolean("enableDefiledLands", "compatibility", true, "Enable Umbrium when available.");
        enableIceAndFire = c.getBoolean("enableIceAndFire", "compatibility", true, "Enable Dragonbone and Myrmex when available.");
        enableSRParasites = c.getBoolean("enableSRParasites", "compatibility", true, "Enable Living and Sentient when available.");

        enableSilverUndeadDamage = c.getBoolean("silverUndeadDamage", "special_effects", true, "Silver adds 2 main-hand damage and deals 1 perfect-parry damage to undead.");
        enableSteelNetherBane = c.getBoolean("steelNetherBane", "special_effects", true,
            "Steel perfect parries deal bonus damage to the Nether Bane targets used by RLMixins.");
        enableMyrmexCreatureDamage = c.getBoolean("myrmexCreatureDamage", "special_effects", true, "Use the native Myrmex creature bonus.");
        enableVenomParryPoison = c.getBoolean("venomParryPoison", "special_effects", true, "Myrmex Stinger hits and perfect parries apply Poison III for ten seconds.");
        enableElementalMainHandEffects = c.getBoolean("elementalMainHandEffects", "special_effects", true, "Native dragon-blood effects on hits.");
        enableElementalParryEffects = c.getBoolean("elementalPerfectParryEffects", "special_effects", true, "Native dragon-blood effects on parries.");
        enableLivingParryEffects = c.getBoolean("livingSentientParryEffects", "special_effects", true, "Immalleable and Viral parry effects.");

        silverUndeadMainHandBonus = c.getFloat("silverUndeadMainHandBonus", "special_effect_values", 2F, 0F, 1024F, "Flat main-hand bonus against undead.");
        silverUndeadParryDamage = c.getFloat("silverUndeadParryDamage", "special_effect_values", 1F, 0F, 1024F, "Silver perfect-parry damage against undead.");
        steelNetherBaneParryDamage = c.getFloat("steelNetherBaneParryDamage", "special_effect_values", 2F, 0F, 1024F,
            "Steel perfect-parry damage against Nether mobs and elementals.");
        myrmexNonArthropodBonus = c.getFloat("myrmexNonArthropodBonus", "special_effect_values", 4F, 0F, 1024F, "Flat Myrmex bonus against non-arthropods.");
        myrmexDeathWormBonus = c.getFloat("myrmexDeathWormBonus", "special_effect_values", 4F, 0F, 1024F, "Separate native Myrmex bonus against Death Worms.");
        venomDurationTicks = c.getInt("venomDurationTicks", "special_effect_values", 200, 1, 72000, "Myrmex Stinger poison duration.");
        venomAmplifier = c.getInt("venomAmplifier", "special_effect_values", 2, 0, 255, "Zero-based poison amplifier; 2 is Poison III.");
        flameDurationSeconds = c.getInt("flameDurationSeconds", "special_effect_values", 5, 0, 3600, "Flamed Defender burn duration.");
        frozenDurationTicks = c.getInt("frozenDurationTicks", "special_effect_values", 200, 0, 72000, "Iced Defender native frozen duration.");
        iceDebuffDurationTicks = c.getInt("iceDebuffDurationTicks", "special_effect_values", 100, 0, 72000, "Iced Defender Slowness and Mining Fatigue duration.");
        iceDebuffAmplifier = c.getInt("iceDebuffAmplifier", "special_effect_values", 2, 0, 255, "Zero-based ice debuff amplifier; 2 is level III.");
        dragonOpposedElementBonus = c.getFloat("dragonOpposedElementBonus", "special_effect_values", 13.5F, 0F, 1024F, "Flamed/Iced bonus against the opposed dragon.");
        lightningDragonBonus = c.getFloat("lightningDragonBonus", "special_effect_values", 6.75F, 0F, 1024F, "Electric bonus against fire and ice dragons.");
        elementalMainHandKnockback = c.getFloat("elementalMainHandKnockback", "special_effect_values", 1F, 0F, 20F, "Native elemental main-hand knockback strength.");
        livingEffectDurationTicks = c.getInt("livingEffectDurationTicks", "special_effect_values", 100, 1, 72000, "Immalleable and Viral duration.");
        immalleableAmplifier = c.getInt("immalleableAmplifier", "special_effect_values", 0, 0, 255, "Zero-based Immalleable amplifier.");
        viralAmplifier = c.getInt("viralAmplifier", "special_effect_values", 0, 0, 255, "Zero-based Viral amplifier.");

        followSrpEvolutionThreshold = c.getBoolean("followSRPThreshold", "evolution", true, "Read SRP's active HP Evolve threshold.");
        evolutionHealthOverride = c.getInt("evolutionHealthOverride", "evolution", 50000, 1, Integer.MAX_VALUE, "Fallback/override evolution threshold.");
        requireParasiteKills = c.getBoolean("requireParasiteKills", "evolution", true,
            "True grants Living Defender evolution points only for SRP parasite kills; false allows all living creatures.");
        showEvolutionProgress = c.getBoolean("showEvolutionProgress", "evolution", true, "Show Living Defender progress.");

        MAIN_DAMAGE.clear();
        OFFHAND_DAMAGE.clear();
        OFFHAND_ATTACK_SPEED.clear();
        for (DefenderTier tier : DefenderTier.values()) {
            MAIN_DAMAGE.put(tier, c.get("weapon_stats", tier.id + "MainHandDamage", tier.defaultMainHandDamage(),
                "Total main-hand damage.", 0D, 1024D).getDouble());
            OFFHAND_DAMAGE.put(tier, c.get("weapon_stats", tier.id + "OffhandBonus", tier.offhandBonus,
                "Flat offhand melee bonus.", 0D, 1024D).getDouble());
            OFFHAND_ATTACK_SPEED.put(tier, c.get("weapon_stats", tier.id + "OffhandAttackSpeed",
                tier.defaultOffhandAttackSpeed(), "Flat attack-speed bonus while equipped off hand.",
                0D, 20D).getDouble());
        }
        if (c.hasChanged()) c.save();
    }
}
