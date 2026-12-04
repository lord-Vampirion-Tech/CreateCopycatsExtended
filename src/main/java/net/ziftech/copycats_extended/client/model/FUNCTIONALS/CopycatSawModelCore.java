package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import com.simibubi.create.content.kinetics.saw.SawBlock;

import net.ziftech.copycats_extended.client.model.BlockbenchGroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatSawModelCore extends CopycatFunctionalModelCore {
  private static final Set<String> ORIGINAL_EMIT_LOGGED = ConcurrentHashMap.newKeySet();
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
    return getFacingTransform(state.getValue(SawBlock.FACING));
  }

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    String orientation = SawBlock.isHorizontal(state) ? "HORIZONTAL" : "VERTICAL";
    if (ORIGINAL_EMIT_LOGGED.add(orientation)) {
      System.out.println("[CCE][SAW] emitOriginal called"
        + " | orientation=" + orientation
        + " | state=" + state
        + " | originalGroup=" + originalGroup.getClass().getName());
    }

    context.assemblePiece(
      transform,
      vec3(0, 0, 0),
      aabb(16, 16, 16),
      cull(0),
      (quad, sprite) -> true
    );
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    Direction facing = state.getValue(SawBlock.FACING);

    for (BlockbenchGroupModel.Piece piece : copycatPieces) {
      context.assemblePiece(
        transform,
        vec3(piece.x(), piece.y(), piece.z()),
        aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
          .move(piece.x(), piece.y(), piece.z()),
        cull(piece.cullMask()),
        manualCull((lightFace, previousCullFace) -> {
          for (var entry : piece.cullFaces().entrySet()) {
            if (transformDirection(entry.getKey(), facing) == lightFace)
              return transformDirection(entry.getValue(), facing);
          }
          return null;
        })
      );
    }
  }

  private static AssemblyTransform getFacingTransform(Direction facing) {
    return switch (facing) {
      case DOWN -> t -> t.flipY(true);
      case UP, SOUTH -> AssemblyTransform.IDENTITY;
      case NORTH -> t -> t.rotateY(180);
      case WEST -> t -> t.rotateY(90);
      case EAST -> t -> t.rotateY(270);
    };
  }

  private static Direction transformDirection(Direction direction, Direction facing) {
    return switch (facing) {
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
        case NORTH -> Direction.EAST;
        case EAST -> Direction.SOUTH;
        case SOUTH -> Direction.WEST;
        case WEST -> Direction.NORTH;
        default -> direction;
      };
      case EAST -> switch (direction) {
        case NORTH -> Direction.WEST;
        case WEST -> Direction.SOUTH;
        case SOUTH -> Direction.EAST;
        case EAST -> Direction.NORTH;
        default -> direction;
      };
    };
  }
}
