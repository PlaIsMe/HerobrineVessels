package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.mojang.math.Axis;
import com.pla.herobrine_vessels.entity.GodHandObsidianEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public final class GodHandObsidianRenderer extends EntityRenderer<GodHandObsidianEntity> {
    public GodHandObsidianRenderer(EntityRendererProvider.Context context) { super(context); }
    @Override public ResourceLocation getTextureLocation(GodHandObsidianEntity entity) { return ResourceLocation.withDefaultNamespace("textures/atlas/blocks.png"); }
    @Override public boolean shouldRender(GodHandObsidianEntity entity, Frustum frustum, double x, double y, double z) { return entity.distanceToSqr(x,y,z) < 128*128; }
    @Override public void render(GodHandObsidianEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        float extension = entity.extension(partial);
        BlockState state;
        if (entity.isPillar() && extension > 0) {
            Vec3 delta = entity.end().subtract(entity.position());
            float length = (float) delta.length() * extension;
            if (length > .01F) pose.mulPose(new Quaternionf().rotationTo(0,1,0,(float)delta.normalize().x,(float)delta.normalize().y,(float)delta.normalize().z));
            renderTiledPillar(entity, pose, buffers, light, length);
            pose.popPose();
            return;
        } else {
            pose.translate(0, Math.sin(entity.age(partial)*.08)*.045, 0);
            pose.mulPose(Axis.YP.rotationDegrees(entity.age(partial)*2));
            pose.scale(.55F,.55F,.55F); pose.translate(-.5,-.5,-.5);
            if (entity.isDeparture()) {
                state = HerobrineVesselsModBlocks.OBSIDIAN_BLOCK.get().defaultBlockState();
            } else if (entity.isPillar()) {
                state = HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_SHORT_PILLAR.get().defaultBlockState();
            } else {
                state = HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_BLOCK.get().defaultBlockState();
            }
        }
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state,pose,buffers,light,OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
    private static void renderTiledPillar(GodHandObsidianEntity entity, PoseStack pose, MultiBufferSource buffers, int light, float length) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper()
                .getParticleIcon(HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_LONG_PILLAR.get().defaultBlockState());
        VertexConsumer vertex = buffers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        float r = .125F;
        // Unit-length tiles preserve pixel density. The tip crops UVs instead of stretching them.
        for (int tile = 0; tile < Math.ceil(length); tile++) {
            float y = tile, top = Math.min(length, tile + 1F), height = top-y;
            int seed = entity.getUUID().hashCode() ^ tile * 0x45d9f3b;
            for (int side = 0; side < 4; side++) {
                pose.pushPose(); pose.mulPose(Axis.YP.rotationDegrees(side*90));
                int variant = (seed >>> (side*5)) & 15;
                float u = (variant & 3)*4, v0 = (variant & 4)==0 ? 0 : 16;
                float v1 = v0==0 ? height*16 : 16-height*16;
                float ua = (variant & 8)==0 ? u : u+4, ub = (variant & 8)==0 ? u+4 : u;
                tileVertex(vertex,pose,sprite,-r,y,r,ua,v0,0,0,1,light);
                tileVertex(vertex,pose,sprite,r,y,r,ub,v0,0,0,1,light);
                tileVertex(vertex,pose,sprite,r,top,r,ub,v1,0,0,1,light);
                tileVertex(vertex,pose,sprite,-r,top,r,ua,v1,0,0,1,light);
                pose.popPose();
            }
        }
        tileVertex(vertex,pose,sprite,-r,length,r,0,0,0,1,0,light);
        tileVertex(vertex,pose,sprite,r,length,r,4,0,0,1,0,light);
        tileVertex(vertex,pose,sprite,r,length,-r,4,4,0,1,0,light);
        tileVertex(vertex,pose,sprite,-r,length,-r,0,4,0,1,0,light);
        tileVertex(vertex,pose,sprite,-r,0,-r,0,4,0,-1,0,light);
        tileVertex(vertex,pose,sprite,r,0,-r,4,4,0,-1,0,light);
        tileVertex(vertex,pose,sprite,r,0,r,4,0,0,-1,0,light);
        tileVertex(vertex,pose,sprite,-r,0,r,0,0,0,-1,0,light);
    }
    private static void tileVertex(VertexConsumer vertex, PoseStack pose, TextureAtlasSprite sprite,
            float x, float y, float z, float u, float v, float nx, float ny, float nz, int light) {
        // The tile coordinates are in texture pixels; 1.21 sprite lookup takes a fraction.
        vertex.addVertex(pose.last().pose(),x,y,z).setColor(255,255,255,255)
                .setUv(sprite.getU(u / 16.0F), sprite.getV(v / 16.0F))
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(),nx,ny,nz);
    }

}
