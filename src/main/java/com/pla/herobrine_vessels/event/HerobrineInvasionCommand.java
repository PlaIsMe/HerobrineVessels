package com.pla.herobrine_vessels.event;

import com.pla.annoyinglib.clazz.Difficulty;
import com.pla.annoyinglib.util.ProgressionUtil;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.spawnhandler.GregData;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasionArrival;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class HerobrineInvasionCommand {
    private static final String MESSAGE = "commands.herobrine_vessels.invasion.";

    private HerobrineInvasionCommand() {}

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("herobrine_vessels")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("start_invasion")
                        .executes(context -> start(context.getSource(), HerobrineInvasionArrival.Target.PLAYER))
                        .then(Commands.literal("nearby_player")
                                .executes(context -> start(context.getSource(), HerobrineInvasionArrival.Target.PLAYER)))
                        .then(Commands.literal("nearby_village")
                                .executes(context -> start(context.getSource(), HerobrineInvasionArrival.Target.VILLAGE))))
                .then(Commands.literal("stop_invasion").executes(context -> stop(context.getSource()))));
    }

    private static int fail(CommandSourceStack source, String key) {
        source.sendFailure(Component.translatable(MESSAGE + key));
        return 0;
    }

    private static int stop(CommandSourceStack source) {
        int stopped = HerobrineInvasion.finishWithin(source.getLevel(), 100);
        if (stopped == 0) return fail(source, "none_active");
        source.sendSuccess(() -> Component.translatable(MESSAGE + "stopping"), true);
        return stopped;
    }

    private static int start(CommandSourceStack source, HerobrineInvasionArrival.Target target) {
        if (!ProgressionUtil.isDifficulty(source.getServer(), Difficulty.HARD)) return fail(source, "requires_hard");
        ServerLevel level = source.getLevel();
        HerobrineInvasionArrival.SearchResult search = HerobrineInvasionArrival.find(level, source.getPosition(), target);
        if (!search.targetsFound()) return fail(source, target == HerobrineInvasionArrival.Target.PLAYER ? "no_player" : "no_village");
        if (search.landing() == null) return fail(source, "no_surface");

        HerobrineGregEntity greg = null;
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof HerobrineGregEntity existing && existing.isAlive() && !existing.isRemoved()) {
                if (!existing.canStartInvasion()) return fail(source, "greg_busy");
                if (greg == null || existing.distanceToSqr(source.getPosition()) < greg.distanceToSqr(source.getPosition())) greg = existing;
            }
        }
        boolean created = greg == null;
        if (created) {
            greg = new HerobrineGregEntity(HerobrineVesselsModEntities.HEROBRINE_GREG.get(), level);
            greg.moveTo(search.landing().center().x, search.landing().center().y, search.landing().center().z, search.landing().yaw(), 0.0F);
        }
        if (!GregData.get(level).tryClaimForCommand(level, greg.getUUID())) return fail(source, "greg_unavailable");
        if (!greg.scheduleCommandInvasion(search, created)) {
            if (created) GregData.get(level).releaseIfMatches(level, greg.getUUID());
            return fail(source, "greg_unavailable");
        }
        BlockPos center = BlockPos.containing(search.landing().center());
        source.sendSuccess(() -> Component.translatable(MESSAGE + "started", center.getX(), center.getY(), center.getZ()), true);
        return 1;
    }
}
