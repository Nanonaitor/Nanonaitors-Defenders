package com.vnano.defenders.config;

import com.vnano.defenders.item.DefenderTier;
import java.util.Arrays;
import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;

public final class DefenderConfig {
    private static final ForgeConfigSpec.Builder B=new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.IntValue PARRY_TICKS, PARRY_ACTIVATION_TICKS, PARRY_RECOVERY_TICKS,
        DEBUFF_TICKS, PARRY_COST, GUARD_COST, MAIN_HAND_COST,
        REFLEXES_TICKS, SIXTH_SENSE_GLOW_TICKS, DIAMOND_DEBUFF_BONUS_TICKS;
    public static final ForgeConfigSpec.DoubleValue GUARDED_REDUCTION, MAX_REDUCTION,
        FORTIFICATION_REDUCTION, VULNERABILITY, KNOCKBACK, MOVE_PENALTY, SOUND_VOLUME,
        FINESSE_DAMAGE, DEFLECTION_REDUCTION, DEFLECTION_MELEE_REDUCTION, SIXTH_SENSE_CHANCE,
        WOOD_MOVEMENT_BONUS, STONE_KNOCKBACK_BONUS, GOLD_SPEED_BONUS;
    public static final ForgeConfigSpec.BooleanValue ALLOW_ATTACKING, BLOCK_ALL,
        BLOCK_MELEE, BLOCK_MAGIC, BLOCK_EXPLOSIONS, BLOCK_FIRE, BLOCK_FALL,
        BLOCK_DROWNING, BLOCK_ENVIRONMENTAL, BLOCK_ARMOR_BYPASSING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_PARRY_POTION_EFFECTS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> PARRY_POTION_EFFECTS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MATERIAL_STATS;
    public static final ForgeConfigSpec.DoubleValue MAIN_HAND_ATTACK_SPEED;
    public static final ForgeConfigSpec.BooleanValue UNLOCK_RECIPES, ENABLE_ALL_ENCHANTMENTS;
    private static final java.util.Map<String,ForgeConfigSpec.BooleanValue> ENCHANTMENTS=new java.util.HashMap<>();
    public static final ForgeConfigSpec SPEC;
    static {
        B.comment("Core Defender timing and guarding settings. Twenty ticks equal one second.").push("combat");
        PARRY_ACTIVATION_TICKS=B.comment("Delay after raising a Defender before a manual parry can activate. 0 is instant.")
            .defineInRange("parryActivationTicks",0,0,200);
        PARRY_TICKS=B.comment("How long a manual parry remains available after the activation delay, in ticks.")
            .defineInRange("parryWindowTicks",20,1,200);
        PARRY_RECOVERY_TICKS=B.comment("Cooldown before another parry.").defineInRange("parryRecoveryTicks",10,0,200);
        DEBUFF_TICKS=B.comment("How long Reprisal waits for your next attack after a parry, in ticks.").defineInRange("debuffTicks",40,1,72000);
        GUARDED_REDUCTION=B.defineInRange("guardedReduction",.30,0,.95);
        MAX_REDUCTION=B.defineInRange("maximumReduction",.95,0,.99);
        FORTIFICATION_REDUCTION=B.comment("Extra sustained melee guard reduction per Fortification level.")
            .defineInRange("fortificationReductionPerLevel",.05,0,1);
        VULNERABILITY=B.defineInRange("vulnerabilityMultiplier",2.0,1,20);
        KNOCKBACK=B.defineInRange("parryKnockbackStrength",.8,0,5);
        MOVE_PENALTY=B.defineInRange("blockingMovementPenalty",.50,0,.95);
        SOUND_VOLUME=B.defineInRange("parrySoundVolume",.8,0,4);
        ALLOW_ATTACKING=B.define("allowAttackingWhileBlocking",true);
        B.pop();
        B.push("durability");
        PARRY_COST=B.defineInRange("parryCost",2,0,100);
        GUARD_COST=B.defineInRange("guardedHitCost",1,0,100);
        MAIN_HAND_COST=B.defineInRange("mainHandHitCost",1,0,100);
        B.pop();
        B.push("damage_types");
        BLOCK_ALL=B.define("blockAllDamage",false);
        BLOCK_MELEE=B.define("blockDirectMelee",true);
        BLOCK_MAGIC=B.define("blockMagic",false);
        BLOCK_EXPLOSIONS=B.define("blockExplosions",false);
        BLOCK_FIRE=B.define("blockFire",false);
        BLOCK_FALL=B.define("blockFall",false);
        BLOCK_DROWNING=B.define("blockDrowning",false);
        BLOCK_ENVIRONMENTAL=B.define("blockEnvironmental",false);
        BLOCK_ARMOR_BYPASSING=B.define("blockArmorBypassing",false);
        B.pop();

        B.comment("A disabled enchantment does nothing. Which enchantments the table and villagers offer is set by data packs.").push("enchantments");
        ENABLE_ALL_ENCHANTMENTS=B.define("enableAllDefenderEnchantments",true);
        for(String id:List.of("footwork","fortification","reprisal","finesse","reflexes","deflection","sixth_sense"))
            ENCHANTMENTS.put(id,B.define("enable"+(id.equals("sixth_sense")?"SixthSense":Character.toUpperCase(id.charAt(0))+id.substring(1)),true));
        FINESSE_DAMAGE=B.defineInRange("finesseDamagePerLevel",.5,0,1024);
        REFLEXES_TICKS=B.defineInRange("reflexesWindowTicksPerLevel",2,0,100);
        DEFLECTION_REDUCTION=B.defineInRange("deflectionReductionPerLevel",.10,0,1);
        DEFLECTION_MELEE_REDUCTION=B.defineInRange("deflectionMeleeReductionPerLevel",.05,0,1);
        SIXTH_SENSE_CHANCE=B.defineInRange("sixthSenseAutoParryChance",.10,0,1);
        SIXTH_SENSE_GLOW_TICKS=B.defineInRange("sixthSenseGlowTicks",100,1,72000);
        B.pop();

        B.push("material_traits");
        WOOD_MOVEMENT_BONUS=B.defineInRange("woodMovementPenaltyReduction",.10,0,.95);
        STONE_KNOCKBACK_BONUS=B.defineInRange("stoneParryKnockbackBonus",.20,0,5);
        GOLD_SPEED_BONUS=B.defineInRange("goldMainHandAttackSpeedBonus",.20,0,20);
        DIAMOND_DEBUFF_BONUS_TICKS=B.defineInRange("diamondDebuffDurationBonusTicks",20,0,72000);
        B.pop();

        B.comment("Potion effects applied to the attacker on a parry. Each entry uses registry_id,level,durationTicks. "
            + "Levels are human-readable; 1 means amplifier 0. Invalid or missing effects are ignored.")
            .push("parry_effects");
        ENABLE_PARRY_POTION_EFFECTS=B.comment("Master switch for the configurable parry potion-effect list.")
            .define("enableParryPotionEffects",true);
        PARRY_POTION_EFFECTS=B.comment("Examples: minecraft:slowness,3,40 and defenders:vulnerable,1,40.")
            .defineListAllowEmpty(List.of("parryPotionEffects"),
                List.of("minecraft:slowness,3,40","defenders:vulnerable,1,40"),value->value instanceof String);
        B.pop();

        B.comment("Weapon values in one readable line per material.").push("weapon_stats");
        MAIN_HAND_ATTACK_SPEED=B.comment("Base main-hand attack speed for Defenders.")
            .defineInRange("mainHandAttackSpeed",1.8,.1,20);
        MATERIAL_STATS=B.comment("Format: material=mainHandDamage,offhandDamage,offhandAttackSpeed. Example: iron=4.5,2.0,0.1.")
            .defineListAllowEmpty(List.of("materialStats"),defaultMaterialStats(),value->value instanceof String);
        B.pop();
        B.push("recipes");
        UNLOCK_RECIPES=B.comment("Give every player all of this mod's recipes in the vanilla recipe book when they join. Off: the book is left alone.").define("unlockRecipesInBook",false);
        B.pop();
        SPEC=B.build();
    }

