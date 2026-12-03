package net.ziftech.copycats_extended.client.model;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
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
import java.util.List;

public final class BlockbenchGroupModel extends BakedModelWrapper<BakedModel> {
  private static final ResourceLocation MODEL_LOCATION = ResourceLocation.fromNamespaceAndPath(
    "copycats_extended",
    "models/block/copycat_drill.json"
  );

  private static final int VERTEX_STRIDE =
    DefaultVertexFormat.BLOCK.getVertexSize() / Integer.BYTES;

  private static final double EPSILON = 0.0001;

  private final List<AABB> bounds;
  private final boolean useMaterialTexture;

  private BlockbenchGroupModel(BakedModel originalModel, List<AABB> bounds, boolean useMaterialTexture) {
    super(originalModel);
    this.bounds = bounds;
    this.useMaterialTexture = useMaterialTexture;
  }

  public static BakedModel select(BakedModel originalModel, String groupName) {
    return new BlockbenchGroupModel(originalModel, loadGroupBounds(groupName), false);
  }

  public static BakedModel selectMaterial(BakedModel originalModel, String groupName) {
    return new BlockbenchGroupModel(originalModel, loadGroupBounds(groupName), true);
  }

  private static List<AABB> loadGroupBounds(String groupName) {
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

      List<AABB> result = new ArrayList<>();
      collectBounds(selectedGroup.getAsJsonArray("children"), elements, result);

      if (result.isEmpty())
        throw new IllegalStateException("Blockbench group '" + groupName + "' has no elements");

      return List.copyOf(result);
    } catch (Exception exception) {
      throw new IllegalStateException("Failed to load Blockbench group '" + groupName + "'", exception);
    }
  }

  private static void collectBounds(JsonArray children, JsonArray elements, List<AABB> result) {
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
            throw new IllegalStateException("Rotated Blockbench elements are not supported by group quad filtering");
        }

        result.add(new AABB(
          from.get(0).getAsDouble() / 16.0,
          from.get(1).getAsDouble() / 16.0,
          from.get(2).getAsDouble() / 16.0,
          to.get(0).getAsDouble() / 16.0,
          to.get(1).getAsDouble() / 16.0,
          to.get(2).getAsDouble() / 16.0
        ));
      } else if (child.isJsonObject()) {
        JsonArray nested = child.getAsJsonObject().getAsJsonArray("children");
        if (nested != null)
          collectBounds(nested, elements, result);
      }
    }
  }

  @Override
  public List<BakedQuad> getQuads(
    @Nullable BlockState state,
    @Nullable Direction side,
    RandomSource random
  ) {
    return retexture(
      filter(super.getQuads(state, side, random)),
      state,
      side,
      random,
      ModelData.EMPTY,
      null
    );
  }

  @Override
  public List<BakedQuad> getQuads(
    @Nullable BlockState state,
    @Nullable Direction side,
    RandomSource random,
    ModelData data,
    @Nullable RenderType renderType
  ) {
    return retexture(
      filter(super.getQuads(state, side, random, data, renderType)),
      state,
      side,
      random,
      data,
      renderType
    );
  }

  private List<BakedQuad> filter(List<BakedQuad> quads) {
    List<BakedQuad> result = new ArrayList<>();
    for (BakedQuad quad : quads) {
      if (belongsToGroup(quad))
        result.add(quad);
    }
    return result;
  }


  private List<BakedQuad> retexture(
    List<BakedQuad> quads,
    @Nullable BlockState material,
    @Nullable Direction side,
    RandomSource random,
    ModelData data,
    @Nullable RenderType renderType
  ) {
    if (!useMaterialTexture || material == null || quads.isEmpty())
      return quads;

    BakedModel materialModel = CopycatModelCore.getModelOf(material);
    List<BakedQuad> result = new ArrayList<>(quads.size());

    for (BakedQuad quad : quads) {
      Direction face = side != null ? side : quad.getDirection();
      List<BakedQuad> materialQuads = materialModel.getQuads(
        material,
        face,
        random,
        data,
        renderType
      );

      BakedQuad materialQuad = materialQuads.isEmpty() ? null : materialQuads.get(0);
      TextureAtlasSprite sprite = materialQuad != null
        ? materialQuad.getSprite()
        : materialModel.getParticleIcon(data);
      int tintIndex = materialQuad != null
        ? materialQuad.getTintIndex()
        : quad.getTintIndex();

      result.add(new BakedQuad(
        quad.getVertices(),
        tintIndex,
        quad.getDirection(),
        sprite,
        quad.isShade(),
        false
      ));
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
}
