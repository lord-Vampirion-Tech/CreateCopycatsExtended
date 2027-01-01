package net.ziftech.copycats_extended.client.model.FUNCTIONALS.Create_Connected;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.ChainDriveModelRotation;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;

public class CopycatChainCogwheelModelCore extends _CopycatFunctionalModelCore {
  public CopycatChainCogwheelModelCore(GroupModel groups) {
    super(groups, ChainDriveModelRotation::getOriginalRotation,
      ChainDriveModelRotation::getCopycatRotation);
  }
}
