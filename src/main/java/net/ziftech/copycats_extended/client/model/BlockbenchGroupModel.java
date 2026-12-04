package net.ziftech.copycats_extended.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

import org.jetbrains.annotations.Nullable;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace;

public final class BlockbenchGroupModel extends BakedModelWrapper<BakedModel> {
  private static final ResourceLocation DRILL_MODEL_LOCATION = ResourceLocation.fromNamespaceAndPath(
    "copycats_extended",
    "models/block/copycat_drill.json"
  );


  private static final int VERTEX_STRIDE =
    DefaultVertexFormat.BLOCK.getVertexSize() / Integer.BYTES;

  private static final double EPSILON = 0.0001;
  private static final Map<GroupKey, List<Piece>> GROUP_CACHE = new HashMap<>();

  private final List<AABB> bounds;
  private final String debugName;
  private final Set<String> debugLogged = ConcurrentHashMap.newKeySet();
  private final BakedModel sourceModel;

  private BlockbenchGroupModel(BakedModel originalModel, List<Piece> elements,
      ResourceLocation modelLocation, String groupName) {
    super(originalModel);
    this.bounds = elements.stream().map(Piece::bounds).toList();
    this.debugName = modelLocation + "#" + groupName;
    this.sourceModel = originalModel;
    System.out.println("[CCE][MODEL] Selected " + debugName
      + " | source=" + sourceModel.getClass().getName()
      + " | elements=" + elements.size());
  }

  public static BakedModel select(BakedModel originalModel, String groupName) {
    return select(originalModel, DRILL_MODEL_LOCATION, groupName);
  }

  public static BakedModel select(BakedModel originalModel, ResourceLocation modelLocation, String groupName) {
    return new BlockbenchGroupModel(originalModel, loadGroup(modelLocation, groupName), modelLocation, groupName);
  }

  public static List<Piece> loadPieces(String groupName) {
    return loadPieces(DRILL_MODEL_LOCATION, groupName);
  }

  public static List<Piece> loadPieces(ResourceLocation modelLocation, String groupName) {
    return loadGroup(modelLocation, groupName);
  }

  private static List<Piece> loadGroup(ResourceLocation modelLocation, String groupName) {
    GroupKey key = new GroupKey(modelLocation, groupName);
    return GROUP_CACHE.computeIfAbsent(key, ignored -> readGroup(modelLocation, groupName));
  }

