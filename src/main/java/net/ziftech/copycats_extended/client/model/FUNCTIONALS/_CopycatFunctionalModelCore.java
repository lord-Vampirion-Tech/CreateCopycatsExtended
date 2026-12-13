package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;
import java.util.function.Function;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.Piece;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public abstract class _CopycatFunctionalModelCore extends CopycatModelCore {
  protected static final String ORIGINAL_KEY = "original";

  protected final GroupModel groups;
  protected final BooleanProperty trueUvProperty;
  private final Function<BlockState, QuadTransform> originalRotation;
  private final Function<BlockState, AssemblyTransform> copycatRotation;
  private final boolean copycatRotationAfterCull;
  private final Function<BlockState, QuadTransform> copycatPostCullRotation;

  protected _CopycatFunctionalModelCore(
    GroupModel groups,
    BooleanProperty trueUvProperty,
    Function<BlockState, QuadTransform> originalRotation,
    Function<BlockState, AssemblyTransform> copycatRotation
  ) {
    this(groups, trueUvProperty, originalRotation, copycatRotation, false, null);
  }

  protected _CopycatFunctionalModelCore(
    GroupModel groups,
    BooleanProperty trueUvProperty,
    Function<BlockState, QuadTransform> originalRotation,
    Function<BlockState, AssemblyTransform> copycatRotation,
    boolean copycatRotationAfterCull,
    Function<BlockState, QuadTransform> copycatPostCullRotation
  ) {
    this.groups = groups;
    this.trueUvProperty = trueUvProperty;
    this.originalRotation = originalRotation;
    this.copycatRotation = copycatRotation;
    this.copycatRotationAfterCull = copycatRotationAfterCull;
    this.copycatPostCullRotation = copycatPostCullRotation;
  }

  protected BakedModel getOriginalModel(BlockState state) {
    return groups.originalModel();
  }

  private void emitOriginal(CopycatRenderContext context, BlockState state) {
    for (Piece piece : groups.originalPieces()) {
      var offset = vec3(piece.x(), piece.y(), piece.z());
      var selection = aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
        .move(piece.x(), piece.y(), piece.z());

      if (originalRotation == null) {
        context.assemblePiece(
          AssemblyTransform.IDENTITY,
          offset,
          selection,
          cull(piece.cullMask()));
      } else {
        context.assemblePiece(
          AssemblyTransform.IDENTITY,
          offset,
          selection,
          cull(piece.cullMask()),
          originalRotation.apply(state)
        );
      }
    }
  }

  private static double clampSelection(double position, double size) {
    return Math.max(0, Math.min(position, 16 - size));
  }

  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    AssemblyTransform transform = copycatRotation == null
      ? AssemblyTransform.IDENTITY
      : copycatRotation.apply(state);
    boolean trueUv = trueUvProperty != null && state.getValue(trueUvProperty);

    for (Piece piece : groups.copycatPieces()) {
      var offset = vec3(piece.x(), piece.y(), piece.z());
      boolean hasElementRotation = piece.rotationAxis() != null;
      double sourceX = clampSelection(hasElementRotation ? piece.originX() : piece.x(), piece.sizeX());
      double sourceY = clampSelection(hasElementRotation ? piece.originY() : piece.y(), piece.sizeY());
      double sourceZ = clampSelection(hasElementRotation ? piece.originZ() : piece.z(), piece.sizeZ());
      var selection = aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
        .move(sourceX, sourceY, sourceZ);

      if (copycatRotationAfterCull) {
        QuadTransform stateRotation = copycatPostCullRotation == null
          ? (quad, sprite) -> true
          : copycatPostCullRotation.apply(state);
        QuadTransform pieceRotation = piece.rotationTransform(trueUv);
        context.assemblePiece(
          AssemblyTransform.IDENTITY,
          offset,
          selection,
          cull(piece.cullMask()),
          (quad, sprite) ->
            pieceRotation.transformQuad(quad, sprite) && stateRotation.transformQuad(quad, sprite)
        );
      } else {
        context.assemblePiece(
          transform,
          offset,
          selection,
          cull(piece.cullMask()),
          piece.rotationTransform(trueUv)
        );
      }
    }
  }

  @Override
  public void registerModels(List<ModelEntry> entries) {
    entries.add(new ModelEntry(
      ORIGINAL_KEY,
      (state, material) -> getOriginalModel(state),
      this,
      EntryType.STATIC
    ));

    entries.add(new ModelEntry(
      MATERIAL_KEY,
      ModelGetter.MATERIAL,
      this,
      EntryType.COPYCAT
    ));
  }

  @Override
  public void emitCopycatQuads(
    String key,
    BlockState state,
    CopycatRenderContext context,
    BlockState material
  ) {
    if (ORIGINAL_KEY.equals(key)) {
      emitOriginal(context, state);
    } else if (MATERIAL_KEY.equals(key)) {
      emitCopycat(context, state);
    }
  }
}
