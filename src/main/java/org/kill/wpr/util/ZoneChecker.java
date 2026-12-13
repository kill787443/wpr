package org.kill.wpr.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import org.kill.wpr.blocks.ModBlocks;
import org.kill.wpr.worldgen.ModDimensions;

import java.util.Objects;

public class ZoneChecker {

    public static boolean isInJumpMarker(World world, PlayerEntity player) {
        boolean isInJump = (Objects.equals(world.getRegistryKey(), ModDimensions.JUMP));
        boolean isInMarker = (world.getBlockState(player.getBlockPos()).getBlock() == ModBlocks.JUMPMARKER);

        return (isInJump && isInMarker && player.isOnGround());
    }

    public static boolean isInPreJumpMarker(World world, PlayerEntity player) {
        boolean isInJump = (Objects.equals(world.getRegistryKey(), ModDimensions.JUMP));
        boolean isInMarker = (world.getBlockState(player.getBlockPos()).getBlock() == ModBlocks.PREJUMPMARKER);

        return (isInJump && isInMarker && player.isOnGround());
    }

}
