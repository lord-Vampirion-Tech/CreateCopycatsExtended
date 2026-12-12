package net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR;

import com.copycatsplus.copycats.foundation.copycat.CCWaterloggedCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;

import com.simibubi.create.content.contraptions.StructureTransform;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatChainConveyorBlock extends CCWaterloggedCopycatBlock {
  public CopycatChainConveyorBlock(Properties properties) {
    super(properties);
  }

  @Override
  public BlockState transform(BlockState blockState, StructureTransform structureTransform) {
    return blockState;
  }

  @Override
  public BlockEntityType<? extends CCCopycatBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_CHAIN_CONVEYOR.get();
  }
}
