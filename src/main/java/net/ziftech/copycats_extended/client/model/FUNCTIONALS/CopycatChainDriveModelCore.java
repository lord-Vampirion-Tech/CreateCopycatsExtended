package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;


public class CopycatChainDriveModelCore extends _CopycatFunctionalModelCore {

  public CopycatChainDriveModelCore(GroupModel groups) {
    super(groups, ChainDriveModelRotation::getOriginalRotation,
      ChainDriveModelRotation::getCopycatRotation);
  }


}