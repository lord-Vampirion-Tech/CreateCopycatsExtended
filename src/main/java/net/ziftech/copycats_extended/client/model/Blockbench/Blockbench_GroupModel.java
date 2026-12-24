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
  private Blockbench_GroupModel() {}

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
    List<Piece> copycatPieces
  ) {}

  public record Metadata(List<MetadataOperation> operations) {
    static final Metadata EMPTY = new Metadata(List.of());
  }

  public sealed interface MetadataOperation permits TextureMoveOperation, TextureSideOperation {}

  public record TextureMoveOperation(float x, float y, float z) implements MetadataOperation {}

  public record TextureSideOperation(Direction currentDir, Direction secondDir) implements MetadataOperation {}

  public record Piece(
    String name,
    Metadata metadata,
    double pos_x,
    double pos_y,
    double pos_z,
    double originX,
    double originY,
    double originZ,
    double size_x,
    double size_y,
    double size_z,
    Direction.Axis rotationAxis,
    float rotationAngle,
    boolean rotationRescale,
    int cullMask,
    Map<Direction, FaceUV> faceUVs
  ) {
    public Vector3f textureMove() {
      float x = 0;
      float y = 0;
      float z = 0;
      for (MetadataOperation operation : metadata.operations()) {
        if (operation instanceof TextureMoveOperation move) {
          x += move.x();
          y += move.y();
          z += move.z();
        }
      }
      return new Vector3f(x, y, z);
    }

    public int textureRotation(Direction direction) {
      FaceUV faceUV = faceUVs.get(direction);
      return faceUV == null ? 0 : faceUV.rotation();
    }
  }

  public record FaceUV(int rotation) {}
}
