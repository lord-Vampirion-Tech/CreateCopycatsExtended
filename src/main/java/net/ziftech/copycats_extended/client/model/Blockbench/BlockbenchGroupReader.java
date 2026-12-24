package net.ziftech.copycats_extended.client.model.Blockbench;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;

final class BlockbenchGroupReader {
  private BlockbenchGroupReader() {}

  static List<Integer> readGroupIndices(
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
      if (hasAlias(group.get("name").getAsString(), groupName, modelLocation)) {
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

  static void collectIndices(JsonArray children, List<Integer> result) {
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

  static Map<Integer, List<String>> readGroupElementPaths(
    JsonArray groups,
    String groupName,
    JsonArray elements,
    int elementCount,
    ResourceLocation modelLocation
  ) {
    if (groups == null)
      return Map.of();

    JsonObject selectedGroup = null;
    for (JsonElement element : groups) {
      JsonObject group = element.getAsJsonObject();
      if (hasAlias(group.get("name").getAsString(), groupName, modelLocation)) {
        selectedGroup = group;
        break;
      }
    }

    if (selectedGroup == null)
      return Map.of();

    Map<Integer, List<String>> paths = new java.util.HashMap<>();
    collectElementPaths(selectedGroup.getAsJsonArray("children"), List.of(""), elements, elementCount, paths, modelLocation);
    return Map.copyOf(paths);
  }

  static void collectElementPaths(
    JsonArray children,
    List<String> parentPaths,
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
        for (String parent : parentPaths) {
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
        List<String> parentAliases = parentPaths;
        List<String> nestedPaths = new ArrayList<>();
        for (String parent : parentAliases) {
          for (String alias : groupAliases)
            nestedPaths.add(parent.isEmpty() ? alias : alias.isEmpty() ? parent : parent + "/" + alias);
        }
        collectElementPaths(nestedChildren, nestedPaths, elements, elementCount, paths, modelLocation);
      }
    }
  }

  static boolean hasAlias(String declaration, String expected, ResourceLocation modelLocation) {
    return readAliases(declaration, modelLocation, "group '" + declaration + "'").contains(expected);
  }

  static List<String> readAliases(String declaration, ResourceLocation modelLocation, String context) {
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


}
