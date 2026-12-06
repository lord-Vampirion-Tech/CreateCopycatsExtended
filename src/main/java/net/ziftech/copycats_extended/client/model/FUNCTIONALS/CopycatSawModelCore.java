package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;
import java.util.Locale;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableQuad;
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

  private static int getOriginalYRotation(BlockState state) {
    Direction facing = state.getValue(CopycatSawBlock.FACING);
    boolean axisAlongFirst = state.getValue(CopycatSawBlock.AXIS_ALONG_FIRST_COORDINATE);
    boolean flipped = state.getValue(SawBlock.FLIPPED);

    if (facing.getAxis().isVertical()) {
      if (!axisAlongFirst)
        return flipped ? (facing == Direction.DOWN ? 0 : 180) : (facing == Direction.DOWN ? 180 : 0);

      int rotation = facing == Direction.DOWN ? -90 : 90;
      return flipped ? -rotation : rotation;
    }

    return switch (facing) {
      case NORTH -> 180;
      case SOUTH -> 0;
      case WEST -> -90;
      case EAST -> 90;
      default -> 0;
    };
  }

  private static int getCopycatYRotation(BlockState state) {
    Direction facing = state.getValue(CopycatSawBlock.FACING);
    boolean axisAlongFirst = state.getValue(CopycatSawBlock.AXIS_ALONG_FIRST_COORDINATE);
    boolean flipped = state.getValue(SawBlock.FLIPPED);

    if (facing.getAxis().isVertical()) {
      if (!axisAlongFirst)
        return flipped ? (facing == Direction.DOWN ? 0 : 180) : (facing == Direction.DOWN ? 180 : 0);

      int rotation = facing == Direction.DOWN ? 90 : -90;
      return flipped ? -rotation : rotation;
    }

    return switch (facing) {
      case NORTH -> 180;
      case SOUTH -> 0;
      case WEST -> 90;
      case EAST -> -90;
      default -> 0;
    };
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    return rotate(
      pivot(8, 8, 8),
      angle(state.getValue(CopycatSawBlock.FACING) == Direction.DOWN ? 180 : 0,
        getOriginalYRotation(state), 0)
    );
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    int xRotation = state.getValue(CopycatSawBlock.FACING) == Direction.DOWN ? 180 : 0;
    int yRotation = getCopycatYRotation(state);

    return transform -> {
      transform.rotateX(xRotation);
      transform.rotateY(yRotation);
    };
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

  private static QuadTransform traceFinalUv(Blockbench_GroupModel.Piece piece, Direction facing) {
    return (quad, sprite) -> {
      if ("Top_1".equals(piece.elementName())) {
        StringBuilder vertices = new StringBuilder();
        for (int i = 0; i < quad.vertices.size(); i++) {
          var vertex = quad.vertices.get(i);
          if (i > 0)
            vertices.append(" | ");
          vertices.append(String.format(
            Locale.ROOT,
            "v%d pos=(%.3f,%.3f,%.3f) uv=(%.3f,%.3f)",
            i,
            vertex.xyz.x,
            vertex.xyz.y,
            vertex.xyz.z,
            vertex.uv.u,
            vertex.uv.v
          ));
        }
        System.out.printf(
          Locale.ROOT,
          "[CCE][UV-TRACE][FINAL] element=%s index=%d facing=%s face=%s quad=%s%n",
          piece.elementName(),
          piece.elementIndex(),
          facing,
          quad.computeLightFace(),
          vertices
        );
      }
      return true;
    };
  }

  @Override
  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    Direction facing = state.getValue(CopycatSawBlock.FACING);
    AssemblyTransform facingTransform = getCopycatRotation(state);
    boolean trueUv = state.getValue(CopycatSawBlock.TRUE_UV);

    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      var offset = vec3(piece.x(), piece.y(), piece.z());
      var selection = aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
        .move(piece.x(), piece.y(), piece.z());

      if (trueUv) {
        if ("Top_1".equals(piece.elementName())) {
          System.out.printf(
            Locale.ROOT,
            "[CCE][UV-TRACE][ROTATION] element=%s facing=%s flipped=%s axisAlongFirst=%s xRotation=%d originalY=%d copycatY=%d offset=%s size=(%.3f,%.3f,%.3f)%n",
            piece.elementName(),
            facing,
            state.getValue(SawBlock.FLIPPED),
            state.getValue(CopycatSawBlock.AXIS_ALONG_FIRST_COORDINATE),
            facing == Direction.DOWN ? 180 : 0,
            getOriginalYRotation(state),
            getCopycatYRotation(state),
            offset,
            piece.sizeX(),
            piece.sizeY(),
            piece.sizeZ()
          );
        }
        context.assemblePiece(
          facingTransform,
          offset,
          selection,
          cull(piece.cullMask()),
          piece.uvTransform(),
          traceFinalUv(piece, facing)
        );
      } else {
        context.assemblePiece(facingTransform, offset, selection, cull(piece.cullMask()));
      }
    }
  }
}
