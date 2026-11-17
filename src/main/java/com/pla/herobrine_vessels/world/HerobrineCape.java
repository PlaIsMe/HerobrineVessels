package com.pla.herobrine_vessels.world;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.GodHandObsidianEntity;
import com.pla.herobrine_vessels.entity.BlackHoleEntity;
import com.pla.herobrine_vessels.entity.VesselColossusEntity;
import com.pla.herobrine_vessels.entity.VesselSpikeEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.item.HerobrineCapeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class HerobrineCape {
    public static final int RIGHT_DOWN=0, RIGHT_UP=1, SPECIAL_DOWN=2, SPECIAL_UP=3, HEARTBEAT=4, CANCEL=5, FLAP=6, FALL=7;
    private static final String FLIGHT = "HerobrineCapeGrantedFlight";
    private static final Map<UUID, Input> INPUTS = new HashMap<>();
    private static final class Input {
        long right=-1, special=-1, heartbeat;
        boolean thrusting, specialFired;
        GodHandObsidianEntity pillar;
        long nextFlap, liftUntil, flightHeartbeat, nextFlightWear;
        boolean jumpHeld;
    }
    private HerobrineCape() {}
    public static boolean usable(LivingEntity player) {
        ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
        return stack.getItem() instanceof HerobrineCapeItem && stack.getDamageValue() < stack.getMaxDamage()-1;
    }
    private static boolean canCast(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator() && usable(player) && player.getMainHandItem().isEmpty();
    }
    private static long time(ServerPlayer p) { return p.server.overworld().getGameTime(); }
    public static void input(ServerPlayer player, int action) {
        if (action == HEARTBEAT && player.isAlive() && !player.isSpectator() && usable(player)) {
            Input state = INPUTS.get(player.getUUID());
            if (state != null) state.heartbeat = time(player);
            return;
        }
        if (action == FLAP || action == FALL) {
            if (!player.isAlive() || player.isSpectator() || player.isCreative() || !usable(player)) return;
            Input state = INPUTS.computeIfAbsent(player.getUUID(), id -> new Input());
            long now = time(player); state.heartbeat = now;
            if (action == FALL) { state.jumpHeld = false; stopLift(player, state); return; }
            state.flightHeartbeat = now;
            if (state.jumpHeld) return;
            state.jumpHeld = true;
            if (now < state.nextFlap) return;
            state.nextFlap = now + 4; state.liftUntil = now + 3;
            player.setDeltaMovement(player.getDeltaMovement().x, .68, player.getDeltaMovement().z);
            player.fallDistance = 0;
            if (now >= state.nextFlightWear) { wear(player, 1); state.nextFlightWear = now + 20; }
            return;
        }
        if (action == CANCEL || !canCast(player)) { cancel(player); return; }
        if (action < 0 || action > HEARTBEAT) return;
        Input state = INPUTS.computeIfAbsent(player.getUUID(), id -> new Input());
        long now = time(player); state.heartbeat = now;
        switch (action) {
            case RIGHT_DOWN -> { if (state.right < 0) state.right = now; }
            case RIGHT_UP -> {
                if (state.right >= 0 && now-state.right < 8 && !state.thrusting) spike(player);
                state.right = -1; dismissPillars(state);
            }
            case SPECIAL_DOWN -> { if (state.special < 0) { state.special = now; state.specialFired=false; } }
            case SPECIAL_UP -> {
                if (state.special >= 0 && !state.specialFired) {
                    // A release packet can arrive on the threshold tick before the player tick fires it.
                    if (now-state.special >= 10) blackHole(player); else stomp(player);
                }
                state.special = -1;
            }
            default -> { }
        }
    }
    private static boolean pay(ServerPlayer player, String skill, int cost, int cooldown) {
        if (!canCast(player)) return false;
        long now = time(player);
        String key = "HerobrineCapeCooldown_" + skill;
        if (player.getPersistentData().getLong(key) > now) return false;
        ItemStack cape = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!player.isCreative() && cape.getMaxDamage()-1-cape.getDamageValue() < cost) return false;
        wear(player, cost);
        player.getPersistentData().putLong(key, now+cooldown);
        return true;
    }
    private static void wear(ServerPlayer player, int cost) {
        if (player.isCreative()) return;
        ItemStack cape = player.getItemBySlot(EquipmentSlot.CHEST);
        // ItemStack.hurt honours Unbreaking; retain the spent relic for Mending.
        cape.hurt(cost, player.getRandom(), player);
        cape.setDamageValue(Math.min(cape.getDamageValue(), cape.getMaxDamage()-1));
        player.getInventory().setChanged();
    }
    private static Vec3 ground(ServerPlayer player) {
        var level=player.serverLevel();
        Vec3 eye=player.getEyePosition(), end=eye.add(player.getLookAngle().scale(32));
        var hit=level.clip(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
        Vec3 aim=hit.getType()==HitResult.Type.BLOCK ? hit.getLocation().add(0,.05,0) : eye.add(player.getLookAngle().scale(24));
        var floor=level.clip(new ClipContext(aim.add(0,2,0),aim.add(0,-40,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
        if (floor.getType()!=HitResult.Type.BLOCK) return null;
        Vec3 at=floor.getLocation().add(0,.02,0); BlockPos pos=BlockPos.containing(at);
        return level.hasChunkAt(pos) && level.getWorldBorder().isWithinBounds(pos) && !level.isOutsideBuildHeight(pos) ? at : null;
    }
    private static void spike(ServerPlayer player) {
        Vec3 at=ground(player); if(at==null) return;
        if(!pay(player,"spike",6,40)) return;
        int pattern=player.getRandom().nextBoolean()?1:2;
        Vec3 forward=player.getLookAngle().multiply(1,0,1).normalize();
        boolean spawned = false;
        for(int i=0;i<(pattern==1?5:1);i++) {
            Vec3 pos=at.add(forward.scale(pattern==1?(i-2)*2:0));
            var level=player.serverLevel();
            var floor=level.clip(new ClipContext(pos.add(0,3,0),pos.add(0,-5,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
            if(floor.getType()!=HitResult.Type.BLOCK || !level.hasChunkAt(floor.getBlockPos())) continue;
            VesselSpikeEntity spike=HerobrineVesselsModEntities.VESSEL_SPIKE.get().create(level);
            if(spike!=null) { spike.begin(player,floor.getLocation(),pattern,i*2,player.getYRot()); spawned |= level.addFreshEntity(spike); }
        }
        if (spawned) player.swing(InteractionHand.MAIN_HAND, true);
    }
    private static void stomp(ServerPlayer player) {
        Vec3 at=ground(player); if(at==null) return;
        if(!pay(player,"stomp",16,160)) return;
        VesselColossusEntity giant=HerobrineVesselsModEntities.VESSEL_COLOSSUS.get().create(player.serverLevel());
        if(giant!=null) {
            giant.begin(player,at);
            if (player.serverLevel().addFreshEntity(giant)) player.swing(InteractionHand.MAIN_HAND, true);
        }
    }
    private static void blackHole(ServerPlayer player) {
        if(!pay(player,"black_hole",20,200)) return;
        Vec3 at=player.getEyePosition().add(player.getLookAngle().scale(2));
        BlackHoleEntity hole=new BlackHoleEntity(player.level(),player,at);
        hole.setGodFalling(); hole.setSizeMultiplier(2.5F); hole.setDamageMultiplier(2); hole.setLifetime(180);
        if (player.serverLevel().addFreshEntity(hole)) player.swing(InteractionHand.MAIN_HAND, true);
    }
    private static GodHandObsidianEntity pillar(ServerPlayer player) {
        GodHandObsidianEntity pillar = HerobrineVesselsModEntities.GOD_HAND_OBSIDIAN.get().create(player.serverLevel());
        if (pillar == null) return null;
        pillar.beginCape(player);
        return player.serverLevel().addFreshEntity(pillar) ? pillar : null;
    }
    private static void dismissPillars(Input state) {
        if (state.pillar != null) state.pillar.discard();
        state.pillar = null;
        state.thrusting = false;
    }
    public static void cancel(ServerPlayer player) {
        Input state=INPUTS.remove(player.getUUID()); if(state!=null) { dismissPillars(state); stopLift(player, state); }
    }
    private static void stopLift(ServerPlayer player, Input state) {
        state.jumpHeld = false; state.liftUntil = 0;
        if (player.isCreative() || player.isSpectator()) return;
        Vec3 movement = player.getDeltaMovement();
        player.setDeltaMovement(movement.x, Math.min(movement.y, -.08), movement.z); player.hurtMarked = true;
    }
    // Old saved cape swords/axes expire instead of joining the new pillar channel.
    public static boolean maintainingPair(ServerPlayer player) { return false; }

    public static boolean maintainingPillars(ServerPlayer player) {
        Input state=INPUTS.get(player.getUUID());
        return state!=null && state.thrusting && state.right>=0 && time(player)-state.heartbeat<=30 && canCast(player);
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        boolean equipped=player.isAlive() && !player.isSpectator() && usable(player);
        // Migrate old cape-granted creative flight; new flight sustains upward movement while Jump is held.
        if(player.getPersistentData().getBoolean(FLIGHT)) revokeFlight(player);
        Input state=INPUTS.get(player.getUUID()); if(state==null) return;
        long now=time(player);
        if(!equipped || now-state.heartbeat>30) { cancel(player); return; }
        if (state.jumpHeld) {
            if (player.isCreative() || now-state.flightHeartbeat>20) stopLift(player, state);
            else {
                Vec3 motion = player.getDeltaMovement();
                player.setDeltaMovement(motion.x, now < state.liftUntil ? .68 : .38, motion.z);
                // Player horizontal travel is client-simulated. Sending the server's stale X/Z
                // velocity every tick overwrites WASD steering on the client.
                player.fallDistance = 0;
                if (now >= state.nextFlightWear) { wear(player, 1); state.nextFlightWear = now + 20; }
            }
        }
        if (!canCast(player)) { dismissPillars(state); state.right=state.special=-1; return; }
        if(state.right>=0 && !state.thrusting && now-state.right>=8) {
            if(pay(player,"pillars",8,20)) {
                state.thrusting=true;
                state.pillar=pillar(player);
                if (state.pillar != null) player.swing(InteractionHand.MAIN_HAND, true);
                else { state.thrusting=false; state.right=-1; }
            } else state.right=-1;
        }
        if(state.thrusting && player.tickCount%20==0) {
            if(!pay(player,"sustain",1,0)) { cancel(player); return; }
        }
        if(state.special>=0 && !state.specialFired && now-state.special>=10) { state.specialFired=true; blackHole(player); }
    }
    private static void revokeFlight(ServerPlayer player) {
        player.getPersistentData().remove(FLIGHT);
        if(player.isCreative() || player.isSpectator()) return;
        boolean airborne=player.getAbilities().flying;
        player.getAbilities().mayfly=false; player.getAbilities().flying=false; player.onUpdateAbilities();
        if(airborne && player.isAlive()) player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,200,0,false,false));
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if(e.getEntity() instanceof ServerPlayer p) { cancel(p); revokeFlight(p); }
    }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if(e.getEntity() instanceof ServerPlayer p) cancel(p);
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e) { INPUTS.clear(); }
}
