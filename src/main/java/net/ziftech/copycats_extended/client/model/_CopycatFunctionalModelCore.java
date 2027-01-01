package net.ziftech.copycats_extended.client.model;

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

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.Piece;
import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatProperties;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public abstract class _CopycatFunctionalModelCore extends CopycatModelCore {
  protected static final String ORIGINAL_KEY = "original";

  protected final GroupModel groups;
  private final Function<BlockState, QuadTransform> originalRotation;
  private final Function<BlockState, AssemblyTransform> copycatRotation;

  protected _CopycatFunctionalModelCore(
    GroupModel groups,
    Function<BlockState, QuadTransform> originalRotation,
    Function<BlockState, AssemblyTransform> copycatRotation
  ) {
    this.groups = groups;
    this.originalRotation = originalRotation;
    this.copycatRotation = copycatRotation;
  }

  protected BakedModel getOriginalModel(BlockState state) {
    return groups.originalModel();
  }

  private void emitOriginal(CopycatRenderContext context, BlockState state) {
    QuadTransform rotation = originalRotation == null
      ? (quad, sprite) -> true
      : originalRotation.apply(state);

    for (Piece piece : groups.originalPieces())
      emitOriginalPiece(context, piece, rotation);

    boolean showIndicators = !state.hasProperty(FunctionalCopycatProperties.SHOW_INDICATORS)
      || state.getValue(FunctionalCopycatProperties.SHOW_INDICATORS);
    if (showIndicators) {
      for (Piece piece : groups.indicatorPieces())
        emitOriginalPiece(context, piece, rotation);
    }
  }

  private static void emitOriginalPiece(CopycatRenderContext context, Piece piece, QuadTransform rotation) {
    var offset = vec3(piece.pos_x(), piece.pos_y(), piece.pos_z());
    var selection = aabb(piece.size_x(), piece.size_y(), piece.size_z())
      .move(piece.pos_x(), piece.pos_y(), piece.pos_z());

    assemblePieceWithTextureSides(context, piece, () -> context.assemblePiece(
      AssemblyTransform.IDENTITY,
      offset,
      selection,
      cull(piece.cullMask()),
      rotation
    ));
  }

  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    if (groups.copycatPieces().isEmpty())
      return;

    AssemblyTransform transform = copycatRotation == null
      ? AssemblyTransform.IDENTITY
      : copycatRotation.apply(state);
    for (Piece piece : groups.copycatPieces()) {
      var offset = vec3(piece.pos_x(), piece.pos_y(), piece.pos_z());
      var move = piece.textureMove();
      var selection = aabb(piece.size_x(), piece.size_y(), piece.size_z())
        .move(move.x, move.y, move.z);

      assemblePieceWithTextureSides(context, piece, () -> context.assemblePiece(
        transform,
        offset,
        selection,
        cull(piece.cullMask())
      ));
    }
  }

  private static void assemblePieceWithTextureSides(
    CopycatRenderContext context,
    Piece piece,
    Runnable assembly
  ) {
    Map<Direction, Direction> textureSides = collectTextureSides(piece);
    boolean hasTextureRotation = piece.faceUVs().values().stream()
      .anyMatch(faceUV -> Math.floorMod(faceUV.rotation(), 360) != 0);

    if (textureSides.isEmpty() && !hasTextureRotation) {
      assembly.run();
      return;
    }
    if (!(context instanceof CopycatRenderContextNeoForge neoForgeContext))
      throw new IllegalStateException("Unsupported Copycat render context: " + context.getClass().getName());

    var source = neoForgeContext.source();
    List<CopycatRenderContextNeoForge.CopycatBakedQuad> original = new ArrayList<>(source);
    Map<Direction, CopycatRenderContextNeoForge.CopycatBakedQuad> sourceQuadBySide =
      collectSourceQuads(original, textureSides);
    List<CopycatRenderContextNeoForge.CopycatBakedQuad> remapped =
      remapQuads(original, textureSides, sourceQuadBySide, piece);

    try {
      source.clear();
      source.addAll(remapped);
      assembly.run();
    } finally {
      source.clear();
      source.addAll(original);
    }
  }

  private static Map<Direction, Direction> collectTextureSides(Piece piece) {
    Map<Direction, Direction> textureSides = new EnumMap<>(Direction.class);
    for (var operation : piece.metadata().operations()) {
      if (operation instanceof Blockbench_GroupModel.TextureSideOperation(Direction currentDir, Direction secondDir))
        textureSides.put(currentDir, secondDir);
    }
    return textureSides;
  }

  private static Map<Direction, CopycatRenderContextNeoForge.CopycatBakedQuad> collectSourceQuads(
    List<CopycatRenderContextNeoForge.CopycatBakedQuad> quads,
    Map<Direction, Direction> textureSides
  ) {
    Map<Direction, CopycatRenderContextNeoForge.CopycatBakedQuad> sourceBySide =
      new EnumMap<>(Direction.class);
    if (textureSides.isEmpty())
      return sourceBySide;

    for (var quad : quads) {
      Direction side = quad.cullFace != null ? quad.cullFace : quad.getDirection();
      sourceBySide.putIfAbsent(side, quad);
    }
    return sourceBySide;
  }

  private static List<CopycatRenderContextNeoForge.CopycatBakedQuad> remapQuads(
    List<CopycatRenderContextNeoForge.CopycatBakedQuad> quads,
    Map<Direction, Direction> textureSides,
    Map<Direction, CopycatRenderContextNeoForge.CopycatBakedQuad> sourceBySide,
    Piece piece
  ) {
    List<CopycatRenderContextNeoForge.CopycatBakedQuad> result = new ArrayList<>(quads.size());
    for (var quad : quads) {
      Direction currentSide = quad.cullFace != null ? quad.cullFace : quad.getDirection();
      Direction sourceSide = textureSides.get(currentSide);
      var sourceQuad = sourceSide == null ? null : sourceBySide.get(sourceSide);
      var oldSprite = quad.getSprite();
      var newSprite = sourceQuad == null ? oldSprite : sourceQuad.getSprite();
      int rotation = Math.floorMod(piece.textureRotation(quad.getDirection()), 360);

      if (oldSprite == newSprite && rotation == 0) {
        result.add(quad);
        continue;
      }

      int[] vertices = quad.getVertices().clone();
      if (oldSprite != newSprite)
        replaceSprite(vertices, oldSprite, newSprite);
      if (rotation != 0)
        rotateUV(vertices, rotation);

      result.add(new CopycatRenderContextNeoForge.CopycatBakedQuad(
        vertices,
        quad.getTintIndex(),
        quad.getDirection(),
        newSprite,
        quad.isShade(),
        quad.cullFace,
        quad.property
      ));
    }
    return result;
  }

  private static void replaceSprite(
    int[] vertices,
    net.minecraft.client.renderer.texture.TextureAtlasSprite oldSprite,
    net.minecraft.client.renderer.texture.TextureAtlasSprite newSprite
  ) {
    float oldURange = oldSprite.getU1() - oldSprite.getU0();
    float oldVRange = oldSprite.getV1() - oldSprite.getV0();
    if (oldURange == 0 || oldVRange == 0)
      return;

    for (int vertex = 0; vertex < 4; vertex++) {
      float normalizedU = (BakedQuadHelper.getU(vertices, vertex) - oldSprite.getU0()) / oldURange;
      float normalizedV = (BakedQuadHelper.getV(vertices, vertex) - oldSprite.getV0()) / oldVRange;
      BakedQuadHelper.setU(vertices, vertex, newSprite.getU(normalizedU));
      BakedQuadHelper.setV(vertices, vertex, newSprite.getV(normalizedV));
    }
  }

  private static void rotateUV(int[] vertices, int rotation) {
    int turns = rotation / 90;
    float[] u = new float[4];
    float[] v = new float[4];
    for (int vertex = 0; vertex < 4; vertex++) {
      u[vertex] = BakedQuadHelper.getU(vertices, vertex);
      v[vertex] = BakedQuadHelper.getV(vertices, vertex);
    }
    for (int vertex = 0; vertex < 4; vertex++) {
      int sourceVertex = (vertex + turns) % 4;
      BakedQuadHelper.setU(vertices, vertex, u[sourceVertex]);
      BakedQuadHelper.setV(vertices, vertex, v[sourceVertex]);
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

    if (!groups.copycatPieces().isEmpty()) {
      entries.add(new ModelEntry(
        MATERIAL_KEY,
        ModelGetter.MATERIAL,
        this,
        EntryType.COPYCAT
      ));
    }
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
