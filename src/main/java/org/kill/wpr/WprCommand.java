package org.kill.wpr;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.kill.wpr.commands.HallucinationCommand;
import org.kill.wpr.commands.SanityCommand;
import org.kill.wpr.commands.WindowEffectsServerCommand;

import static net.minecraft.server.command.CommandManager.literal;

public class WprCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {dispatcher.register(literal("wpr").requires(source -> source.hasPermissionLevel(2)).then(SanityCommand.branch()));});
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {dispatcher.register(literal("wpr").requires(source -> source.hasPermissionLevel(2)).then(HallucinationCommand.branch()));});
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {dispatcher.register(literal("wpr").requires(source -> source.hasPermissionLevel(2)).then(WindowEffectsServerCommand.branch()));});
    }

}
