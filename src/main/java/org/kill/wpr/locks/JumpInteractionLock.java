package org.kill.wpr.locks;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.kill.wpr.util.ZoneChecker;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class JumpInteractionLock implements AttackBlockCallback, UseBlockCallback,
        UseItemCallback, AttackEntityCallback, UseEntityCallback {

    private static final long LOCK_TICKS = 100L;

    private final Map<UUID, Long> unlockAt = new ConcurrentHashMap<>();

    public static void register() {
        JumpInteractionLock lock = new JumpInteractionLock();
        AttackBlockCallback.EVENT.register(lock);
        UseBlockCallback.EVENT.register(lock);
        UseItemCallback.EVENT.register(lock);
        AttackEntityCallback.EVENT.register(lock);
        UseEntityCallback.EVENT.register(lock);
        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> lock.unlockAt.remove(handler.player.getUuid()));
    }

    private boolean locked(World world, PlayerEntity player) {
        if (world.isClient || world.getServer() == null) {return false;}
        long now = world.getServer().getTicks();
        if (now < unlockAt.getOrDefault(player.getUuid(), 0L)) {return true;}
        if (ZoneChecker.isInJumpMarker(world, player)) {
            unlockAt.put(player.getUuid(), now + LOCK_TICKS);
            return true;
        }
        return false;
    }

    @Override
    public ActionResult interact(PlayerEntity player, World world, Hand hand, BlockPos pos, Direction direction) {
        return locked(world, player) ? ActionResult.FAIL : ActionResult.PASS;
    }

    @Override
    public ActionResult interact(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
        return locked(world, player) ? ActionResult.FAIL : ActionResult.PASS;
    }

    @Override
    public TypedActionResult<ItemStack> interact(PlayerEntity player, World world, Hand hand) {
        return locked(world, player)
                ? TypedActionResult.fail(player.getStackInHand(hand))
                : TypedActionResult.pass(player.getStackInHand(hand));
    }

    @Override
    public ActionResult interact(PlayerEntity player, World world, Hand hand, Entity entity, EntityHitResult hitResult) {
        return locked(world, player) ? ActionResult.FAIL : ActionResult.PASS;
    }
}