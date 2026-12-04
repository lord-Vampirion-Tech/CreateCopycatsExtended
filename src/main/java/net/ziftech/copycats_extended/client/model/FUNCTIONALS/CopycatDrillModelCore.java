package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;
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
    return getFacingTransform(state.getValue(CopycatDrillBlock.FACING));
  }

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    Direction facing = state.getValue(CopycatDrillBlock.FACING);

    context.assemblePiece(
      AssemblyTransform.IDENTITY,
      vec3(0, 0, 0),
      aabb(16, 16, 16),
      cull(0),
      getFacingQuadTransform(facing)
    );
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    Direction facing = state.getValue(CopycatDrillBlock.FACING);

    System.out.println("[CCE][UV-TEST][DRILL] facing=" + facing
      + " pieces=" + copycatPieces.size() + " model=" + state);
    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      System.out.println("[CCE][UV-TEST][DRILL][PIECE] origin=("
        + piece.x() + "," + piece.y() + "," + piece.z() + ") size=("
        + piece.sizeX() + "," + piece.sizeY() + "," + piece.sizeZ()
        + ") jsonFaces=" + piece.uvFaces());
      context.assemblePiece(
        transform,
        vec3(piece.x(), piece.y(), piece.z()),
        aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
          .move(piece.x(), piece.y(), piece.z()),
        cull(piece.cullMask()),
        getCullTransform(piece, facing),
        piece.uvTransform()
      );
    }
  }

  private static com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform getFacingQuadTransform(Direction facing) {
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

  private static AssemblyTransform getFacingTransform(Direction facing) {
    return switch (facing) {
      case DOWN -> t -> t.flipY(true);
      case UP -> AssemblyTransform.IDENTITY;
      case NORTH -> t -> t.rotateX(90);
      case SOUTH -> t -> t.rotateX(-90);
      case WEST -> t -> t.rotateZ(-90);
      case EAST -> t -> t.rotateZ(90);
    };
  }

  private static com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform getCullTransform(
    Blockbench_GroupModel.Piece piece,
    Direction facing
  ) {
    return manualCull((lightFace, previousCullFace) -> {
      for (var entry : piece.cullFaces().entrySet()) {
        if (transformDirection(entry.getKey(), facing) == lightFace)
          return transformDirection(entry.getValue(), facing);
      }
      return null;
    });
  }

  private static Direction transformDirection(Direction direction, Direction facing) {
    return switch (facing) {
      case UP -> direction;
      case DOWN -> switch (direction) {
        case UP -> Direction.DOWN;
        case DOWN -> Direction.UP;
        default -> direction;
      };
      case NORTH -> switch (direction) {
        case UP -> Direction.NORTH;
        case DOWN -> Direction.SOUTH;
        case NORTH -> Direction.DOWN;
        case SOUTH -> Direction.UP;
        default -> direction;
      };
      case SOUTH -> switch (direction) {
        case UP -> Direction.SOUTH;
        case DOWN -> Direction.NORTH;
        case NORTH -> Direction.UP;
        case SOUTH -> Direction.DOWN;
        default -> direction;
      };
      case WEST -> switch (direction) {
        case UP -> Direction.WEST;
        case DOWN -> Direction.EAST;
        case EAST -> Direction.UP;
        case WEST -> Direction.DOWN;
        default -> direction;
      };
      case EAST -> switch (direction) {
        case UP -> Direction.EAST;
        case DOWN -> Direction.WEST;
        case EAST -> Direction.DOWN;
        case WEST -> Direction.UP;
        default -> direction;
      };
    };
  }
}
