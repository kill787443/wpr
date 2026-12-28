package org.kill.wpr.client.glfwtools;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class GlfwToolsCommand {
    public static LiteralArgumentBuilder<FabricClientCommandSource> branch() {
        return literal("glfwtools")
                .then(literal("fullscreen")
                        .then(argument("boolean", BoolArgumentType.bool())
                                .executes(context -> {
                                    boolean boo = BoolArgumentType.getBool(context, "boolean");
                                    WindowEffects.setFullscreen(boo);
                                    return 1;
                                })))
                .then(literal("maximize")
                        .then(argument("boolean", BoolArgumentType.bool())
                                .executes(context -> {
                                    boolean boo = BoolArgumentType.getBool(context, "boolean");
                                    WindowEffects.setMaximized(boo);
                                    return 1;
                                })))
                .then(literal("moveby")
                        .then(argument("x", IntegerArgumentType.integer())
                                .then(argument("y", IntegerArgumentType.integer())
                                        .executes(context -> {
                                            int x = IntegerArgumentType.getInteger(context, "x");
                                            int y = IntegerArgumentType.getInteger(context, "y");
                                            WindowEffects.moveBy(x, y);
                                            return 1;
                                        }))))
                .then(literal("move")
                        .then(argument("x", IntegerArgumentType.integer())
                                .then(argument("y", IntegerArgumentType.integer())
                                        .executes(context -> {
                                            int x = IntegerArgumentType.getInteger(context, "x");
                                            int y = IntegerArgumentType.getInteger(context, "y");
                                            WindowEffects.move(x, y);
                                            return 1;
                                        }))))
                .then(literal("resize")
                        .then(argument("x", IntegerArgumentType.integer())
                                .then(argument("y", IntegerArgumentType.integer())
                                        .executes(context -> {
                                            int x = IntegerArgumentType.getInteger(context, "x");
                                            int y = IntegerArgumentType.getInteger(context, "y");
                                            WindowEffects.resize(x, y);
                                            return 1;
                                        }))))
                .then(literal("restore")
                        .executes(context -> {
                            WindowEffects.restore();
                            return 1;
                        }))
                .then(literal("shake")
                        .then(argument("ticks", IntegerArgumentType.integer())
                                .then(argument("intensity", FloatArgumentType.floatArg())
                                        .then(argument("controlled", BoolArgumentType.bool())
                                                .then(argument("everyNticks", IntegerArgumentType.integer())
                                                        .executes(context -> {
                                                            int ticks = IntegerArgumentType.getInteger(context, "ticks");
                                                            float intensity = FloatArgumentType.getFloat(context, "intensity");
                                                            boolean controlled = BoolArgumentType.getBool(context, "controlled");
                                                            int eNt = IntegerArgumentType.getInteger(context, "everyNticks");
                                                            WindowEffects.shake(ticks, intensity, controlled, eNt);
                                                            return 1;
                                                        }))))));

    }
}