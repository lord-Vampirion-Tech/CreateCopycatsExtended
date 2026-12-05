package net.ziftech.copycats_extended.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Blockbench_GroupModel {
  private static final ResourceLocation DRILL_MODEL_LOCATION = ResourceLocation.fromNamespaceAndPath(
    "copycats_extended",
    "models/block/copycat_drill.json"
  );

  private static final Map<GroupKey, List<Piece>> GROUP_CACHE = new HashMap<>();

  private Blockbench_GroupModel() {
  }

  public static List<Piece> loadPieces(String groupName) {
    return loadPieces(DRILL_MODEL_LOCATION, groupName);
  }

  public static List<Piece> loadPieces(ResourceLocation modelLocation, String groupName) {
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
        JsonObject faces = element.getAsJsonObject("faces");
        int cullMask = MutableCullFace.DOWN | MutableCullFace.UP | MutableCullFace.NORTH
          | MutableCullFace.SOUTH | MutableCullFace.WEST | MutableCullFace.EAST;

        for (Direction direction : Direction.values()) {
          if (faces.has(direction.getName()))
            cullMask &= ~faceFlag(direction);
        }

        double x = from.get(0).getAsDouble();
        double y = from.get(1).getAsDouble();
        double z = from.get(2).getAsDouble();

        result.add(new Piece(
          x, y, z,
          to.get(0).getAsDouble() - x,
          to.get(1).getAsDouble() - y,
          to.get(2).getAsDouble() - z,
          cullMask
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
      case DOWN -> MutableCullFace.DOWN;
      case UP -> MutableCullFace.UP;
      case NORTH -> MutableCullFace.NORTH;
      case SOUTH -> MutableCullFace.SOUTH;
      case WEST -> MutableCullFace.WEST;
      case EAST -> MutableCullFace.EAST;
    };
  }

  private record GroupKey(ResourceLocation modelLocation, String groupName) {
  }

  public record Piece(
    double x,
    double y,
    double z,
    double sizeX,
    double sizeY,
    double sizeZ,
    int cullMask
  ) {
  }
}
