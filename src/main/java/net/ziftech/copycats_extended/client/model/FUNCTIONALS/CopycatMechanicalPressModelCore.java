package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_PRESS.CopycatMechanicalPressBlock;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatMechanicalPressModelCore extends CopycatFunctionalModelCore {
  private final BakedModel originalGroup;
  private final int originalCullMask;
  private final List<Blockbench_GroupModel.Piece> copycatPieces;

  public CopycatMechanicalPressModelCore(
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

  private static int getYRotation(BlockState state) {
    return switch (state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING)) {
      case EAST -> 90;
      case SOUTH -> 180;
      case WEST -> 270;
      default -> 0;
    };
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    return rotate(pivot(8, 8, 8), angle(0, getYRotation(state), 0));
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    int yRotation = getYRotation(state);
    return transform -> transform.rotateY(yRotation);
  }

  @Override
  protected BlockState getOriginalState(BlockState state) {
    return state;
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return originalGroup;
  }

  @Override
  protected void emitOriginal(CopycatRenderContext context, BlockState state) {
    context.assemblePiece(
      AssemblyTransform.IDENTITY,
      vec3(0, 0, 0),
      aabb(16, 16, 16),
      cull(originalCullMask),
      getOriginalRotation(state)
    );
  }

  @Override
  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    AssemblyTransform facingTransform = getCopycatRotation(state);
    boolean trueUv = state.getValue(CopycatMechanicalPressBlock.TRUE_UV);

    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      var offset = vec3(piece.x(), piece.y(), piece.z());
      var selection = aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
        .move(piece.x(), piece.y(), piece.z());

      if (trueUv) {
        assembleTrueUvPiece(context, facingTransform, piece);
      } else {
        context.assemblePiece(facingTransform, offset, selection, cull(piece.cullMask()));
      }
    }
  }
}
