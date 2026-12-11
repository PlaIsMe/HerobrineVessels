package com.pla.herobrine_vessels.item;

import net.minecraft.world.item.Item;

import com.pla.annoyinglib.item.LegacySwordItem;

import com.pla.annoyinglib.item.LegacyTier;

import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;

import com.pla.herobrine_vessels.entity.VoidSlashEntity;
import com.pla.annoyinglib.rig.RigCombatProfileProvider;
import com.pla.annoyinglib.rig.RigCombatStyle;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class EnderGlaiveItem extends LegacySwordItem implements RigCombatProfileProvider {
    private static final double DEFAULT_SPEED = 0.50D;
    private static final int VANILLA_ABILITY_COOLDOWN_TICKS = 20 * 30;
    public static final float DEFAULT_DAMAGE = 10.0F;

    private static final Tier TIER = new LegacyTier() {
        @Override public int getUses() { return 1561; }
        @Override public float getSpeed() { return 4.0F; }
        @Override public float getAttackDamageBonus() { return 5.0F; }
        @Override public int getLevel() { return 1; }
        @Override public int getEnchantmentValue() { return 2; }
        @Override public @NotNull Ingredient getRepairIngredient() { return Ingredient.of(HerobrineVesselsModItems.ELITE_OBSIDIAN.get()); }
    };

    public EnderGlaiveItem() {
        super(TIER, 3, -2.5F, new Properties().fireResistant());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!VanillaWeaponAbilityUtil.abilitiesEnabled() || hand != InteractionHand.MAIN_HAND || player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            spawnVoidSlash(serverLevel, player, DEFAULT_DAMAGE);
            VanillaWeaponAbilityUtil.swingMainHand(player, VanillaWeaponAbilityUtil.BETTER_COMBAT_TWO_HANDED_SLASH_HORIZONTAL_LEFT);
            player.getCooldowns().addCooldown(this, VANILLA_ABILITY_COOLDOWN_TICKS);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public void inventoryTick(@NotNull ItemStack itemstack, @NotNull Level level, @NotNull Entity entity, int i, boolean flag) {
        super.inventoryTick(itemstack, level, entity, i, flag);
    }

    public static void spawnVoidSlash(ServerLevel level, LivingEntity owner) {
        spawnVoidSlash(level, owner, DEFAULT_DAMAGE);
    }

    public static void spawnVoidSlash(ServerLevel level, LivingEntity owner, float damage) {
        VoidSlashEntity slice = HerobrineVesselsModEntities.VOID_SLASH.get().create(level);
        if (slice == null) return;
        // Capture pitch and yaw at release. Later target movement never steers the slash.
        Vec3 velocity = owner.getLookAngle().normalize().scale(DEFAULT_SPEED);
        Vec3 spawnPosition = owner.getEyePosition().add(0, -0.25, 0);
        slice.setOwner(owner);
        slice.captureWeaponEnchantments(owner.getMainHandItem());
        slice.setDamage(damage);
        slice.setPos(spawnPosition);
        slice.setDeltaMovement(velocity);
        setInitialRotation(slice, velocity);
        level.addFreshEntity(slice);
    }

    /** Kept for existing AnnoyingLib ability hooks and optional addons. */
    public static void spawnVacuumSlice(ServerLevel level, LivingEntity owner) {
        spawnVoidSlash(level, owner);
    }

    public static void spawnVacuumSlice(ServerLevel level, LivingEntity owner, float damage) {
        spawnVoidSlash(level, owner, damage);
    }

    public static void spawnVacuumSlice(ServerLevel level, LivingEntity owner, double speed, double downwardAngleDegrees, float damage) {
        spawnVoidSlash(level, owner, damage);
    }

    private static void setInitialRotation(VoidSlashEntity slice, Vec3 velocity) {
        double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        slice.setYRot((float)(Mth.atan2(-velocity.x, velocity.z) * Mth.RAD_TO_DEG));
        slice.setXRot((float)(Mth.atan2(-velocity.y, horizontalSpeed) * Mth.RAD_TO_DEG));
        slice.yRotO = slice.getYRot();
        slice.xRotO = slice.getXRot();
    }

    public static void spawnVacumSlise(ServerLevel level, LivingEntity owner) {
        spawnVoidSlash(level, owner);
    }

    public static void spawnVacumSlise(ServerLevel level, LivingEntity owner, float damage) {
        spawnVoidSlash(level, owner, damage);
    }

    @Override
    public void appendHoverText(ItemStack itemstack, Item.TooltipContext level, List<Component> list, TooltipFlag tooltipflag) {
        super.appendHoverText(itemstack, level, list, tooltipflag);
        list.add(Component.translatable("tooltip.herobrine_vessels.ender_glaive"));
    }

    @Override
    public RigCombatStyle getRigCombatStyle(ItemStack stack) {
        return RigCombatStyle.GLAIVE_HEROBRINE;
    }
}
