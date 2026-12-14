package org.kill.wpr.locks;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.kill.wpr.util.ZoneChecker;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class JumpInteractionLock implements AttackBlockCallback, UseBlockCallback, UseItemCallback {

    Map<UUID, Long> unlockAt = new ConcurrentHashMap<>();

    private boolean locked(World world, PlayerEntity player) {
        if (world.getTime() <= unlockAt.getOrDefault(player.getUuid(), 0L)) {return true;}
        if (ZoneChecker.isInJumpMarker(world, player)) {unlockAt.put(player.getUuid(), (world.getTime() + 60L)); return true;}
        return false;
    }

    @Override
    public ActionResult interact(PlayerEntity player, World world, Hand hand, BlockPos pos, Direction direction) {
        if (locked(world, player)) {return ActionResult.FAIL;}
        return ActionResult.PASS;
    }

    @Override
    public ActionResult interact(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
        if (locked(world, player)) {return ActionResult.FAIL;}
        return ActionResult.PASS;
    }

    @Override
    public TypedActionResult<ItemStack> interact(PlayerEntity player, World world, Hand hand) {
        if (locked(world, player)) {return TypedActionResult.fail(player.getStackInHand(hand));}
        return TypedActionResult.pass(player.getStackInHand(hand));
    }
}
