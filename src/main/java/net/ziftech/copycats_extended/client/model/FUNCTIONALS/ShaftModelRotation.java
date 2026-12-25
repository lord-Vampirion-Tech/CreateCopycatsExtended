package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

final class ShaftModelRotation {
  private ShaftModelRotation() {
  }

  static QuadTransform getOriginalRotation(BlockState state) {
    Direction.Axis axis = state.getValue(com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock.AXIS);
    return rotate(pivot(8, 8, 8),
      angle(axis == Direction.Axis.Y ? -90 : 0, axis == Direction.Axis.X ? 90 : 0, 0));
  }

  static AssemblyTransform getCopycatRotation(BlockState state) {
    Direction.Axis axis = state.getValue(com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock.AXIS);
    return transform -> {
      transform.rotateY(axis == Direction.Axis.X ? -90 : 0);
      transform.rotateX(axis == Direction.Axis.Y ? 90 : 0);
    };
  }
}
