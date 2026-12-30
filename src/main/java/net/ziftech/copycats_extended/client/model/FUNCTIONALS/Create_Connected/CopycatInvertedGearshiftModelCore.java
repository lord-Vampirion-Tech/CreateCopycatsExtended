package net.ziftech.copycats_extended.client.model.FUNCTIONALS.Create_Connected;

import com.simibubi.create.content.kinetics.transmission.GearshiftBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.ShaftModelRotation;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;


public class CopycatInvertedGearshiftModelCore extends _CopycatFunctionalModelCore {
  private final BakedModel originalUnpowered;
  private final BakedModel originalPowered;

  public CopycatInvertedGearshiftModelCore(GroupModel unpoweredGroups, BakedModel originalPowered) {
    super(unpoweredGroups, ShaftModelRotation::getOriginalRotation,
      ShaftModelRotation::getCopycatRotation);
    this.originalUnpowered = unpoweredGroups.originalModel();
    this.originalPowered = originalPowered;
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return state.getValue(GearshiftBlock.POWERED) ? originalPowered : originalUnpowered;
  }
}