  private static List<Piece> readGroup(ResourceLocation modelLocation, String groupName) {
    try (var resource = Minecraft.getInstance().getResourceManager()
           .getResource(modelLocation)
           .orElseThrow(() -> new IllegalStateException("Missing model resource: " + modelLocation))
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
        throw new IllegalStateException("Missing Blockbench group '" + groupName + "' in " + modelLocation);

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

        AABB bounds = getElementBounds(element, from, to);

        JsonObject faces = element.getAsJsonObject("faces");
        int cullMask = MutableCullFace.DOWN | MutableCullFace.UP | MutableCullFace.NORTH | MutableCullFace.SOUTH | MutableCullFace.WEST | MutableCullFace.EAST;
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
          Map.copyOf(cullFaces),
          bounds
        ));
      } else if (child.isJsonObject()) {
        JsonArray nested = child.getAsJsonObject().getAsJsonArray("children");
        if (nested != null)
          collectPieces(nested, elements, result);
      }
    }
  }

  private static AABB getElementBounds(JsonObject element, JsonArray from, JsonArray to) {
    double minX = from.get(0).getAsDouble(), minY = from.get(1).getAsDouble(), minZ = from.get(2).getAsDouble();
    double maxX = to.get(0).getAsDouble(), maxY = to.get(1).getAsDouble(), maxZ = to.get(2).getAsDouble();
    JsonElement rotationElement = element.get("rotation");
    if (rotationElement == null || rotationElement.isJsonNull())
      return new AABB(minX / 16, minY / 16, minZ / 16, maxX / 16, maxY / 16, maxZ / 16);
    JsonObject rotation = rotationElement.getAsJsonObject();
    double angle = Math.toRadians(rotation.get("angle").getAsDouble());
    if (Math.abs(angle) < EPSILON)
      return new AABB(minX / 16, minY / 16, minZ / 16, maxX / 16, maxY / 16, maxZ / 16);

    String axis = rotation.get("axis").getAsString();
    JsonArray origin = rotation.getAsJsonArray("origin");
    double ox = origin.get(0).getAsDouble(), oy = origin.get(1).getAsDouble(), oz = origin.get(2).getAsDouble();
    double lx = Double.POSITIVE_INFINITY, ly = Double.POSITIVE_INFINITY, lz = Double.POSITIVE_INFINITY;
    double hx = Double.NEGATIVE_INFINITY, hy = Double.NEGATIVE_INFINITY, hz = Double.NEGATIVE_INFINITY;

    for (int x = 0; x < 2; x++) for (int y = 0; y < 2; y++) for (int z = 0; z < 2; z++) {
      double px = (x == 0 ? minX : maxX) - ox, py = (y == 0 ? minY : maxY) - oy, pz = (z == 0 ? minZ : maxZ) - oz;
      double rx = px, ry = py, rz = pz;
      switch (axis) {
        case "x" -> { ry = py * Math.cos(angle) - pz * Math.sin(angle); rz = py * Math.sin(angle) + pz * Math.cos(angle); }
        case "y" -> { rx = px * Math.cos(angle) + pz * Math.sin(angle); rz = -px * Math.sin(angle) + pz * Math.cos(angle); }
        case "z" -> { rx = px * Math.cos(angle) - py * Math.sin(angle); ry = px * Math.sin(angle) + py * Math.cos(angle); }
        default -> throw new IllegalStateException("Unknown Blockbench rotation axis: " + axis);
      }
      rx += ox; ry += oy; rz += oz;
      lx = Math.min(lx, rx); ly = Math.min(ly, ry); lz = Math.min(lz, rz);
      hx = Math.max(hx, rx); hy = Math.max(hy, ry); hz = Math.max(hz, rz);
    }
    return new AABB(lx / 16, ly / 16, lz / 16, hx / 16, hy / 16, hz / 16);
  }

  private static int faceFlag(Direction direction) {
    return switch (direction) {
      case DOWN -> MutableCullFace.DOWN;
      case UP -> MutableCullFace.UP;
      case NORTH -> MutableCullFace.NORTH;
      case SOUTH -> MutableCullFace.SOUTH;
      case WEST -> MutableCullFace.WEST;
      case EAST -> MutableCullFace.EAST;
    };
  }

  @Override
  public List<BakedQuad> getQuads(
    @Nullable BlockState state,
    @Nullable Direction side,
    RandomSource random
  ) {
    return filter(super.getQuads(state, side, random), state, side, null);
  }

  @Override
  public List<BakedQuad> getQuads(
    @Nullable BlockState state,
    @Nullable Direction side,
    RandomSource random,
    ModelData data,
    @Nullable RenderType renderType
  ) {
    return filter(super.getQuads(state, side, random, data, renderType), state, side, renderType);
  }

  private List<BakedQuad> filter(List<BakedQuad> quads, @Nullable BlockState state,
      @Nullable Direction side, @Nullable RenderType renderType) {
    List<BakedQuad> result = new ArrayList<>();
    for (BakedQuad quad : quads) {
      int[] vertices = quad.getVertices();

      System.out.println("[CCE][MODEL] Quad vertices:");
      for (int vertex = 0; vertex < 4; vertex++) {
        int offset = vertex * VERTEX_STRIDE;

        double x = Float.intBitsToFloat(vertices[offset]);
        double y = Float.intBitsToFloat(vertices[offset + 1]);
        double z = Float.intBitsToFloat(vertices[offset + 2]);

        System.out.println("  [" + vertex + "] " + x + ", " + y + ", " + z);
      }

      if (belongsToGroup(quad))
        result.add(quad);
    }

    String queryKey = (side == null ? "unculled" : side.getName())
      + "|" + (renderType == null ? "default" : renderType.toString());
    if (debugLogged.add(queryKey)) {
      System.out.println("[CCE][MODEL] Quads " + debugName
        + " | state=" + state
        + " | side=" + queryKey
        + " | source=" + sourceModel.getClass().getName()
        + " | bounds=" + bounds.size()
        + " | raw=" + quads.size()
        + " | accepted=" + result.size()
        + " | rejected=" + (quads.size() - result.size()));
    }

    return result;
  }

  private boolean belongsToGroup(BakedQuad quad) {
    int[] vertices = quad.getVertices();

    for (AABB box : bounds) {
      boolean inside = true;

      for (int vertex = 0; vertex < 4; vertex++) {
        int offset = vertex * VERTEX_STRIDE;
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

  private record GroupKey(ResourceLocation modelLocation, String groupName) {}

  public record Piece(
    double x, double y, double z,
    double sizeX, double sizeY, double sizeZ,
    int cullMask,
    Map<Direction, Direction> cullFaces,
    AABB bounds
  ) {
    public Piece(double x, double y, double z, double sizeX, double sizeY, double sizeZ,
        int cullMask, Map<Direction, Direction> cullFaces) {
      this(x, y, z, sizeX, sizeY, sizeZ, cullMask, cullFaces,
        new AABB(x / 16, y / 16, z / 16, (x + sizeX) / 16, (y + sizeY) / 16, (z + sizeZ) / 16));
    }
  }
}
