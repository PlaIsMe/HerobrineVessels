package com.pla.herobrine_vessels.item;

import net.minecraft.world.entity.EquipmentSlotGroup;

import net.minecraft.world.item.component.ItemAttributeModifiers;

import net.minecraft.world.item.Item;

import com.pla.annoyinglib.util.ItemStackData;

import com.pla.annoyinglib.util.ResettableWeaponCooldown;
import net.minecraft.server.level.ServerPlayer;

import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.entity.EnderAegisProjectile;
import com.pla.herobrine_vessels.event.ShieldRendererEvent;
import com.pla.annoyinglib.init.AnnoyingLibModSounds;
import com.pla.herobrine_vessels.network.ClientboundEnderAegisSparkFx;
import com.pla.annoyinglib.rig.RigCombatProfileProvider;
import com.pla.annoyinglib.rig.RigCombatStyle;
import com.pla.herobrine_vessels.util.HerobrineUtil;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.function.Consumer;

public class EnderAegisItem extends ShieldItem implements RigCombatProfileProvider, ResettableWeaponCooldown {
    @Override public void resetWeaponCooldown(ServerPlayer player,ItemStack stack) {
        player.getPersistentData().remove(SPECIAL_COOLDOWN_TAG);
        if(isSecondForm(stack)) {
            setSecondForm(stack,false);
            ItemStackData.update(stack, data -> data.remove(SECOND_FORM_UNTIL_TAG));
            ItemStackData.update(stack, data -> data.putFloat(CHARGE_TAG,0));
        }
    }

