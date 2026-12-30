package org.kill.wpr.blocks;

import net.minecraft.block.*;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class FakeBlock extends Block {

    public FakeBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected int getOpacity(BlockState state, BlockView world, BlockPos pos) {
        return 15;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }


    public static BlockSettings create() {
        return new BlockSettings();
    }

    public static class BlockSettings {
        private final Settings base = Settings.create()
                .strength(-1.0F, 3600000.0F)
                .dropsNothing()
                .allowsSpawning(Blocks::never)
                .suffocates(Blocks::never)
                .blockVision(Blocks::never);

        public BlockSettings mapColor(MapColor color) {
            base.mapColor(color);
            return this;
        }

        public FakeBlock build() {
            return new FakeBlock(base);
        }
    }
}