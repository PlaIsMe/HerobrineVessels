package com.pla.herobrine_vessels.world;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasionArrival;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;
import net.minecraftforge.event.TickEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collection;

/** Datapack-defined flat realm; commands provide a safe entry and a return to the previous dimension. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class VesselsRealm {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID,"vessels");
    public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, ID);
    public static final int FLOOR_Y = 64;
    private static final int REALM_RADIUS = 1024;
    private VesselsRealm() {}

    @SubscribeEvent public static void protectFloor(BlockEvent.BreakEvent event) {
        if (event.getState().is(HerobrineVesselsModBlocks.VESSEL_FLOOR.get())) event.setCanceled(true);
    }

    @SubscribeEvent public static void protectFloorClick(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getLevel().getBlockState(event.getPos()).is(HerobrineVesselsModBlocks.VESSEL_FLOOR.get()))
            event.setCanceled(true);
    }

    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("herobrine_vessels").requires(source -> source.hasPermission(2))
                .then(Commands.literal("start_arrive").executes(context -> arrive(context.getSource())))
                .then(Commands.literal("stop_arrive").executes(context -> stopGod(context.getSource())))
                .then(Commands.literal("stalk").then(Commands.argument("targets", EntityArgument.entities())
                        .executes(context -> GodStalking.trigger(context.getSource(), EntityArgument.getEntities(context, "targets")))))
                .then(Commands.literal("possess").then(Commands.argument("targets", EntityArgument.entities())
                        .executes(context -> possess(context.getSource(), EntityArgument.getEntities(context, "targets")))))
                .then(Commands.literal("join_dimension").executes(context -> enter(context.getSource())))
                .then(Commands.literal("leave_dimension").executes(context -> leave(context.getSource()))));
    }

    private static int possess(CommandSourceStack source, Collection<? extends Entity> targets) {
        int count = 0;
        for (Entity target : targets)
            if (target instanceof LivingEntity living && HerobrineEntity.possessTarget(null, living)) count++;
        if (count == 0) {
            source.sendFailure(Component.translatable("commands.herobrine_vessels.possess.no_targets"));
            return 0;
        }
        final int possessed = count;
        source.sendSuccess(() -> Component.translatable("commands.herobrine_vessels.possess.success", possessed, targets.size() - possessed), true);
        return count;
    }

    private static int arrive(CommandSourceStack source) {
        ServerLevel level=source.getLevel();
        if (!RealmProgression.get(source.getServer()).canSpawnGod()) {
            source.sendFailure(Component.translatable("commands.herobrine_vessels.god_already_present")); return 0;
        }
        var landing=HerobrineInvasionArrival.findAround(level,source.getPosition());
        if(landing==null) { source.sendFailure(Component.translatable("commands.herobrine_vessels.invasion.no_surface"));return 0; }
        if (!RealmProgression.get(source.getServer()).spawnArrival(level, landing.center(), landing.yaw(), 100)) return 0;
        source.sendSuccess(() -> Component.translatable("commands.herobrine_vessels.god_arriving"),true);
        return 1;
    }

    private static int stopGod(CommandSourceStack source) {
        int count = RealmProgression.get(source.getServer()).cancelQueuedArrival(source.getLevel()) ? 1 : 0;
        for (Entity entity : com.google.common.collect.ImmutableList.copyOf(source.getLevel().getAllEntities()))
            if (entity instanceof HerobrineEntity god && god.phase() < 2) { god.finishWithin(100); count++; }
        final int stopped = count;
        source.sendSuccess(() -> Component.translatable("commands.herobrine_vessels.god_stopped", stopped), true);
        return count;
    }

    @SubscribeEvent public static void boundary(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension() != KEY) return;
        int radius = REALM_RADIUS;
        var border = level.getWorldBorder();
        if (border.getSize() != radius * 2.0 || border.getCenterX() != 0 || border.getCenterZ() != 0) {
            border.setCenter(0, 0); border.setSize(radius * 2.0); border.setWarningBlocks(6);
        }
        for (ServerPlayer player : level.players()) {
            if (level.getGameTime() % 20 == 0) player.connection.send(new ClientboundInitializeBorderPacket(border));
            double limit = radius - 1.5;
            if (Math.abs(player.getX()) > limit || Math.abs(player.getZ()) > limit || player.getY() < FLOOR_Y - 2) {
                double x = net.minecraft.util.Mth.clamp(player.getX(), -limit, limit);
                double z = net.minecraft.util.Mth.clamp(player.getZ(), -limit, limit);
                player.teleportTo(level, x, Math.max(FLOOR_Y, player.getY()), z, player.getYRot(), player.getXRot());
            }
        }
    }

    public static Vec3 prepareEntry(ServerLevel realm) {
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
            realm.getChunkAt(new BlockPos(x,FLOOR_Y,z));
            realm.setBlockAndUpdate(new BlockPos(x,FLOOR_Y-1,z),HerobrineVesselsModBlocks.VESSEL_FLOOR.get().defaultBlockState());
            for(int y=FLOOR_Y;y<FLOOR_Y+3;y++) realm.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
        }
        return new Vec3(.5, FLOOR_Y, .5);
    }

    private static int enter(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player=source.getPlayerOrException();
        ServerLevel realm=source.getServer().getLevel(KEY);
        if(realm==null) {source.sendFailure(Component.translatable("commands.herobrine_vessels.realm_missing"));return 0;}
        if(player.level().dimension()!=KEY) {
            CompoundTag back=new CompoundTag();
            back.putString("Dimension",player.level().dimension().location().toString());
            back.putDouble("X",player.getX());back.putDouble("Y",player.getY());back.putDouble("Z",player.getZ());
            back.putFloat("Yaw",player.getYRot());back.putFloat("Pitch",player.getXRot());
            player.getPersistentData().put("VesselsReturn",back);
        }
        prepareEntry(realm);
        player.teleportTo(realm,0.5,FLOOR_Y,0.5,0,0);
        populate(realm);

        return 1;
    }

    private static int leave(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player=source.getPlayerOrException();
        if(player.level().dimension()!=KEY) {source.sendFailure(Component.translatable("commands.herobrine_vessels.not_in_realm"));return 0;}
        if (RealmProgression.get(source.getServer()).isDefeated()) {
            RealmProgression.returnHome(player);
            player.getPersistentData().remove("VesselsReturn");
            return 1;
        }
        CompoundTag back=player.getPersistentData().getCompound("VesselsReturn");
        ResourceLocation id=ResourceLocation.tryParse(back.getString("Dimension"));
        ServerLevel destination=id==null?null:source.getServer().getLevel(ResourceKey.create(Registries.DIMENSION,id));
        if(destination==null || destination.dimension()==KEY) {
            destination=source.getServer().overworld();
            back=new CompoundTag();
        }
        double x=back.isEmpty()?destination.getSharedSpawnPos().getX()+0.5:back.getDouble("X");
        double z=back.isEmpty()?destination.getSharedSpawnPos().getZ()+0.5:back.getDouble("Z");
        destination.getChunkAt(BlockPos.containing(x,64,z));
        double y=back.isEmpty()?destination.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(int)Math.floor(x),(int)Math.floor(z)):back.getDouble("Y");
        BlockPos feet=BlockPos.containing(x,y,z);
        if(!destination.getBlockState(feet).getCollisionShape(destination,feet).isEmpty()
                || !destination.getBlockState(feet.above()).getCollisionShape(destination,feet.above()).isEmpty())
            y=destination.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,feet.getX(),feet.getZ());
        player.teleportTo(destination,x,y,z,back.getFloat("Yaw"),back.getFloat("Pitch"));
        player.getPersistentData().remove("VesselsReturn");
        return 1;
    }

    private static void populate(ServerLevel level) {
        // The crowd is populated per nearby loaded chunk by VesselsRealmPopulation.
        for(int i=0;i<12;i++) {
            double a=i*Math.PI/6;
            BlockPos foot=BlockPos.containing(Math.cos(a)*36,FLOOR_Y,Math.sin(a)*36);
            level.getChunkAt(foot);
            for(int y=0;y<4+(i%3);y++) if(level.isEmptyBlock(foot.above(y))) level.setBlockAndUpdate(foot.above(y),Blocks.OBSIDIAN.defaultBlockState());
            BlockPos top=foot.above(4+i%3);
            if(level.isEmptyBlock(top)) {
                level.setBlockAndUpdate(top.below(),Blocks.NETHERRACK.defaultBlockState());
                level.setBlockAndUpdate(top,Blocks.FIRE.defaultBlockState());
            }
        }
    }

    @SubscribeEvent public static void naturalSpawn(MobSpawnEvent.PositionCheck event) {
        if(event.getLevel().getLevel().dimension()==KEY && (event.getSpawnType()==MobSpawnType.NATURAL
                || event.getSpawnType()==MobSpawnType.CHUNK_GENERATION)) event.setResult(Event.Result.DENY);
    }

    @SubscribeEvent public static void finalizeNatural(MobSpawnEvent.FinalizeSpawn event) {
        if(event.getLevel().getLevel().dimension()==KEY && (event.getSpawnType()==MobSpawnType.NATURAL
                || event.getSpawnType()==MobSpawnType.CHUNK_GENERATION)) event.setSpawnCancelled(true);
    }

    @SubscribeEvent public static void loaded(EntityJoinLevelEvent event) {
        if(!(event.getLevel() instanceof ServerLevel level) || level.dimension()!=KEY
                || !(event.getEntity() instanceof Mob mob) || PlayerPossession.isVessel(mob) || mob instanceof HerobrineEntity) return;
        // The previous air layer permitted natural spawning on bedrock below the mirror.
        // Discard those underground mobs without invoking their corpse/replacement chain.
        boolean resident=mob.getPersistentData().getBoolean("VesselRealmResident");
        if(mob.getY()<FLOOR_Y-2) {
            event.setCanceled(true);
            mob.discard();
        } else if(resident) {
            mob.setNoAi(false);
            mob.setPersistenceRequired();
        }
    }

    @SubscribeEvent public static void followMaster(LivingEvent.LivingTickEvent event) {
        if(!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level) || mob.tickCount%20!=0
                || !mob.getPersistentData().hasUUID("TrueHerobrineMaster") || mob.getTarget()!=null) return;
        Entity master=level.getEntity(mob.getPersistentData().getUUID("TrueHerobrineMaster"));
        if(master instanceof HerobrineEntity && mob.distanceToSqr(master)>36)
            mob.getNavigation().moveTo(master.getX(),mob.getY(),master.getZ(),1.1);
    }

    @Mod.EventBusSubscriber(modid=HerobrineVessels.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class AttributesRegistration {
        @SubscribeEvent public static void attributes(EntityAttributeCreationEvent event) {
            event.put(HerobrineVesselsModEntities.HEROBRINE.get(),HerobrineEntity.createAttributes().build());
        }
    }
}
