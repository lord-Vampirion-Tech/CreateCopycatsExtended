package net.ziftech.copycats_extended.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import com.simibubi.create.foundation.model.BakedModelWrapperWithData;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;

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
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public final class Blockbench_GroupModel {
  private static final String METADATA_SECTION = "copycats_extended:model_metadata";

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
    return readModel(modelLocation, textureGetter, translucentOriginal);
  }

  private static GroupModel readModel(
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter,
    boolean translucentOriginal
  ) {
    try (var resource = Minecraft.getInstance().getResourceManager()
      .getResource(modelLocation)
      .orElseThrow(() -> new IllegalStateException("Missing model resource: " + modelLocation))
      .open();
         var reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {

      JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
      JsonArray elements = root.getAsJsonArray("elements");
      JsonArray groups = root.getAsJsonArray("groups");

      List<Integer> originalIndices = readGroupIndices(groups, "original", elements.size(), modelLocation, false);
      List<Integer> copycatIndices = readGroupIndices(groups, "copycat", elements.size(), modelLocation, true);
      Map<Integer, String> originalElementPaths = readGroupElementPaths(
        groups, "original", elements, elements.size(), modelLocation
      );
      Map<Integer, String> copycatElementPaths = readGroupElementPaths(
        groups, "copycat", elements, elements.size(), modelLocation
      );

      Map<String, Metadata> copycatMetadata = readMetadata(modelLocation);
      validateMetadataKeys(copycatMetadata, copycatIndices, elements, copycatElementPaths, "copycat", modelLocation);
      JsonObject textures = root.getAsJsonObject("textures");
      List<Piece> originalPieces = createPieces(originalIndices, elements, false, textures, modelLocation, textureGetter, Map.of(), originalElementPaths);
      List<Piece> copycatPieces = createPieces(copycatIndices, elements, true, textures, modelLocation, textureGetter, copycatMetadata, copycatElementPaths);
      BakedModel originalModel = bakeGroup(root, elements, originalIndices, modelLocation, textureGetter);
      if (translucentOriginal)
        originalModel = new TranslucentBakedModel(originalModel);

      return new GroupModel(originalModel, originalPieces, copycatPieces, Bounds.from(originalPieces, copycatPieces));
    } catch (Exception exception) {
      throw new IllegalStateException("Failed to load Blockbench model " + modelLocation, exception);
    }
  }

  private static List<Integer> readGroupIndices(
    JsonArray groups,
    String groupName,
    int elementCount,
    ResourceLocation modelLocation,
    boolean required
  ) {
    if (groups == null) {
      if (required)
        throw new IllegalStateException("Missing Blockbench group '" + groupName + "' in " + modelLocation);
      return List.of();
    }

    JsonObject selectedGroup = null;
    for (JsonElement element : groups) {
      JsonObject group = element.getAsJsonObject();
      if (hasAlias(group.get("name").getAsString(), groupName)) {
        selectedGroup = group;
        break;
      }
    }

    if (selectedGroup == null) {
      if (required)
        throw new IllegalStateException("Missing Blockbench group '" + groupName + "' in " + modelLocation);
      return List.of();
    }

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

  private static Map<Integer, List<String>> readGroupElementPaths(
    JsonArray groups,
    String groupName,
    JsonArray elements,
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
      return Map.of();

    Map<Integer, List<String>> paths = new java.util.HashMap<>();
    collectElementPaths(selectedGroup.getAsJsonArray("children"), "", elements, elementCount, paths, modelLocation);
    return Map.copyOf(paths);
  }

  private static void collectElementPaths(
    JsonArray children,
    String parentPath,
    JsonArray elements,
    int elementCount,
    Map<Integer, List<String>> paths,
    ResourceLocation modelLocation
  ) {
    for (JsonElement child : children) {
      if (child.isJsonPrimitive() && child.getAsJsonPrimitive().isNumber()) {
        int index = child.getAsInt();
        if (index < 0 || index >= elementCount)
          throw new IllegalStateException("Blockbench element index out of bounds: " + index + " in " + modelLocation);

        JsonObject element = elements.get(index).getAsJsonObject();
        List<String> names = readAliases(element.has("name") ? element.get("name").getAsString() : "<unnamed:" + index + ">", modelLocation, "cube " + index);
        List<String> elementPaths = new ArrayList<>();
        for (String parent : splitPathAliases(parentPath, modelLocation, "cube " + index)) {
          for (String name : names)
            elementPaths.add(parent.isEmpty() ? name : parent + "/" + name);
        }
        if (paths.putIfAbsent(index, List.copyOf(new java.util.LinkedHashSet<>(elementPaths))) != null)
          throw new IllegalStateException("Duplicate Blockbench element index " + index + " while resolving nested group paths in " + modelLocation);
      } else if (child.isJsonObject()) {
        JsonObject nestedGroup = child.getAsJsonObject();
        JsonArray nestedChildren = nestedGroup.getAsJsonArray("children");
        if (nestedChildren == null)
          continue;

        String nestedName = nestedGroup.has("name") ? nestedGroup.get("name").getAsString() : "";
        List<String> groupAliases = nestedName.isEmpty() ? List.of("")
          : readAliases(nestedName, modelLocation, "group '" + nestedName + "'");
        List<String> parentAliases = splitPathAliases(parentPath, modelLocation, "nested group");
        List<String> nestedPaths = new ArrayList<>();
        for (String parent : parentAliases) {
          for (String alias : groupAliases)
            nestedPaths.add(parent.isEmpty() ? alias : alias.isEmpty() ? parent : parent + "/" + alias);
        }
        collectElementPaths(nestedChildren, String.join("\u0000", nestedPaths), elements, elementCount, paths, modelLocation);
      }
    }
  }

  private static boolean hasAlias(String declaration, String expected) {
    return readAliases(declaration, null, "group lookup").contains(expected);
  }

  private static List<String> readAliases(String declaration, ResourceLocation modelLocation, String context) {
    String[] split = declaration.split("\\|", -1);
    List<String> aliases = new ArrayList<>();
    boolean invalid = false;
    for (String value : split) {
      String alias = value.trim();
      if (alias.isEmpty()) {
        invalid = true;
        continue;
      }
      if (!aliases.contains(alias))
        aliases.add(alias);
    }
    if (invalid) {
      System.err.println("[CreateCopycatsExtended] Empty alias in " + context + " of model '"
        + modelLocation + "'. Empty alternatives are ignored.");
    }
    return aliases.isEmpty() ? List.of(declaration.trim()) : List.copyOf(aliases);
  }

  private static List<String> splitPathAliases(String encodedPaths, ResourceLocation modelLocation, String context) {
    if (encodedPaths.isEmpty())
      return List.of("");
    return List.of(encodedPaths.split("\\u0000", -1));
  }

  private static void validateMetadataKeys(
    Map<String, Metadata> metadata,
    List<Integer> indices,
    JsonArray elements,
    Map<Integer, List<String>> elementPaths,
    String groupName,
    ResourceLocation modelLocation
  ) {
    Set<String> availableKeys = new HashSet<>();
    for (int index : indices) {
      JsonObject element = elements.get(index).getAsJsonObject();
      List<String> names = readAliases(element.has("name") ? element.get("name").getAsString() : "<unnamed:" + index + ">", modelLocation, "cube " + index);
      availableKeys.addAll(names);
      availableKeys.addAll(elementPaths.getOrDefault(index, names));
    }

    for (String key : metadata.keySet()) {
      boolean matches = availableKeys.stream().anyMatch(availableKey -> matchesRegex(key, availableKey));
      if (!matches)
        throw new IllegalStateException(
          "Metadata regex '" + key + "' does not match any element path or name in Blockbench group '"
            + groupName + "' of " + modelLocation
        );
    }
  }

  private static Metadata resolveMetadata(
    Map<String, Metadata> metadataByName,
    List<String> metadataPaths,
    List<String> names
  ) {
    List<Map.Entry<String, Metadata>> matchingEntries = new ArrayList<>();
    for (Map.Entry<String, Metadata> entry : metadataByName.entrySet()) {
      String pattern = entry.getKey();
      boolean matches = pattern.indexOf('/') >= 0
        ? metadataPaths.stream().anyMatch(path -> matchesRegex(pattern, path))
        : names.stream().anyMatch(name -> matchesRegex(pattern, name));

      if (matches)
        matchingEntries.add(entry);
    }

    // Apply broader expressions first and more literal/specific expressions last.
    // List.sort is stable, preserving metadata file order for equal specificity.
    matchingEntries.sort((first, second) ->
      Integer.compare(regexSpecificity(first.getKey()), regexSpecificity(second.getKey()))
    );

    if (matchingEntries.isEmpty())
      return Metadata.EMPTY;

    List<MetadataOperation> operations = new ArrayList<>();
    for (Map.Entry<String, Metadata> entry : matchingEntries)
      operations.addAll(entry.getValue().operations());

    return new Metadata(List.copyOf(operations));
  }

  private static boolean matchesRegex(String expression, String value) {
    return Pattern.matches(expression, value);
  }

  private static int regexSpecificity(String expression) {
    int literalCharacters = 0;
    boolean escaped = false;
    boolean inCharacterClass = false;

    for (int i = 0; i < expression.length(); i++) {
      char character = expression.charAt(i);
      if (escaped) {
        literalCharacters++;
        escaped = false;
        continue;
      }
      if (character == '\\') {
        escaped = true;
        continue;
      }
      if (character == '[') {
        inCharacterClass = true;
        continue;
      }
      if (character == ']') {
        inCharacterClass = false;
        literalCharacters++;
        continue;
      }
      if (inCharacterClass)
        continue;
      if ("().^$*+?{}|".indexOf(character) < 0)
        literalCharacters++;
    }

    return literalCharacters;
  }

  private static List<Piece> createPieces(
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
      List<String> names = readAliases(rawName, modelLocation, "cube " + index);
      List<String> metadataPaths = metadataPathByIndex.getOrDefault(index, names);
      Metadata metadata = resolveMetadata(metadataByName, metadataPaths, names);
      String name = names.get(0);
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

      JsonObject rotation = element.getAsJsonObject("rotation");
      JsonArray rotationOrigin = rotation == null ? null : rotation.getAsJsonArray("origin");
      double originX = rotationOrigin == null ? 0 : rotationOrigin.get(0).getAsDouble();
      double originY = rotationOrigin == null ? 0 : rotationOrigin.get(1).getAsDouble();
      double originZ = rotationOrigin == null ? 0 : rotationOrigin.get(2).getAsDouble();
      Map<Direction, FaceUV> faceUVs = copycatGroup
        ? readCopycatFaceUVs(element, textures, textureGetter)
        : Map.of();

      Direction.Axis rotationAxis = rotation != null
        ? Direction.Axis.valueOf(rotation.get("axis").getAsString().toUpperCase(Locale.ROOT))
        : null;
      float rotationAngle = rotation != null ? rotation.get("angle").getAsFloat() : 0;
      boolean rotationRescale = rotation != null && rotation.has("rescale") && rotation.get("rescale").getAsBoolean();

        result.add(new Piece(
        name, metadata,
        posX, posY, posZ, originX, originY, originZ,
        sizeX, sizeY, sizeZ,
        rotationAxis, rotationAngle, rotationRescale, cullMask, faceUVs
      ));
    }
    return List.copyOf(result);
  }

  private static Map<String, Metadata> readMetadata(ResourceLocation modelLocation) {
    ResourceLocation metadataLocation = modelLocation.withSuffix(".mcmeta");
    var resource = Minecraft.getInstance().getResourceManager().getResource(metadataLocation).orElse(null);
    if (resource == null)
      return Map.of();

    try (var input = resource.open(); var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
      JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
      JsonObject group = root.getAsJsonObject(METADATA_SECTION);
      if (group == null)
        return Map.of();
      Map<String, Metadata> result = new java.util.LinkedHashMap<>();
      for (Map.Entry<String, JsonElement> entry : group.entrySet()) {
        try {
          Pattern.compile(entry.getKey());
        } catch (PatternSyntaxException exception) {
          System.err.println(
            "[CreateCopycatsExtended] Invalid metadata RegEx in model '" + modelLocation
              + "', cube filter '" + entry.getKey() + "': " + exception.getDescription()
              + " (index " + exception.getIndex() + "). Rule skipped."
          );
          continue;
        }

        JsonArray operationsJson = entry.getValue().getAsJsonArray();
        List<MetadataOperation> operations = new ArrayList<>();

        for (JsonElement operationElement : operationsJson) {
          JsonObject operation = operationElement.getAsJsonObject();
          String type = operation.get("type").getAsString();
          switch (type) {
            case "texture_move" -> operations.add(new TextureMoveOperation(
              operation.get("x").getAsFloat(),
              operation.get("y").getAsFloat(),
              operation.get("z").getAsFloat()
            ));
            case "texture_side" -> operations.add(new TextureSideOperation(
              readDirection(operation, "current_dir"),
              readDirection(operation, "second_dir")
            ));
            case "texture_rotate" -> {
              // Texture rotation is now read from the model JSON face's "rotation" property.
            }
            default -> throw new IllegalStateException(
              "Unknown metadata operation '" + type + "' in " + metadataLocation + " for " + entry.getKey()
            );
          }
        }
        result.put(entry.getKey(), new Metadata(List.copyOf(operations)));
      }
      return java.util.Collections.unmodifiableMap(result);
    } catch (Exception exception) {
      throw new IllegalStateException("Failed to load model metadata " + metadataLocation, exception);
    }
  }

  private static Direction readDirection(JsonObject object, String key) {
    Direction direction = Direction.byName(object.get(key).getAsString().toLowerCase(Locale.ROOT));
    if (direction == null)
      throw new IllegalStateException("Invalid direction '" + object.get(key).getAsString() + "' for " + key);
    return direction;
  }

  private static Map<Direction, FaceUV> readCopycatFaceUVs(
    JsonObject element,
    JsonObject textures,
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

      result.put(direction, new FaceUV(positions, normalizedUV, uvRotation));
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


  private static final class TranslucentBakedModel extends BakedModelWrapperWithData {
    private TranslucentBakedModel(BakedModel originalModel) {
      super(originalModel);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(
      net.minecraft.world.level.block.state.BlockState state,
      RandomSource random,
      ModelData data
    ) {
      return ChunkRenderTypeSet.of(RenderType.translucent());
    }

    @Override
    protected ModelData.Builder gatherModelData(
      ModelData.Builder builder,
      net.minecraft.world.level.BlockAndTintGetter world,
      net.minecraft.core.BlockPos pos,
      net.minecraft.world.level.block.state.BlockState state,
      ModelData blockEntityData
    ) {
      return builder;
    }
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
    List<Piece> copycatPieces,
    Bounds bounds
  ) {
  }

  public record Bounds(
    double minX,
    double minY,
    double minZ,
    double maxX,
    double maxY,
    double maxZ
  ) {
    private static Bounds from(List<Piece> originalPieces, List<Piece> copycatPieces) {
      List<Piece> allPieces = new ArrayList<>(originalPieces.size() + copycatPieces.size());
      allPieces.addAll(originalPieces);
      allPieces.addAll(copycatPieces);

      double minX = Double.POSITIVE_INFINITY;
      double minY = Double.POSITIVE_INFINITY;
      double minZ = Double.POSITIVE_INFINITY;
      double maxX = Double.NEGATIVE_INFINITY;
      double maxY = Double.NEGATIVE_INFINITY;
      double maxZ = Double.NEGATIVE_INFINITY;

      for (Piece piece : allPieces) {
        for (int corner = 0; corner < 8; corner++) {
          double x = piece.pos_x() + ((corner & 1) == 0 ? 0 : piece.size_x());
          double y = piece.pos_y() + ((corner & 2) == 0 ? 0 : piece.size_y());
          double z = piece.pos_z() + ((corner & 4) == 0 ? 0 : piece.size_z());
          double[] rotated = piece.rotatePoint(x, y, z);

          minX = Math.min(minX, rotated[0]);
          minY = Math.min(minY, rotated[1]);
          minZ = Math.min(minZ, rotated[2]);
          maxX = Math.max(maxX, rotated[0]);
          maxY = Math.max(maxY, rotated[1]);
          maxZ = Math.max(maxZ, rotated[2]);
        }
      }

      if (allPieces.isEmpty())
        return new Bounds(0, 0, 0, 16, 16, 16);

      return new Bounds(minX, minY, minZ, maxX, maxY, maxZ);
    }
  }

  public record Metadata(List<MetadataOperation> operations) {
    private static final Metadata EMPTY = new Metadata(List.of());
  }

  public sealed interface MetadataOperation permits TextureMoveOperation, TextureSideOperation {
  }

  public record TextureMoveOperation(float x, float y, float z) implements MetadataOperation {
  }

  public record TextureSideOperation(Direction currentDir, Direction secondDir) implements MetadataOperation {
  }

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
    public float textureMoveX() {
      return (float) metadata.operations().stream()
        .filter(TextureMoveOperation.class::isInstance)
        .map(TextureMoveOperation.class::cast)
        .mapToDouble(TextureMoveOperation::x)
        .sum();
    }

    public float textureMoveY() {
      return (float) metadata.operations().stream()
        .filter(TextureMoveOperation.class::isInstance)
        .map(TextureMoveOperation.class::cast)
        .mapToDouble(TextureMoveOperation::y)
        .sum();
    }

    public float textureMoveZ() {
      return (float) metadata.operations().stream()
        .filter(TextureMoveOperation.class::isInstance)
        .map(TextureMoveOperation.class::cast)
        .mapToDouble(TextureMoveOperation::z)
        .sum();
    }

    public int textureRotation(Direction direction) {
      FaceUV faceUV = faceUVs.get(direction);
      return faceUV == null ? 0 : faceUV.rotation();
    }

    private double[] rotatePoint(double x, double y, double z) {
      if (rotationAxis == null || rotationAngle == 0)
        return new double[]{x, y, z};

      double px = x - originX;
      double py = y - originY;
      double pz = z - originZ;
      double radians = Math.toRadians(rotationAngle);
      if (rotationRescale) {
        double factor = 1.0 / Math.cos(radians);
        switch (rotationAxis) {
          case X -> {
            py *= factor;
            pz *= factor;
          }
          case Y -> {
            px *= factor;
            pz *= factor;
          }
          case Z -> {
            px *= factor;
            py *= factor;
          }
        }
      }
      double sin = Math.sin(radians);
      double cos = Math.cos(radians);

      switch (rotationAxis) {
        case X -> {
          double nextY = py * cos - pz * sin;
          pz = py * sin + pz * cos;
          py = nextY;
        }
        case Y -> {
          double nextX = px * cos + pz * sin;
          pz = -px * sin + pz * cos;
          px = nextX;
        }
        case Z -> {
          double nextX = px * cos - py * sin;
          py = px * sin + py * cos;
          px = nextX;
        }
      }

      return new double[]{px + originX, py + originY, pz + originZ};
    }

    public QuadTransform transform(boolean useJsonUV) {
      return (quad, sprite) -> {
        Direction originalFace = quad.computeLightFace();
        if (useJsonUV) {
          FaceUV faceUV = faceUVs.get(originalFace);
          if (faceUV != null)
            faceUV.apply(quad, sprite);
        }

        return true;
      };
    }

    public QuadTransform rotationTransform() {
      return (quad, sprite) -> {
        applyElementRotation(quad);
        return true;
      };
    }

    private void applyElementRotation(MutableQuad quad) {
      if (rotationAxis == null || rotationAngle == 0)
        return;

      if (rotationRescale) {
        float factor = (float) (1.0 / Math.cos(Math.toRadians(rotationAngle)));
        float pivotX = (float) (originX / 16.0);
        float pivotY = (float) (originY / 16.0);
        float pivotZ = (float) (originZ / 16.0);
        for (var vertex : quad.vertices) {
          switch (rotationAxis) {
            case X -> {
              vertex.xyz.y = pivotY + (vertex.xyz.y - pivotY) * factor;
              vertex.xyz.z = pivotZ + (vertex.xyz.z - pivotZ) * factor;
            }
            case Y -> {
              vertex.xyz.x = pivotX + (vertex.xyz.x - pivotX) * factor;
              vertex.xyz.z = pivotZ + (vertex.xyz.z - pivotZ) * factor;
            }
            case Z -> {
              vertex.xyz.x = pivotX + (vertex.xyz.x - pivotX) * factor;
              vertex.xyz.y = pivotY + (vertex.xyz.y - pivotY) * factor;
            }
          }
        }
      }

      float x = rotationAxis == Direction.Axis.X ? rotationAngle : 0;
      float y = rotationAxis == Direction.Axis.Y ? rotationAngle : 0;
      float z = rotationAxis == Direction.Axis.Z ? rotationAngle : 0;
      rotate(pivot(originX, originY, originZ), angle(x, y, z)).transformQuad(quad, null);
    }

    public QuadTransform uvTransform() {
      return (quad, sprite) -> {
        FaceUV faceUV = faceUVs.get(quad.computeLightFace());
        if (faceUV != null)
          faceUV.apply(quad, sprite);
        return true;
      };
    }

    public QuadTransform geometryScaleTransform() {
      float scaleX = (float) Math.max(1.0, size_x / 16.0);
      float scaleY = (float) Math.max(1.0, size_y / 16.0);
      float scaleZ = (float) Math.max(1.0, size_z / 16.0);
      float pivotX = (float) (pos_x / 16.0);
      float pivotY = (float) (pos_y / 16.0);
      float pivotZ = (float) (pos_z / 16.0);

      return (quad, sprite) -> {
        if (scaleX == 1 && scaleY == 1 && scaleZ == 1)
          return true;

        for (var vertex : quad.vertices) {
          vertex.xyz.x = pivotX + (vertex.xyz.x - pivotX) * scaleX;
          vertex.xyz.y = pivotY + (vertex.xyz.y - pivotY) * scaleY;
          vertex.xyz.z = pivotZ + (vertex.xyz.z - pivotZ) * scaleZ;
        }
        return true;
      };
    }


    public void applyNorthUVTransform(int[] vertices, TextureAtlasSprite sprite) {
      FaceUV faceUV = faceUVs.get(Direction.NORTH);
      if (faceUV == null)
        return;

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

      float coeffU = (maxU - minU) / 16.0f;
      float coeffV = (maxV - minV) / 16.0f;
      if (coeffU == 0 || coeffV == 0)
        return;

      float shiftU = 0.0f;
      float shiftV = 0.0f;
      float uRange = sprite.getU1() - sprite.getU0();
      float vRange = sprite.getV1() - sprite.getV0();
      if (uRange == 0 || vRange == 0)
        return;

      for (int vertex = 0; vertex < 4; vertex++) {
        float u = (BakedQuadHelper.getU(vertices, vertex) - sprite.getU0()) / uRange * 16.0f;
        float v = (BakedQuadHelper.getV(vertices, vertex) - sprite.getV0()) / vRange * 16.0f;

        u = u * coeffU + shiftU;
        v = v * coeffV + shiftV;

        BakedQuadHelper.setU(vertices, vertex, sprite.getU(u));
        BakedQuadHelper.setV(vertices, vertex, sprite.getV(v));
      }
    }
  }

  public record FaceUV(float[] positions, float[] uv, int rotation) {
    public void apply(MutableQuad quad, TextureAtlasSprite sprite) {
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
    }
  }
}
