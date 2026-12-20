package org.kill.wpr.util;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.kill.wpr.worldgen.ModDimensions;

public class UpdateInfestedSpeed {
    private static final Identifier SPEED_ID = Identifier.of("wpr", "speed");

    private static void updateSpeed(ServerPlayerEntity player) {
        EntityAttributeInstance speedAttr = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (speedAttr == null) return;

        if (player.getWorld().getRegistryKey() == ModDimensions.INFESTED) {
            speedAttr.overwritePersistentModifier(new EntityAttributeModifier(
                    SPEED_ID,
                    0.3,
                    EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
            ));
        } else {
            speedAttr.removeModifier(SPEED_ID);
        }
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            updateSpeed(handler.player);
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            updateSpeed(player);
        });
    }
}
