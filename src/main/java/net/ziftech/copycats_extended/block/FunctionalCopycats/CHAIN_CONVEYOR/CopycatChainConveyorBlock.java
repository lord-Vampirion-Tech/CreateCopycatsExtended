package net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR;

import com.copycatsplus.copycats.foundation.copycat.CCWaterloggedCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;

import com.simibubi.create.content.contraptions.StructureTransform;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatProperties;
import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatChainConveyorBlock extends CCWaterloggedCopycatBlock {
  public static final BooleanProperty TRUE_UV = FunctionalCopycatProperties.TRUE_UV;

  public CopycatChainConveyorBlock(Properties properties) {
    super(properties);
    registerDefaultState(defaultBlockState().setValue(TRUE_UV, false));
  }

  @Override
  public BlockState transform(BlockState blockState, StructureTransform structureTransform) {
    return blockState;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(TRUE_UV);
  }

  @Override
  public BlockEntityType<? extends CCCopycatBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_CHAIN_CONVEYOR.get();
  }
}
