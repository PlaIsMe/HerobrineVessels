package com.pla.herobrine_vessels.item;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.network.ClientboundEnderEyePillars;
import com.pla.herobrine_vessels.util.ShadowPillarFormation;
import com.pla.herobrine_vessels.entity.GodHandObsidianEntity;
import com.pla.herobrine_vessels.util.CapeCombat;

import com.pla.annoyinglib.entity.BlockProjectileEntity;
import com.pla.annoyinglib.task.DelayedTask;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public class HerobrineEnderEyeItem extends Item {
    private static final Set<LivingEntity> PILLAR_WINDUP = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<ServerPlayer> PREVIEW_COOLDOWN = Collections.newSetFromMap(new WeakHashMap<>());
    public static final int VANILLA_PILLAR_COOLDOWN_TICKS = 20 * 10;
    public static final int VANILLA_MACHINE_GUN_COOLDOWN_TICKS = 20 * 60;

    public HerobrineEnderEyeItem() {
        super((new Properties()).stacksTo(1).durability(300));
    }

    @Override
    public boolean isFoil(ItemStack pStack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag tooltipflag) {
        super.appendHoverText(itemstack, level, list, tooltipflag);
        list.add(Component.translatable("tooltip.herobrine_vessels.herobrine_ender_eye"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND || player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.pass(stack);
        if (level instanceof ServerLevel serverLevel) {
            startShadowObsidianMachineGun(serverLevel, player);
            VanillaWeaponAbilityUtil.swingMainHand(player);
            VanillaWeaponAbilityUtil.damageHeldItem(player, InteractionHand.MAIN_HAND, 10);
            player.getCooldowns().addCooldown(this, VANILLA_MACHINE_GUN_COOLDOWN_TICKS);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static boolean activateVanillaPressedSpecial(Player player) {
        return false;
    }

    public static boolean activateVanillaHeldSpecial(Player player) {
        if (player.level().isClientSide() || !(player.level() instanceof ServerLevel serverLevel)) return false;
        ItemStack stack = player.getOffhandItem();
        if (!(stack.getItem() instanceof HerobrineEnderEyeItem item) || player.getCooldowns().isOnCooldown(item)) return false;
        spawnAndShootDarkObPillars(serverLevel, player, 10);
        VanillaWeaponAbilityUtil.swingOffHand(player);
        VanillaWeaponAbilityUtil.damageHeldItem(player, InteractionHand.OFF_HAND, 5);
        player.getCooldowns().addCooldown(item, VANILLA_PILLAR_COOLDOWN_TICKS);
        return true;
    }

    public static void spawnAndShootDarkObPillars(ServerLevel level, LivingEntity shooter, int delayTicks) {
        if (!PILLAR_WINDUP.add(shooter)) return;
        boolean extend = shooter instanceof Player player && player.isShiftKeyDown();
        new DelayedTask(delayTicks) {
            @Override public void run() {
                PILLAR_WINDUP.remove(shooter);
                if (!shooter.isAlive() || shooter.isRemoved() || shooter.level() != level) return;
                launchPillars(level, shooter, extend);
            }
        };
    }

    private static void launchPillars(ServerLevel level, LivingEntity shooter, boolean extend) {
        Vec3 eye = shooter.getEyePosition();
        Vec3 look = shooter.getLookAngle();
        if (extend) {
            Vec3 end = eye.add(look.scale(24));
            Vec3 aim = level.getEntitiesOfClass(LivingEntity.class, shooter.getBoundingBox().expandTowards(look.scale(24)).inflate(1),
                            enemy -> CapeCombat.canHit(shooter, enemy) && shooter.hasLineOfSight(enemy)
                                    && enemy.getBoundingBox().inflate(.65).clip(eye, end).isPresent())
                    .stream().min(Comparator.comparingDouble(shooter::distanceToSqr))
                    .map(enemy -> enemy.getBoundingBox().getCenter()).orElse(end);
            for (ShadowPillarFormation slot : ShadowPillarFormation.values()) {
                GodHandObsidianEntity.thrustFrom(level, shooter, slot.position(shooter, 1.0F), aim, 1);
            }
            return;
        }

        Vec3 aim = eye.add(look.scale(16));
        BlockState block = HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_SHORT_PILLAR.get().defaultBlockState();
        for (ShadowPillarFormation slot : ShadowPillarFormation.values()) {
            Vec3 origin = slot.position(shooter, 1.0F);
            BlockProjectileEntity pillar = new BlockProjectileEntity(level, shooter, block);
            pillar.setOwnerUUID(shooter.getUUID());
            pillar.setPos(origin);
            pillar.setDeltaMovement(aim.subtract(origin).normalize().scale(2.0));
            level.addFreshEntity(pillar);
        }
    }

    private static boolean previewCoolingDown(ServerPlayer player) {
        return player.getCooldowns().isOnCooldown(HerobrineVesselsModItems.HEROBRINE_ENDER_EYE.get())
                && !PILLAR_WINDUP.contains(player);
    }

    @SubscribeEvent
    public static void syncPillarPreview(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        boolean cooldown = previewCoolingDown(player);
        boolean changed = cooldown ? PREVIEW_COOLDOWN.add(player) : PREVIEW_COOLDOWN.remove(player);
        if (changed) {
            HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                    new ClientboundEnderEyePillars(player.getId(), cooldown));
        }
    }

    @SubscribeEvent
    public static void syncPillarPreviewToTracker(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer player
                && previewCoolingDown(player)) {
            HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> viewer),
                    new ClientboundEnderEyePillars(player.getId(), true));
        }
    }

    @SubscribeEvent
    public static void syncPillarPreviewAfterTravel(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player),
                    new ClientboundEnderEyePillars(player.getId(), previewCoolingDown(player)));
        }
    }

    public static void startShadowObsidianMachineGun(ServerLevel level, Player player) {
        final int[] remaining = {20};
        fireChainTick(level, player, remaining);
    }

    private static void fireChainTick(ServerLevel level, Player player, int[] remaining) {
        if (remaining[0] <= 0 || !player.isAlive()) return;

        BlockState block = Objects.requireNonNull(HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_BLOCK.get()).defaultBlockState();
        player.setDeltaMovement(Vec3.ZERO);
        shootChain(player, block, 2.5F, 5);

        remaining[0]--;
        new DelayedTask(1) { @Override public void run() { fireChainTick(level, player, remaining); } };
    }

    private static void shootChain(LivingEntity shooter, BlockState block, float velocity, int length) {
        Level level = shooter.level();
        if (level.isClientSide) return;

        double eyeY = shooter.getEyeY();
        Vec3 look = shooter.getLookAngle().normalize();
        Random rand = new Random();

        for (int i = 0; i < length; i++) {
            BlockProjectileEntity proj = new BlockProjectileEntity(level, shooter, block);

            Vec3 forward = look.scale(i * 1.0);

            double sideX = (rand.nextDouble() - 0.5) * 2.0;
            double sideY = (rand.nextDouble() - 0.5) * 2.0;
            double sideZ = (rand.nextDouble() - 0.5) * 2.0;

            proj.setPos(
                    shooter.getX() + forward.x + sideX,
                    eyeY + forward.y + sideY,
                    shooter.getZ() + forward.z + sideZ
            );
            if (shooter instanceof Player player) proj.setOwnerUUID(player.getUUID());
            proj.setDeltaMovement(look.scale(velocity));

            level.addFreshEntity(proj);
        }
    }
}
