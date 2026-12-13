package net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR;

import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatChainConveyorBlockEntity extends CCCopycatBlockEntity {
  public CopycatChainConveyorBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.COPYCAT_CHAIN_CONVEYOR.get(), pos, state);
  }
}
