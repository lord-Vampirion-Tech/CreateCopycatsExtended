package net.ziftech.copycats_extended.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableQuad;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.foundation.model.BakedQuadHelper;

import org.joml.Vector3f;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Set;
import java.util.Arrays;
import java.util.function.Function;

public final class Blockbench_GroupModel {
  private Blockbench_GroupModel() {
  }

  public static GroupModel loadModel(
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter
  ) {
    return readModel(modelLocation, textureGetter);
  }

  private static GroupModel readModel(
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter
  ) {
    try (var resource = Minecraft.getInstance().getResourceManager()
      .getResource(modelLocation)
      .orElseThrow(() -> new IllegalStateException("Missing model resource: " + modelLocation))
      .open();
         var reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {

      JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
      JsonArray elements = root.getAsJsonArray("elements");
      JsonArray groups = root.getAsJsonArray("groups");

      List<Integer> originalIndices = readGroupIndices(groups, "original", elements.size(), modelLocation);
      List<Integer> copycatIndices = readGroupIndices(groups, "copycat", elements.size(), modelLocation);

      JsonObject textures = root.getAsJsonObject("textures");
      List<Piece> originalPieces = createPieces(originalIndices, elements, false, textures, modelLocation, textureGetter);
      List<Piece> copycatPieces = createPieces(copycatIndices, elements, true, textures, modelLocation, textureGetter);
      BakedModel originalModel = bakeGroup(root, elements, originalIndices, modelLocation, textureGetter);

      return new GroupModel(originalModel, originalPieces, copycatPieces);
    } catch (Exception exception) {
      throw new IllegalStateException("Failed to load Blockbench model " + modelLocation, exception);
    }
  }

  private static List<Integer> readGroupIndices(
    JsonArray groups,
    String groupName,
    int elementCount,
    ResourceLocation modelLocation
  ) {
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

    List<Integer> indices = new ArrayList<>();
    collectIndices(selectedGroup.getAsJsonArray("children"), indices);

    if (indices.isEmpty())
      throw new IllegalStateException("Blockbench group '" + groupName + "' has no elements");

    Set<Integer> unique = new HashSet<>();
    for (int index : indices) {
      if (index < 0 || index >= elementCount)
        throw new IllegalStateException("Blockbench element index out of bounds: " + index);
      if (!unique.add(index))
        throw new IllegalStateException("Duplicate Blockbench element index " + index + " in group '" + groupName + "'");
    }

    return List.copyOf(indices);
  }

  private static void collectIndices(JsonArray children, List<Integer> result) {
    for (JsonElement child : children) {
      if (child.isJsonPrimitive() && child.getAsJsonPrimitive().isNumber()) {
        result.add(child.getAsInt());
      } else if (child.isJsonObject()) {
        JsonArray nested = child.getAsJsonObject().getAsJsonArray("children");
        if (nested != null)
          collectIndices(nested, result);
      }
    }
  }

  private static List<Piece> createPieces(
    List<Integer> indices,
    JsonArray elements,
    boolean copycatGroup,
    JsonObject textures,
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter
  ) {
    List<Piece> result = new ArrayList<>(indices.size());
    for (int index : indices) {
      JsonObject element = elements.get(index).getAsJsonObject();
      JsonObject faces = element.getAsJsonObject("faces");
      int cullMask = MutableCullFace.DOWN | MutableCullFace.UP | MutableCullFace.NORTH
        | MutableCullFace.SOUTH | MutableCullFace.WEST | MutableCullFace.EAST;

      for (Direction direction : Direction.values()) {
        if (faces.has(direction.getName()))
          cullMask &= ~faceFlag(direction);
      }

      JsonArray from = element.getAsJsonArray("from");
      JsonArray to = element.getAsJsonArray("to");
      double x = from.get(0).getAsDouble();
      double y = from.get(1).getAsDouble();
      double z = from.get(2).getAsDouble();

      double sizeX = to.get(0).getAsDouble() - x;
      double sizeY = to.get(1).getAsDouble() - y;
      double sizeZ = to.get(2).getAsDouble() - z;

      String elementName = element.has("name") ? element.get("name").getAsString() : null;
      JsonObject rotation = element.getAsJsonObject("rotation");
      JsonArray rotationOrigin = rotation == null ? null : rotation.getAsJsonArray("origin");
      double originX = rotationOrigin == null ? 0 : rotationOrigin.get(0).getAsDouble();
      double originY = rotationOrigin == null ? 0 : rotationOrigin.get(1).getAsDouble();
      double originZ = rotationOrigin == null ? 0 : rotationOrigin.get(2).getAsDouble();
      Map<Direction, FaceUV> faceUVs = copycatGroup
        ? readCopycatFaceUVs(element, index, elementName, textures, modelLocation, textureGetter)
        : Map.of();

      result.add(new Piece(modelLocation, index, elementName, x, y, z, originX, originY, originZ, sizeX, sizeY, sizeZ, cullMask, faceUVs));
    }
    return List.copyOf(result);
  }

  private static Map<Direction, FaceUV> readCopycatFaceUVs(
    JsonObject element,
    int elementIndex,
    String elementName,
    JsonObject textures,
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter
  ) {
    JsonObject faces = element.getAsJsonObject("faces");
    Map<Direction, FaceUV> result = new java.util.EnumMap<>(Direction.class);
    FaceBakery bakery = new FaceBakery();
    Vector3f from = vector(element.getAsJsonArray("from"));
    Vector3f to = vector(element.getAsJsonArray("to"));
    BlockElementRotation rotation = readRotation(element.getAsJsonObject("rotation"));
    boolean shade = !element.has("shade") || element.get("shade").getAsBoolean();
    ResourceLocation copycatTexture = ResourceLocation.parse("copycats_extended:block/copycat");

    for (Map.Entry<String, JsonElement> entry : faces.entrySet()) {
      Direction direction = Direction.byName(entry.getKey());
      if (direction == null)
        continue;

      JsonObject faceJson = entry.getValue().getAsJsonObject();
      ResourceLocation textureLocation = resolveTexture(textures, faceJson.get("texture").getAsString());
      if (!copycatTexture.equals(textureLocation))
        continue;

      TextureAtlasSprite sprite = textureGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, textureLocation));
      JsonArray uvJson = faceJson.getAsJsonArray("uv");
      float[] uv = {
        uvJson.get(0).getAsFloat(),
        uvJson.get(1).getAsFloat(),
        uvJson.get(2).getAsFloat(),
        uvJson.get(3).getAsFloat()
      };
      int uvRotation = faceJson.has("rotation") ? faceJson.get("rotation").getAsInt() : 0;
      Direction cullFace = faceJson.has("cullface")
        ? Direction.byName(faceJson.get("cullface").getAsString())
        : null;

      BlockElementFace face = new BlockElementFace(
        cullFace,
        BlockElementFace.NO_TINT,
        faceJson.get("texture").getAsString(),
        new BlockFaceUV(uv, uvRotation)
      );
      var quad = bakery.bakeQuad(
        from, to, face, sprite, direction,
        BlockModelRotation.X0_Y0, rotation, shade
      );

      int[] vertices = quad.getVertices();
      float[] positions = new float[12];
      float[] normalizedUV = new float[8];
      float uRange = sprite.getU1() - sprite.getU0();
      float vRange = sprite.getV1() - sprite.getV0();

      for (int vertex = 0; vertex < 4; vertex++) {
        var position = BakedQuadHelper.getXYZ(vertices, vertex);
        positions[vertex * 3] = (float) position.x;
        positions[vertex * 3 + 1] = (float) position.y;
        positions[vertex * 3 + 2] = (float) position.z;
        normalizedUV[vertex * 2] =
          (BakedQuadHelper.getU(vertices, vertex) - sprite.getU0()) / uRange * 16;
        normalizedUV[vertex * 2 + 1] =
          (BakedQuadHelper.getV(vertices, vertex) - sprite.getV0()) / vRange * 16;
      }

      if ("Top_1".equals(elementName)) {
        System.out.printf(
          Locale.ROOT,
          "[CCE][UV-TRACE][JSON] model=%s element=%s index=%d face=%s positions=%s uv=%s%n",
          modelLocation,
          elementName,
          elementIndex,
          direction,
          Arrays.toString(positions),
          Arrays.toString(normalizedUV)
        );
      }

      result.put(direction, new FaceUV(positions, normalizedUV));
    }

