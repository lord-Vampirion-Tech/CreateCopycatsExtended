package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.saw.SawBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.SAW.CopycatSawBlock;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatSawModelCore extends CopycatFunctionalModelCore {
  private final BakedModel originalGroup;
  private final int originalCullMask;
  private final List<Blockbench_GroupModel.Piece> copycatPieces;

  public CopycatSawModelCore(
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
    Direction facing = state.getValue(CopycatSawBlock.FACING);

    return facing.getAxis().isVertical()
      ? (state.getValue(CopycatSawBlock.AXIS_ALONG_FIRST_COORDINATE) ? 270 : 0)
        + (state.getValue(SawBlock.FLIPPED) ? 0 : 180)
      : (int) facing.toYRot();
  }

  private static QuadTransform getFacingQuadTransform(BlockState state) {
    Direction facing = state.getValue(CopycatSawBlock.FACING);
    int yRotation = getYRotation(state) + 180;

    if (facing.getAxis() == Direction.Axis.Z
      || (facing.getAxis().isVertical()
        && state.getValue(CopycatSawBlock.AXIS_ALONG_FIRST_COORDINATE))) {
      yRotation += 180;
    }

    return rotate(
      pivot(8, 8, 8),
      angle(facing == Direction.DOWN ? 180 : 0, yRotation, 0)
    );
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
      getFacingQuadTransform(state)
    );
  }

  @Override
  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    Direction facing = state.getValue(CopycatSawBlock.FACING);
    int xRotation = facing == Direction.DOWN ? 180 : 0;
    int yRotation = getYRotation(state);

    AssemblyTransform facingTransform = transform -> {
      transform.rotateX(xRotation);
      transform.rotateY(yRotation);
    };

    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      context.assemblePiece(
        facingTransform,
        vec3(piece.x(), piece.y(), piece.z()),
        aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
          .move(piece.x(), piece.y(), piece.z()),
        cull(piece.cullMask())
      );
    }
  }
}
