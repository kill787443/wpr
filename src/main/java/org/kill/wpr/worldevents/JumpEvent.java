package org.kill.wpr.worldevents;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import org.kill.wpr.entities.ModEntities;
import org.kill.wpr.entities.OpticJumpEntity;
import org.kill.wpr.util.ZoneChecker;
import org.kill.wpr.worldgen.ModDimensions;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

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

            if (ticks == 50) {
                player.tryEatFood(world, ItemStack.EMPTY);

                OpticJumpEntity entity = ModEntities.OPTICJUMP.create(world);
                if (entity == null) continue;

                entity.refreshPositionAndAngles(Math.floor(player.getX())+0.5, player.getY()-5, Math.floor(player.getZ())+6.5, 0, 0);
                entity.setPersistent();
                entity.startCutscene(player, player.getY());
                world.spawnEntity(entity);
                playerHasntSeenMessage.put(uuid, true);
            }
        }
    }
}
