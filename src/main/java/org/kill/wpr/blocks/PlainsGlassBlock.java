package org.kill.wpr.blocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.util.math.BlockPos;
public class PlainsGlassBlock extends BlockWithEntity {
 public static final MapCodec<PlainsGlassBlock> CODEC = createCodec(PlainsGlassBlock::new);
 public PlainsGlassBlock(Settings s){super(s);}

 @Override
 protected MapCodec<? extends BlockWithEntity> getCodec() {
  return CODEC;
 }

 public BlockEntity createBlockEntity(BlockPos p,BlockState s){return new PlainsGlassBlockEntity(p,s);}
 public BlockRenderType getRenderType(BlockState s){return BlockRenderType.MODEL;}
}
