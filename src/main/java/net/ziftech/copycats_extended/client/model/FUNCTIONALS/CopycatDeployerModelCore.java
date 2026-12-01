package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DEPLOYER.CopycatDeployerBlock;

public class CopycatDeployerModelCore extends CopycatFunctionalModelCore {

  @Override
  protected BlockState getOriginalState(BlockState state) {
    return AllBlocks.DEPLOYER.get().defaultBlockState()
      .setValue(DeployerBlock.FACING, state.getValue(CopycatDeployerBlock.FACING))
      .setValue(DeployerBlock.AXIS_ALONG_FIRST_COORDINATE,
        state.getValue(CopycatDeployerBlock.AXIS_ALONG_FIRST_COORDINATE));
  }

  @Override
  protected AssemblyTransform getTransform(BlockState state) {
    Direction facing = state.getValue(DeployerBlock.FACING);
    boolean alongFirst = state.getValue(DeployerBlock.AXIS_ALONG_FIRST_COORDINATE);
    int x = 0;
    int y = 0;

    if (!alongFirst) {
      switch (facing) {
        case DOWN -> { x = 270; y = 90; }
        case EAST -> y = 270;
        case NORTH -> y = 180;
        case UP -> { x = 90; y = 90; }
        case WEST -> y = 90;
        default -> {}
      }
    } else {
      switch (facing) {
        case DOWN -> x = 270;
        case EAST -> y = 270;
        case NORTH -> y = 180;
        case UP -> x = 90;
        case WEST -> y = 90;
        default -> {}
      }
    }

    final int rotationX = x;
    final int rotationY = y;
    return t -> {
      if (rotationX != 0)
        t.rotateX(rotationX);
      if (rotationY != 0)
        t.rotateY(rotationY);
    };
  }

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    context.assemblePiece(transform, vec3(0, 0, 0), aabb(16, 16, 16), cull(0));
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
  }
}
