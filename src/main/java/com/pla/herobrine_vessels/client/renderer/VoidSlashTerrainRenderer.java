package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.client.engine.VoidCutMesh.*;
import static com.pla.herobrine_vessels.client.engine.VoidCutMesh.*;
import com.pla.herobrine_vessels.util.VoidLiftMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.herobrine_vessels.entity.VoidSlashEntity;
import com.pla.herobrine_vessels.entity.VoidSlashTerrainEntity;
import com.pla.herobrine_vessels.world.VoidSlashTerrain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.HashMap;

/** Bakes original block models once, clips their polygons at the flight plane, and moves two coherent meshes. */
public final class VoidSlashTerrainRenderer extends EntityRenderer<VoidSlashTerrainEntity> {
    private static final RenderType CUT_FACE = VoidRenderTypes.CUT;
    private final Map<VoidSlashTerrainEntity, Mesh> cache = new WeakHashMap<>();
    public VoidSlashTerrainRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override public void render(VoidSlashTerrainEntity entity, float yaw, float partial, PoseStack poses, MultiBufferSource target, int light) {
        if (entity.cells().isEmpty()) return;
        Mesh mesh = cache.computeIfAbsent(entity, this::bake);
        drawHalves(entity, partial, poses, target, mesh, false);
    }

    public void renderCaps(VoidSlashTerrainEntity entity, float partial, PoseStack poses, MultiBufferSource target) {
        Mesh mesh = cache.get(entity);
        if (mesh != null) drawHalves(entity, partial, poses, target, mesh, true);
    }

    private static void drawHalves(VoidSlashTerrainEntity entity, float partial, PoseStack poses, MultiBufferSource target, Mesh mesh, boolean caps) {
        float age = entity.age(partial);
        float separation = VoidLiftMotion.height(age, entity.lift());
        float roll = VoidLiftMotion.roll(age, entity.tilt());
        Vec3 normal = VoidSlashTerrain.normal(entity.forward());
        Vec3 pivot = entity.forward().scale(VoidSlashEntity.MAX_RANGE * 0.5);
        for (int half = 0; half < 2; half++) {
            poses.pushPose();
            // A slight normal separation also keeps a near-vertical cut visible.
            Vec3 offset = half == 0 ? new Vec3(normal.x * 0.08 * separation, separation, normal.z * 0.08 * separation)
                    : Vec3.ZERO;
            poses.translate(offset.x + pivot.x, offset.y + pivot.y, offset.z + pivot.z);
            Vec3 axis = entity.forward();
            poses.mulPose(new Quaternionf().rotationAxis((half == 0 ? roll : 0) * Mth.DEG_TO_RAD, (float) axis.x, (float) axis.y, (float) axis.z));
            poses.translate(-pivot.x, -pivot.y, -pivot.z);
            draw(half == 0 ? mesh.upper(caps) : mesh.lower(caps), poses.last(), target, caps);
            poses.popPose();
        }
    }

    private Mesh bake(VoidSlashTerrainEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        var snapshot = new TerrainView(entity);
        List<Face> upper = new ArrayList<>(), lower = new ArrayList<>();
        Vec3 normal = VoidSlashTerrain.normal(entity.forward());
        int ambient = LevelRenderer.getLightColor(entity.level(), entity.blockPosition());
        for (Direction direction : Direction.values()) {
            ambient = brighter(ambient, LevelRenderer.getLightColor(entity.level(), entity.blockPosition().relative(direction, 6)));
        }
        try (Capture capture = new Capture()) {
            for (VoidSlashTerrain.Cell cell : entity.cells()) {
                PoseStack poses = new PoseStack();
                Vec3 offset = Vec3.atLowerCornerOf(cell.pos()).subtract(entity.position());
                poses.translate(offset.x, offset.y, offset.z);
                int light = ambient;
                for (Direction direction : Direction.values()) {
                    light = brighter(light, LevelRenderer.getLightColor(entity.level(), cell.pos().relative(direction)));
                }
                if (cell.state().getRenderShape() == RenderShape.MODEL) {
                    renderBlock(cell, snapshot, poses, capture, light);
                }
                if (cell.blockEntity() != null) {
                    BlockEntity be = BlockEntity.loadStatic(cell.pos(), cell.state(), cell.blockEntity(), entity.registryAccess());
                    if (be != null) {
                        be.setLevel(entity.level());
                        renderBlockEntity(be, poses, capture, light);
                    }
                }
                // Fluids have no baked block model. Preserve their own atlas surface and tint.
                if (cell.state().getRenderShape() == RenderShape.INVISIBLE && !cell.state().getFluidState().isEmpty()) {
                    boolean lava = cell.state().getFluidState().is(FluidTags.LAVA);
                    TextureAtlasSprite sprite = mc.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(
                            ResourceLocation.fromNamespaceAndPath("minecraft", lava ? "block/lava_still" : "block/water_still"));
                    int color = lava ? 0xFFFFFF : BiomeColors.getAverageWaterColor(entity.level(), cell.pos());
                    fluidCube(offset, sprite, color, lava ? 15728880 : light, normal, upper, lower);
                }
                // Close the exposed cut through each actual shape box (including slabs/stairs).
                for (AABB box : cell.state().getShape(snapshot, cell.pos()).toAabbs()) {
                    cap(box.move(offset), entity.forward(), normal, upper, lower);
                }
            }
            capture.clip(normal, upper, lower);
        }

        return new Mesh(upper, lower);
    }

