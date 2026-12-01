package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.*;

public abstract class CopycatSplitShaftModelCore extends CopycatFunctionalModelCore {

  @Override
  protected AssemblyTransform getTransform(BlockState state) {
    return switch (state.getValue(BlockStateProperties.AXIS)) {
      case X -> t -> t.rotateZ(90);
      case Y -> t -> {};
      case Z -> t -> t.rotateX(90);
    };
  }

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    piece(context, transform, NORTH | SOUTH | EAST | WEST, 0, 0, 0, 16, 16, 16);
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    piece(context, transform, UP | DOWN, 0, 0, 0, 16, 16, 16);
  }
}
