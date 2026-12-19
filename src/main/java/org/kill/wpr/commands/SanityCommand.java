package org.kill.wpr.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.kill.wpr.insanity.SanityState;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class SanityCommand {

    public static SanityState getState(ServerCommandSource source) {
        //might crash but whatever

        ServerPlayerEntity player = source.getPlayer();
        MinecraftServer server = player.getServer();
        SanityState state = SanityState.get(server);

        return state;
    }

    public static LiteralArgumentBuilder<ServerCommandSource> branch() {
        return literal("sanity")
                .then(literal("get").executes(context -> {
                    // dont run this in console i DARE YOU DONT RUN THIS YOU FUCKING BITCH I SEE  YOU OPENING THE CONSOLE NO
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    MinecraftServer server = player.getServer();
                    SanityState state = SanityState.get(server);
                    int insanity = state.getInt(player.getUuid());

                    context.getSource().sendFeedback(() -> Text.literal("insanity: " + insanity), true);

                    return 1;
                }))
                .then(literal("add")
                        .then(argument("amount", IntegerArgumentType.integer())
                                .executes(context -> {
                                    // read amount, state.add(...), feedback
                                    int amount = IntegerArgumentType.getInteger(context, "amount");
                                    getState(context.getSource()).add(context.getSource().getPlayer().getUuid(), amount);
                                    context.getSource().sendFeedback(() -> Text.literal("added " + amount + " to state of " + context.getSource().getPlayer().getName().toString()), true);
                                    return 1;
                                })))
                .then(literal("set")
                        .then(argument("value", IntegerArgumentType.integer())
                                .executes(context -> {
                                    // read value, state.set(...), feedback
                                    int amount = IntegerArgumentType.getInteger(context, "value");
                                    getState(context.getSource()).set(context.getSource().getPlayer().getUuid(), amount);
                                    context.getSource().sendFeedback(() -> Text.literal("set " + amount + " to state of " + context.getSource().getPlayer().getName().toString()), true);
                                    return 1;
                                })))
                .then(literal("subtract")
                        .then(argument("value", IntegerArgumentType.integer())
                                .executes(context -> {
                                    // read value, state.set(...), feedback
                                    int amount = IntegerArgumentType.getInteger(context, "value");
                                    getState(context.getSource()).add(context.getSource().getPlayer().getUuid(), -amount);
                                    context.getSource().sendFeedback(() -> Text.literal("subtracted " + amount + " from state of " + context.getSource().getPlayer().getName().toString()), true);
                                    return 1;
                                })));
    }
}