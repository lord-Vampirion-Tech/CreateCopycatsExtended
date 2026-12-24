package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.saw.SawBlock;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.SAW.CopycatSawBlock;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatSawModelCore extends _CopycatFunctionalModelCore {
  public CopycatSawModelCore(GroupModel groups) {
    super(groups, CopycatSawModelCore::getOriginalRotation,
      CopycatSawModelCore::getCopycatRotation);
  }

  private static int getOriginalYRotation(BlockState state) {
    Direction facing = state.getValue(CopycatSawBlock.FACING);
    boolean axisAlongFirst = state.getValue(CopycatSawBlock.AXIS_ALONG_FIRST_COORDINATE);
    boolean flipped = state.getValue(SawBlock.FLIPPED);
    if (facing.getAxis().isVertical()) {
      if (!axisAlongFirst)
        return flipped ? (facing == Direction.DOWN ? 0 : 180) : (facing == Direction.DOWN ? 180 : 0);
      int rotation = facing == Direction.DOWN ? -90 : 90;
      return flipped ? -rotation : rotation;
    }
    return switch (facing) {
      case NORTH -> 180;
      case SOUTH -> 0;
      case WEST -> -90;
      case EAST -> 90;
      default -> 0;
    };
  }

  private static int getCopycatYRotation(BlockState state) {
    Direction facing = state.getValue(CopycatSawBlock.FACING);
    boolean axisAlongFirst = state.getValue(CopycatSawBlock.AXIS_ALONG_FIRST_COORDINATE);
    boolean flipped = state.getValue(SawBlock.FLIPPED);
    if (facing.getAxis().isVertical()) {
      if (!axisAlongFirst)
        return flipped ? (facing == Direction.DOWN ? 0 : 180) : (facing == Direction.DOWN ? 180 : 0);
      int rotation = facing == Direction.DOWN ? 90 : -90;
      return flipped ? -rotation : rotation;
    }
    return switch (facing) {
      case NORTH -> 180;
      case SOUTH -> 0;
      case WEST -> 90;
      case EAST -> -90;
      default -> 0;
    };
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    return rotate(pivot(8, 8, 8),
      angle(state.getValue(CopycatSawBlock.FACING) == Direction.DOWN ? 180 : 0,
        getOriginalYRotation(state), 0));
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    int xRotation = state.getValue(CopycatSawBlock.FACING) == Direction.DOWN ? 180 : 0;
    int yRotation = getCopycatYRotation(state);
    return transform -> {
      transform.rotateX(xRotation);
      transform.rotateY(yRotation);
    };
  }
}