    /** Neighbor tests see the original selected structure, not its invisible reservation blocks. */
    private static final class TerrainView implements BlockGetter {
        private final Map<BlockPos, BlockState> states = new HashMap<>();
        private final VoidSlashTerrainEntity entity;
        TerrainView(VoidSlashTerrainEntity entity) {
            this.entity = entity;
            for (var cell : entity.cells()) states.put(cell.pos(), cell.state());
        }
        @Override public BlockState getBlockState(BlockPos pos) { return states.getOrDefault(pos, Blocks.AIR.defaultBlockState()); }
        @Override public FluidState getFluidState(BlockPos pos) { return getBlockState(pos).getFluidState(); }
        @Override public BlockEntity getBlockEntity(BlockPos pos) { return null; }
        @Override public int getHeight() { return entity.level().getHeight(); }
        @Override public int getMinBuildHeight() { return entity.level().getMinBuildHeight(); }
    }

    private static void renderBlock(VoidSlashTerrain.Cell cell, TerrainView snapshot, PoseStack poses, MultiBufferSource target, int light) {
        var mc = Minecraft.getInstance();
        var renderer = mc.getBlockRenderer();
        BakedModel original = renderer.getBlockModel(cell.state());
        boolean[] hidden = new boolean[6];
        for (Direction face : Direction.values()) hidden[face.ordinal()] = !Block.shouldRenderFace(cell.state(), snapshot, cell.pos(), face, cell.pos().relative(face));
        BakedModel visible = new BakedModelWrapper<BakedModel>(original) {
            @Override public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType type) {
                return side != null && hidden[side.ordinal()] ? List.of() : original.getQuads(state, side, random, data, type);
            }
        };
        int color = mc.getBlockColors().getColor(cell.state(), snapshot.entity.level(), cell.pos(), 0);
        for (RenderType type : original.getRenderTypes(cell.state(), RandomSource.create(42), ModelData.EMPTY)) {
            renderer.getModelRenderer().renderModel(poses.last(), target.getBuffer(RenderTypeHelper.getEntityRenderType(type, false)),
                    cell.state(), visible, (color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F,
                    light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, type);
        }
    }

    private static int brighter(int a, int b) {
        return LightTexture.pack(Math.max(LightTexture.block(a), LightTexture.block(b)), Math.max(LightTexture.sky(a), LightTexture.sky(b)));
    }

    private static <T extends BlockEntity> void renderBlockEntity(T be, PoseStack poses, MultiBufferSource target, int light) {
        var renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(be);
        if (renderer != null) renderer.render(be, 0, poses, target, light, OverlayTexture.NO_OVERLAY);
    }

    private static void cap(AABB box, Vec3 forward, Vec3 normal, List<Face> upper, List<Face> lower) {
        Vec3[] corners = corners(box);
        List<Vec3> points = new ArrayList<>(6);
        for (Vec3 corner : corners) if (Math.abs(corner.dot(normal)) < 1.0E-7) points.add(corner);
        for (int i = 0; i < 8; i++) for (int bit : new int[]{1, 2, 4}) {
            int j = i ^ bit;
            if (j < i) continue;
            double a = corners[i].dot(normal), b = corners[j].dot(normal);
            if (a * b >= -1.0E-14) continue;
            Vec3 point = corners[i].lerp(corners[j], a / (a - b));
            if (points.stream().noneMatch(p -> p.distanceToSqr(point) < 1.0E-10)) points.add(point);
        }
        if (points.size() < 3) return;
        Vec3 center = Vec3.ZERO;
        for (Vec3 point : points) center = center.add(point);
        Vec3 pivot = center.scale(1.0 / points.size()), side = VoidSlashTerrain.right(forward);
        points.sort(Comparator.comparingDouble(p -> Math.atan2(p.subtract(pivot).dot(side), p.subtract(pivot).dot(forward))));
        for (int half = 0; half < 2; half++) {
            List<Vertex> vertices = new ArrayList<>();
            Vec3 n = normal.scale(half == 0 ? -1 : 1);
            for (int i = 0; i < points.size(); i++) {
                Vec3 p = points.get(half == 0 ? points.size() - 1 - i : i);
                vertices.add(new Vertex(p, (float) p.dot(side), (float) p.dot(forward),
                        1, 1, 1, 1, n, 15728880));
            }
            (half == 0 ? upper : lower).add(new Face(CUT_FACE, vertices));
        }
    }

    private static Vec3[] corners(AABB box) {
        Vec3[] result = new Vec3[8];
        for (int i = 0; i < 8; i++) result[i] = new Vec3((i & 1) == 0 ? box.minX : box.maxX,
                (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ);
        return result;
    }

    private static void fluidCube(Vec3 offset, TextureAtlasSprite sprite, int color, int light, Vec3 plane, List<Face> upper, List<Face> lower) {
        Vec3[] c = corners(new AABB(offset, offset.add(1, 1, 1)));
        int[][] faces = {{0, 4, 6, 2}, {5, 1, 3, 7}, {0, 1, 5, 4}, {2, 6, 7, 3}, {1, 0, 2, 3}, {4, 5, 7, 6}};
        for (int[] indices : faces) {
            Vec3 n = c[indices[1]].subtract(c[indices[0]]).cross(c[indices[2]].subtract(c[indices[0]])).normalize();
            List<Vertex> vertices = new ArrayList<>();
            for (int i = 0; i < 4; i++) vertices.add(new Vertex(c[indices[i]], i < 2 ? sprite.getU0() : sprite.getU1(),
                    i == 0 || i == 3 ? sprite.getV0() : sprite.getV1(), (color >> 16 & 255) / 255F,
                    (color >> 8 & 255) / 255F, (color & 255) / 255F, 0.85F, n, light));
            split(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), vertices, plane, upper, lower);
        }
    }

    @Override public ResourceLocation getTextureLocation(VoidSlashTerrainEntity entity) { return TextureAtlas.LOCATION_BLOCKS; }
}
