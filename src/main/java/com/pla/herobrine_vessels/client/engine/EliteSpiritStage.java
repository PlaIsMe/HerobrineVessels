package com.pla.herobrine_vessels.client.engine;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.pla.annoyinglib.client.animation.RigClientAnimationState;
import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.annoyinglib.client.renderer.ColoredGlintRenderTypes;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.herobrine_vessels.util.HerobrineAssistanceLight;
import com.pla.herobrine_vessels.client.renderer.PortalGlow;
import com.mojang.math.Axis;
import net.minecraft.util.RandomSource;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.world.VesselsRealm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.IdentityHashMap;

/** Real entity renderers in an isolated render target. No dimension switch, world insertion or actor mutation. */
public final class EliteSpiritStage implements CinematicCameraController.ShotPath, AutoCloseable {
    private static boolean rendering;
    private static EliteSpiritStage renderingStage;
    private final Map<LivingEntity, Vec3> handAnchors = new IdentityHashMap<>();
    private Matrix4f inverseView;
    private Vec3 renderCamera;
    private boolean reflectedActors;
    private static final ResourceLocation LIGHT=ResourceLocation.fromNamespaceAndPath("herobrine_vessels","textures/particle/vessel_light.png");
    private static final int[][] SPARK_CORNERS={{-1,-1},{1,-1},{1,1},{-1,1}};
    private final HerobrineMob actor;
    private final LivingEntity caster;
    private final EntityRenderer<? super Entity> casterRenderer;
    private final LivingEntity[] helpers = new LivingEntity[3];
    private final Vec3 entryPosition;
    private final Vec3 entryLook;
    private final double entryFov;
    private static float renderSceneSeconds;
    private static final double[][] HELPERS = {{-3.1,3.1},{3.1,3.1},{0,-4.2}};
    public static float sceneSeconds() { return renderSceneSeconds; }
    private final List<BlockPos> fires = new ArrayList<>();
    private TextureTarget target;
    private final MultiBufferSource.BufferSource stageBuffers=createStageBuffers();
    private long dismissedAt;
    private float lastWeight;
    private int warmupPass;
    private static final double FLOOR = VesselsRealm.FLOOR_Y;

    private static MultiBufferSource.BufferSource createStageBuffers() {
        // ItemRenderer submits a foiled item's base and glint simultaneously. An immediate
        // source with only one fallback builder aliases both consumers and crashes.
        // Keep foil buffers fixed and separate, as in Minecraft's world RenderBuffers.
        var foil = new Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>();
        for (RenderType type : new RenderType[]{RenderType.armorEntityGlint(),
                RenderType.glint(), RenderType.glintTranslucent(),
                RenderType.entityGlint(), RenderType.entityGlintDirect()}) {
            foil.put(type, new ByteBufferBuilder(type.bufferSize()));
        }
        ColoredGlintRenderTypes.registerIntoFixed(foil);
        // The fallback base geometry flushes before fixed glints, preserving their depth test.
        return MultiBufferSource.immediateWithBuffers(foil, new ByteBufferBuilder(262144));
    }

    public EliteSpiritStage(HerobrineMob actor) {
        this.actor = actor;
        var mc = Minecraft.getInstance();
        entryPosition = mc.gameRenderer.getMainCamera().getPosition();
        entryLook = entryPosition.add(mc.player.getViewVector(1).scale(8));
        entryFov = mc.options.fov().get();
        caster = (LivingEntity) actor.getType().create(actor.level());
        casterRenderer = mc.getEntityRenderDispatcher().getRenderer(actor);
        if (caster != null) {
            // Keep the actual elite's synchronized appearance, not the factory's default presentation.
            var appearance = actor.getEntityData().getNonDefaultValues();
            if (appearance != null) caster.getEntityData().assignValues(appearance);
            caster.setId(actor.getId()); // Stuck-arrow positions and glint colors use the entity ID as their seed.
            caster.setUUID(actor.getUUID()); // Same speech clock and approved face; separate render-only body pose.
            place(caster, 0, 0, 0);
            for (EquipmentSlot slot : EquipmentSlot.values()) caster.setItemSlot(slot,
                    slot.getType() == EquipmentSlot.Type.HAND ? ItemStack.EMPTY : actor.getItemBySlot(slot).copy());
        }
        double[][] positions = HELPERS;
        for (int i = 0; i < helpers.length; i++) {
            helpers[i] = HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get().create(actor.level());
            if (helpers[i] != null) place(helpers[i], positions[i][0], positions[i][1],
                    (float)Math.toDegrees(Math.atan2(positions[i][0], -positions[i][1])));
        }
        for (int[] p : new int[][]{{-5,2},{-2,6},{4,5},{6,0},{2,-6},{-5,-4},{-9,7},{8,9},{11,-8},{-12,-10},{1,13},{-15,1}})
            fires.add(new BlockPos(p[0], VesselsRealm.FLOOR_Y, p[1]));
    }

