package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatDrillModelCore extends _CopycatFunctionalModelCore {
  private static final AssemblyTransform[] TRANSFORMS = {
    t -> t.flipY(true),
    t -> {
    },
    t -> t.rotateX(90),
    t -> {
      t.rotateX(-90);
      t.rotateZ(180);
    },
    t -> {
      t.rotateZ(-90);
      t.rotateX(90);
    },
    t -> {
      t.rotateZ(90);
      t.rotateX(90);
    }
  };

  public CopycatDrillModelCore(GroupModel groups) {
    super(groups, CopycatDrillModelCore::getFacingQuadTransform,
      CopycatDrillModelCore::getFacingTransform);
  }

  private static AssemblyTransform getFacingTransform(BlockState state) {
    return TRANSFORMS[state.getValue(CopycatDrillBlock.FACING).ordinal()];
  }

  private static QuadTransform getFacingQuadTransform(BlockState state) {
    Direction facing = state.getValue(CopycatDrillBlock.FACING);
    return switch (facing) {
      case DOWN -> (quad, sprite) -> {
        quad.flipY(true);
        return true;
      };
      case UP -> (quad, sprite) -> true;
      case NORTH -> rotate(pivot(8, 8, 8), angle(-90, 0, 0));
      case SOUTH -> rotate(pivot(8, 8, 8), angle(-90, 180, 0));
      case WEST -> rotate(pivot(8, 8, 8), angle(-90, 90, 0));
      case EAST -> rotate(pivot(8, 8, 8), angle(-90, -90, 0));
    };
  }
}
