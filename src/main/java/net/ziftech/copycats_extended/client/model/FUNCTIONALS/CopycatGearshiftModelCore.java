package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.simibubi.create.content.kinetics.transmission.GearshiftBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;


public class CopycatGearshiftModelCore extends _CopycatFunctionalModelCore {
  private final BakedModel originalUnpowered;
  private final BakedModel originalPowered;

  public CopycatGearshiftModelCore(GroupModel unpoweredGroups, BakedModel originalPowered) {
    super(unpoweredGroups, state -> ShaftModelRotation.getOriginalRotation(state, GearshiftBlock.AXIS),
      state -> ShaftModelRotation.getCopycatRotation(state, GearshiftBlock.AXIS));
    this.originalUnpowered = unpoweredGroups.originalModel();
    this.originalPowered = originalPowered;
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return state.getValue(GearshiftBlock.POWERED) ? originalPowered : originalUnpowered;
  }
}