    private static void place(LivingEntity entity, double x, double z, float yaw) {
        entity.moveTo(x, FLOOR, z, yaw, 0);
        entity.xOld = entity.xo = x; entity.yOld = entity.yo = FLOOR; entity.zOld = entity.zo = z;
        entity.yRotO = yaw; entity.yBodyRot = entity.yBodyRotO = yaw;
        entity.yHeadRot = entity.yHeadRotO = yaw;
        if (entity instanceof Mob mob) mob.setNoAi(true);
    }

    public static boolean rendering() { return rendering; }
    public static void captureHand(LivingEntity entity, Matrix4f transform) {
        var stage = renderingStage;
        if (stage == null || !stage.reflectedActors) return;
        Vector3f point = transform.transformPosition(new Vector3f());
        stage.inverseView.transformPosition(point);
        Vec3 world = new Vec3(point.x, point.y, point.z).add(stage.renderCamera);
        stage.handAnchors.put(entity, new Vec3(world.x, 2 * FLOOR - world.y, world.z));
    }
    public boolean valid() { return actor.level() == Minecraft.getInstance().level && actor.isAlive()
            && !actor.isRemoved() && actor.isElitePhaseTransition(); }
    @Override public boolean localScene() { return true; }
    @Override public boolean controlsWorldCamera() { return true; }
    @Override public boolean hidesViewer() { return true; }
    @Override public int returnTicks() { return 0; }
    @Override public double refocusMinimumDot() { return .90; }
    @Override public Vec3 refocusTarget(ClientboundCinematicCamera request, Vec3 fallback) {
        return actor.getPosition(1).add(0, actor.getBbHeight() * .65, 0);
    }
    @Override public double cameraFov(long elapsed) { return Mth.lerp(ease(elapsed/3000F), entryFov, 36); }
    private static float ease(float t) { t=Mth.clamp(t,0,1); return t*t*(3-2*t); }
    @Override public void dismissed() { dismissedAt = net.minecraft.Util.getMillis(); }
    public void renderDismissed(GuiGraphics gui) {
        long age = net.minecraft.Util.getMillis() - dismissedAt;
        if (dismissedAt > 0 && age < 250 && target != null) {
            float q = age / 250F;
            composite(gui, lastWeight * (1 - q*q*(3-2*q)));
        }
    }
    @Override public float letterboxFraction() { return 0; }
    @Override public int elapsedTicksOnEntry(ClientboundCinematicCamera request) { return actor.elitePhaseElapsed(); }
    @Override public CinematicCameraController.ShotFrame frame(ClientboundCinematicCamera request, long elapsed) {
        float q=ease(elapsed/3000F);
        float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        Vec3 eye=actor.getPosition(partial).add(0,1.65,0);
        double yaw=Math.toRadians(request.facingYaw());
        Vec3 facing=new Vec3(-Math.sin(yaw),0,Math.cos(yaw));
        Vec3 face=eye.add(facing.scale(1.05));
        return new CinematicCameraController.ShotFrame(entryLook.lerp(eye,q),entryPosition.lerp(face,q));
    }

    public record View(Vec3 position, Vec3 focus, float fov, float roll) {}
    private static Vec3 point(double x, double y, double z) { return new Vec3(x, FLOOR + y, z); }
    /** Seconds are measured from the untrimmed master audio; video is 25 ms earlier. */
    public static View view(float t) {
        if (t < .225F) return new View(point(.02,1.64,1.05),point(0,1.65,0),36,0);
        if (t < 7.092F) {
            float q=Mth.clamp((t-.225F)/6.867F,0,1);
            return new View(point(-2.2-q*1.5,4.1+q*1.4,5.8+q*2.3),point(0,.9,0),46,-5-q*3);
        }
        if (t < 8.175F) {
            float q=ease((t-7.092F)/1.083F);
            return new View(point(.40-q*.83,1.66,-.82),point(-3.1,1.48,3.1),47,0);
        }
        if (t < 9.892F) {
            float q=ease((t-8.175F)/1.717F);
            return new View(point(.85+q*.1,1.02+q*.58,-.65),point(3.1,1.28+q*.22,3.1),43,0);
        }
        if (t < 11.592F) {
            float q=(t-9.892F)/1.7F;
            return new View(point(8.5+q*.5,3.1+q*.12,5.2+q*.3),point(0,1.05,0),56,-5);
        }
        if (t < 12.558F) {
            float q=(t-11.592F)/.966F;
            return new View(point(3+q*.12,12,1.5+q*.08),point(0,.7,0),55,-12);
        }
        return new View(point(.02,1.64,1.05),point(0,1.65,0),36,0);
    }

