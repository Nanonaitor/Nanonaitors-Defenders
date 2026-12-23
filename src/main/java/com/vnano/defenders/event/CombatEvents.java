package com.vnano.defenders.event;

import com.vnano.defenders.config.DefenderConfig;
import com.vnano.defenders.item.*;
import com.vnano.defenders.registry.ModEffects;
import com.vnano.defenders.DefendersMod;
import com.vnano.defenders.registry.ModEnchantments;
import com.vnano.defenders.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.resources.Identifier;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;

public final class CombatEvents {
    private static final String BLOCKING="DefendersBlocking",START="DefendersBlockStart",
        READY="DefendersParryReady",VULN_BY="DefendersVulnerableBy",
        VULN_UNTIL="DefendersVulnerableUntil",REPRISAL="DefendersReprisal",
        REPRISAL_UNTIL="DefendersReprisalUntil";
    private static final Identifier FINESSE_ID=Identifier.fromNamespaceAndPath(DefendersMod.MOD_ID,"finesse");
    public static void beginBlocking(Player player){
        CompoundTag data=player.getPersistentData();
        if(!data.getBooleanOr(BLOCKING,false)){data.putBoolean(BLOCKING,true);data.putLong(START,player.level().getGameTime());}
    }
    public static void endBlocking(Player player){player.getPersistentData().putBoolean(BLOCKING,false);}
    public static boolean isBlocking(Player player){return player.isUsingItem()
        && player.getUsedItemHand()==InteractionHand.OFF_HAND
        && player.getOffhandItem().getItem() instanceof ItemDefender;}

    public static boolean onAttack(LivingAttackEvent event){
        if(!(event.getEntity() instanceof Player player))return false;
        ItemStack stack=player.getOffhandItem();
        if(!(stack.getItem() instanceof ItemDefender defender))return false;
        long now=player.level().getGameTime(); CompoundTag data=player.getPersistentData();
        boolean blocking=isBlocking(player),melee=directMelee(event.getSource());
        int reflexes=ModEnchantments.level(ModEnchantments.REFLEXES,stack);
        int sixth=ModEnchantments.level(ModEnchantments.SIXTH_SENSE,stack);
        long elapsed=now-data.getLongOr(START,now);
        if(blocking&&allowedDamage(event.getSource())&&elapsed>=DefenderConfig.PARRY_ACTIVATION_TICKS.get()
            &&elapsed<=DefenderConfig.PARRY_ACTIVATION_TICKS.get()+DefenderConfig.PARRY_TICKS.get()+reflexes*DefenderConfig.REFLEXES_TICKS.get()
            &&now>=data.getLongOr(READY,0)){parry(player,stack,defender.tier(),
                event.getSource().getEntity() instanceof LivingEntity living&&melee?living:null,sixth>0,now);return true;}
        if(sixth>0&&melee&&event.getAmount()>0&&now>=data.getLongOr(READY,0)
            &&player.getRandom().nextDouble()<DefenderConfig.SIXTH_SENSE_CHANCE.get()){parry(player,stack,defender.tier(),
                (LivingEntity)event.getSource().getEntity(),true,now);return true;}
        return false;
    }

