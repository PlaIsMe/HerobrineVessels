package com.pla.herobrine_vessels.client;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.neoforge.network.PacketDistributor;

import com.pla.annoyinglib.init.AnnoyingLibModKeyMappings;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.network.ServerboundCapeInput;
import com.pla.herobrine_vessels.world.HerobrineCape;
import com.pla.herobrine_vessels.util.CapeFlightMovement;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid=HerobrineVessels.MOD_ID, value=Dist.CLIENT)
public final class CapeInput {
    private static boolean right, special, jump;
    private static int boostTicks, nextBoostTick;
    private static boolean active() {
        Minecraft mc=Minecraft.getInstance();
        return mc.player!=null && mc.screen==null && mc.player.isAlive() && !mc.player.isSpectator()
                && HerobrineCape.usable(mc.player) && mc.player.getMainHandItem().isEmpty();
    }
    private static void send(int action) { PacketDistributor.sendToServer(new ServerboundCapeInput(action)); }
    @SubscribeEvent public static void interact(InputEvent.InteractionKeyMappingTriggered event) {
        if(active() && event.isUseItem()) { event.setCanceled(true); event.setSwingHand(false); }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {

        Minecraft mc=Minecraft.getInstance();
        boolean flight = mc.player != null && mc.screen == null && mc.player.isAlive()
                && !mc.player.isCreative() && !mc.player.isSpectator() && HerobrineCape.usable(mc.player);
        boolean nextJump = flight && mc.options.keyJump.isDown();
        if (nextJump != jump && mc.getConnection() != null) {
            send(nextJump ? HerobrineCape.FLAP : HerobrineCape.FALL);
            if (!nextJump && mc.player != null && !mc.player.isCreative() && !mc.player.isSpectator()) {
                var motion = mc.player.getDeltaMovement();
                mc.player.setDeltaMovement(motion.x, Math.min(motion.y, -.08), motion.z);
            }
        }
        // Local movement prediction is essential: player travel is simulated on the client.
        if (nextJump) {
            if (!jump && mc.player.tickCount >= nextBoostTick) {
                boostTicks = 3; nextBoostTick = mc.player.tickCount + 4;
            }
            var motion = CapeFlightMovement.steer(mc.player.getDeltaMovement(), mc.player.getYRot(),
                    mc.player.input.leftImpulse, mc.player.input.forwardImpulse);
            mc.player.setDeltaMovement(motion.x, boostTicks-- > 0 ? .68 : .38, motion.z);
            mc.player.fallDistance = 0;
            if (mc.player.tickCount % 10 == 0) send(HerobrineCape.FLAP);
        } else boostTicks = 0;
        if (mc.player == null) nextBoostTick = 0;
        jump = nextJump;
        if(!active()) {
            if((right||special) && mc.getConnection()!=null) send(HerobrineCape.CANCEL);
            right=special=false; return;
        }
        boolean nextRight=mc.options.keyUse.isDown(), nextSpecial=AnnoyingLibModKeyMappings.SPECIAL_ATTACK.isDown();
        if(nextRight!=right) send(nextRight?HerobrineCape.RIGHT_DOWN:HerobrineCape.RIGHT_UP);
        if(nextSpecial!=special) send(nextSpecial?HerobrineCape.SPECIAL_DOWN:HerobrineCape.SPECIAL_UP);
        right=nextRight; special=nextSpecial;
        if((right||special) && mc.player.tickCount%10==0) send(HerobrineCape.HEARTBEAT);
    }
}
