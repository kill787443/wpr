package org.kill.wpr.blocks;

import net.minecraft.block.*;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class MarkerBlock extends Block {

    public MarkerBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.INVISIBLE;
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }

    @Override
    protected void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        // sum logic here later...
    }

    public static MarkerSettings create() {
        return new MarkerSettings();
    }

    public static class MarkerSettings {
        private final Settings base = Settings.create()
                .strength(-1.0F, 3600000.0F)
                .dropsNothing()
                .allowsSpawning(Blocks::never)
                .nonOpaque()
                .suffocates(Blocks::never)
                .blockVision(Blocks::never)
                .noCollision();

        public MarkerSettings mapColor(MapColor color) {
            base.mapColor(color);
            return this;
        }

        public MarkerBlock build() {
            return new MarkerBlock(base);
        }
    }
}