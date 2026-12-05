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
  private final List<Blockbench_GroupModel.Piece> originalPieces;
  private final List<Blockbench_GroupModel.Piece> copycatPieces;

  public CopycatSawModelCore(
    BakedModel originalGroup,
    List<Blockbench_GroupModel.Piece> originalPieces,
    List<Blockbench_GroupModel.Piece> copycatPieces
  ) {
    this.originalGroup = originalGroup;
    this.originalPieces = originalPieces;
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

  private static int getXRotation(BlockState state) {
    return state.getValue(CopycatSawBlock.FACING) == Direction.DOWN ? 180 : 0;
  }

  private static int getYRotation(BlockState state) {
    Direction facing = state.getValue(CopycatSawBlock.FACING);

    if (facing.getAxis().isVertical()) {
      boolean alongFirst = state.getValue(CopycatSawBlock.AXIS_ALONG_FIRST_COORDINATE);
      boolean flipped = state.getValue(SawBlock.FLIPPED);
      return (alongFirst ? 270 : 0) + (flipped ? 180 : 0);
    }

    return (int) facing.toYRot();
  }

  private static AssemblyTransform getFacingAssemblyTransform(BlockState state) {
    int xRotation = getXRotation(state);
    int yRotation = getYRotation(state);

    return transform -> {
      transform.rotateX(xRotation);
      transform.rotateY(yRotation);
    };
  }

  private static QuadTransform getFacingQuadTransform(BlockState state) {
    return rotate(
      pivot(8, 8, 8),
      angle(getXRotation(state), getYRotation(state), 0)
    );
  }

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state
  ) {
    QuadTransform facingTransform = getFacingQuadTransform(state);

    for (Blockbench_GroupModel.Piece piece : originalPieces) {
      context.assemblePiece(
        AssemblyTransform.IDENTITY,
        vec3(piece.x(), piece.y(), piece.z()),
        aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
          .move(piece.x(), piece.y(), piece.z()),
        cull(piece.cullMask()),
        facingTransform
      );
    }
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state
  ) {
    AssemblyTransform facingTransform = getFacingAssemblyTransform(state);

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
