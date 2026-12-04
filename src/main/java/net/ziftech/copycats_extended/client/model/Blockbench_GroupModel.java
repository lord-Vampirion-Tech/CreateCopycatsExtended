package net.ziftech.copycats_extended.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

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
import java.util.Locale;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;

public final class Blockbench_GroupModel extends BakedModelWrapper<BakedModel> {
  private static final ResourceLocation DRILL_MODEL_LOCATION = ResourceLocation.fromNamespaceAndPath(
    "copycats_extended",
    "models/block/copycat_drill.json"
  );


  private static final int VERTEX_STRIDE = DefaultVertexFormat.BLOCK.getVertexSize() / Integer.BYTES;
  private static final double EPSILON = 0.0001;
  private static final Map<GroupKey, List<Piece>> GROUP_CACHE = new HashMap<>();

  private final List<AABB> bounds;

  private Blockbench_GroupModel(BakedModel originalModel, List<Piece> elements) {
    super(originalModel);
    this.bounds = elements.stream().map(Piece::bounds).toList();
  }

  public static BakedModel select(BakedModel originalModel, String groupName) {
    return select(originalModel, DRILL_MODEL_LOCATION, groupName);
  }

  public static BakedModel select(BakedModel originalModel, ResourceLocation modelLocation, String groupName) {
    return new Blockbench_GroupModel(originalModel, loadGroup(modelLocation, groupName));
  }

  public static List<Piece> loadPieces(String groupName) {
    return loadPieces(DRILL_MODEL_LOCATION, groupName);
  }

  public static List<Piece> loadPieces(String groupName, BakedModel referenceModel) {
    return loadPieces(DRILL_MODEL_LOCATION, groupName);
  }

