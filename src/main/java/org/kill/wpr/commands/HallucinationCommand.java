package org.kill.wpr.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.kill.wpr.hallucination.Hallucination;
import org.kill.wpr.insanity.SanityState;
import org.kill.wpr.worldgen.ModDimensions;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class HallucinationCommand {
    public static LiteralArgumentBuilder<ServerCommandSource> branch() {
        return literal("hallucinations")
                .then(literal("sleep").executes(context -> {
                    // dont run this in console i DARE YOU DONT RUN THIS YOU FUCKING BITCH I SEE  YOU OPENING THE CONSOLE NO
                    ServerPlayerEntity player = context.getSource().getPlayer();

                    Hallucination.enter(player, 0, ModDimensions.SLEEP);

                    return 1;
                }))
                .then(literal("jump").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();

                    Hallucination.enter(player, 0, ModDimensions.JUMP);

                    return 1;
                }))
                .then(literal("forest").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();

                    Hallucination.enter(player, 0, ModDimensions.FOREST);

                    return 1;
                }));
    }
}