package net.ziftech.copycats_extended.client.model.TEST_FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.*;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;
import static net.ziftech.copycats_extended.utility.QuadTransformHelper.notFace;

public class TEST_CopycatDrillModelCore extends TEST_CopycatFunctionalModelCore {
  private static QuadTransform getFacingTransform(Direction facing) {
    return switch (facing) {
      case DOWN -> (quad, sprite) -> {
        quad.flipY(true);
        return true;
      };
      case UP -> (quad, sprite) -> true;
      case NORTH -> rotate(pivot(8, 8, 8), angle(-90, 0, 0));
      case SOUTH -> rotate(pivot(8, 8, 8), angle(90, 0, 0));
      case WEST -> rotate(pivot(8, 8, 8), angle(0, 0, 90));
      case EAST -> rotate(pivot(8, 8, 8), angle(0, 0, -90));
    };
  }

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    context.assemblePiece(
      AssemblyTransform.IDENTITY,
      vec3(0, 0, 0),
      aabb(16, 16, 16),
      cull(0),
      getFacingTransform(state.getValue(CopycatDrillBlock.FACING))
    );
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    AssemblyTransform t = getFacingAssemblyTransform(state.getValue(CopycatDrillBlock.FACING));

    piece(context, t, notFace(NORTH, DOWN), 5, 0, 0, 6, 7, 4);
    piece(context, t, notFace(SOUTH, DOWN), 5, 0, 12, 6, 7, 4);
    piece(context, t, notFace(WEST, DOWN), 0, 0, 5, 4, 7, 6);
    piece(context, t, notFace(EAST, DOWN), 12, 0, 5, 4, 7, 6);

    piece(context, t, notFace(DOWN, WEST, NORTH), 0, 0, 0, 5, 7, 5);
    piece(context, t, notFace(DOWN, WEST, SOUTH), 0, 0, 11, 5, 7, 5);
    piece(context, t, notFace(DOWN, EAST, NORTH), 11, 0, 0, 5, 7, 5);
    piece(context, t, notFace(DOWN, EAST, SOUTH), 11, 0, 11, 5, 7, 5);

    piece(context, t, notFace(WEST, NORTH), 0, 7, 0, 3, 1, 3);
    piece(context, t, notFace(WEST, SOUTH), 0, 7, 13, 3, 1, 3);
    piece(context, t, notFace(EAST, NORTH), 13, 7, 0, 3, 1, 3);
    piece(context, t, notFace(EAST, SOUTH), 13, 7, 13, 3, 1, 3);
  }

  private static AssemblyTransform getFacingAssemblyTransform(Direction facing) {
    return switch (facing) {
      case DOWN -> t -> t.flipY(true);
      case UP -> t -> {};
      case NORTH -> t -> t.rotateX(90);
      case SOUTH -> t -> t.rotateX(-90);
      case WEST -> t -> t.rotateZ(-90);
      case EAST -> t -> t.rotateZ(90);
    };
  }
}
