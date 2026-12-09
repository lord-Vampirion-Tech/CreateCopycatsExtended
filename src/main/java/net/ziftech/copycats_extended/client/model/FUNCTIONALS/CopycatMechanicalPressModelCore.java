package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;

import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_PRESS.CopycatMechanicalPressBlock;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatMechanicalPressModelCore extends _CopycatFunctionalModelCore {
  public CopycatMechanicalPressModelCore(GroupModel groups) {
    super(groups, CopycatMechanicalPressBlock.TRUE_UV,
      CopycatMechanicalPressModelCore::getOriginalRotation,
      CopycatMechanicalPressModelCore::getCopycatRotation);
  }

  private static int getYRotation(BlockState state) {
    return switch (state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING)) {
      case EAST -> 90;
      case SOUTH -> 180;
      case WEST -> 270;
      default -> 0;
    };
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    return rotate(pivot(8, 8, 8), angle(0, getYRotation(state), 0));
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    int yRotation = getYRotation(state);
    return transform -> transform.rotateY(yRotation);
  }
}