    private static float realmWeight(float sceneSeconds) {
        return ease((sceneSeconds-2.65F)/.35F) * (1-ease((sceneSeconds-15.72F)/.22F));
    }

    @Override public void renderScene(GuiGraphics gui, long elapsedMillis, float partial, float weight) {
        float scene=elapsedMillis/1000F;
        // Reveal the physical actor during the shared eye-flare peak (voice 12.72-12.94s),
        // so the glow bridges both views instead of fading out before the world returns.
        weight *= realmWeight(scene);
        // Spread first-use shader/renderer work across the invisible opening approach.
        // Each pass prepares one component; none is composited onto the player's view.
        boolean warming = weight <= 0 && scene < 2.65F && warmupPass < 5;
        if (!valid() || caster == null || weight <= 0 && !warming) { lastWeight=0; return; }
        int pass = warming ? warmupPass++ : -1;
        dismissedAt=0; lastWeight=weight;
        var mc = Minecraft.getInstance();
        gui.flush();
        int width=mc.getWindow().getWidth(), height=mc.getWindow().getHeight();
        if (target == null) target = new TextureTarget(width,height,true,Minecraft.ON_OSX);
        else if (target.width != width || target.height != height) target.resize(width,height,Minecraft.ON_OSX);
        float seconds=Math.max(0,scene-3);
        renderSceneSeconds=seconds;
        View shot=view(seconds);
        Matrix4f projection=new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting sorting=RenderSystem.getVertexSorting();
        float fogStart=RenderSystem.getShaderFogStart(), fogEnd=RenderSystem.getShaderFogEnd();
        float[] color=RenderSystem.getShaderColor().clone();
        int[] textures={RenderSystem.getShaderTexture(0),RenderSystem.getShaderTexture(1),RenderSystem.getShaderTexture(2)};
        var modelView=RenderSystem.getModelViewStack();
        modelView.pushMatrix(); modelView.identity(); RenderSystem.applyModelViewMatrix();
        rendering=true;
        renderingStage=this;
        try {
            target.setClearColor(.04F,0,0,1); target.clear(Minecraft.ON_OSX); target.bindWrite(true);
            RenderSystem.setProjectionMatrix(new Matrix4f().perspective((float)Math.toRadians(shot.fov()),
                    (float)width/height,.035F,768F),VertexSorting.DISTANCE_TO_ORIGIN);
            RenderSystem.setShaderFogStart(500); RenderSystem.setShaderFogEnd(768);
            RenderSystem.setShaderColor(1,1,1,1);
            RenderSystem.enableDepthTest(); RenderSystem.depthMask(true); RenderSystem.disableBlend();
            PoseStack pose=new PoseStack();
            Vec3 direction=shot.focus().subtract(shot.position()).normalize();
            Matrix4f rotation=new Matrix4f().rotationZ((float)Math.toRadians(shot.roll())).lookAt(
                    new Vector3f(),new Vector3f((float)direction.x,(float)direction.y,(float)direction.z),new Vector3f(0,1,0));
            pose.mulPose(rotation);
            inverseView=new Matrix4f(rotation).invert(); renderCamera=shot.position(); handAnchors.clear();
            if (pass < 0 || pass == 0) {
                VesselsRealmRenderer.sky(pose);
                RealmAtmosphereRenderer.sky(pose,partial);
            }
            VesselsRealmRenderer.mirrorBacking(pose,shot.position(),.7F);
            var buffers=stageBuffers;
            mc.gameRenderer.lightTexture().turnOnLightLayer();
            mc.gameRenderer.overlayTexture().setupOverlayColor();
            if (pass < 0 || pass == 1) {
                reflectedActors = true;
                try (var reflection = new RealmReflectionBuffer(buffers, .16F, pose.last().pose(), (float)(FLOOR+.004-shot.position().y))) {
                    renderActors(pose, shot.position(), reflection, seconds, partial, true);
                } finally {
                    reflectedActors = false;
                }
            }
            buffers.endBatch();
            if (pass < 0 || pass == 2) energy(pose,shot.position(),seconds);
            if (pass < 0 || pass == 3) RealmAtmosphereRenderer.renderSites(pose,shot.position(),fires,seconds,160);
            // Resolve the real bodies last: atmospheric additive passes must not bleach their skins.
            RenderSystem.enableDepthTest(); RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc(); RenderSystem.setShaderColor(1,1,1,1);
            if (pass < 0 || pass == 4) renderActors(pose,shot.position(),buffers,seconds,partial,false);
            buffers.endBatch();
            if (pass < 0) assistance(pose,shot.position(),seconds);
            mc.gameRenderer.overlayTexture().teardownOverlayColor();
            mc.gameRenderer.lightTexture().turnOffLightLayer();
        } finally {
            rendering=false;
            renderingStage=null; reflectedActors=false;
            mc.getMainRenderTarget().bindWrite(true);
            modelView.popMatrix(); RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(projection,sorting);
            RenderSystem.setShaderFogStart(fogStart); RenderSystem.setShaderFogEnd(fogEnd);
            RenderSystem.setShaderColor(color[0],color[1],color[2],color[3]);
            for(int slot=0;slot<textures.length;slot++) RenderSystem.setShaderTexture(slot,textures[slot]);
            RenderSystem.depthMask(true); RenderSystem.enableCull(); RenderSystem.defaultBlendFunc();
        }
        if (!warming) composite(gui, weight);
    }
    private void composite(GuiGraphics gui, float weight) {
        gui.flush();
        RenderSystem.disableDepthTest(); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,target.getColorTextureId());
        var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        float w=gui.guiWidth(),h=gui.guiHeight(); int alpha=(int)(Mth.clamp(weight,0,1)*255);
        var matrix=gui.pose().last().pose();
        b.addVertex(matrix,0,h,0).setUv(0,0).setColor(255,255,255,alpha);
        b.addVertex(matrix,w,h,0).setUv(1,0).setColor(255,255,255,alpha);
        b.addVertex(matrix,w,0,0).setUv(1,1).setColor(255,255,255,alpha);
        b.addVertex(matrix,0,0,0).setUv(0,1).setColor(255,255,255,alpha);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.disableBlend(); RenderSystem.enableDepthTest();
    }

    private void renderActors(PoseStack pose,Vec3 camera,MultiBufferSource buffers,float seconds,float partial,boolean mirror) {
        renderActor(caster,pose,camera,buffers,seconds*20,partial,mirror,RigAnimationId.ELITE_PHASE_SPIRIT,casterRenderer);
        for(int i=0;i<helpers.length;i++) if(helpers[i]!=null) {
            float start=i==0?6.7F:i==1?7.9F:9.5F;
            renderActor(helpers[i],pose,camera,buffers,
                    Math.min(40,Math.max(0,seconds-start)*20),partial,mirror,RigAnimationId.HEROBRINE_ASSISTANCE,
                    Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(helpers[i]));
        }
    }

    private static void renderActor(LivingEntity entity,PoseStack pose,Vec3 camera,MultiBufferSource buffers,
                                    float ticks,float partial,boolean mirror,RigAnimationId animation,EntityRenderer<? super Entity> renderer) {
        entity.tickCount=(int)ticks;
        pose.pushPose();
        try {
            pose.translate(entity.getX()-camera.x,(mirror?2*FLOOR-entity.getY():entity.getY())-camera.y,entity.getZ()-camera.z);
            if(mirror) pose.scale(1,-1,1);
            RigClientAnimationState.withPose(entity,animation,ticks,()-> {
                renderer.render(entity,entity.getYRot(),partial,pose,buffers,LightTexture.FULL_BRIGHT);
            });
        } finally { pose.popPose(); }
    }

    private void energy(PoseStack pose,Vec3 camera,float seconds) {
        float growth=1-(float)Math.pow(1-Mth.clamp(seconds/.65F,0,1),3);
        float shrink=1-ease((seconds-10.1F)/1.45F);
        float spread=growth*shrink;
        float fade=Mth.clamp(seconds/.25F,0,1)*Mth.clamp(shrink*4,0,1);
        // The same layered portal renderer used by Greg, now on the spirit-stage floor.
        pose.pushPose(); pose.translate(-camera.x,FLOOR+.02-camera.y,-camera.z);
        pose.mulPose(Axis.XP.rotationDegrees(90));
        PortalGlow.drawRing(pose,stageBuffers,2.5F*spread,seconds*20,fade*.82F);
        pose.popPose(); stageBuffers.endBatch();
        RenderSystem.enableBlend(); RenderSystem.blendFunc(770,1); RenderSystem.disableCull(); RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        Minecraft.getInstance().getTextureManager().getTexture(LIGHT).setFilter(true,false);
        RenderSystem.setShaderTexture(0,LIGHT);
        BufferBuilder b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        float rain=Mth.clamp((11.8F-seconds)/.8F,0,1);
        for(int i=0;i<96;i++) {
            double a=i*2.399963,r=.4+(i%31)/31.0*2.3,y=4.2-((seconds*1.2+i*.137)%4.2);
            spark(b,pose,camera,Math.cos(a)*r,y,Math.sin(a)*r,.007,.07,rain*.65F);
        }
        var mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        RenderSystem.defaultBlendFunc(); RenderSystem.disableBlend(); RenderSystem.enableCull(); RenderSystem.depthMask(true);
    }

    private void assistance(PoseStack pose,Vec3 camera,float seconds) {
        // Unlike the floor portal, hand light must test against the completed actor depth buffer.
        // Drawing bodies last used to erase even sparks in front of the fist and face.
        RenderSystem.enableDepthTest(); RenderSystem.enableBlend(); RenderSystem.blendFunc(770,1);
        RenderSystem.disableCull(); RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader); RenderSystem.setShaderTexture(0,LIGHT);
        BufferBuilder b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        for(int side=0;side<helpers.length;side++) {
            float start=side==0?6.7F:side==1?7.9F:9.5F;
            float age=seconds-start;
            if(age<=0 || seconds>=12.65F || helpers[side]==null) continue;
            Vec3 from=handAnchors.get(helpers[side]);
            if(from==null) continue;
            spark(b,pose,camera,from.x,from.y-FLOOR,from.z,.024,.024,
                    ease(age/.18F)*Mth.clamp((12.65F-seconds)/.15F,0,1));
            Vec3 to=caster.getBoundingBox().clip(from,caster.getEyePosition()).orElse(caster.getEyePosition());
            float now=age*20;
            // Reuse the actual helper's light emitter and LightParticle lifetime/drag/gravity.
            // Reconstruct recent particles deterministically so Esc/V never resets their motion.
            for(int tick=Math.max(0,(int)now-38);tick<=(int)now;tick++) {
                final float particleAge=now-tick;
                RandomSource random=RandomSource.create(31991L+side*1777L+tick*971L);
                for(int density=0;density<5;density++) HerobrineAssistanceLight.emit(from,to,tick,random,(position,velocity)-> {
                    int life=18+random.nextInt(20); if(particleAge>=life) return;
                    double drag=Math.pow(.98,particleAge),travel=(1-drag)/.02;
                    Vec3 at=position.add(velocity.scale(travel)).add(0,-.001*particleAge*(particleAge-1)*.5,0);
                    float alpha=Math.min(1,(life-particleAge)/10F)*Mth.clamp((12.65F-seconds)/.15F,0,1);
                    spark(b,pose,camera,at.x,at.y-FLOOR,at.z,.045,.08,alpha);
                });
            }
            // Reference's curled gold filaments travel from the same hand anchor to the caster.
            Vec3 axis=to.subtract(from),unit=axis.normalize();
            Vec3 u=unit.cross(new Vec3(0,1,0)).normalize(),v=unit.cross(u).normalize();
            for(int strand=0;strand<3;strand++) for(int i=0;i<70;i++) {
                double q=i/70.0, angle=q*13-age*7+strand*2.094;
                double radius=.075*Math.sin(q*Math.PI);
                Vec3 at=from.add(axis.scale(q)).add(u.scale(Math.cos(angle)*radius)).add(v.scale(Math.sin(angle)*radius));
                float visibility=(float)Math.pow(Math.max(0,Math.sin(q*25-age*9+strand)),3)*ease(age/.35F);
                spark(b,pose,camera,at.x,at.y-FLOOR,at.z,.026,.026,visibility*.9F*Mth.clamp((12.65F-seconds)/.15F,0,1));
            }
        }
        var mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        RenderSystem.defaultBlendFunc(); RenderSystem.disableBlend(); RenderSystem.enableCull(); RenderSystem.depthMask(true);
    }
    private static void spark(BufferBuilder b,PoseStack pose,Vec3 camera,double x,double y,double z,double size,double height,float alpha) {
        if (camera.distanceToSqr(x,FLOOR+y,z)<.65*.65) return;
        for(int plane=0;plane<3;plane++) for(int[] c:SPARK_CORNERS)
            b.addVertex(pose.last().pose(),(float)(x-camera.x+(plane==0||plane==2?c[0]*size:0)),(float)(FLOOR+y-camera.y+(plane<2?c[1]*height:0)),
                    (float)(z-camera.z+(plane==1?c[0]*size:plane==2?c[1]*size:0))).setUv((c[0]+1)*.5F,(c[1]+1)*.5F).setColor(255,255,255,(int)(alpha*240));
    }
    @Override public void close() { if(target!=null) { target.destroyBuffers(); target=null; } }
}
