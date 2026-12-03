package net.ziftech.copycats_extended.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.*;

public final class BlockbenchGroupModel extends BakedModelWrapper<BakedModel> {
  private static final ResourceLocation MODEL_LOCATION = ResourceLocation.fromNamespaceAndPath(
    "copycats_extended",
    "models/block/copycat_drill.json"
  );

  private static final double EPSILON = 0.0001;
  private static final Map<String, List<Piece>> GROUP_CACHE = new HashMap<>();

  private final List<AABB> bounds;

  private BlockbenchGroupModel(BakedModel originalModel, List<Piece> elements) {
    super(originalModel);
    this.bounds = elements.stream().map(Piece::bounds).toList();
  }

  public static BakedModel select(BakedModel originalModel, String groupName) {
    return new BlockbenchGroupModel(originalModel, loadGroup(groupName));
  }

  public static List<Piece> loadPieces(String groupName) {
    return loadGroup(groupName);
  }

  private static List<Piece> loadGroup(String groupName) {
    return GROUP_CACHE.computeIfAbsent(groupName, BlockbenchGroupModel::readGroup);
  }

  private static List<Piece> readGroup(String groupName) {
    try (var resource = Minecraft.getInstance().getResourceManager()
           .getResource(MODEL_LOCATION)
           .orElseThrow(() -> new IllegalStateException("Missing model resource: " + MODEL_LOCATION))
           .open();
         var reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {

      JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
      JsonArray elements = root.getAsJsonArray("elements");
      JsonArray groups = root.getAsJsonArray("groups");

      JsonObject selectedGroup = null;
      for (JsonElement element : groups) {
        JsonObject group = element.getAsJsonObject();
        if (groupName.equals(group.get("name").getAsString())) {
          selectedGroup = group;
          break;
        }
      }

      if (selectedGroup == null)
        throw new IllegalStateException("Missing Blockbench group '" + groupName + "' in " + MODEL_LOCATION);

      List<Piece> result = new ArrayList<>();
      collectPieces(selectedGroup.getAsJsonArray("children"), elements, result);

      if (result.isEmpty())
        throw new IllegalStateException("Blockbench group '" + groupName + "' has no elements");

      return List.copyOf(result);
    } catch (Exception exception) {
      throw new IllegalStateException("Failed to load Blockbench group '" + groupName + "'", exception);
    }
  }

  private static void collectPieces(JsonArray children, JsonArray elements, List<Piece> result) {
    for (JsonElement child : children) {
      if (child.isJsonPrimitive() && child.getAsJsonPrimitive().isNumber()) {
        int index = child.getAsInt();
        if (index < 0 || index >= elements.size())
          throw new IllegalStateException("Blockbench element index out of bounds: " + index);

        JsonObject element = elements.get(index).getAsJsonObject();
        JsonArray from = element.getAsJsonArray("from");
        JsonArray to = element.getAsJsonArray("to");

        JsonElement rotationElement = element.get("rotation");
        if (rotationElement != null && !rotationElement.isJsonNull()) {
          JsonObject rotation = rotationElement.getAsJsonObject();
          if (Math.abs(rotation.get("angle").getAsDouble()) > EPSILON)
            throw new IllegalStateException("Rotated Blockbench elements are not supported: " + index);
        }

        JsonObject faces = element.getAsJsonObject("faces");
        int cullMask = DOWN | UP | NORTH | SOUTH | WEST | EAST;
        Map<Direction, Direction> cullFaces = new HashMap<>();

        for (Direction direction : Direction.values()) {
          String faceName = direction.getName();
          if (faces.has(faceName)) {
            cullMask &= ~faceFlag(direction);

            JsonObject face = faces.getAsJsonObject(faceName);
            if (face.has("cullface")) {
              Direction cullFace = Direction.byName(face.get("cullface").getAsString());
              if (cullFace != null)
                cullFaces.put(direction, cullFace);
            }
          }
        }

        double x = from.get(0).getAsDouble();
        double y = from.get(1).getAsDouble();
        double z = from.get(2).getAsDouble();

        result.add(new Piece(
          x, y, z,
          to.get(0).getAsDouble() - x,
          to.get(1).getAsDouble() - y,
          to.get(2).getAsDouble() - z,
          cullMask,
          Map.copyOf(cullFaces)
        ));
      } else if (child.isJsonObject()) {
        JsonArray nested = child.getAsJsonObject().getAsJsonArray("children");
        if (nested != null)
          collectPieces(nested, elements, result);
      }
    }
  }

  private static int faceFlag(Direction direction) {
    return switch (direction) {
      case DOWN -> DOWN;
      case UP -> UP;
      case NORTH -> NORTH;
      case SOUTH -> SOUTH;
      case WEST -> WEST;
      case EAST -> EAST;
    };
  }

  @Override
  public List<net.minecraft.client.renderer.block.model.BakedQuad> getQuads(
    net.minecraft.world.level.block.state.BlockState state,
    Direction side,
    net.minecraft.util.RandomSource random
  ) {
    return filter(super.getQuads(state, side, random));
  }

  @Override
  public List<net.minecraft.client.renderer.block.model.BakedQuad> getQuads(
    net.minecraft.world.level.block.state.BlockState state,
    Direction side,
    net.minecraft.util.RandomSource random,
    net.neoforged.neoforge.client.model.data.ModelData data,
    net.minecraft.client.renderer.RenderType renderType
  ) {
    return filter(super.getQuads(state, side, random, data, renderType));
  }

  private List<net.minecraft.client.renderer.block.model.BakedQuad> filter(
    List<net.minecraft.client.renderer.block.model.BakedQuad> quads
  ) {
    List<net.minecraft.client.renderer.block.model.BakedQuad> result = new ArrayList<>();
    for (var quad : quads) {
      if (belongsToGroup(quad))
        result.add(quad);
    }
    return result;
  }

  private boolean belongsToGroup(net.minecraft.client.renderer.block.model.BakedQuad quad) {
    int[] vertices = quad.getVertices();
    int vertexStride = net.minecraft.client.renderer.block.model.BakedQuad.class != null
      ? com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK.getVertexSize() / Integer.BYTES
      : 8;

    for (AABB box : bounds) {
      boolean inside = true;

      for (int vertex = 0; vertex < 4; vertex++) {
        int offset = vertex * vertexStride;
        double x = Float.intBitsToFloat(vertices[offset]);
        double y = Float.intBitsToFloat(vertices[offset + 1]);
        double z = Float.intBitsToFloat(vertices[offset + 2]);

        if (x < box.minX - EPSILON || x > box.maxX + EPSILON
          || y < box.minY - EPSILON || y > box.maxY + EPSILON
          || z < box.minZ - EPSILON || z > box.maxZ + EPSILON) {
          inside = false;
          break;
        }
      }

      if (inside)
        return true;
    }

    return false;
  }

  public record Piece(
    double x, double y, double z,
    double sizeX, double sizeY, double sizeZ,
    int cullMask,
    Map<Direction, Direction> cullFaces
  ) {
    public AABB bounds() {
      return new AABB(
        x / 16.0, y / 16.0, z / 16.0,
        (x + sizeX) / 16.0, (y + sizeY) / 16.0, (z + sizeZ) / 16.0
      );
    }
  }
}
