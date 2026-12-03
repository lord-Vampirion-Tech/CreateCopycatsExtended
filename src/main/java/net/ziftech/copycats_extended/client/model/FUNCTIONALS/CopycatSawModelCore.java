package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import com.simibubi.create.content.kinetics.saw.SawBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.client.model.BlockbenchGroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatSawModelCore extends CopycatFunctionalModelCore {
  private final BakedModel originalGroup;
  private final List<BlockbenchGroupModel.Piece> copycatPieces;

  public CopycatSawModelCore(
    BakedModel originalGroup,
    List<BlockbenchGroupModel.Piece> copycatPieces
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
    Direction facing = state.getValue(SawBlock.FACING);

    if (SawBlock.isHorizontal(state)) {
      return switch (facing) {
        case SOUTH -> AssemblyTransform.IDENTITY;
        case NORTH -> t -> t.rotateY(180);
        case EAST -> t -> t.rotateY(90);
        case WEST -> t -> t.rotateY(-90);
        default -> AssemblyTransform.IDENTITY;
      };
    }

    boolean alongX = state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE);
    boolean upsideDown = facing == Direction.DOWN;

    if (upsideDown && alongX)
      return t -> {
        t.flipY(true);
        t.rotateY(90);
      };
    if (upsideDown)
      return t -> t.flipY(true);
    if (alongX)
      return t -> t.rotateY(90);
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
    for (BlockbenchGroupModel.Piece piece : copycatPieces) {
      context.assemblePiece(
        transform,
        vec3(piece.x(), piece.y(), piece.z()),
        aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
          .move(piece.x(), piece.y(), piece.z()),
        cull(piece.cullMask()),
        manualCull((lightFace, previousCullFace) -> piece.cullFaces().get(lightFace))
      );
    }
  }
}
