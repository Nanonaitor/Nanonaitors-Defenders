package com.vnano.defenders.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.vnano.defenders.enchantment.ModEnchantments;
import com.vnano.defenders.compat.CompatEffects;
import com.vnano.defenders.compat.CompatManager;
import com.vnano.defenders.config.DefenderConfig;
import com.vnano.defenders.event.DefenderCombatHandler;
import java.util.List;
import java.util.UUID;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class ItemDefender extends Item {
    private static final DecimalFormat VALUE_FORMAT = new DecimalFormat("0.##",
        DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final UUID ATTACK_BONUS_UUID = UUID.fromString("3a9472fd-19f1-48be-a2b0-746796e68f51");
    private static final UUID ATTACK_SPEED_BONUS_UUID = UUID.fromString("bf923046-29e0-4a1b-9c48-40d41d52ff25");
    private final DefenderTier tier;

    public ItemDefender(DefenderTier tier) {
        this.tier = tier;
        setRegistryName("defender_" + tier.id);
        setUnlocalizedName("defenders.defender_" + tier.id);
        setMaxStackSize(1);
        setMaxDamage(tier.durability);
        setCreativeTab(com.vnano.defenders.DefendersMod.CREATIVE_TAB);
        addPropertyOverride(new ResourceLocation("blocking"), (stack, world, entity) ->
            entity != null && entity.isHandActive() && entity.getActiveItemStack() == stack ? 1.0F : 0.0F);
    }

    public DefenderTier getTier() {
        return tier;
    }

    /** Losing durability must not lower the guard. By default any change to the item does. */
    @Override
    public boolean canContinueUsing(ItemStack oldStack, ItemStack newStack) {
        return oldStack.getItem() == newStack.getItem();
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab) && CompatManager.isTierAvailable(tier)) items.add(new ItemStack(this));
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.BLOCK;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (hand != EnumHand.OFF_HAND) return new ActionResult<>(EnumActionResult.FAIL, stack);
        DefenderCombatHandler.beginBlocking(player);
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityLivingBase entity, int timeLeft) {
        if (entity instanceof EntityPlayer) DefenderCombatHandler.endBlocking((EntityPlayer) entity);
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        Multimap<String, AttributeModifier> modifiers = super.getItemAttributeModifiers(slot);
        if (slot == EntityEquipmentSlot.OFFHAND) {
            modifiers.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                new AttributeModifier(ATTACK_BONUS_UUID, "Defender melee bonus", DefenderConfig.getOffhandDamage(tier), 0));
            modifiers.put(SharedMonsterAttributes.ATTACK_SPEED.getName(),
                new AttributeModifier(ATTACK_SPEED_BONUS_UUID, "Defender attack speed bonus",
                    DefenderConfig.getOffhandAttackSpeed(tier), 0));
        } else if (slot == EntityEquipmentSlot.MAINHAND) {
            modifiers.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", DefenderConfig.getMainHandDamage(tier) - 1.0D, 0));
            modifiers.put(SharedMonsterAttributes.ATTACK_SPEED.getName(),
                new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", DefenderConfig.mainHandAttackSpeed - 4.0D, 0));
        }
        return modifiers;
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        Multimap<String, AttributeModifier> modifiers = HashMultimap.create(super.getAttributeModifiers(slot, stack));
        if (slot == EntityEquipmentSlot.OFFHAND) {
            String attackDamage = SharedMonsterAttributes.ATTACK_DAMAGE.getName();
            modifiers.get(attackDamage).removeIf(modifier -> ATTACK_BONUS_UUID.equals(modifier.getID()));
            int finesse = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.FINESSE, stack);
            double total = DefenderConfig.getOffhandDamage(tier) + finesse * DefenderConfig.finesseDamagePerLevel;
            modifiers.put(attackDamage,
                new AttributeModifier(ATTACK_BONUS_UUID, "Defender melee bonus", total, 0));
        }
        return modifiers;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (DefenderConfig.mainHandHitDurabilityCost > 0) {
            stack.damageItem(DefenderConfig.mainHandHitDurabilityCost, attacker);
        }
        CompatEffects.applyMainHandHit(tier, target, attacker);
        return true;
    }

    @Override
    public int getItemEnchantability(ItemStack stack) {
        return tier.enchantability;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment == Enchantments.UNBREAKING
            || enchantment == Enchantments.MENDING
            || enchantment == Enchantments.SHARPNESS
            || enchantment == Enchantments.SMITE
            || enchantment == Enchantments.BANE_OF_ARTHROPODS
            || enchantment == Enchantments.KNOCKBACK
            || enchantment == Enchantments.FIRE_ASPECT
            || enchantment == Enchantments.LOOTING
            || enchantment == Enchantments.SWEEPING
            || enchantment == ModEnchantments.FOOTWORK
            || enchantment == ModEnchantments.FORTIFICATION
            || enchantment == ModEnchantments.REPRISAL
            || enchantment == ModEnchantments.FINESSE
            || enchantment == ModEnchantments.REFLEXES
            || enchantment == ModEnchantments.DEFLECTION
            || enchantment == ModEnchantments.SIXTH_SENSE
            || DefenderConfig.isExtraEnchantment(enchantment);
    }

    /**
     * Defender durability is always spent through ItemStack#damageItem. That
     * vanilla path applies Unbreaking before damage is committed, while the
     * vanilla XP pickup handler repairs any damaged stack carrying Mending.
     * Keep enchanted-book/anvil application enabled so both durability
     * enchantments work even though Defenders are custom Item instances.
     */
    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return true;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return CompatManager.matchesIngredient(tier.repairIngredient, repair) || super.getIsRepairable(toRepair, repair);
    }

    @Override
    public boolean isShield(ItemStack stack, @Nullable EntityLivingBase entity) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GOLD + I18n.format("tooltip.defenders.use"));
        if (!GuiScreen.isShiftKeyDown()) {
            tooltip.add(TextFormatting.DARK_GRAY + I18n.format("tooltip.defenders.details",
                TextFormatting.AQUA + "SHIFT" + TextFormatting.DARK_GRAY));
            return;
        }
        tooltip.add(TextFormatting.GRAY + I18n.format("tooltip.defenders.guard",
            seconds(DefenderConfig.parryWindowTicks), value(DefenderConfig.guardedReduction * 100.0D)));
        if (!DefenderConfig.blockAllDamage && !DefenderConfig.blockProjectiles) {
            tooltip.add(TextFormatting.RED + I18n.format("tooltip.defenders.no_ranged"));
        }
        if (tier == DefenderTier.LIVING && DefenderConfig.showEvolutionProgress && stack.hasTagCompound()) {
            tooltip.add(TextFormatting.GRAY + I18n.format("tooltip.defenders.evolution",
                stack.getTagCompound().getInteger("srpkills")));
        }
    }

    private static String seconds(int ticks) {
        return value(ticks / 20.0D);
    }

    private static String value(double number) {
        synchronized (VALUE_FORMAT) {
            return VALUE_FORMAT.format(number);
        }
    }

}
