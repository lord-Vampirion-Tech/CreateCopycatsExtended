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

      float[] positions = faceUV.positions();
      float[] uv = faceUV.uv();

      float edgeALength = edgeLength(positions, 0, 1);
      float edgeBLength = edgeLength(positions, 0, 3);
      if (edgeALength < 1.0e-6f || edgeBLength < 1.0e-6f)
        continue;

      float duA = uv[2] - uv[0];
      float dvA = uv[3] - uv[1];
      float duB = uv[6] - uv[0];
      float dvB = uv[7] - uv[1];

      float scaleU = 1;
      float scaleV = 1;
      if (Math.abs(duA) >= Math.abs(dvA)) {
        scaleU = Math.abs(duA) / edgeALength;
      } else {
        scaleV = Math.abs(dvA) / edgeALength;
      }
      if (Math.abs(duB) >= Math.abs(dvB)) {
        scaleU = Math.abs(duB) / edgeBLength;
      } else {
        scaleV = Math.abs(dvB) / edgeBLength;
      }

      double anchorX = piece.pos_x();
      double anchorY = piece.pos_y();
      double anchorZ = piece.pos_z();
      switch (direction) {
        case EAST -> anchorX += piece.size_x();
        case UP -> anchorY += piece.size_y();
        case SOUTH -> anchorZ += piece.size_z();
        default -> {
        }
      }

      double[] rotatedAnchor = piece.rotatePoint(anchorX, anchorY, anchorZ);
      float[] pivot = mapPositionToUv(
        positions, uv, rotatedAnchor[0] / 16.0, rotatedAnchor[1] / 16.0, rotatedAnchor[2] / 16.0
      );
      transforms.add(uvScale(direction, pivot[0], pivot[1], scaleU, scaleV));
    }
    return transforms;
  }

  private static float edgeLength(float[] positions, int firstVertex, int secondVertex) {
    int a = firstVertex * 3;
    int b = secondVertex * 3;
    float dx = positions[b] - positions[a];
    float dy = positions[b + 1] - positions[a + 1];
    float dz = positions[b + 2] - positions[a + 2];
    return (float) Math.sqrt(dx * dx + dy * dy + dz * dz) * 16;
  }

  private static float[] mapPositionToUv(
    float[] positions,
    float[] uv,
    double x,
    double y,
    double z
  ) {
    double x0 = positions[0];
    double y0 = positions[1];
    double z0 = positions[2];
    double ax = positions[3] - x0;
    double ay = positions[4] - y0;
    double az = positions[5] - z0;
    double bx = positions[9] - x0;
    double by = positions[10] - y0;
    double bz = positions[11] - z0;
    double aa = ax * ax + ay * ay + az * az;
    double ab = ax * bx + ay * by + az * bz;
    double bb = bx * bx + by * by + bz * bz;
    double determinant = aa * bb - ab * ab;
    if (Math.abs(determinant) < 1.0e-8)
      return new float[]{uv[0], uv[1]};

    double dx = x - x0;
    double dy = y - y0;
    double dz = z - z0;
    double da = dx * ax + dy * ay + dz * az;
    double db = dx * bx + dy * by + dz * bz;
    double a = (da * bb - db * ab) / determinant;
    double b = (db * aa - da * ab) / determinant;

    return new float[]{
      uv[0] + (float) a * (uv[2] - uv[0]) + (float) b * (uv[6] - uv[0]),
      uv[1] + (float) a * (uv[3] - uv[1]) + (float) b * (uv[7] - uv[1])
    };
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
