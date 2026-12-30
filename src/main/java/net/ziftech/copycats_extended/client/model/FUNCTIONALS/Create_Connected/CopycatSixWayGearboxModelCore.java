package net.ziftech.copycats_extended.client.model.FUNCTIONALS.Create_Connected;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatGearshiftModelCore;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatSixWayGearboxModelCore extends CopycatGearshiftModelCore {
  public CopycatSixWayGearboxModelCore(GroupModel groups) {
    //TODO починить это
    super(groups, CopycatParallelGearboxModelCore::getOriginalRotation,
      CopycatParallelGearboxModelCore::getCopycatRotation);
  }

}
