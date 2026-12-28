package net.ziftech.copycats_extended.client.model.Blockbench;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.Piece;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.Metadata;

final class BlockbenchModelLoader {
  private BlockbenchModelLoader() {}

  static GroupModel load(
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

      List<Integer> originalIndices = BlockbenchGroupReader.readGroupIndices(
        groups, "original", elements.size(), modelLocation, false
      );
      List<Integer> copycatIndices = BlockbenchGroupReader.readGroupIndices(
        groups, "copycat", elements.size(), modelLocation, false
      );
      Map<Integer, List<String>> originalPaths = BlockbenchGroupReader.readGroupElementPaths(
        groups, "original", elements, elements.size(), modelLocation
      );
      Map<Integer, List<String>> copycatPaths = BlockbenchGroupReader.readGroupElementPaths(
        groups, "copycat", elements, elements.size(), modelLocation
      );

      Map<String, Metadata> metadata = copycatIndices.isEmpty()
        ? Map.of()
        : BlockbenchMetadataReader.readMetadata(modelLocation);
      if (!copycatIndices.isEmpty()) {
        BlockbenchMetadataReader.validateMetadataKeys(
          metadata, copycatIndices, elements, copycatPaths, "copycat", modelLocation
        );
      }

      List<Integer> indicatorIndices = originalIndices.stream()
        .filter(index -> isIndicator(originalPaths.getOrDefault(index, List.of())))
        .toList();
      List<Integer> regularOriginalIndices = originalIndices.stream()
        .filter(index -> !isIndicator(originalPaths.getOrDefault(index, List.of())))
        .toList();

      JsonObject textures = root.getAsJsonObject("textures");
      List<Piece> originalPieces = BlockbenchPieceFactory.createPieces(
        regularOriginalIndices, elements, false, textures, modelLocation, textureGetter, Map.of(), originalPaths
      );
      List<Piece> indicatorPieces = BlockbenchPieceFactory.createPieces(
        indicatorIndices, elements, false, textures, modelLocation, textureGetter, Map.of(), originalPaths
      );
      List<Piece> copycatPieces = BlockbenchPieceFactory.createPieces(
        copycatIndices, elements, true, textures, modelLocation, textureGetter, metadata, copycatPaths
      );

      BakedModel originalModel = BlockbenchModelBaker.bakeGroup(
        root, elements, originalIndices, modelLocation, textureGetter
      );
      if (translucentOriginal)
        originalModel = new BlockbenchModelBaker.TranslucentBakedModel(originalModel);

      return new GroupModel(originalModel, originalPieces, indicatorPieces, copycatPieces);
    } catch (Exception exception) {
      throw new IllegalStateException("Failed to load Blockbench model " + modelLocation, exception);
    }
  }

  private static boolean isIndicator(List<String> paths) {
    return paths.stream().anyMatch(path ->
      java.util.Arrays.asList(path.split("/", -1)).contains("[INDICATE]")
    );
  }
}
