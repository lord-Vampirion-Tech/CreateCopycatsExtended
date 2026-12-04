package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatDrillModelCore extends CopycatFunctionalModelCore {
  private final BakedModel originalGroup;
  private final List<Blockbench_GroupModel.Piece> copycatPieces;

  public CopycatDrillModelCore(
    BakedModel originalGroup,
    List<Blockbench_GroupModel.Piece> copycatPieces
  ) {
    this.originalGroup = originalGroup;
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

  @Override
  protected AssemblyTransform getTransform(BlockState state) {
    return AssemblyTransform.IDENTITY;
  }

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    context.assemblePiece(
      transform,
      vec3(0, 0, 0),
      aabb(16, 16, 16),
      cull(0)
    );
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      context.assemblePiece(
        transform,
        vec3(piece.x(), piece.y(), piece.z()),
        aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
          .move(piece.x(), piece.y(), piece.z()),
        cull(piece.cullMask())
      );
    }
  }
}
