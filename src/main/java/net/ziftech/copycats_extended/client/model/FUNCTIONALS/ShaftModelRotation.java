package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

final class ShaftModelRotation {
  private ShaftModelRotation() {}

  static QuadTransform getOriginalRotation(BlockState state, Property<Direction.Axis> axisProperty) {
    Direction.Axis axis = state.getValue(axisProperty);
    return rotate(pivot(8, 8, 8),
      angle(axis == Direction.Axis.Z ? 0 : 90, 0, axis == Direction.Axis.Y ? 0 : 90));
  }

  static AssemblyTransform getCopycatRotation(BlockState state, Property<Direction.Axis> axisProperty) {
    Direction.Axis axis = state.getValue(axisProperty);
    return transform -> {
      transform.rotateX(axis == Direction.Axis.Z ? 0 : 90);
      transform.rotateZ(axis == Direction.Axis.Y ? 0 : 90);
    };
  }
}