    public static double mainHandDamage(DefenderTier tier){return materialStat(tier,0);}
    public static double offhandDamage(DefenderTier tier){return materialStat(tier,1);}
    public static double offhandSpeed(DefenderTier tier){return materialStat(tier,2);}
    public static double mainHandSpeed(DefenderTier tier){return MAIN_HAND_ATTACK_SPEED.get()+(tier==DefenderTier.GOLD?GOLD_SPEED_BONUS.get():0);}
    public static boolean enchantmentEnabled(String id){return ENABLE_ALL_ENCHANTMENTS.get()&&ENCHANTMENTS.containsKey(id)&&ENCHANTMENTS.get(id).get();}

    private static List<String> defaultMaterialStats(){return Arrays.stream(DefenderTier.values()).map(tier->tier.id+"="
        +tier.mainHandDamage+","+tier.offhandBonus+","+tier.offhandSpeed()).toList();}
    private static double materialStat(DefenderTier tier,int column){double fallback=column==0?tier.mainHandDamage:
        column==1?tier.offhandBonus:tier.offhandSpeed();
        for(String entry:MATERIAL_STATS.get())try{String[] sides=entry.split("=",2);
            if(sides.length!=2||!sides[0].trim().equalsIgnoreCase(tier.id))continue;
            String[] values=sides[1].split(",");if(values.length!=3)return fallback;
            double value=Double.parseDouble(values[column].trim());return Math.max(0,Math.min(column==2?20:1024,value));
        }catch(RuntimeException ignored){return fallback;}return fallback;}
    private DefenderConfig() {}
}
