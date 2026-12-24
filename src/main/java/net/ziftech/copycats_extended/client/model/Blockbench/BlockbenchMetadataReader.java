package net.ziftech.copycats_extended.client.model.Blockbench;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.Metadata;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.MetadataOperation;

final class BlockbenchMetadataReader {
  private static final String METADATA_SECTION = "copycats_extended:model_metadata";

  private BlockbenchMetadataReader() {}

  static void validateMetadataKeys(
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
      List<String> names = BlockbenchGroupReader.readAliases(element.has("name") ? element.get("name").getAsString() : "<unnamed:" + index + ">", modelLocation, "cube " + index);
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

  static Metadata resolveMetadata(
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

  static boolean matchesRegex(String expression, String value) {
    return Pattern.matches(expression, value);
  }

  static int regexSpecificity(String expression) {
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


  static Map<String, Metadata> readMetadata(ResourceLocation modelLocation) {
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

        result.put(entry.getKey(), readOperations(
          entry.getValue().getAsJsonArray(), metadataLocation, entry.getKey()
        ));
      }
      return java.util.Collections.unmodifiableMap(result);
    } catch (Exception exception) {
      throw new IllegalStateException("Failed to load model metadata " + metadataLocation, exception);
    }
  }

  private static Metadata readOperations(
    JsonArray operationsJson,
    ResourceLocation metadataLocation,
    String rule
  ) {
    List<MetadataOperation> operations = new ArrayList<>();
    for (JsonElement element : operationsJson) {
      JsonObject operation = element.getAsJsonObject();
      String type = operation.get("type").getAsString();
      switch (type) {
        case "texture_move" -> operations.add(new Blockbench_GroupModel.TextureMoveOperation(
          operation.get("x").getAsFloat(),
          operation.get("y").getAsFloat(),
          operation.get("z").getAsFloat()
        ));
        case "texture_side" -> operations.add(new Blockbench_GroupModel.TextureSideOperation(
          readDirection(operation, "current_dir"),
          readDirection(operation, "second_dir")
        ));
        default -> throw new IllegalStateException(
          "Unknown metadata operation '" + type + "' in " + metadataLocation + " for " + rule
        );
      }
    }
    return new Metadata(List.copyOf(operations));
  }

  static Direction readDirection(JsonObject object, String key) {
    Direction direction = Direction.byName(object.get(key).getAsString().toLowerCase(Locale.ROOT));
    if (direction == null)
      throw new IllegalStateException("Invalid direction '" + object.get(key).getAsString() + "' for " + key);
    return direction;
  }


}