    private static void parry(Player player,ItemStack stack,
            DefenderTier tier,LivingEntity attacker,boolean glow,long now){
        player.getPersistentData().putLong(READY,now+DefenderConfig.PARRY_RECOVERY_TICKS.get());
        damage(stack,player,DefenderConfig.PARRY_COST.get());
        if(attacker!=null){
            int vulnerableDuration=applyConfiguredParryEffects(attacker,tier);
            if(glow)attacker.addEffect(new MobEffectInstance(MobEffects.GLOWING,DefenderConfig.SIXTH_SENSE_GLOW_TICKS.get(),0));
            if(vulnerableDuration>0){attacker.getPersistentData().putString(VULN_BY,player.getUUID().toString());
                attacker.getPersistentData().putLong(VULN_UNTIL,now+vulnerableDuration);}
            double kb=DefenderConfig.KNOCKBACK.get()+(tier==DefenderTier.STONE?DefenderConfig.STONE_KNOCKBACK_BONUS.get():0);
            attacker.knockback(kb,player.getX()-attacker.getX(),player.getZ()-attacker.getZ());}
        int reprisal=ModEnchantments.level(ModEnchantments.REPRISAL,stack);
        if(reprisal>0){player.getPersistentData().putInt(REPRISAL,reprisal);player.getPersistentData().putLong(REPRISAL_UNTIL,now+DefenderConfig.DEBUFF_TICKS.get());}
        float volume=DefenderConfig.SOUND_VOLUME.get().floatValue();
        if(volume>0)player.level().playSound(null,player.blockPosition(),ModSounds.PARRY.get(),SoundSource.PLAYERS,volume,1f);
        if(player.level() instanceof ServerLevel server)server.sendParticles(ParticleTypes.CRIT,
            attacker==null?player.getX():attacker.getX(),attacker==null?player.getY()+1:attacker.getY()+attacker.getBbHeight()*.65,
            attacker==null?player.getZ():attacker.getZ(),14,.25,.35,.25,.08);
    }

    private static int applyConfiguredParryEffects(LivingEntity attacker,DefenderTier tier){
        if(!DefenderConfig.ENABLE_PARRY_POTION_EFFECTS.get())return 0;int vulnerableDuration=0;
        for(String entry:DefenderConfig.PARRY_POTION_EFFECTS.get())try{String[] values=entry.split(",");
            if(values.length!=3)continue;Identifier id=Identifier.tryParse(values[0].trim());if(id==null)continue;
            var holder=ForgeRegistries.MOB_EFFECTS.getHolder(id);if(holder.isEmpty())continue;MobEffect effect=holder.get().value();
            int level=Math.max(1,Integer.parseInt(values[1].trim()));int configured=Math.max(1,Integer.parseInt(values[2].trim()));
            int duration=configured+(tier==DefenderTier.DIAMOND?DefenderConfig.DIAMOND_DEBUFF_BONUS_TICKS.get():0);
            attacker.addEffect(new MobEffectInstance(holder.get(),duration,level-1));
            if(effect==ModEffects.VULNERABLE.get())vulnerableDuration=duration;
        }catch(RuntimeException ignored){}return vulnerableDuration;}

    public static void onHurt(LivingHurtEvent event){
        DamageSource source=event.getSource();
        if(directMelee(source)&&source.getEntity() instanceof Player attacker)applyOffense(event,attacker);
        if(!(event.getEntity() instanceof Player player)||!isBlocking(player)||voidDamage(source))return;
        ItemStack stack=player.getOffhandItem(); if(!(stack.getItem() instanceof ItemDefender defender))return;
        boolean base=allowedDamage(source); int deflection="starve".equals(source.getMsgId())?0:ModEnchantments.level(ModEnchantments.DEFLECTION,stack);
        int fortification=ModEnchantments.level(ModEnchantments.FORTIFICATION,stack);
        if(!base&&deflection<=0)return;
        double reduction=deflection*(directMelee(source)?DefenderConfig.DEFLECTION_MELEE_REDUCTION:DefenderConfig.DEFLECTION_REDUCTION).get();
        if(base)reduction+=DefenderConfig.GUARDED_REDUCTION.get()+fortification*DefenderConfig.FORTIFICATION_REDUCTION.get();
        reduction=Math.min(DefenderConfig.MAX_REDUCTION.get(),reduction);
        event.setAmount((float)(event.getAmount()*(1-reduction)));
        damage(stack,player,DefenderConfig.GUARD_COST.get());
    }
    private static void applyOffense(LivingHurtEvent event,Player attacker){
        LivingEntity target=event.getEntity();long now=attacker.level().getGameTime();CompoundTag td=target.getPersistentData();
        if(attacker.getUUID().toString().equals(td.getStringOr(VULN_BY,""))&&now<=td.getLongOr(VULN_UNTIL,0))
            event.setAmount((float)(event.getAmount()*DefenderConfig.VULNERABILITY.get()));
        CompoundTag ad=attacker.getPersistentData();int reprisal=ad.getIntOr(REPRISAL,0);
        if(reprisal>0&&now<=ad.getLongOr(REPRISAL_UNTIL,0))event.setAmount(event.getAmount()+reprisal);
        if(reprisal>0){ad.remove(REPRISAL);ad.remove(REPRISAL_UNTIL);}
    }

