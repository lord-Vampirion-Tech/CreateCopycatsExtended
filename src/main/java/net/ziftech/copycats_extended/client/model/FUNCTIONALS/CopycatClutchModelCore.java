package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.transmission.ClutchBlock;

import net.minecraft.world.level.block.state.BlockState;

public class CopycatClutchModelCore extends CopycatSplitShaftModelCore {

  @Override
  protected BlockState getOriginalState(BlockState state) {
    return AllBlocks.CLUTCH.get().defaultBlockState()
      .setValue(ClutchBlock.AXIS, state.getValue(ClutchBlock.AXIS))
      .setValue(ClutchBlock.POWERED, state.getValue(ClutchBlock.POWERED));
  }
}
