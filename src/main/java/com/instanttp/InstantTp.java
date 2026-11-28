package com.instanttp;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;

/**
 * Instant teleport. No request, no confirm, anyone can use it.
 *   /tpa <player>      - teleport yourself to a player
 *   /tpahere <player>  - teleport a player to you
 *   /tpall             - teleport every player to you
 */
public class InstantTp implements ModInitializer {

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // No .requires(...) = every player can run these.
        dispatcher.register(Commands.literal("tpa")
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(InstantTp::tpTo)));

        dispatcher.register(Commands.literal("tpahere")
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(InstantTp::tpHere)));

        dispatcher.register(Commands.literal("tpall")
                .executes(InstantTp::tpAll));
    }

    private static int tpTo(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer self = ctx.getSource().getPlayerOrException();
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        if (self == target) {
            ctx.getSource().sendFailure(Component.literal("You can't teleport to yourself."));
            return 0;
        }
        teleport(self, target);
        ctx.getSource().sendSuccess(() -> Component.literal("Teleported to " + target.getName().getString()), false);
        return 1;
    }

    private static int tpHere(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer self = ctx.getSource().getPlayerOrException();
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        if (self == target) {
            ctx.getSource().sendFailure(Component.literal("You're already here."));
            return 0;
        }
        teleport(target, self);
        target.sendSystemMessage(Component.literal(self.getName().getString() + " teleported you to them."));
        ctx.getSource().sendSuccess(() -> Component.literal("Teleported " + target.getName().getString() + " to you"), false);
        return 1;
    }

    private static int tpAll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer self = ctx.getSource().getPlayerOrException();
        int count = 0;
        for (ServerPlayer p : ctx.getSource().getServer().getPlayerList().getPlayers()) {
            if (p == self) continue;
            teleport(p, self);
            p.sendSystemMessage(Component.literal(self.getName().getString() + " teleported everyone to them."));
            count++;
        }
        final int n = count;
        ctx.getSource().sendSuccess(() -> Component.literal("Teleported " + n + " player(s) to you"), false);
        return count;
    }

    /** Moves {@code who} to {@code dest}'s exact position, facing and dimension. Works across dimensions. */
    private static void teleport(ServerPlayer who, ServerPlayer dest) {
        ServerLevel level = (ServerLevel) dest.level();
        who.stopRiding();
        who.teleportTo(level, dest.getX(), dest.getY(), dest.getZ(), Set.of(),
                dest.getYRot(), dest.getXRot(), true);
        who.fallDistance = 0;
    }
}
