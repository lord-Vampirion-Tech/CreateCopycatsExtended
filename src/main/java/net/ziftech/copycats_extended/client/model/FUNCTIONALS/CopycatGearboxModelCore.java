package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX.CopycatGearboxBlock;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatGearboxModelCore extends _CopycatFunctionalModelCore {
  public CopycatGearboxModelCore(GroupModel groups) {
    super(groups, CopycatGearboxBlock.TRUE_UV,
      CopycatGearboxModelCore::getOriginalRotation,
      CopycatGearboxModelCore::getCopycatRotation);
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    Direction.Axis axis = state.getValue(GearboxBlock.AXIS);
    return rotate(pivot(8, 8, 8),
      angle(axis == Direction.Axis.Y ? 0 : 90,
        axis == Direction.Axis.X ? 90 : axis == Direction.Axis.Z ? 180 : 0, 0));
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    return transform -> {
      Direction.Axis axis = state.getValue(GearboxBlock.AXIS);
      transform.rotateX(axis == Direction.Axis.Y ? 0 : 90);
      transform.rotateY(axis == Direction.Axis.X ? 90 : axis == Direction.Axis.Z ? 180 : 0);
    };
  }
}
