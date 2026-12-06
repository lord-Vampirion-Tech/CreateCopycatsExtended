package net.ziftech.copycats_extended.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

public class CopycatSawRenderer extends SawRenderer {
  private static final ResourceLocation SAW_TEXTURE =
    ResourceLocation.withDefaultNamespace("block/stonecutter_saw");

  public CopycatSawRenderer(BlockEntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  protected void renderBlade(SawBlockEntity be, PoseStack ms, MultiBufferSource buffer, int light) {
    var atlas = Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
    var sprite = atlas.getSprite(SAW_TEXTURE);
    sprite.contents().getUniqueFrames().count();
    atlas.getTextures().containsKey(SAW_TEXTURE);

    super.renderBlade(be, ms, buffer, light);
  }
}