    public static void onTick(TickEvent.PlayerTickEvent.Post event){Player player=event.player();
        CompoundTag data=player.getPersistentData();if(isBlocking(player)&&!data.getBooleanOr(BLOCKING,false))beginBlocking(player);
        if(!isBlocking(player)&&data.getBooleanOr(BLOCKING,false))endBlocking(player);updateMovement(player);updateFinesse(player);}
    /** Part of the attack itself, so it follows the attack cooldown and critical hits. */
    private static void updateFinesse(Player player){AttributeInstance damage=player.getAttribute(Attributes.ATTACK_DAMAGE);
        if(damage==null)return;ItemStack stack=player.getOffhandItem();
        double bonus=stack.getItem() instanceof ItemDefender
            ?ModEnchantments.level(ModEnchantments.FINESSE,stack)*DefenderConfig.FINESSE_DAMAGE.get():0;
        AttributeModifier old=damage.getModifier(FINESSE_ID);if((old==null?0:old.amount())==bonus)return;
        damage.removeModifier(FINESSE_ID);
        if(bonus!=0)damage.addTransientModifier(new AttributeModifier(FINESSE_ID,bonus,AttributeModifier.Operation.ADD_VALUE));}
    private static void updateMovement(Player player){ItemStack stack=player.getOffhandItem();
        if(!(stack.getItem() instanceof ItemDefender defender))return;
        int footwork=ModEnchantments.level(ModEnchantments.FOOTWORK,stack);
        double base=DefenderConfig.MOVE_PENALTY.get()-(defender.tier()==DefenderTier.WOOD?DefenderConfig.WOOD_MOVEMENT_BONUS.get():0);
        float multiplier=(float)Math.max(0,Math.min(1,1-Math.max(0,base-footwork*.10)));
        UseEffects current=stack.getOrDefault(DataComponents.USE_EFFECTS,UseEffects.DEFAULT);
        UseEffects desired=new UseEffects(false,true,multiplier);
        if(!desired.equals(current))stack.set(DataComponents.USE_EFFECTS,desired);}
    private static void damage(ItemStack stack,Player player,int amount){if(amount>0)stack.hurtAndBreak(amount,player,InteractionHand.OFF_HAND);}
    private static boolean allowedDamage(DamageSource source){if(voidDamage(source)||source.is(DamageTypeTags.IS_PROJECTILE))return false;
        if(DefenderConfig.BLOCK_ALL.get())return true;if(source.is(DamageTypeTags.BYPASSES_ARMOR)&&!DefenderConfig.BLOCK_ARMOR_BYPASSING.get())return false;
        if(directMelee(source))return DefenderConfig.BLOCK_MELEE.get();if(source.is(DamageTypeTags.IS_EXPLOSION))return DefenderConfig.BLOCK_EXPLOSIONS.get();
        if(source.is(DamageTypeTags.IS_FIRE))return DefenderConfig.BLOCK_FIRE.get();String type=source.getMsgId();
        if("fall".equals(type))return DefenderConfig.BLOCK_FALL.get();if("drown".equals(type))return DefenderConfig.BLOCK_DROWNING.get();
        if(type.toLowerCase().contains("magic")||"thorns".equals(type))return DefenderConfig.BLOCK_MAGIC.get();return DefenderConfig.BLOCK_ENVIRONMENTAL.get();}
    private static boolean voidDamage(DamageSource s){return "outOfWorld".equals(s.getMsgId())||"genericKill".equals(s.getMsgId());}
    private static boolean directMelee(DamageSource source){Entity attacker=source.getEntity();return attacker instanceof LivingEntity
        &&source.getDirectEntity()==attacker&&!source.is(DamageTypeTags.IS_PROJECTILE)&&!source.is(DamageTypeTags.IS_EXPLOSION);}
    private CombatEvents(){}
}
