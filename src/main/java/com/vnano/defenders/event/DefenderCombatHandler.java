package com.vnano.defenders.event;

import com.vnano.defenders.DefendersMod;
import com.vnano.defenders.compat.CompatEffects;
import com.vnano.defenders.compat.CompatManager;
import com.vnano.defenders.config.DefenderConfig;
import com.vnano.defenders.enchantment.ModEnchantments;
import com.vnano.defenders.item.ItemDefender;
import com.vnano.defenders.item.DefenderTier;
import com.vnano.defenders.registry.ModContent;
import java.util.UUID;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = DefendersMod.MOD_ID)
public final class DefenderCombatHandler {
    private static final String NBT_BLOCKING = "DefendersBlocking";
    private static final String NBT_BLOCK_START = "DefendersBlockStart";
    private static final String NBT_PARRY_READY = "DefendersParryReady";
    private static final String NBT_VULNERABLE_BY = "DefendersVulnerableBy";
    private static final String NBT_VULNERABLE_UNTIL = "DefendersVulnerableUntil";
    private static final String NBT_REPRISAL_LEVEL = "DefendersReprisalLevel";
    private static final String NBT_REPRISAL_UNTIL = "DefendersReprisalUntil";
    private static final String NBT_BYPASSING_VANILLA_BLOCK = "DefendersBypassingVanillaBlock";
    private static final UUID MOVEMENT_UUID = UUID.fromString("d37d6237-d2fe-4f73-b970-68d3cb7633d9");
    private static final double VANILLA_ACTIVE_ITEM_MOVEMENT_FACTOR = 0.20D;

    private static boolean guardLowered;

    private DefenderCombatHandler() {}

    public static boolean isBlockingWithDefender(EntityPlayer player) {
        return player.isHandActive()
            && player.getActiveHand() == EnumHand.OFF_HAND
            && player.getActiveItemStack().getItem() instanceof ItemDefender;
    }

