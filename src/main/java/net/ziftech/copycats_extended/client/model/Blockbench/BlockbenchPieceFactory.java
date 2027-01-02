package net.ziftech.copycats_extended.client.model.Blockbench;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.FaceUV;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.Metadata;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.Piece;

import org.joml.Vector3f;

final class BlockbenchPieceFactory {
  private BlockbenchPieceFactory() {}

  static List<Piece> createPieces(
    List<Integer> indices,
    JsonArray elements,
    boolean copycatGroup,
    JsonObject textures,
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter,
    Map<String, Metadata> metadataByName,
    Map<Integer, List<String>> metadataPathByIndex
  ) {
    List<Piece> result = new ArrayList<>(indices.size());
    for (int index : indices) {
      JsonObject element = elements.get(index).getAsJsonObject();
      String rawName = element.has("name") ? element.get("name").getAsString() : "<unnamed:" + index + ">";
      List<String> names = BlockbenchGroupReader.readAliases(rawName, modelLocation, "cube " + index);
      List<String> metadataPaths = metadataPathByIndex.getOrDefault(index, names);
      Metadata metadata = BlockbenchMetadataReader.resolveMetadata(metadataByName, metadataPaths, names);
      String name = names.getFirst();
      JsonObject faces = element.getAsJsonObject("faces");
      int cullMask = MutableCullFace.DOWN | MutableCullFace.UP | MutableCullFace.NORTH
        | MutableCullFace.SOUTH | MutableCullFace.WEST | MutableCullFace.EAST;

      for (Direction direction : Direction.values()) {
        if (faces.has(direction.getName()))
          cullMask &= ~faceFlag(direction);
      }

      JsonArray from = element.getAsJsonArray("from");
      JsonArray to = element.getAsJsonArray("to");
      double posX = from.get(0).getAsDouble();
      double posY = from.get(1).getAsDouble();
      double posZ = from.get(2).getAsDouble();

      double sizeX = to.get(0).getAsDouble() - posX;
      double sizeY = to.get(1).getAsDouble() - posY;
      double sizeZ = to.get(2).getAsDouble() - posZ;

      Map<Direction, FaceUV> faceUVs = copycatGroup
        ? readCopycatFaceUVs(element, textures, textureGetter)
        : Map.of();

      result.add(new Piece(
        name, metadata,
        posX, posY, posZ,
        sizeX, sizeY, sizeZ,
        cullMask, faceUVs
      ));
    }
    return List.copyOf(result);
  }


  static Map<Direction, FaceUV> readCopycatFaceUVs(
    JsonObject element,
    JsonObject textures,
    Function<Material, TextureAtlasSprite> textureGetter
  ) {
    JsonObject faces = element.getAsJsonObject("faces");
    Map<Direction, FaceUV> result = new java.util.EnumMap<>(Direction.class);
    ResourceLocation copycatTexture = ResourceLocation.parse("copycats_extended:block/copycat");

    for (Map.Entry<String, JsonElement> entry : faces.entrySet()) {
      Direction direction = Direction.byName(entry.getKey());
      if (direction == null)
        continue;

      JsonObject face = entry.getValue().getAsJsonObject();
      ResourceLocation texture = resolveTexture(textures, face.get("texture").getAsString());
      if (copycatTexture.equals(texture) && face.has("uv")) {
        // Keep the copycat texture resolved in the atlas; the runtime remapper uses its sprite.
        textureGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, texture));
        int rotation = face.has("rotation") ? face.get("rotation").getAsInt() : 0;
        JsonArray uv = face.getAsJsonArray("uv");
        result.put(direction, new FaceUV(
          rotation,
          uv.get(0).getAsFloat(),
          uv.get(1).getAsFloat(),
          uv.get(2).getAsFloat(),
          uv.get(3).getAsFloat()
        ));
      }
    }

    return Map.copyOf(result);
  }


  static int faceFlag(Direction direction) {
    return switch (direction) {
      case DOWN -> MutableCullFace.DOWN;
      case UP -> MutableCullFace.UP;
      case NORTH -> MutableCullFace.NORTH;
      case SOUTH -> MutableCullFace.SOUTH;
      case WEST -> MutableCullFace.WEST;
      case EAST -> MutableCullFace.EAST;
    };
  }


  static ResourceLocation resolveTexture(JsonObject textures, String texture) {
    String resolved = texture;
    for (int depth = 0; resolved.startsWith("#"); depth++) {
      if (depth > 16)
        throw new IllegalStateException("Texture reference loop: " + texture);
      String key = resolved.substring(1);
      if (textures == null || !textures.has(key))
        throw new IllegalStateException("Missing texture reference: " + resolved);
      resolved = textures.get(key).getAsString();
    }
    return ResourceLocation.parse(resolved);
  }

  static Vector3f vector(JsonArray values) {
    return new Vector3f(
      values.get(0).getAsFloat(),
      values.get(1).getAsFloat(),
      values.get(2).getAsFloat()
    );
  }

  static BlockElementRotation readRotation(JsonObject rotation) {
    if (rotation == null)
      return null;

    return new BlockElementRotation(
      vector(rotation.getAsJsonArray("origin")),
      Direction.Axis.valueOf(rotation.get("axis").getAsString().toUpperCase(Locale.ROOT)),
      rotation.get("angle").getAsFloat(),
      rotation.has("rescale") && rotation.get("rescale").getAsBoolean()
    );
  }



}
