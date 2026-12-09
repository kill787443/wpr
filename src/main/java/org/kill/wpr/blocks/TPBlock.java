package org.kill.wpr.blocks;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.entity.Entity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;
import org.kill.wpr.worldgen.Destination;
import org.kill.wpr.worldgen.DestinationLoader;

import java.util.Optional;

public class TPBlock extends Block {
    private final RegistryKey<World> targetDimension;

    public TPBlock(Settings settings, RegistryKey<World> targetDimension) {
        super(settings);
        this.targetDimension = targetDimension;
    }

    @Override
    protected void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        if (!world.isClient && entity instanceof ServerPlayerEntity player && targetDimension != null) {
            ServerWorld destWorld = player.getServer().getWorld(targetDimension);

            if (destWorld != null && world != destWorld) {
                Optional<Destination> dest = DestinationLoader.DESTINATIONS.stream()
                        .filter(d -> d.dimension().equals(targetDimension.getValue()))
                        .findFirst();

                int targetY = dest.isPresent() ? dest.get().y() : 64;

                int startX = (int) entity.getX();
                int startZ = (int) entity.getZ();
                BlockPos safePos = null;
                int maxRadius = 10;

                for (int r = 0; r <= maxRadius; r++) {
                    for (int x = -r; x <= r; x++) {
                        for (int z = -r; z <= r; z++) {
                            if (Math.abs(x) == r || Math.abs(z) == r) {
                                BlockPos checkPos = new BlockPos(startX + x, targetY, startZ + z);
                                boolean feetAir = destWorld.getBlockState(checkPos).isAir();
                                boolean headAir = destWorld.getBlockState(checkPos.up()).isAir();

                                if (feetAir && headAir) {
                                    safePos = checkPos;
                                    break;
                                }
                            }
                        }
                        if (safePos != null) break;
                    }
                    if (safePos != null) break;
                }

                if (safePos != null) {
                    player.teleportTo(new TeleportTarget(
                            destWorld,
                            Vec3d.ofBottomCenter(safePos),
                            Vec3d.ZERO,
                            player.getYaw(),
                            player.getPitch(),
                            TeleportTarget.NO_OP
                    ));
                } else {
                    player.teleportTo(new TeleportTarget(
                            destWorld,
                            Vec3d.ofBottomCenter(new BlockPos(startX, targetY, startZ)),
                            Vec3d.ZERO,
                            player.getYaw(),
                            player.getPitch(),
                            TeleportTarget.NO_OP
                    ));
                }
            }
        }
    }

    public static TriggerSettings create() {
        return new TriggerSettings();
    }

    public static class TriggerSettings {
        private final AbstractBlock.Settings base = AbstractBlock.Settings.create()
                .mapColor(MapColor.WHITE)
                .strength(-1.0F, 3600000.0F)
                .dropsNothing()
                .allowsSpawning(Blocks::never)
                .noCollision()
                .luminance(state -> 15);

        private RegistryKey<World> dimension;

        public TriggerSettings mapColor(MapColor color) {
            base.mapColor(color);
            return this;
        }

        public TriggerSettings onEnter(RegistryKey<World> dimension) {
            this.dimension = dimension;
            return this;
        }

        public TPBlock build() {
            return new TPBlock(base, dimension);
        }
    }
}