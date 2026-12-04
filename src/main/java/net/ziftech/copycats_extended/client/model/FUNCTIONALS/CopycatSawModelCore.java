package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import com.simibubi.create.content.kinetics.saw.SawBlock;

import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatSawModelCore extends CopycatFunctionalModelCore {
  private final BakedModel originalGroup;
  private final List<Blockbench_GroupModel.Piece> copycatPieces;

  public CopycatSawModelCore(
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
    Direction facing = state.getValue(SawBlock.FACING);
    boolean extraRotation = needsExtraRotation(state, facing);

    return switch (facing) {
      case DOWN -> extraRotation
        ? t -> {
            t.flipY(true);
            t.rotateY(90);
          }
        : t -> t.flipY(true);
      case UP -> extraRotation ? t -> t.rotateY(90) : AssemblyTransform.IDENTITY;
      case SOUTH -> AssemblyTransform.IDENTITY;
      case NORTH -> t -> t.rotateY(180);
      case WEST -> t -> t.rotateY(90);
      case EAST -> t -> t.rotateY(-90);
    };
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
    Direction facing = state.getValue(SawBlock.FACING);
    boolean extraRotation = needsExtraRotation(state, facing);

    System.out.println("[CCE][UV-TEST][SAW] facing=" + facing
      + " pieces=" + copycatPieces.size() + " model=" + state);
    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      System.out.println("[CCE][UV-TEST][SAW][PIECE] origin=("
        + piece.x() + "," + piece.y() + "," + piece.z() + ") size=("
        + piece.sizeX() + "," + piece.sizeY() + "," + piece.sizeZ()
        + ") jsonFaces=" + piece.uvFaces());
      context.assemblePiece(
        transform,
        vec3(piece.x(), piece.y(), piece.z()),
        aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ()).move(piece.x(), piece.y(), piece.z()),
        cull(piece.cullMask()),
        manualCull((lightFace, previousCullFace) -> {
          for (var entry : piece.cullFaces().entrySet()) {
            if (transformDirection(entry.getKey(), facing, extraRotation) == lightFace)
              return transformDirection(entry.getValue(), facing, extraRotation);
          }
          return null;
        }),
        piece.uvTransformTopFace()
      );
    }
  }

  private static boolean needsExtraRotation(BlockState state, Direction facing) {
    return state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE)
      && (facing == Direction.UP || facing == Direction.DOWN);
  }


  private static Direction transformDirection(
    Direction direction,
    Direction facing,
    boolean extraRotation
  ) {
    Direction transformed = switch (facing) {
      case DOWN -> switch (direction) {
        case UP -> Direction.DOWN;
        case DOWN -> Direction.UP;
        default -> direction;
      };
      case UP, SOUTH -> direction;
      case NORTH -> switch (direction) {
        case NORTH -> Direction.SOUTH;
        case SOUTH -> Direction.NORTH;
        case EAST -> Direction.WEST;
        case WEST -> Direction.EAST;
        default -> direction;
      };
      case WEST -> switch (direction) {
        case NORTH -> Direction.SOUTH;
        case SOUTH -> Direction.NORTH;
        case EAST -> Direction.WEST;
        case WEST -> Direction.EAST;
        default -> direction;
      };
      case EAST -> direction;
    };

    if (extraRotation) {
      transformed = switch (transformed) {
        case NORTH -> Direction.EAST;
        case EAST -> Direction.SOUTH;
        case SOUTH -> Direction.WEST;
        case WEST -> Direction.NORTH;
        default -> transformed;
      };
    }

    return transformed;
  }
}
