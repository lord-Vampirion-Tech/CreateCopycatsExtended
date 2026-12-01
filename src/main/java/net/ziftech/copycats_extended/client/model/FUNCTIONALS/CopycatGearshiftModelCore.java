package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlock;

import net.minecraft.world.level.block.state.BlockState;

public class CopycatGearshiftModelCore extends CopycatSplitShaftModelCore {

  @Override
  protected BlockState getOriginalState(BlockState state) {
    return AllBlocks.GEARSHIFT.get().defaultBlockState()
      .setValue(GearshiftBlock.AXIS, state.getValue(GearshiftBlock.AXIS))
      .setValue(GearshiftBlock.POWERED, state.getValue(GearshiftBlock.POWERED));
  }
}
