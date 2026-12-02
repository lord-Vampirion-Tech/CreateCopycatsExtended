package net.ziftech.copycats_extended.client.model.TEST_FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableVec3;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.*;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;
import static net.ziftech.copycats_extended.utility.QuadTransformHelper.notFace;

public class TEST_CopycatDrillModelCore extends TEST_CopycatFunctionalModelCore {
  private static final AssemblyTransform[] TRANSFORMS = {
    t -> t.flipY(true),
    t -> {},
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

  @Override
  protected AssemblyTransform getTransform(BlockState state) {
    Direction facing = state.getValue(CopycatDrillBlock.FACING);
    return TRANSFORMS[facing.ordinal()];
  }

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    context.assemblePiece(
      transform,
      getTransformOffset(transform),
      aabb(16, 16, 16),
      cull(0)
    );
  }

  private MutableVec3 getTransformOffset(AssemblyTransform transform) {
    for (int x = 0; x <= 1; x++) {
      for (int y = 0; y <= 1; y++) {
        for (int z = 0; z <= 1; z++) {
          MutableVec3 candidate = new MutableVec3(x, y, z);
          transform.apply(candidate);
          if (candidate.isZero())
            return vec3(x * 16, y * 16, z * 16);
        }
      }
    }
    throw new IllegalStateException("TEST_ drill transform has no block-corner origin");
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    piece(context, transform, notFace(NORTH, DOWN), 5, 0, 0, 6, 7, 4);
    piece(context, transform, notFace(SOUTH, DOWN), 5, 0, 12, 6, 7, 4);
    piece(context, transform, notFace(WEST, DOWN), 0, 0, 5, 4, 7, 6);
    piece(context, transform, notFace(EAST, DOWN), 12, 0, 5, 4, 7, 6);

    piece(context, transform, notFace(DOWN, WEST, NORTH), 0, 0, 0, 5, 7, 5);
    piece(context, transform, notFace(DOWN, WEST, SOUTH), 0, 0, 11, 5, 7, 5);
    piece(context, transform, notFace(DOWN, EAST, NORTH), 11, 0, 0, 5, 7, 5);
    piece(context, transform, notFace(DOWN, EAST, SOUTH), 11, 0, 11, 5, 7, 5);

    piece(context, transform, notFace(WEST, NORTH), 0, 7, 0, 3, 1, 3);
    piece(context, transform, notFace(WEST, SOUTH), 0, 7, 13, 3, 1, 3);
    piece(context, transform, notFace(EAST, NORTH), 13, 7, 0, 3, 1, 3);
    piece(context, transform, notFace(EAST, SOUTH), 13, 7, 13, 3, 1, 3);
  }
}
