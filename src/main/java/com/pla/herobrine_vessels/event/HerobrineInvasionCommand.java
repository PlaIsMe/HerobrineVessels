package com.pla.herobrine_vessels.event;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.pla.annoyinglib.clazz.Difficulty;
import com.pla.annoyinglib.util.ProgressionUtil;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import com.pla.herobrine_vessels.spawnhandler.HerobrineWorldEvents;
import com.pla.herobrine_vessels.spawnhandler.GregData;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasionArrival;
import com.pla.herobrine_vessels.spawnhandler.InvasionCompanions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class HerobrineInvasionCommand {
    private static final String MESSAGE = "commands.herobrine_vessels.invasion.";

    private HerobrineInvasionCommand() {}

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("herobrine_vessels")
                .then(Commands.literal("start_invasion").requires(source -> source.hasPermission(2))
                        .executes(context -> start(context.getSource(), HerobrineInvasionArrival.Target.PLAYER, InvasionCompanions.RANDOM))
                        .then(target("nearby_player", HerobrineInvasionArrival.Target.PLAYER))
                        .then(target("nearby_village", HerobrineInvasionArrival.Target.VILLAGE)))
                .then(Commands.literal("stop_invasion").requires(source -> source.hasPermission(2)).executes(context -> stop(context.getSource()))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> target(String literal, HerobrineInvasionArrival.Target target) {
        return Commands.literal(literal)
                .executes(context -> start(context.getSource(), target, InvasionCompanions.RANDOM))
                .then(companion(target, 1));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> companion(HerobrineInvasionArrival.Target target, int count) {
        var argument = Commands.argument("companion" + count, StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(InvasionCompanions.SUPPORTED, builder))
                .executes(context -> startWithCompanions(context, target, count, false))
                .then(Commands.literal("true").executes(context -> startWithCompanions(context, target, count, true)))
                .then(Commands.literal("false").executes(context -> startWithCompanions(context, target, count, false)));
        if (count < InvasionCompanions.MAX_COMPANIONS) argument.then(companion(target, count + 1));
        return argument;
    }

    private static int startWithCompanions(CommandContext<CommandSourceStack> context, HerobrineInvasionArrival.Target target,
                                       int count, boolean fill) {
        List<String> companions = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            String id = StringArgumentType.getString(context, "companion" + i);
            if (!InvasionCompanions.SUPPORTED.contains(id)) {
                context.getSource().sendFailure(Component.translatable(MESSAGE + "unknown_companion", id));
                return 0;
            }
            companions.add(id);
        }
        return start(context.getSource(), target, new InvasionCompanions(companions, fill));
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

    private static int start(CommandSourceStack source, HerobrineInvasionArrival.Target target, InvasionCompanions companionsConfig) {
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
        java.util.UUID id = created ? java.util.UUID.randomUUID() : greg.getUUID();
        if (!GregData.get(level).tryClaimForCommand(level, id)) return fail(source, "greg_unavailable");
        boolean scheduled = created
                ? HerobrineWorldEvents.queueInvasion(level, id, search, false, true, 100, true, companionsConfig)
                : greg.scheduleCommandInvasion(search, false, companionsConfig);
        if (!scheduled) {
            if (created) GregData.get(level).releaseIfMatches(level, id);
            return fail(source, "greg_unavailable");
        }
        BlockPos center = BlockPos.containing(search.landing().center());
        source.sendSuccess(() -> Component.translatable(MESSAGE + "started", center.getX(), center.getY(), center.getZ()), true);
        return 1;
    }
}