    public static void beginBlocking(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.getBoolean(NBT_BLOCKING)) {
            data.setBoolean(NBT_BLOCKING, true);
            data.setLong(NBT_BLOCK_START, player.world.getTotalWorldTime());
        }
    }

    public static void endBlocking(EntityPlayer player) {
        player.getEntityData().setBoolean(NBT_BLOCKING, false);
    }

    /**
     * EnumAction.BLOCK is required for the vanilla arm poses, but it also invokes
     * vanilla shield mitigation before LivingHurtEvent. Briefly lowering the
     * active hand here lets the Defender's own damage rules remain authoritative.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        // The player's own game also fires this when it shows the hurt animation. Damage is decided on the server.
        if (player.world.isRemote) return;
        ItemStack defenderStack = player.getHeldItemOffhand();
        if (!(defenderStack.getItem() instanceof ItemDefender)) return;

        NBTTagCompound data = player.getEntityData();
        long blockStart = data.getLong(NBT_BLOCK_START);
        long now = player.world.getTotalWorldTime();
        boolean blocking = isBlockingWithDefender(player);
        long elapsed = now - blockStart;
        int reflexes = ModEnchantments.getLevel(ModEnchantments.REFLEXES, defenderStack);
        int sixthSense = ModEnchantments.getLevel(ModEnchantments.SIXTH_SENSE, defenderStack);
        int parryWindow = DefenderConfig.parryWindowTicks
            + reflexes * DefenderConfig.reflexesWindowTicksPerLevel;

        if (blocking && isAllowedDamage(event.getSource())
            && elapsed >= DefenderConfig.parryActivationTicks
            && elapsed <= DefenderConfig.parryActivationTicks + parryWindow
            && now >= data.getLong(NBT_PARRY_READY)
            && defenderStack.getItem() instanceof ItemDefender) {
            Entity sourceEntity = event.getSource().getTrueSource();
            EntityLivingBase attacker = sourceEntity instanceof EntityLivingBase
                && (isDirectMelee(event.getSource()) || DefenderConfig.retaliateAgainstIndirectAttacker)
                ? (EntityLivingBase) sourceEntity : null;
            DefenderTier tier = ((ItemDefender) defenderStack.getItem()).getTier();
            int reprisal = ModEnchantments.getLevel(ModEnchantments.REPRISAL, defenderStack);

            // Cancel before vanilla reaches its hurt feedback and damage pipeline.
            event.setCanceled(true);
            data.setLong(NBT_PARRY_READY, now + DefenderConfig.parryRecoveryTicks);
            if (DefenderConfig.parryDurabilityCost > 0) {
                defenderStack.damageItem(DefenderConfig.parryDurabilityCost, player);
            }
            applyParry(player, attacker, tier, reprisal, sixthSense > 0, now);
            return;
        }

        if (sixthSense > 0 && isDirectMelee(event.getSource())
            && now >= data.getLong(NBT_PARRY_READY)
            && player.getRNG().nextFloat() < DefenderConfig.sixthSenseAutoParryChance) {
            EntityLivingBase attacker = (EntityLivingBase) event.getSource().getTrueSource();
            DefenderTier tier = ((ItemDefender) defenderStack.getItem()).getTier();
            int reprisal = ModEnchantments.getLevel(ModEnchantments.REPRISAL, defenderStack);
            event.setCanceled(true);
            data.setLong(NBT_PARRY_READY, now + DefenderConfig.parryRecoveryTicks);
            if (DefenderConfig.parryDurabilityCost > 0) {
                defenderStack.damageItem(DefenderConfig.parryDurabilityCost, player);
            }
            applyParry(player, attacker, tier, reprisal, true, now);
            return;
        }

        if (!blocking) return;
        data.setBoolean(NBT_BYPASSING_VANILLA_BLOCK, true);
        player.resetActiveHand();

        // resetActiveHand calls ItemDefender#onPlayerStoppedUsing; retain the
        // original guard session so attacks cannot reset the parry window.
        data.setBoolean(NBT_BLOCKING, true);
        data.setLong(NBT_BLOCK_START, blockStart);
        guardLowered = true;
    }

    /**
     * Raises the guard again before the world tells clients about the lowered hand. Otherwise the
     * player's own game sees Use held with no guard up, and uses the main-hand item instead.
     */
    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (!guardLowered || event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        for (EntityPlayer player : event.world.playerEntities) restoreGuard(player);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) guardLowered = false;
    }

    private static void restoreGuard(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.getBoolean(NBT_BYPASSING_VANILLA_BLOCK)) return;
        data.removeTag(NBT_BYPASSING_VANILLA_BLOCK);
        if (player.getHeldItemOffhand().getItem() instanceof ItemDefender && !player.isHandActive()) {
            player.setActiveHand(EnumHand.OFF_HAND);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            updateBlockingMovement(event.player);
            return;
        }
        EntityPlayer player = event.player;
        NBTTagCompound data = player.getEntityData();

        restoreGuard(player);

        boolean blocking = isBlockingWithDefender(player);
        if (blocking && !data.getBoolean(NBT_BLOCKING)) beginBlocking(player);
        if (!blocking && data.getBoolean(NBT_BLOCKING)) endBlocking(player);

        updateBlockingMovement(player);
    }

    private static void updateBlockingMovement(EntityPlayer player) {
        IAttributeInstance speed = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        AttributeModifier old = speed.getModifier(MOVEMENT_UUID);
        double wanted = 0.0D;
        if (isBlockingWithDefender(player)) {
            ItemStack defender = player.getHeldItemOffhand();
            int footwork = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.FOOTWORK, defender);
            double penalty = Math.max(0.0D, DefenderConfig.movementPenalty - footwork * 0.10D);
            double intendedFactor = Math.max(0.0D, Math.min(1.0D, 1.0D - penalty));
            double compensation = intendedFactor / VANILLA_ACTIVE_ITEM_MOVEMENT_FACTOR - 1.0D;
            if (Math.abs(compensation) > 0.0001D) wanted = compensation;
        }
        // Every change is sent to all players nearby, so leave an unchanged speed alone.
        if ((old == null ? 0.0D : old.getAmount()) == wanted) return;
        if (old != null) speed.removeModifier(old);
        if (wanted != 0.0D) {
            speed.applyModifier(new AttributeModifier(MOVEMENT_UUID,
                "Defender blocking movement compensation", wanted, 2).setSaved(false));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(LivingHurtEvent event) {
        DamageSource source = event.getSource();
        Entity trueSource = source.getTrueSource();

        if (isDirectMelee(source) && trueSource instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer) trueSource;
            applyOffensiveEffects(event, attacker);
        }

        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;
        EntityPlayer defender = (EntityPlayer) event.getEntityLiving();
        NBTTagCompound data = defender.getEntityData();
        boolean defenderWasActive = isBlockingWithDefender(defender)
            || data.getBoolean(NBT_BYPASSING_VANILLA_BLOCK);
        if (!defenderWasActive) return;

        ItemStack stack = defender.getHeldItemOffhand();
        if (!(stack.getItem() instanceof ItemDefender)) return;
        boolean baseAllowed = isAllowedDamage(source);
        int fortification = ModEnchantments.getLevel(ModEnchantments.FORTIFICATION, stack);
        int deflection = isHungerOrVoid(source) ? 0 : ModEnchantments.getLevel(ModEnchantments.DEFLECTION, stack);
        if (!baseAllowed && deflection <= 0) return;
        float reduction = deflection * (isDirectMelee(source)
            ? DefenderConfig.deflectionMeleeReductionPerLevel
            : DefenderConfig.deflectionReductionPerLevel);
        if (baseAllowed) {
            reduction += DefenderConfig.guardedReduction
                + fortification * DefenderConfig.fortificationReductionPerLevel;
        }
        reduction = Math.min(DefenderConfig.maximumGuardedReduction, reduction);
        event.setAmount(event.getAmount() * (1.0F - reduction));
        if (DefenderConfig.guardedHitDurabilityCost > 0) {
            stack.damageItem(DefenderConfig.guardedHitDurabilityCost, defender);
        }
    }

    private static void applyOffensiveEffects(LivingHurtEvent event, EntityPlayer attacker) {
        EntityLivingBase target = event.getEntityLiving();
        ItemStack main = attacker.getHeldItemMainhand();
        if (main.getItem() instanceof ItemDefender) {
            DefenderTier tier = ((ItemDefender) main.getItem()).getTier();
            event.setAmount(CompatEffects.modifyMainHandDamage(tier, target, event.getAmount()));
        }
        long now = attacker.world.getTotalWorldTime();
        NBTTagCompound targetData = target.getEntityData();
        if (targetData.hasUniqueId(NBT_VULNERABLE_BY)
            && attacker.getUniqueID().equals(targetData.getUniqueId(NBT_VULNERABLE_BY))
            && now <= targetData.getLong(NBT_VULNERABLE_UNTIL)) {
            event.setAmount(event.getAmount() * DefenderConfig.vulnerabilityMultiplier);
        }

        NBTTagCompound attackerData = attacker.getEntityData();
        int reprisal = attackerData.getInteger(NBT_REPRISAL_LEVEL);
        if (reprisal > 0 && now <= attackerData.getLong(NBT_REPRISAL_UNTIL)) {
            event.setAmount(event.getAmount() + reprisal);
            attackerData.removeTag(NBT_REPRISAL_LEVEL);
            attackerData.removeTag(NBT_REPRISAL_UNTIL);
        } else if (reprisal > 0) {
            attackerData.removeTag(NBT_REPRISAL_LEVEL);
            attackerData.removeTag(NBT_REPRISAL_UNTIL);
        }
    }

    private static void applyParry(EntityPlayer defender, EntityLivingBase attacker,
                                          DefenderTier tier, int reprisal,
                                          boolean applyGlow, long now) {
        if (attacker != null) {
            int vulnerableDuration = applyConfiguredParryEffects(attacker, tier);
            if (applyGlow) {
                attacker.addPotionEffect(new PotionEffect(MobEffects.GLOWING,
                    DefenderConfig.sixthSenseGlowDurationTicks, 0));
            }
            if (vulnerableDuration > 0) {
                NBTTagCompound attackerData = attacker.getEntityData();
                attackerData.setUniqueId(NBT_VULNERABLE_BY, defender.getUniqueID());
                attackerData.setLong(NBT_VULNERABLE_UNTIL, now + vulnerableDuration);
            }
            CompatEffects.applyParry(tier, attacker, defender);
        }

        if (reprisal > 0) {
            NBTTagCompound defenderData = defender.getEntityData();
            defenderData.setInteger(NBT_REPRISAL_LEVEL, reprisal);
            defenderData.setLong(NBT_REPRISAL_UNTIL, now + DefenderConfig.debuffDurationTicks);
        }

        if (attacker != null) {
            double dx = defender.posX - attacker.posX;
            double dz = defender.posZ - attacker.posZ;
            attacker.knockBack(defender, DefenderConfig.parryKnockbackStrength, dx, dz);
        }
        defender.world.playSound(null, defender.posX, defender.posY, defender.posZ,
            ModContent.PARRY_SOUND, SoundCategory.PLAYERS, DefenderConfig.parrySoundVolume, 1.0F);

        if (defender.world instanceof WorldServer) {
            ((WorldServer) defender.world).spawnParticle(EnumParticleTypes.CRIT,
                attacker == null ? defender.posX : attacker.posX,
                attacker == null ? defender.posY + 1D : attacker.posY + attacker.height * 0.65D,
                attacker == null ? defender.posZ : attacker.posZ,
                14, 0.25D, 0.35D, 0.25D, 0.08D);
        }
    }

    private static int applyConfiguredParryEffects(EntityLivingBase attacker, DefenderTier tier) {
        if (!DefenderConfig.enableParryPotionEffects) return 0;
        int vulnerableDuration = 0;
        for (String entry : DefenderConfig.parryPotionEffects) {
            try {
                String[] values = entry.split(",");
                if (values.length != 3) continue;
                ResourceLocation id = new ResourceLocation(values[0].trim());
                Potion potion = Potion.REGISTRY.getObject(id);
                if (potion == null) continue;
                int level = Math.max(1, Integer.parseInt(values[1].trim()));
                int duration = Math.max(1, Integer.parseInt(values[2].trim()))
                    + (tier == DefenderTier.DIAMOND ? DefenderConfig.diamondDebuffDurationBonusTicks : 0);
                attacker.addPotionEffect(new PotionEffect(potion, duration, level - 1));
                if (potion == ModContent.VULNERABLE) vulnerableDuration = duration;
            } catch (RuntimeException ignored) {
                // Invalid user entries are ignored so a typo cannot prevent the game from loading.
            }
        }
        return vulnerableDuration;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getTrueSource() instanceof EntityPlayer) || !isDirectMelee(event.getSource())) return;
        EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
        EnumHand hand = null;
        ItemStack living = player.getHeldItemOffhand();
        if (isTier(living, DefenderTier.LIVING)) hand = EnumHand.OFF_HAND;
        else {
            living = player.getHeldItemMainhand();
            if (isTier(living, DefenderTier.LIVING)) hand = EnumHand.MAIN_HAND;
        }
        if (hand == null) return;
        if (DefenderConfig.requireParasiteKills && !CompatManager.isSrpParasite(event.getEntityLiving())) return;

        NBTTagCompound tag = living.hasTagCompound() ? living.getTagCompound() : new NBTTagCompound();
        int progress = (int) (tag.getInteger("srpkills") + event.getEntityLiving().getMaxHealth());
        tag.setInteger("srpkills", progress);
        living.setTagCompound(tag);
        if (progress > CompatManager.getSrpEvolutionThreshold()) evolveDefender(player, hand, living);
    }

    private static void evolveDefender(EntityPlayer player, EnumHand hand, ItemStack living) {
        ItemDefender sentientItem = ModContent.DEFENDERS.get(DefenderTier.SENTIENT);
        if (sentientItem == null) return;
        ItemStack sentient = new ItemStack(sentientItem);
        if (living.hasTagCompound()) {
            NBTTagCompound tag = living.getTagCompound().copy();
            tag.removeTag("srpkills");
            sentient.setTagCompound(tag);
        }
        float used = living.getMaxDamage() <= 0 ? 0F : (float) living.getItemDamage() / living.getMaxDamage();
        sentient.setItemDamage(Math.min(sentient.getMaxDamage() - 1, Math.round(used * sentient.getMaxDamage())));
        player.setHeldItem(hand, sentient);
        player.world.playSound(null, player.posX, player.posY, player.posZ,
            SoundEvents.ENTITY_LIGHTNING_THUNDER, SoundCategory.PLAYERS, .7F, 1.3F);
        if (player.world instanceof WorldServer) {
            ((WorldServer) player.world).addWeatherEffect(new EntityLightningBolt(player.world,
                player.posX, player.posY, player.posZ, true));
            ((WorldServer) player.world).spawnParticle(EnumParticleTypes.SPELL_MOB,
                player.posX, player.posY + 1D, player.posZ, 35, .35D, .6D, .35D, .05D);
        }
    }

    private static boolean isTier(ItemStack stack, DefenderTier tier) {
        return stack.getItem() instanceof ItemDefender && ((ItemDefender) stack.getItem()).getTier() == tier;
    }

    private static boolean isAllowedDamage(DamageSource source) {
        if (DamageSource.OUT_OF_WORLD == source || "outOfWorld".equals(source.getDamageType())) return false;
        if (DefenderConfig.blockAllDamage) return true;
        if (source.isUnblockable() && !DefenderConfig.blockArmorBypassing) return false;
        if (isDirectMelee(source)) return DefenderConfig.blockDirectMelee;
        if (source.isProjectile()) return DefenderConfig.blockProjectiles;
        if (source.isExplosion()) return DefenderConfig.blockExplosions;
        if (source.isMagicDamage()) return DefenderConfig.blockMagic;
        if (source.isFireDamage()) return DefenderConfig.blockFire;
        if ("fall".equals(source.getDamageType())) return DefenderConfig.blockFall;
        if ("drown".equals(source.getDamageType())) return DefenderConfig.blockDrowning;
        return DefenderConfig.blockEnvironmental;
    }

    private static boolean isHungerOrVoid(DamageSource source) {
        return source == DamageSource.STARVE || source == DamageSource.OUT_OF_WORLD
            || "starve".equals(source.getDamageType()) || "outOfWorld".equals(source.getDamageType());
    }

    private static boolean isDirectMelee(DamageSource source) {
        Entity immediate = source.getImmediateSource();
        Entity trueSource = source.getTrueSource();
        return trueSource instanceof EntityLivingBase
            && immediate == trueSource
            && !source.isProjectile()
            && !source.isExplosion()
            && !source.isMagicDamage();
    }
}
