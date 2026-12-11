package com.pla.herobrine_vessels.client.renderer;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.model.ModelAvWarden;
import com.pla.herobrine_vessels.entity.AvWarden;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import org.joml.Vector3f;

/** Chest light during consumption only; departure uses the original digging animation. */
@EventBusSubscriber(modid=HerobrineVessels.MOD_ID,value=Dist.CLIENT)
public final class WardenConsumptionVfx {
    private WardenConsumptionVfx() {}

    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        var mc=Minecraft.getInstance();
        if(mc.level==null) return;
        var buffers=mc.renderBuffers().bufferSource();
        try(var pass=new WorldVfxPass(event)) {
            for(var e:mc.level.entitiesForRendering()) {
                if(!(e instanceof AvWarden actor) || !actor.isConsuming() || !actor.isAlive() || actor.isInvisible()
                        || actor.distanceToSqr(event.getCamera().getPosition())>128*128
                        || !event.getFrustum().isVisible(actor.getBoundingBox().inflate(3))) continue;
                float age=actor.consumptionAge(event.getPartialTick().getGameTimeDeltaPartialTick(false));
                if(age<103 || age>=AvWarden.CONSUMPTION_DIG_START) continue;
                if(!(mc.getEntityRenderDispatcher().getRenderer(actor) instanceof AvWardenRenderer renderer)) continue;
                ModelAvWarden model=renderer.getModel();
                model.setupAnim(actor,0,0,actor.tickCount+event.getPartialTick().getGameTimeDeltaPartialTick(false),0,0);
                var pose=pass.pose;
                pose.pushPose();
                Vec3 offset=actor.getPosition(event.getPartialTick().getGameTimeDeltaPartialTick(false)).subtract(event.getCamera().getPosition());
                pose.translate(offset.x,offset.y,offset.z);
                core(actor,model,age,pose,buffers.getBuffer(WardenGlow.LIGHT));
                buffers.endBatch(WardenGlow.LIGHT);
                pose.popPose();
            }
            buffers.endBatch(WardenGlow.LIGHT);
        }
    }

    public static void modelTransform(PoseStack pose,float yaw) {
        pose.mulPose(Axis.YP.rotationDegrees(180-yaw));
        pose.scale(-1,-1,1);
        pose.translate(0,-1.501,0);
    }

    private static void core(AvWarden actor,ModelAvWarden model,float age,PoseStack pose,VertexConsumer out) {
        float t=age/20F;
        float strength=smooth((t-5.15F)/.3F)*(1-smooth((age-150)/8F));
        PoseStack anchor=new PoseStack(); modelTransform(anchor,actor.getYRot()); model.translateToCore(anchor);
        Vector3f center=anchor.last().pose().transformPosition(new Vector3f());
        // Several irregular light knots inside the ribs, with broad soft halos. No face or rectangular plates.
        for(int i=0;i<11;i++) {
            float phase=i*2.39996F;
            float x=Mth.cos(phase+t*1.6F)*(.035F+(i%3)*.035F);
            float y=(i-5)*.072F;
            float flicker=.82F+.18F*Mth.sin(t*27+i*4.1F);
            light(pose,out,center.x+x,center.y+y,center.z+.025F,.45F,.24F,.42F,.08F,1,strength*.5F);
            light(pose,out,center.x+x,center.y+y,center.z+.035F,.23F,.22F,.2F,.95F,1,strength*flicker*.85F);
            light(pose,out,center.x+x,center.y+y,center.z+.04F,.12F,.13F,1,1,1,strength*flicker);
        }
    }

    private static void light(PoseStack pose,VertexConsumer out,float x,float y,float z,float width,float height,
                              float r,float g,float b,float strength) {
        if(strength<=.002F)return;
        pose.pushPose(); pose.translate(x,y,z);
        pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        WardenGlow.sprite(out,pose,width,height,r,g,b,Mth.clamp(strength,0,1));
        pose.popPose();
    }
    private static float smooth(float value) { float x=Mth.clamp(value,0,1);return x*x*(3-2*x); }

}
