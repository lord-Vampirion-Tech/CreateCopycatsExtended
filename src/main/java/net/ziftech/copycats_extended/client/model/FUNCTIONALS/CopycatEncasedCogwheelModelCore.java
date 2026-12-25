package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;

public class CopycatEncasedCogwheelModelCore extends _CopycatFunctionalModelCore {
  public CopycatEncasedCogwheelModelCore(GroupModel groups) {
    super(groups, ShaftModelRotation::getOriginalRotation, ShaftModelRotation::getCopycatRotation);
  }

  @Override
  protected boolean useFullOriginalSelection() {
    return true;
  }
}
