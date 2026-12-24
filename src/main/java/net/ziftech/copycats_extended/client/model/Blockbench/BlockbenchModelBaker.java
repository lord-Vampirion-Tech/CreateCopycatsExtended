package net.ziftech.copycats_extended.client.model.Blockbench;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import com.simibubi.create.foundation.model.BakedModelWrapperWithData;

import net.minecraft.client.renderer.RenderType;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;

import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;

import org.joml.Vector3f;

import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel;

final class BlockbenchModelBaker {
  private BlockbenchModelBaker() {}

  static BakedModel bakeGroup(
    JsonObject root,
    JsonArray elements,
    List<Integer> indices,
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter
  ) {
    JsonObject textures = root.getAsJsonObject("textures");
    SimpleBakedModel.Builder builder = new SimpleBakedModel.Builder(
      true, true, true, ItemTransforms.NO_TRANSFORMS, ItemOverrides.EMPTY
    );

    TextureAtlasSprite particle = textures != null && textures.has("particle")
      ? textureGetter.apply(new Material(
          InventoryMenu.BLOCK_ATLAS,
          BlockbenchPieceFactory.resolveTexture(textures, "particle")
        ))
      : null;

    FaceBakery bakery = new FaceBakery();
    for (int index : indices)
      particle = bakeElement(elements.get(index).getAsJsonObject(), textures, modelLocation,
        textureGetter, bakery, builder, particle);

    if (particle == null)
      throw new IllegalStateException("Blockbench group has no textured faces: " + modelLocation);

    return builder.particle(particle).build();
  }

  private static TextureAtlasSprite bakeElement(
    JsonObject element,
    JsonObject textures,
    ResourceLocation modelLocation,
    Function<Material, TextureAtlasSprite> textureGetter,
    FaceBakery bakery,
    SimpleBakedModel.Builder builder,
    TextureAtlasSprite particle
  ) {
    Vector3f from = BlockbenchPieceFactory.vector(element.getAsJsonArray("from"));
    Vector3f to = BlockbenchPieceFactory.vector(element.getAsJsonArray("to"));
    BlockElementRotation rotation = BlockbenchPieceFactory.readRotation(element.getAsJsonObject("rotation"));
    boolean shade = !element.has("shade") || element.get("shade").getAsBoolean();

    for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject("faces").entrySet()) {
      Direction direction = Direction.byName(entry.getKey());
      if (direction == null)
        throw new IllegalStateException("Unknown face '" + entry.getKey() + "' in " + modelLocation);

      particle = bakeFace(
        entry.getValue().getAsJsonObject(), direction, from, to, textures, textureGetter,
        bakery, rotation, shade, builder, particle
      );
    }
    return particle;
  }

  private static TextureAtlasSprite bakeFace(
    JsonObject faceJson,
    Direction direction,
    Vector3f from,
    Vector3f to,
    JsonObject textures,
    Function<Material, TextureAtlasSprite> textureGetter,
    FaceBakery bakery,
    BlockElementRotation rotation,
    boolean shade,
    SimpleBakedModel.Builder builder,
    TextureAtlasSprite particle
  ) {
    String texture = faceJson.get("texture").getAsString();
    ResourceLocation textureLocation = BlockbenchPieceFactory.resolveTexture(textures, texture);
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

    BlockElementFace face = new BlockElementFace(cullFace, tintIndex, texture, new BlockFaceUV(uv, uvRotation));
    var quad = bakery.bakeQuad(
      from, to, face, sprite, direction, BlockModelRotation.X0_Y0, rotation, shade
    );

    if (cullFace == null)
      builder.addUnculledFace(quad);
    else
      builder.addCulledFace(cullFace, quad);

    return particle;
  }


  static final class TranslucentBakedModel extends BakedModelWrapperWithData {
    TranslucentBakedModel(BakedModel originalModel) {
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


}
