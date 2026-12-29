package org.kill.wpr.commands;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.kill.wpr.insanity.SanityState;
import org.kill.wpr.network.payloads.WindowEffectsPayload;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class WindowEffectsServerCommand {
    public static LiteralArgumentBuilder<ServerCommandSource> branch() {
        return literal("glfwtools")
                .then(literal("restore").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    ServerPlayNetworking.send(player, new WindowEffectsPayload("restore", 0, 0, 0F, false));
                    return 1;
                }))
                .then(literal("shake")
                        .then(argument("ticks", IntegerArgumentType.integer())
                                        .then(argument("intensity", FloatArgumentType.floatArg())
                                                .then(argument("controlled", BoolArgumentType.bool())
                                                        .then(argument("everyNticks", IntegerArgumentType.integer()))
                                                        .executes(context -> {
                                                            int ticks = IntegerArgumentType.getInteger(context, "ticks");
                                                            float intensity = FloatArgumentType.getFloat(context, "intensity");
                                                            boolean controlled = BoolArgumentType.getBool(context, "controlled");
                                                            int eNt = IntegerArgumentType.getInteger(context, "everyNticks");
                                                            ServerPlayerEntity player = context.getSource().getPlayer();
                                                            ServerPlayNetworking.send(player, new WindowEffectsPayload("shake", ticks, eNt, intensity, controlled));
                                                            return 1;
                                                        })))))
                .then(literal("setfullscreen")
                        .then(argument("bool", BoolArgumentType.bool())
                                .executes(context -> {
                                    boolean flag = BoolArgumentType.getBool(context, "bool");
                                    ServerPlayerEntity player = context.getSource().getPlayer();
                                    ServerPlayNetworking.send(player, new WindowEffectsPayload("setfs", 0, 0, 0F, flag));
                                    return 1;
                                })))
                .then(literal("setmaximized")
                        .then(argument("bool", BoolArgumentType.bool())
                                .executes(context -> {
                                    boolean flag = BoolArgumentType.getBool(context, "bool");
                                    ServerPlayerEntity player = context.getSource().getPlayer();
                                    ServerPlayNetworking.send(player, new WindowEffectsPayload("setmx", 0, 0, 0F, flag));
                                    return 1;
                                })))
                .then(literal("moveby")
                        .then(argument("x", IntegerArgumentType.integer())
                                .then(argument("y", IntegerArgumentType.integer())
                                        .executes(context -> {
                                            int x = IntegerArgumentType.getInteger(context, "x");
                                            int y = IntegerArgumentType.getInteger(context, "y");
                                            ServerPlayerEntity player = context.getSource().getPlayer();
                                            ServerPlayNetworking.send(player, new WindowEffectsPayload("moveby", x, y, 0F, false));
                                            return 1;
                                        }))))
                .then(literal("move")
                        .then(argument("x", IntegerArgumentType.integer())
                                .then(argument("y", IntegerArgumentType.integer())
                                        .executes(context -> {
                                            int x = IntegerArgumentType.getInteger(context, "x");
                                            int y = IntegerArgumentType.getInteger(context, "y");
                                            ServerPlayerEntity player = context.getSource().getPlayer();
                                            ServerPlayNetworking.send(player, new WindowEffectsPayload("move", x, y, 0F, false));
                                            return 1;
                                        }))))
                .then(literal("resize")
                        .then(argument("x", IntegerArgumentType.integer())
                                .then(argument("y", IntegerArgumentType.integer())
                                        .executes(context -> {
                                            int x = IntegerArgumentType.getInteger(context, "x");
                                            int y = IntegerArgumentType.getInteger(context, "y");
                                            ServerPlayerEntity player = context.getSource().getPlayer();
                                            ServerPlayNetworking.send(player, new WindowEffectsPayload("resize", x, y, 0F, false));
                                            return 1;
                                        }))))
                .then(literal("lag")
                        .then(argument("ms", IntegerArgumentType.integer())
                                .executes(context -> {
                                    int x = IntegerArgumentType.getInteger(context, "ms");
                                    ServerPlayerEntity player = context.getSource().getPlayer();
                                    ServerPlayNetworking.send(player, new WindowEffectsPayload("lag", x, 0, 0F, false));
                                    return 1;
                                })));
    }
}