package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;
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
    boolean trueUv = trueUvProperty != null && state.getValue(trueUvProperty);
    for (Piece piece : groups.copycatPieces()) {
      var offset = vec3(piece.pos_x(), piece.pos_y(), piece.pos_z());
      var selection = aabb(piece.size_x(), piece.size_y(), piece.size_z());
      var selection_offset = selection.move(piece.move_x(), piece.move_y(), piece.move_z());

      if (copycatRotationAfterCull) {
        QuadTransform stateRotation = copycatPostCullRotation == null
          ? (quad, sprite) -> true
          : copycatPostCullRotation.apply(state);
        QuadTransform pieceTransform = piece.transform(trueUv);
        assemblePieceWithTextureSides(context, piece, () -> context.assemblePiece(
          AssemblyTransform.IDENTITY,
          offset,
          selection_offset,
          cull(piece.cullMask()),
          (quad, sprite) ->
            pieceTransform.transformQuad(quad, sprite) && stateRotation.transformQuad(quad, sprite)
        ));
      } else {
        assemblePieceWithTextureSides(context, piece, () -> context.assemblePiece(
          transform,
          offset,
          selection_offset,
          cull(piece.cullMask()),
          piece.transform(trueUv)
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
      if (operation instanceof Blockbench_GroupModel.TextureSideOperation(Direction currentDir, Direction secondDir))
        textureSides.put(currentDir, secondDir);
    }

    if (textureSides.isEmpty()) {
      assembly.run();
      return;
    }

    if (!(context instanceof CopycatRenderContextNeoForge neoForgeContext))
      throw new IllegalStateException("Unsupported Copycat render context: " + context.getClass().getName());

    var source = neoForgeContext.source();
    List<CopycatRenderContextNeoForge.CopycatBakedQuad> original = new ArrayList<>(source);
    Map<Direction, List<CopycatRenderContextNeoForge.CopycatBakedQuad>> quadsBySide =
      new EnumMap<>(Direction.class);

    for (var quad : original) {
      if (quad.cullFace != null)
        quadsBySide.computeIfAbsent(quad.cullFace, ignored -> new ArrayList<>()).add(quad);
    }

    Map<Direction, Integer> sideIndices = new HashMap<>();
    List<CopycatRenderContextNeoForge.CopycatBakedQuad> remapped = new ArrayList<>(original.size());

    for (var quad : original) {
      Direction sourceSide = quad.cullFace == null ? null : textureSides.get(quad.cullFace);
      if (sourceSide == null) {
        remapped.add(quad);
        continue;
      }

      List<CopycatRenderContextNeoForge.CopycatBakedQuad> sourceQuads = quadsBySide.get(sourceSide);
      if (sourceQuads == null || sourceQuads.isEmpty()) {
        remapped.add(quad);
        continue;
      }

      int index = sideIndices.merge(quad.cullFace, 1, Integer::sum) - 1;
      var sourceQuad = sourceQuads.get(Math.min(index, sourceQuads.size() - 1));
      var oldSprite = quad.getSprite();
      var newSprite = sourceQuad.getSprite();
      int[] vertices = quad.getVertices().clone();

      if (oldSprite != newSprite) {
        float oldURange = oldSprite.getU1() - oldSprite.getU0();
        float oldVRange = oldSprite.getV1() - oldSprite.getV0();

        for (int vertex = 0; vertex < 4; vertex++) {
          float normalizedU = (BakedQuadHelper.getU(vertices, vertex) - oldSprite.getU0()) / oldURange;
          float normalizedV = (BakedQuadHelper.getV(vertices, vertex) - oldSprite.getV0()) / oldVRange;
          BakedQuadHelper.setU(vertices, vertex, newSprite.getU(normalizedU));
          BakedQuadHelper.setV(vertices, vertex, newSprite.getV(normalizedV));
        }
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

    source.clear();
    source.addAll(remapped);
    try {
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
