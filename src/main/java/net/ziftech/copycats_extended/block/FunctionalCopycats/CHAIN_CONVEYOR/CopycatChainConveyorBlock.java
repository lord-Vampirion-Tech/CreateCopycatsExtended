package net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR;

import com.copycatsplus.copycats.foundation.copycat.CCWaterloggedCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;

import com.simibubi.create.content.contraptions.StructureTransform;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatProperties;
import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatChainConveyorBlock extends CCWaterloggedCopycatBlock {
  public static final net.minecraft.world.level.block.state.properties.BooleanProperty TRUE_UV =
    FunctionalCopycatProperties.TRUE_UV;

  public CopycatChainConveyorBlock(Properties properties) {
    super(properties);
    registerDefaultState(defaultBlockState().setValue(TRUE_UV, false));
  }

  @Override
  public BlockState transform(BlockState blockState, StructureTransform structureTransform) {
    return blockState;
  }

  protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
    super.createBlockStateDefinition(builder.add(TRUE_UV));
  }

  @Override
  public BlockEntityType<? extends CCCopycatBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_CHAIN_CONVEYOR.get();
  }
}