    return Map.copyOf(result);
  }

  private static BakedModel bakeGroup(
    JsonObject root,
    JsonArray elements,
    List<Integer> indices,
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter
  ) {
    JsonObject textures = root.getAsJsonObject("textures");
    FaceBakery bakery = new FaceBakery();

    SimpleBakedModel.Builder builder = new SimpleBakedModel.Builder(
      true,
      true,
      true,
      ItemTransforms.NO_TRANSFORMS,
      ItemOverrides.EMPTY
    );

    TextureAtlasSprite particle = null;
    if (textures != null && textures.has("particle"))
      particle = textureGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, resolveTexture(textures, "particle")));

    for (int index : indices) {
      JsonObject element = elements.get(index).getAsJsonObject();
      JsonArray fromJson = element.getAsJsonArray("from");
      JsonArray toJson = element.getAsJsonArray("to");
      Vector3f from = vector(fromJson);
      Vector3f to = vector(toJson);
      BlockElementRotation rotation = readRotation(element.getAsJsonObject("rotation"));
      boolean shade = !element.has("shade") || element.get("shade").getAsBoolean();
      JsonObject faces = element.getAsJsonObject("faces");

      for (Map.Entry<String, JsonElement> entry : faces.entrySet()) {
        Direction direction = Direction.byName(entry.getKey());
        if (direction == null)
          throw new IllegalStateException("Unknown face '" + entry.getKey() + "' in " + modelLocation);

        JsonObject faceJson = entry.getValue().getAsJsonObject();
        String texture = faceJson.get("texture").getAsString();
        ResourceLocation textureLocation = resolveTexture(textures, texture);
        TextureAtlasSprite sprite = textureGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, textureLocation));
        if (particle == null)
          particle = sprite;

        JsonArray uvJson = faceJson.getAsJsonArray("uv");
        float[] uv = {
          uvJson.get(0).getAsFloat(),
          uvJson.get(1).getAsFloat(),
          uvJson.get(2).getAsFloat(),
          uvJson.get(3).getAsFloat()
        };
        int uvRotation = faceJson.has("rotation") ? faceJson.get("rotation").getAsInt() : 0;
        Direction cullFace = faceJson.has("cullface")
          ? Direction.byName(faceJson.get("cullface").getAsString())
          : null;
        int tintIndex = faceJson.has("tintindex")
          ? faceJson.get("tintindex").getAsInt()
          : BlockElementFace.NO_TINT;

        BlockElementFace face = new BlockElementFace(
          cullFace,
          tintIndex,
          texture,
          new BlockFaceUV(uv, uvRotation)
        );
        var quad = bakery.bakeQuad(
          from,
          to,
          face,
          sprite,
          direction,
          BlockModelRotation.X0_Y0,
          rotation,
          shade
        );

        if (cullFace == null)
          builder.addUnculledFace(quad);
        else
          builder.addCulledFace(cullFace, quad);
      }
    }

    if (particle == null)
      throw new IllegalStateException("Blockbench group has no textured faces: " + modelLocation);

    return builder.particle(particle).build();
  }

  private static ResourceLocation resolveTexture(JsonObject textures, String texture) {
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

  private static Vector3f vector(JsonArray values) {
    return new Vector3f(
      values.get(0).getAsFloat(),
      values.get(1).getAsFloat(),
      values.get(2).getAsFloat()
    );
  }

  private static BlockElementRotation readRotation(JsonObject rotation) {
    if (rotation == null)
      return null;

    return new BlockElementRotation(
      vector(rotation.getAsJsonArray("origin")),
      Direction.Axis.valueOf(rotation.get("axis").getAsString().toUpperCase(Locale.ROOT)),
      rotation.get("angle").getAsFloat(),
      rotation.has("rescale") && rotation.get("rescale").getAsBoolean()
    );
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

  public record GroupModel(
    BakedModel originalModel,
    List<Piece> originalPieces,
    List<Piece> copycatPieces
  ) {
  }

  public record Piece(
    ResourceLocation modelLocation,
    int elementIndex,
    String elementName,
    double x,
    double y,
    double z,
    double originX,
    double originY,
    double originZ,
    double sizeX,
    double sizeY,
    double sizeZ,
    int cullMask,
    Map<Direction, FaceUV> faceUVs
  ) {
    public QuadTransform uvTransform() {
      return (quad, sprite) -> {
        Direction face = quad.computeLightFace();
        FaceUV faceUV = faceUVs.get(face);

        if ("Top_1".equals(elementName)) {
          System.out.printf(
            Locale.ROOT,
            "[CCE][UV-TRACE][CALLBACK-IN] model=%s element=%s index=%d face=%s quad=%s%n",
            modelLocation,
            elementName,
            elementIndex,
            face,
            FaceUV.describeQuad(quad)
          );
        }

        if (faceUV != null) {
          faceUV.apply(quad, sprite, modelLocation, elementIndex, elementName, face);
        } else if ("Top_1".equals(elementName)) {
          System.out.printf(
            Locale.ROOT,
            "[CCE][UV-TRACE][NO-FACE-UV] model=%s element=%s index=%d transformedFace=%s availableFaces=%s%n",
            modelLocation,
            elementName,
            elementIndex,
            face,
            faceUVs.keySet()
          );
        }
        return true;
      };
    }
  }

  public record FaceUV(float[] positions, float[] uv) {
    public void apply(
      MutableQuad quad,
      TextureAtlasSprite sprite,
      ResourceLocation modelLocation,
      int elementIndex,
      String elementName,
      Direction face
    ) {
      if ("Top_1".equals(elementName)) {
        System.out.printf(
          Locale.ROOT,
          "[CCE][UV-TRACE][APPLY-IN] model=%s element=%s index=%d face=%s sourcePositions=%s sourceUV=%s quad=%s%n",
          modelLocation,
          elementName,
          elementIndex,
          face,
          Arrays.toString(positions),
          Arrays.toString(uv),
          describeQuad(quad)
        );
      }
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
        return;

      float u0 = uv[0];
      float v0 = uv[1];
      float duA = uv[2] - u0;
      float dvA = uv[3] - v0;
      float duB = uv[6] - u0;
      float dvB = uv[7] - v0;

      for (var vertex : quad.vertices) {
        double dx = vertex.xyz.x - x0;
        double dy = vertex.xyz.y - y0;
        double dz = vertex.xyz.z - z0;
        double da = dx * ax + dy * ay + dz * az;
        double db = dx * bx + dy * by + dz * bz;
        double a = (da * bb - db * ab) / determinant;
        double b = (db * aa - da * ab) / determinant;

        float mappedU = u0 + (float) a * duA + (float) b * duB;
        float mappedV = v0 + (float) a * dvA + (float) b * dvB;

        vertex.uv.u = sprite.getU(mappedU / 16);
        vertex.uv.v = sprite.getV(mappedV / 16);
      }

      if ("Top_1".equals(elementName)) {
        System.out.printf(
          Locale.ROOT,
          "[CCE][UV-TRACE][APPLY-OUT] model=%s element=%s index=%d face=%s quad=%s%n",
          modelLocation,
          elementName,
          elementIndex,
          face,
          describeQuad(quad)
        );
      }
    }

    private static String describeQuad(MutableQuad quad) {
      StringBuilder result = new StringBuilder();
      for (int i = 0; i < 4; i++) {
        var vertex = quad.vertices.get(i);
        if (i > 0)
          result.append(" | ");
        result.append(String.format(
          Locale.ROOT,
          "v%d pos=(%.3f,%.3f,%.3f) uv=(%.3f,%.3f)",
          i,
          vertex.xyz.x,
          vertex.xyz.y,
          vertex.xyz.z,
          vertex.uv.u,
          vertex.uv.v
        ));
      }
      return result.toString();
    }
  }
}
