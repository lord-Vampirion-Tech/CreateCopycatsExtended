package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Locale;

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
  private static final Set<String> COPYCAT_TRACE = ConcurrentHashMap.newKeySet();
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

  private record RotationKey(Direction facing, boolean axisAlongFirst, boolean flipped) {}

  private record Rotation(
    int originalX,
    int originalY,
    int originalZ,
    int copycatX,
    int copycatY,
    int copycatZ
  ) {}

  private static final Rotation ZERO = new Rotation(0, 0, 0, 0, 0,0);

  // Edit these values independently for each block-state combination.
  private static final java.util.Map<RotationKey, Rotation> ROTATIONS = java.util.Map.ofEntries(
    java.util.Map.entry(new RotationKey(Direction.DOWN,  false, false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.DOWN,  false, true),  ZERO),
    java.util.Map.entry(new RotationKey(Direction.DOWN,  true,  false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.DOWN,  true,  true),  ZERO),
    java.util.Map.entry(new RotationKey(Direction.UP,    false, false), ZERO), // Эталон
    java.util.Map.entry(new RotationKey(Direction.UP,    false, true),  ZERO),
    java.util.Map.entry(new RotationKey(Direction.UP,    true,  false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.UP,    true,  true),  new Rotation(90,90,90,0,90,0)),
    java.util.Map.entry(new RotationKey(Direction.NORTH, false, false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.NORTH, false, true),  ZERO),
    java.util.Map.entry(new RotationKey(Direction.NORTH, true,  false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.NORTH, true,  true),  ZERO),
    java.util.Map.entry(new RotationKey(Direction.SOUTH, false, false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.SOUTH, false, true),  ZERO),
    java.util.Map.entry(new RotationKey(Direction.SOUTH, true,  false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.SOUTH, true,  true),  ZERO),
    java.util.Map.entry(new RotationKey(Direction.WEST,  false, false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.WEST,  false, true),  ZERO),
    java.util.Map.entry(new RotationKey(Direction.WEST,  true,  false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.WEST,  true,  true),  ZERO),
    java.util.Map.entry(new RotationKey(Direction.EAST,  false, false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.EAST,  false, true),  ZERO),
    java.util.Map.entry(new RotationKey(Direction.EAST,  true,  false), ZERO),
    java.util.Map.entry(new RotationKey(Direction.EAST,  true,  true),  ZERO)
  );

  private static Rotation getRotation(BlockState state) {
    return ROTATIONS.get(new RotationKey(
      state.getValue(CopycatSawBlock.FACING),
      state.getValue(CopycatSawBlock.AXIS_ALONG_FIRST_COORDINATE),
      state.getValue(SawBlock.FLIPPED)
    ));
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
    Rotation rotation = getRotation(state);
    context.assemblePiece(
      AssemblyTransform.IDENTITY,
      vec3(0, 0, 0),
      aabb(16, 16, 16),
      cull(originalCullMask),
      rotate(
        pivot(8, 8, 8),
        angle(rotation.originalX(), rotation.originalY(), rotation.originalZ())
      )
    );
  }

  @Override
  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    Rotation rotation = getRotation(state);
    AssemblyTransform facingTransform = transform -> {
      transform.rotateX(rotation.copycatX());
      transform.rotateY(rotation.copycatY());
      transform.rotateZ(rotation.copycatZ());
    };

    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      var offset = vec3(piece.x(), piece.y(), piece.z());
      var selection = aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
        .move(piece.x(), piece.y(), piece.z());

      String traceKey = state + ":" + piece.elementIndex();
      if (COPYCAT_TRACE.add(traceKey)) {
        System.out.printf(
          Locale.ROOT,
          "[CCE][COPYCAT-WORLD] state=%s element=%d facing=%s rotation=(x=%d,y=%d) jsonMin=(%.3f, %.3f, %.3f) jsonSize=(%.3f, %.3f, %.3f) offset=(%.3f, %.3f, %.3f) selectionMin=(%.3f, %.3f, %.3f) selectionMax=(%.3f, %.3f, %.3f) cullMask=%d%n",
          state,
          piece.elementIndex(),
          state.getValue(CopycatSawBlock.FACING),
          rotation.copycatX(),
          rotation.copycatY(),
          piece.x(), piece.y(), piece.z(),
          piece.sizeX(), piece.sizeY(), piece.sizeZ(),
          piece.x() / 16.0, piece.y() / 16.0, piece.z() / 16.0,
          piece.x() / 16.0, piece.y() / 16.0, piece.z() / 16.0,
          (piece.x() + piece.sizeX()) / 16.0,
          (piece.y() + piece.sizeY()) / 16.0,
          (piece.z() + piece.sizeZ()) / 16.0,
          piece.cullMask()
        );
      }

      context.assemblePiece(
        facingTransform,
        offset,
        selection,
        cull(piece.cullMask())
      );
    }
  }
}
