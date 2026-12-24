package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.simibubi.create.content.kinetics.chainDrive.ChainGearshiftBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;


public class CopycatAdjustableChainGearshiftModelCore extends _CopycatFunctionalModelCore {
  private final BakedModel originalPowered;

  public CopycatAdjustableChainGearshiftModelCore(GroupModel unpoweredGroups, BakedModel originalPowered) {
    super(unpoweredGroups, ChainDriveModelRotation::getOriginalRotation,
      ChainDriveModelRotation::getCopycatRotation);
    this.originalPowered = originalPowered;
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return state.getValue(ChainGearshiftBlock.POWERED) ? originalPowered : super.getOriginalModel(state);
  }
}
