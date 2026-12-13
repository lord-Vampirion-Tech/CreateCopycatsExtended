package net.ziftech.copycats_extended.block;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.ziftech.copycats_extended.registry.ModBlockEntities;
import org.jetbrains.annotations.Nullable;

public class CopycatBaseBlock extends Block implements ICopycatBlock, EntityBlock {
  public CopycatBaseBlock(BlockBehaviour.Properties properties) {
    super(properties);
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new CopycatBaseBlockEntity(pos, state);
  }

  @Override
  public BlockEntityType<?> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_BASE.get();
  }

  @Override
  public BlockState getAppearance(
    BlockState state,
    BlockAndTintGetter level,
    BlockPos pos,
    Direction side,
    @Nullable BlockState queryState,
    @Nullable BlockPos queryPos
  ) {
    return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
  }
}
