package com.pla.herobrine_vessels.client.renderer;

import net.minecraft.util.FastColor.ARGB32;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pla.herobrine_vessels.client.model.VesselAnimationModel;
import com.pla.herobrine_vessels.client.model.VesselSpikeOneModel;
import com.pla.herobrine_vessels.client.model.VesselSpikeTwoModel;
import com.pla.herobrine_vessels.entity.VesselSpikeEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class VesselSpikeRenderer extends EntityRenderer<VesselSpikeEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "textures/block/obsidian.png");
    private final VesselAnimationModel first=new VesselAnimationModel(VesselSpikeOneModel.createRoot(),VesselSpikeOneModel.ANIMATION);
    private final VesselAnimationModel second=new VesselAnimationModel(VesselSpikeTwoModel.createRoot(),VesselSpikeTwoModel.ANIMATION);
    public VesselSpikeRenderer(EntityRendererProvider.Context context) {super(context);}
    @Override public ResourceLocation getTextureLocation(VesselSpikeEntity entity) {return TEXTURE;}
    @Override public boolean shouldRender(VesselSpikeEntity entity,Frustum frustum,double x,double y,double z) {
        return entity.distanceToSqr(x,y,z)<128*128 && frustum.isVisible(entity.getBoundingBox().inflate(6,4,6));
    }
    @Override public void render(VesselSpikeEntity entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light) {
        float age=entity.age(partial);if(age<0) return;
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        // Preserve the original rise; retract only at the end of this temporary effect.
        float fade=Mth.clamp((entity.lifetime()-age)/6,0,1);
        pose.translate(0,-(1-fade)*2,0);
        VesselAnimationModel model=entity.pattern()==1?first:second;
        model.pose(age/20);
        model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity))),light,OverlayTexture.NO_OVERLAY, ARGB32.color((int) (255 * (fade)), (int) (255 * (1)), (int) (255 * (1)), (int) (255 * (1))));
        pose.popPose();
    }
}