  public static List<Piece> loadPieces(ResourceLocation modelLocation, String groupName, BakedModel referenceModel) {
    return loadPieces(modelLocation, groupName);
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
        Map<Direction, UvRect> uvFaces = new HashMap<>();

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

            JsonArray uv = face.getAsJsonArray("uv");
            if (uv != null) {
              uvFaces.put(direction, new UvRect(
                uv.get(0).getAsFloat(),
                uv.get(1).getAsFloat(),
                uv.get(2).getAsFloat(),
                uv.get(3).getAsFloat(),
                face.has("rotation") ? face.get("rotation").getAsInt() : 0
              ));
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
          bounds,
          Map.copyOf(uvFaces)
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

    for (int x = 0; x < 2; x++)
      for (int y = 0; y < 2; y++)
        for (int z = 0; z < 2; z++) {
          double px = (x == 0 ? minX : maxX) - ox, py = (y == 0 ? minY : maxY) - oy, pz = (z == 0 ? minZ : maxZ) - oz;
          double rx = px, ry = py, rz = pz;
          switch (axis) {
            case "x" -> {
              ry = py * Math.cos(angle) - pz * Math.sin(angle);
              rz = py * Math.sin(angle) + pz * Math.cos(angle);
            }
            case "y" -> {
              rx = px * Math.cos(angle) + pz * Math.sin(angle);
              rz = -px * Math.sin(angle) + pz * Math.cos(angle);
            }
            case "z" -> {
              rx = px * Math.cos(angle) - py * Math.sin(angle);
              ry = px * Math.sin(angle) + py * Math.cos(angle);
            }
            default -> throw new IllegalStateException("Unknown Blockbench rotation axis: " + axis);
          }
          rx += ox;
          ry += oy;
          rz += oz;
          lx = Math.min(lx, rx);
          ly = Math.min(ly, ry);
          lz = Math.min(lz, rz);
          hx = Math.max(hx, rx);
          hy = Math.max(hy, ry);
          hz = Math.max(hz, rz);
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
  public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
    return filter(super.getQuads(state, side, random));
  }

  @Override
  public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType renderType) {
    return filter(super.getQuads(state, side, random, data, renderType));
  }

  private List<BakedQuad> filter(List<BakedQuad> quads) {
    List<BakedQuad> result = new ArrayList<>();
    for (BakedQuad quad : quads) {
      if (belongsToGroup(quad))
        result.add(quad);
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

  private record GroupKey(ResourceLocation modelLocation, String groupName) {
  }

  public record Piece(
    double x, double y, double z,
    double sizeX, double sizeY, double sizeZ,
    int cullMask,
    Map<Direction, Direction> cullFaces,
    AABB bounds,
    Map<Direction, UvRect> uvFaces
  ) {
    public Piece(double x, double y, double z, double sizeX, double sizeY, double sizeZ, int cullMask, Map<Direction, Direction> cullFaces, AABB bounds) {
      this(x, y, z, sizeX, sizeY, sizeZ, cullMask, cullFaces, bounds, Map.of());
    }

    public Piece(double x, double y, double z, double sizeX, double sizeY, double sizeZ, int cullMask, Map<Direction, Direction> cullFaces) {
      this(x, y, z, sizeX, sizeY, sizeZ, cullMask, cullFaces,
        new AABB(x / 16, y / 16, z / 16, (x + sizeX) / 16, (y + sizeY) / 16, (z + sizeZ) / 16), Map.of());
    }

    public QuadTransform uvTransform() {
      return createUvTransform(false);
    }

    public QuadTransform uvTransformTopFace() {
      return createUvTransform(true);
    }

    private QuadTransform createUvTransform(boolean mapTopFaceFromPosition) {
      return (quad, sprite) -> {
        Direction lightFace = quad.computeLightFace();
        UvRect face = uvFaces.get(lightFace);
        StringBuilder before = new StringBuilder();
        for (int i = 0; i < quad.vertices.size(); i++) {
          var vertex = quad.vertices.get(i);
          before.append(String.format(
            " v%d pos=(%.4f,%.4f,%.4f) uv=(%.5f,%.5f)",
            i, vertex.xyz.x, vertex.xyz.y, vertex.xyz.z, vertex.uv.u, vertex.uv.v
          ));
        }

        System.out.println("[CCE][UV-TEST] face=" + lightFace
          + " jsonFaces=" + uvFaces.keySet()
          + " selected=" + face
          + " sprite=(" + sprite.getU0() + "," + sprite.getV0()
          + " -> " + sprite.getU1() + "," + sprite.getV1() + ")"
          + before);

        if (face == null) {
          System.out.println("[CCE][UV-TEST][NO_MATCH] face=" + lightFace);
          return true;
        }

        float uRange = sprite.getU1() - sprite.getU0();
        float vRange = sprite.getV1() - sprite.getV0();
        if (Math.abs(uRange) < 1.0E-8f || Math.abs(vRange) < 1.0E-8f) {
          System.out.println("[CCE][UV-TEST][INVALID_SPRITE_RANGE]");
          return true;
        }

        float minInputU = Float.POSITIVE_INFINITY;
        float maxInputU = Float.NEGATIVE_INFINITY;
        float minInputV = Float.POSITIVE_INFINITY;
        float maxInputV = Float.NEGATIVE_INFINITY;

        for (var vertex : quad.vertices) {
          minInputU = Math.min(minInputU, vertex.uv.u);
          maxInputU = Math.max(maxInputU, vertex.uv.u);
          minInputV = Math.min(minInputV, vertex.uv.v);
          maxInputV = Math.max(maxInputV, vertex.uv.v);
        }

        float inputURange = maxInputU - minInputU;
        float inputVRange = maxInputV - minInputV;
//        if (inputURange < 1.0E-8f || inputVRange < 1.0E-8f) {
//          System.out.println("[CCE][UV-TEST][INVALID_INPUT_RANGE] face=" + lightFace
//            + " inputU=" + inputURange + " inputV=" + inputVRange);
//          return true;
//        }

        boolean usePositionMapping = mapTopFaceFromPosition && lightFace == Direction.UP;
        if (!usePositionMapping && (inputURange < 1.0E-8f || inputVRange < 1.0E-8f)) {
          System.out.println("[CCE][UV-TEST][INVALID_INPUT_RANGE] face=" + lightFace
            + " inputU=" + inputURange + " inputV=" + inputVRange);
          return true;
        }

        for (int vertexIndex = 0; vertexIndex < quad.vertices.size(); vertexIndex++) {
          var vertex = quad.vertices.get(vertexIndex);
          double u;
          double v;

          if (usePositionMapping) {
            double localX = vertex.xyz.x - x / 16.0;
            double localZ = vertex.xyz.z - z / 16.0;
            u = localX / (sizeX / 16.0);
            v = localZ / (sizeZ / 16.0);
            System.out.println(String.format(Locale.ROOT,
              "[CCE][UV-TEST][TOP_VERTEX] face=%s vertex=%d pos=(%.5f,%.5f,%.5f) local=(%.5f,%.5f) normalized=(%.5f,%.5f)",
              lightFace, vertexIndex, vertex.xyz.x, vertex.xyz.y, vertex.xyz.z,
              localX, localZ, u, v));
          } else {
            u = (vertex.uv.u - minInputU) / inputURange;
            v = (vertex.uv.v - minInputV) / inputVRange;
          }

          if (!usePositionMapping) {
            switch (face.rotation()) {
              case 90 -> {
                double oldU = u;
                u = v;
                v = 1 - oldU;
              }
              case 180 -> {
                u = 1 - u;
                v = 1 - v;
              }
              case 270 -> {
                double oldU = u;
                u = 1 - v;
                v = oldU;
              }
              default -> {
              }
            }
          }

          float uvU = (float) (face.u1() + (face.u2() - face.u1()) * u);
          float uvV = (float) (face.v1() + (face.v2() - face.v1()) * v);
          vertex.uv.u = sprite.getU(uvU / 16f);
          vertex.uv.v = sprite.getV(uvV / 16f);
        }

        float minOutputU = Float.POSITIVE_INFINITY;
        float maxOutputU = Float.NEGATIVE_INFINITY;
        float minOutputV = Float.POSITIVE_INFINITY;
        float maxOutputV = Float.NEGATIVE_INFINITY;
        for (var vertex : quad.vertices) {
          minOutputU = Math.min(minOutputU, vertex.uv.u);
          maxOutputU = Math.max(maxOutputU, vertex.uv.u);
          minOutputV = Math.min(minOutputV, vertex.uv.v);
          maxOutputV = Math.max(maxOutputV, vertex.uv.v);
        }

        float actualURange = maxOutputU - minOutputU;
        float actualVRange = maxOutputV - minOutputV;
        float expectedURange = Math.abs(face.u2() - face.u1()) / 16f
          * (sprite.getU1() - sprite.getU0());
        float expectedVRange = Math.abs(face.v2() - face.v1()) / 16f
          * (sprite.getV1() - sprite.getV0());
        boolean uPass = Math.abs(actualURange - expectedURange) <= Math.max(1.0E-6f, expectedURange * 0.02f);
        boolean vPass = Math.abs(actualVRange - expectedVRange) <= Math.max(1.0E-6f, expectedVRange * 0.02f);

        System.out.println(String.format(Locale.ROOT,
          "[CCE][UV-TEST][RANGE] face=%s input=(%.6f..%.6f, %.6f..%.6f) json=(%.2f..%.2f, %.2f..%.2f) output=(%.7f, %.7f) expected=(%.7f, %.7f) result=%s",
          lightFace, minInputU, maxInputU, minInputV, maxInputV,
          face.u1(), face.u2(), face.v1(), face.v2(),
          actualURange, actualVRange, expectedURange, expectedVRange,
          uPass && vPass ? "PASS" : "FAIL"));

        StringBuilder after = new StringBuilder();
        for (int i = 0; i < quad.vertices.size(); i++) {
          var vertex = quad.vertices.get(i);
          after.append(String.format(
            " v%d pos=(%.4f,%.4f,%.4f) uv=(%.5f,%.5f)",
            i, vertex.xyz.x, vertex.xyz.y, vertex.xyz.z, vertex.uv.u, vertex.uv.v
          ));
        }
        System.out.println("[CCE][UV-TEST][AFTER] face=" + lightFace + after);
        return true;
      };
    }
  }

  public record UvRect(float u1, float v1, float u2, float v2, int rotation) {
  }
}
