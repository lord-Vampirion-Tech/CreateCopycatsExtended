package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;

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
    boolean flipped = state.getValue(SawBlock.FLIPPED);
    boolean upsideDown = facing == Direction.DOWN;

    return t -> {
      if (upsideDown)
        t.flipY(true);
      if (!alongX && !flipped)
        t.flipX(true);
      if (alongX)
        t.rotateY(90);
      if (flipped)
        t.rotateY(180);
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
      getOriginalQuadTransform(state)
    );
  }

  private static QuadTransform getOriginalQuadTransform(BlockState state) {
    Direction facing = state.getValue(SawBlock.FACING);
    int rotateY;

    if (SawBlock.isHorizontal(state)) {
      rotateY = switch (facing) {
        case SOUTH -> 0;
        case NORTH -> 180;
        case EAST -> 90;
        case WEST -> 270;
        default -> 0;
      };
    } else {
      boolean alongX = state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE);
      boolean flipped = state.getValue(SawBlock.FLIPPED);
      rotateY = (alongX ? 90 : 0) + (flipped ? 180 : 0);
    }

    QuadTransform rotation = rotateY == 0
      ? (quad, sprite) -> true
      : rotate(pivot(8, 8, 8), angle(0, rotateY, 0));

    boolean flipX = !SawBlock.isHorizontal(state)
      && !state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE)
      && !state.getValue(SawBlock.FLIPPED);
    boolean flipY = !SawBlock.isHorizontal(state) && facing == Direction.DOWN;

    return (quad, sprite) -> {
      if (flipX)
        quad.flipX(true);
      if (flipY)
        quad.flipY(true);
      return rotation.transformQuad(quad, sprite);
    };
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
