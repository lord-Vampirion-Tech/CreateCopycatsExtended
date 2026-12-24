package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.simibubi.create.content.kinetics.transmission.ClutchBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;


public class CopycatClutchModelCore extends _CopycatFunctionalModelCore {
  private final BakedModel originalUnpowered;
  private final BakedModel originalPowered;

  public CopycatClutchModelCore(GroupModel unpoweredGroups, BakedModel originalPowered) {
    super(unpoweredGroups, state -> ShaftModelRotation.getOriginalRotation(state, ClutchBlock.AXIS),
      state -> ShaftModelRotation.getCopycatRotation(state, ClutchBlock.AXIS));
    this.originalUnpowered = unpoweredGroups.originalModel();
    this.originalPowered = originalPowered;
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return state.getValue(ClutchBlock.POWERED) ? originalPowered : originalUnpowered;
  }
}
