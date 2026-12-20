package org.kill.wpr.client.xaero;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class XaeroCompat {
    public static final Identifier NO_MINIMAP = Identifier.of("xaerominimap", "no_minimap");
    public static final Identifier NO_WORLD_MAP = Identifier.of("xaeroworldmap", "no_world_map");

    public static void tick(ClientPlayerEntity player) {
        boolean inWpr = player.getEntityWorld().getRegistryKey().getValue().getNamespace().equals("wpr");
        applyOrRemove(player, NO_MINIMAP, inWpr);
        applyOrRemove(player, NO_WORLD_MAP, inWpr);
    }

    public static void applyOrRemove(ClientPlayerEntity player, Identifier id, boolean apply) {
        var effect = Registries.STATUS_EFFECT.getEntry(id);
        if (effect.isEmpty()) return;
        if (apply) {
            if (!player.hasStatusEffect(effect.get()))
                player.addStatusEffect(new StatusEffectInstance(effect.get(), -1, 0, true, false, false));
        } else {
            player.removeStatusEffect(effect.get());
        }
    }
}
