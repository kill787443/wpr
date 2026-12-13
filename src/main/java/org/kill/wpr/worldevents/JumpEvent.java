package org.kill.wpr.worldevents;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import org.kill.wpr.util.ZoneChecker;
import org.kill.wpr.worldgen.ModDimensions;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// TODO: add entity that kicks u off the column when ticks = 100 !!!!!!!!!!

public class JumpEvent implements ServerTickEvents.EndWorldTick {

    Map<UUID, Integer> playerTicksInMarker = new HashMap<>();
    Map<UUID, Integer> playerTicksInJump = new HashMap<>();
    Map<UUID, Boolean> playerHasntSeenMessage = new HashMap<>();

    @Override
    public void onEndTick(ServerWorld world) {
        if (!world.getRegistryKey().equals(ModDimensions.JUMP)) {return;}

        for (ServerPlayerEntity player : world.getPlayers()) {
            UUID uuid = player.getUuid();
            int ticks = 0;
            if (ZoneChecker.isInJumpMarker(world, player)) {
                playerTicksInMarker.put(uuid, ticks = playerTicksInMarker.getOrDefault(uuid, 0) + 1);
            }
            else {
                playerTicksInMarker.remove(uuid);
            }

            if (ZoneChecker.isInPreJumpMarker(world, player) && playerHasntSeenMessage.getOrDefault(uuid, true)) {
                player.sendMessage(Text.literal("{}{}{} jum p! come join u s !! !"));
                playerHasntSeenMessage.put(uuid, false);
            }

            if (ticks == 100) {
                player.sendMessage(Text.literal("hit now!"), false);
                playerHasntSeenMessage.put(uuid, true);
            }
        }
    }
}
