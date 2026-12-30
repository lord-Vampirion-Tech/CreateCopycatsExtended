package net.ziftech.copycats_extended.client.model.FUNCTIONALS.Create_Connected;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatParallelGearboxModelCore extends _CopycatFunctionalModelCore {
  public CopycatParallelGearboxModelCore(GroupModel groups) {
    super(groups, CopycatParallelGearboxModelCore::getOriginalRotation, CopycatParallelGearboxModelCore::getCopycatRotation);
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
    return rotate(pivot(8, 8, 8),
      angle(axis == Direction.Axis.Y ? 0 : 90,
        axis == Direction.Axis.X ? 90 : axis == Direction.Axis.Z ? 180 : 0, 0));
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    return transform -> {
      Direction.Axis axis = state.getValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS);
      transform.rotateX(axis == Direction.Axis.Y ? 0 : 90);
      transform.rotateY(axis == Direction.Axis.X ? 90 : axis == Direction.Axis.Z ? 180 : 0);
    };
  }
}