    private static final double ATTACK_DAMAGE_MODIFIER = 7.0D;
    private static final double ATTACK_SPEED_MODIFIER = -2.8D;
    public static final String SECOND_FORM_TAG = "SecondForm";
    public static final String AWAKEN_SOUND_PLAYED_TAG = "PlaySound";
    private static final String SECOND_FORM_UNTIL_TAG = "SecondFormUntil";
    private static final String CHARGE_TAG = "EnderAegisCharge";
    private static final String SPECIAL_COOLDOWN_TAG = "AVEnderAegisSpecialCooldown";
    private static final float MAX_CHARGE = 100.0F;
    private static final int SECOND_FORM_DURATION_TICKS = 20 * 60;
    private static final int SPECIAL_COOLDOWN_TICKS = 20;
    public EnderAegisItem() {
        super(new Properties().stacksTo(1).durability(1561).fireResistant().attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, ATTACK_DAMAGE_MODIFIER,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, ATTACK_SPEED_MODIFIER,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build()));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return ShieldRendererEvent.instance;
            }
        });
    }

    public static boolean isSecondForm(ItemStack stack) {
        return ItemStackData.hasData(stack) && ItemStackData.read(stack).getBoolean(SECOND_FORM_TAG);
    }

    public static void setSecondForm(ItemStack stack,boolean secondForm) {
        if (secondForm) {
            ItemStackData.update(stack, data -> data.putBoolean(SECOND_FORM_TAG,true));
        } else if (ItemStackData.hasData(stack)) {
            ItemStackData.update(stack, data -> data.remove(SECOND_FORM_TAG));
            ItemStackData.update(stack, data -> data.remove(AWAKEN_SOUND_PLAYED_TAG));
        }
    }

    public static float getCharge(ItemStack stack) {
        return Mth.clamp(ItemStackData.read(stack).getFloat(CHARGE_TAG), 0.0F, MAX_CHARGE);
    }

    public static void addBlockedCharge(ItemStack stack, Player player, float blockedDamage) {
        if (!VanillaWeaponAbilityUtil.abilitiesEnabled() || blockedDamage <= 0.0F || isSecondForm(stack)) return;
        float charge = Mth.clamp(getCharge(stack) + blockedDamage, 0.0F, MAX_CHARGE);
        ItemStackData.update(stack, data -> data.putFloat(CHARGE_TAG, charge));
        if (charge >= MAX_CHARGE) {
            setSecondForm(stack, true);
            ItemStackData.update(stack, data -> data.putLong(SECOND_FORM_UNTIL_TAG, player.level().getGameTime() + SECOND_FORM_DURATION_TICKS));
            player.getCooldowns().addCooldown(stack.getItem(), SECOND_FORM_DURATION_TICKS);
        }
    }

    public static boolean activateVanillaSpecial(Player player) {
        return false;
    }

    public static void shieldShoot(Level level, Entity entity) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        Vec3 eye = entity.getEyePosition(1.0F);
        Vec3 look = entity.getLookAngle();

        if (entity instanceof Mob mob) {
            LivingEntity target = mob.getTarget();
            if (target != null) {
                look = target.getEyePosition(1.0F).subtract(eye);
            }
        } else if (entity instanceof Player) {
            look = new Vec3(look.x, 0.0D, look.z);
        }

        if (look.lengthSqr() < 1.0E-6D) {
            float yawRad = (float) Math.toRadians(entity.getYRot());
            look = new Vec3(-Mth.sin(yawRad), 0.0D, Mth.cos(yawRad));
        }
        Vec3 forward = look.normalize();

        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = forward.cross(up).normalize();

        double spawnForward = 0.0D;
        double spread = 0.05D;
        float velocity = 1.2F;
        float inaccuracy = 0.0F;

        Vec3[] offsets = new Vec3[] {
                Vec3.ZERO,
                up,
                up.scale(-1.0D),
                right.scale(-1.0D),
                right
        };

        for (Vec3 off : offsets) {
            Vec3 spawnPos = eye.add(forward.scale(spawnForward)).add(off.scale(0.15D));
            Vec3 dir = forward.add(off.scale(spread)).normalize();

            EnderAegisProjectile proj = new EnderAegisProjectile(
                    HerobrineVesselsModEntities.ENDER_AEGIS_PROJECTILE.get(), level
            );
            proj.setOwner(entity);
            proj.setBaseDamage(15.0F);
            proj.setKnockback(5);
            proj.setSilent(true);
            proj.setPierceLevel((byte) 5);

            proj.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            proj.shoot(dir.x, dir.y, dir.z, velocity, inaccuracy);

            serverLevel.addFreshEntity(proj);
        }

        Vec3 sparkFrom = eye.add(0.0D, -1.0D, 0.0D);
        Vec3 sparkTo = eye.add(forward.scale(1.2D)).add(0.0D, -1.0D, 0.0D);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, new ClientboundEnderAegisSparkFx(sparkFrom, sparkTo));

        level.playSound(null, entity.blockPosition(), AnnoyingLibModSounds.ENDER_SHOT.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    private void secondFormNbtTag(@NotNull ItemStack itemstack, @NotNull Level level, @NotNull Entity entity) {
    }

    public void inventoryTick(@NotNull ItemStack itemstack,@NotNull Level level,@NotNull Entity entity,int i,boolean flag) {
        super.inventoryTick(itemstack,level,entity,i,flag);
        if (VanillaWeaponAbilityUtil.abilitiesEnabled() && !level.isClientSide() && entity instanceof Player player && !isSecondForm(itemstack) && getCharge(itemstack) >= MAX_CHARGE) {
            setSecondForm(itemstack, true);
            ItemStackData.update(itemstack, data -> data.putLong(SECOND_FORM_UNTIL_TAG, level.getGameTime() + SECOND_FORM_DURATION_TICKS));
            player.getCooldowns().addCooldown(itemstack.getItem(), SECOND_FORM_DURATION_TICKS);
        }
        if (VanillaWeaponAbilityUtil.abilitiesEnabled() && !level.isClientSide() && isSecondForm(itemstack)) {
            CompoundTag tag = ItemStackData.read(itemstack);
            long remaining = tag != null && tag.contains(SECOND_FORM_UNTIL_TAG)
                    ? tag.getLong(SECOND_FORM_UNTIL_TAG) - level.getGameTime()
                    : 0L;
            if (remaining <= 0L) {
                setSecondForm(itemstack, false);
                ItemStackData.update(itemstack, data -> data.remove(SECOND_FORM_UNTIL_TAG));
                ItemStackData.update(itemstack, data -> data.putFloat(CHARGE_TAG, 0.0F));
            } else if (entity instanceof Player player && player.getCooldowns().getCooldownPercent(itemstack.getItem(), 0.0F) <= 0.0F) {
                player.getCooldowns().addCooldown(itemstack.getItem(), (int)Math.min(Integer.MAX_VALUE, remaining));
            }
        }
        if (VanillaWeaponAbilityUtil.abilitiesEnabled() && flag && isSecondForm(itemstack)) HerobrineUtil.spawnEliteEffect(level, entity.getX(), entity.getY(), entity.getZ(), entity);
    }

    public void appendHoverText(@NotNull ItemStack itemstack, Item.TooltipContext level, @NotNull List<Component> list, @NotNull TooltipFlag tooltipflag) {
        super.appendHoverText(itemstack, level, list, tooltipflag);
        list.add(Component.translatable("tooltip.herobrine_vessels.ender_aegis"));
    }

    @Override
    public RigCombatStyle getRigCombatStyle(ItemStack stack) {
        return RigCombatStyle.AEGIS_HEROBRINE;
    }
}
