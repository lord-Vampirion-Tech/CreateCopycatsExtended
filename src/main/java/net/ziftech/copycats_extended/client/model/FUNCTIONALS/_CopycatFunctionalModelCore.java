package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.neoforge.CopycatRenderContextNeoForge;
import com.simibubi.create.foundation.model.BakedQuadHelper;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.Piece;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public abstract class _CopycatFunctionalModelCore extends CopycatModelCore {
  protected static final String ORIGINAL_KEY = "original";

  protected final GroupModel groups;
  private final Function<BlockState, QuadTransform> originalRotation;
  private final Function<BlockState, AssemblyTransform> copycatRotation;
  private final boolean copycatRotationAfterCull;
  private final Function<BlockState, QuadTransform> copycatPostCullRotation;

  protected _CopycatFunctionalModelCore(
    GroupModel groups,
    Function<BlockState, QuadTransform> originalRotation,
    Function<BlockState, AssemblyTransform> copycatRotation
  ) {
    this(groups, originalRotation, copycatRotation, false, null);
  }

  protected _CopycatFunctionalModelCore(
    GroupModel groups,
    Function<BlockState, QuadTransform> originalRotation,
    Function<BlockState, AssemblyTransform> copycatRotation,
    boolean copycatRotationAfterCull,
    Function<BlockState, QuadTransform> copycatPostCullRotation
  ) {
    this.groups = groups;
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
      var offset = vec3(piece.pos_x(), piece.pos_y(), piece.pos_z());
      var selection = aabb(piece.size_x(), piece.size_y(), piece.size_z())
        .move(piece.pos_x(), piece.pos_y(), piece.pos_z());

      if (originalRotation == null) {
        context.assemblePiece(
          AssemblyTransform.IDENTITY,
          offset,
          selection,
          cull(piece.cullMask())
        );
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

  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    AssemblyTransform transform = copycatRotation == null
      ? AssemblyTransform.IDENTITY
      : copycatRotation.apply(state);
    for (Piece piece : groups.copycatPieces()) {
      var offset = vec3(piece.pos_x(), piece.pos_y(), piece.pos_z());
      var selection = aabb(piece.size_x(), piece.size_y(), piece.size_z());
      var selection_offset = selection.move(piece.move_x(), piece.move_y(), piece.move_z());

      if (copycatRotationAfterCull) {
        QuadTransform stateRotation = copycatPostCullRotation == null
          ? (quad, sprite) -> true
          : copycatPostCullRotation.apply(state);
        QuadTransform elementRotation = piece.rotationTransform();
        QuadTransform pieceTransform = piece.transform(false);
        assemblePieceWithTextureSides(context, piece, () -> context.assemblePiece(
          AssemblyTransform.IDENTITY,
          offset,
          selection_offset,
          cull(piece.cullMask()),
          (quad, sprite) ->
            elementRotation.transformQuad(quad, sprite)
              && pieceTransform.transformQuad(quad, sprite)
              && stateRotation.transformQuad(quad, sprite)
        ));
      } else {
        QuadTransform elementRotation = piece.rotationTransform();
        QuadTransform pieceTransform = piece.transform(false);
        assemblePieceWithTextureSides(context, piece, () -> context.assemblePiece(
          transform,
          offset,
          selection_offset,
          cull(piece.cullMask()),
          (quad, sprite) ->
            elementRotation.transformQuad(quad, sprite)
              && pieceTransform.transformQuad(quad, sprite)
        ));
      }
    }
  }

  private static void assemblePieceWithTextureSides(
    CopycatRenderContext context,
    Piece piece,
    Runnable assembly
  ) {
    Map<Direction, Direction> textureSides = new EnumMap<>(Direction.class);
    for (var operation : piece.metadata().operations()) {
      if (operation instanceof Blockbench_GroupModel.TextureSideOperation textureSide)
        textureSides.put(textureSide.currentDir(), textureSide.secondDir());
    }

    if (textureSides.isEmpty()) {
      assembly.run();
      return;
    }

    if (!(context instanceof CopycatRenderContextNeoForge neoForgeContext))
      throw new IllegalStateException("Unsupported Copycat render context: " + context.getClass().getName());

    var source = neoForgeContext.source();
    List<CopycatRenderContextNeoForge.CopycatBakedQuad> original = new ArrayList<>(source);
    Map<Direction, CopycatRenderContextNeoForge.CopycatBakedQuad> sourceQuadBySide =
      new EnumMap<>(Direction.class);

    for (var quad : original) {
      Direction side = quad.cullFace != null ? quad.cullFace : quad.getDirection();
      sourceQuadBySide.putIfAbsent(side, quad);
    }

    List<CopycatRenderContextNeoForge.CopycatBakedQuad> remapped = new ArrayList<>(original.size());
    for (var quad : original) {
      Direction currentSide = quad.cullFace != null ? quad.cullFace : quad.getDirection();
      Direction sourceSide = textureSides.get(currentSide);
      var sourceQuad = sourceSide == null ? null : sourceQuadBySide.get(sourceSide);

      if (sourceQuad == null) {
        remapped.add(quad);
        continue;
      }

      var oldSprite = quad.getSprite();
      var newSprite = sourceQuad.getSprite();
      if (oldSprite == newSprite) {
        remapped.add(quad);
        continue;
      }

      float oldURange = oldSprite.getU1() - oldSprite.getU0();
      float oldVRange = oldSprite.getV1() - oldSprite.getV0();
      if (oldURange == 0 || oldVRange == 0) {
        remapped.add(quad);
        continue;
      }

      int[] vertices = quad.getVertices().clone();
      for (int vertex = 0; vertex < 4; vertex++) {
        float normalizedU = (BakedQuadHelper.getU(vertices, vertex) - oldSprite.getU0()) / oldURange;
        float normalizedV = (BakedQuadHelper.getV(vertices, vertex) - oldSprite.getV0()) / oldVRange;
        BakedQuadHelper.setU(vertices, vertex, newSprite.getU(normalizedU));
        BakedQuadHelper.setV(vertices, vertex, newSprite.getV(normalizedV));
      }

      remapped.add(new CopycatRenderContextNeoForge.CopycatBakedQuad(
        vertices,
        quad.getTintIndex(),
        quad.getDirection(),
        newSprite,
        quad.isShade(),
        quad.cullFace,
        quad.property
      ));
    }

    try {
      source.clear();
      source.addAll(remapped);
      assembly.run();
    } finally {
      source.clear();
      source.addAll(original);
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
