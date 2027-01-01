package net.ziftech.copycats_extended.client.model.Blockbench;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import org.joml.Vector3f;

public final class Blockbench_GroupModel {
  private Blockbench_GroupModel() {
  }

  public static GroupModel loadModel(
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter
  ) {
    return loadModel(modelLocation, textureGetter, false);
  }

  public static GroupModel loadModel(
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter,
    boolean translucentOriginal
  ) {
    return BlockbenchModelLoader.load(modelLocation, textureGetter, translucentOriginal);
  }

  public record GroupModel(
    BakedModel originalModel,
    List<Piece> originalPieces,
    List<Piece> indicatorPieces,
    List<Piece> copycatPieces
  ) {
  }

  public record Metadata(List<MetadataOperation> operations) {
    static final Metadata EMPTY = new Metadata(List.of());
  }

  public sealed interface MetadataOperation permits TextureSideOperation {
  }

  public record TextureSideOperation(Direction currentDir, Direction secondDir) implements MetadataOperation {
  }

  public record Piece(
    String name,
    Metadata metadata,
    double pos_x,
    double pos_y,
    double pos_z,
    double size_x,
    double size_y,
    double size_z,
    int cullMask,
    Map<Direction, FaceUV> faceUVs
  ) {
    public Vector3f textureMove() {
      float X = 0;
      float Y = 0;
      float Z = 0;

      FaceUV face;

      face = faceUVs.get(Direction.NORTH);
      if (face != null) {
        X = 16 - face.u2();
      } else {
        face = faceUVs.get(Direction.NORTH);
        if (face != null) {
          X = 16 - face.u2();
        }else }

      face = faceUVs.get(Direction.EAST);
      if (face != null) {
        Y = face.u1();
      } else {
        face = faceUVs.get(Direction.WEST);
        if (face != null)
          Y = 16 - face.u2();
      }

      face = faceUVs.get(Direction.UP);
      if (face != null) {
        Z = 0;
      } else {
        face = faceUVs.get(Direction.DOWN);
        if (face != null)
          Z = 0;
      }

      return new Vector3f(X, Y, Z);
    }

    public int textureRotation(Direction direction) {
      FaceUV faceUV = faceUVs.get(direction);
      return faceUV == null ? 0 : faceUV.rotation();
    }
  }

  public record FaceUV(int rotation, float u1, float v1, float u2, float v2) {
  }
}
