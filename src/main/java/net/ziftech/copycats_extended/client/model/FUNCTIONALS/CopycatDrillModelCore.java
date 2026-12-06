package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableVec3;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadUVUpdate;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatDrillModelCore extends CopycatFunctionalModelCore {
  private final BakedModel originalGroup;
  private final int originalCullMask;
  private final List<Blockbench_GroupModel.Piece> copycatPieces;

  private static final AssemblyTransform[] TRANSFORMS = {
    t -> t.flipY(true), // DOWN
    t -> {
    }, // UP
    t -> t.rotateX(90), // NORTH
    t -> {
      t.rotateX(-90);
      t.rotateZ(180);
    }, // SOUTH
    t -> {
      t.rotateZ(-90);
      t.rotateX(90);
    }, // WEST
    t -> {
      t.rotateZ(90);
      t.rotateX(90);
    } // EAST
  };

  public CopycatDrillModelCore(
    BakedModel originalGroup,
    List<Blockbench_GroupModel.Piece> originalPieces,
    List<Blockbench_GroupModel.Piece> copycatPieces
  ) {
    this.originalGroup = originalGroup;
    this.originalCullMask = originalPieces.stream()
      .mapToInt(Blockbench_GroupModel.Piece::cullMask)
      .reduce(-1, (a, b) -> a & b);
    this.copycatPieces = copycatPieces;
  }

  @Override
  protected BlockState getOriginalState(BlockState state) {
    return state;
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return originalGroup;
  }

  private static QuadTransform getFacingQuadTransform(Direction facing) {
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

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state
  ) {
    Direction facing = state.getValue(CopycatDrillBlock.FACING);

    context.assemblePiece(
      AssemblyTransform.IDENTITY,
      vec3(0, 0, 0),
      aabb(16, 16, 16),
      cull(originalCullMask),
      getFacingQuadTransform(facing)
    );
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state
  ) {
    Direction facing = state.getValue(CopycatDrillBlock.FACING);
    AssemblyTransform facingTransform = TRANSFORMS[facing.ordinal()];
    boolean trueUv = state.getValue(CopycatDrillBlock.TRUE_UV);

    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      var offset = vec3(piece.x(), piece.y(), piece.z());
      var selection = aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
        .move(piece.x(), piece.y(), piece.z());

      if (trueUv) {
        context.assemblePiece(facingTransform, offset, selection, cull(piece.cullMask()), piece.uvTransform(state));
      } else {
        context.assemblePiece(facingTransform, offset, selection, cull(piece.cullMask()));
      }
    }
  }
}
