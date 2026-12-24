package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;

public class CopycatEncasingShaftModelCore extends _CopycatFunctionalModelCore {
  public CopycatEncasingShaftModelCore(GroupModel groups) {
    super(groups, ShaftModelRotation::getOriginalRotation, ShaftModelRotation::getCopycatRotation);
  }
}
