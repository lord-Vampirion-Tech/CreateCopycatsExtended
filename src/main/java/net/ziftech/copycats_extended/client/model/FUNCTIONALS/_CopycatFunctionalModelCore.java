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
    for (Piece piece : groups.originalPieces()) {
      var offset = vec3(piece.pos_x(), piece.pos_y(), piece.pos_z());
      var selection = aabb(piece.size_x(), piece.size_y(), piece.size_z())
        .move(piece.pos_x(), piece.pos_y(), piece.pos_z());

      QuadTransform rotation = originalRotation == null
        ? (quad, sprite) -> true
        : originalRotation.apply(state);
      context.assemblePiece(
        AssemblyTransform.IDENTITY,
        offset,
        selection,
        cull(piece.cullMask()),
        rotation
      );
    }
  }

  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    AssemblyTransform transform = copycatRotation == null
      ? AssemblyTransform.IDENTITY
      : copycatRotation.apply(state);
    for (Piece piece : groups.copycatPieces()) {
      var offset = vec3(piece.pos_x(), piece.pos_y(), piece.pos_z());
      var selection = aabb(piece.size_x(), piece.size_y(), piece.size_z())
        .move(piece.textureMoveX(), piece.textureMoveY(), piece.textureMoveZ());

      List<QuadTransform> transforms = faceUvScaleTransforms(piece);
      transforms.add(piece.rotationTransform());
      assemblePieceWithTextureSides(context, piece, () -> context.assemblePiece(
        transform,
        offset,
        selection,
        cull(piece.cullMask()),
        transforms.toArray(QuadTransform[]::new)
      ));
    }
  }

  private static List<QuadTransform> faceUvScaleTransforms(Piece piece) {
    List<QuadTransform> transforms = new ArrayList<>();
    for (Direction direction : Direction.values()) {
      var faceUV = piece.faceUVs().get(direction);
      if (faceUV == null)
        continue;

      float minU = Float.POSITIVE_INFINITY;
      float maxU = Float.NEGATIVE_INFINITY;
      float minV = Float.POSITIVE_INFINITY;
      float maxV = Float.NEGATIVE_INFINITY;
      for (int vertex = 0; vertex < 4; vertex++) {
        float u = faceUV.uv()[vertex * 2];
        float v = faceUV.uv()[vertex * 2 + 1];
        minU = Math.min(minU, u);
        maxU = Math.max(maxU, u);
        minV = Math.min(minV, v);
        maxV = Math.max(maxV, v);
      }

      float faceWidth;
      float faceHeight;
      switch (direction.getAxis()) {
        case X -> {
          faceWidth = (float) piece.size_z();
          faceHeight = (float) piece.size_y();
        }
        case Y -> {
          faceWidth = (float) piece.size_x();
          faceHeight = (float) piece.size_z();
        }
        case Z -> {
          faceWidth = (float) piece.size_x();
          faceHeight = (float) piece.size_y();
        }
        default -> throw new IllegalStateException("Unsupported direction: " + direction);
      }

      // A 90°/270° face UV rotation swaps the geometry axes represented by U and V.
      if (faceUV.rotation() == 90 || faceUV.rotation() == 270) {
        float temp = faceWidth;
        faceWidth = faceHeight;
        faceHeight = temp;
      }


      float uvWidth = maxU - minU;
      float uvHeight = maxV - minV;
      // uvScale scales UV coordinates: a smaller UV multiplier stretches the texture.
      float scaleU = (uvWidth / faceWidth);
      float scaleV = (uvHeight / 16);

      float pivotU = 0;
      float pivotV = 0;


      if (direction == Direction.NORTH) {
      } else if (direction == Direction.WEST) {
      }else if (direction == Direction.UP) {
      }

      transforms.add(uvScale(direction, pivotU, pivotV, scaleU, 1));
    }
    return transforms;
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

    if (textureSides.isEmpty() && piece.faceUVs().values().stream().allMatch(faceUV -> faceUV.rotation() == 0)) {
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

      var oldSprite = quad.getSprite();
      var newSprite = sourceQuad == null ? oldSprite : sourceQuad.getSprite();
      int rotation = piece.textureRotation(quad.getDirection());
      boolean applyNorthUV = quad.getDirection() == Direction.NORTH
        && piece.faceUVs().containsKey(Direction.NORTH);
      if (oldSprite == newSprite && rotation == 0 && !applyNorthUV) {
        remapped.add(quad);
        continue;
      }

      int[] vertices = quad.getVertices().clone();
      if (oldSprite != newSprite) {
        float oldURange = oldSprite.getU1() - oldSprite.getU0();
        float oldVRange = oldSprite.getV1() - oldSprite.getV0();
        if (oldURange != 0 && oldVRange != 0) {
          for (int vertex = 0; vertex < 4; vertex++) {
            float normalizedU = (BakedQuadHelper.getU(vertices, vertex) - oldSprite.getU0()) / oldURange;
            float normalizedV = (BakedQuadHelper.getV(vertices, vertex) - oldSprite.getV0()) / oldVRange;
            BakedQuadHelper.setU(vertices, vertex, newSprite.getU(normalizedU));
            BakedQuadHelper.setV(vertices, vertex, newSprite.getV(normalizedV));
          }
        }
      }

      if (rotation != 0) {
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
