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

  private String lastDiagnosticsKey;

  public CopycatSawRenderer(BlockEntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  protected void renderBlade(SawBlockEntity be, PoseStack ms, MultiBufferSource buffer, int light) {
    {
      var state = be.getBlockState();
      var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
      var sprite = atlas.getSprite(SAW_TEXTURE);
      var contents = sprite.contents();
      boolean texturePresent = atlas.getTextures().containsKey(SAW_TEXTURE);
      long uniqueFrames = contents.getUniqueFrames().count();
      float speed = be.getSpeed();

      String bladeModel;
      if (SawBlock.isHorizontal(state)) {
        bladeModel = speed > 0 ? "horizontal_active"
          : speed < 0 ? "horizontal_reversed" : "horizontal_inactive";
      } else {
        bladeModel = speed > 0 ? "vertical_active"
          : speed < 0 ? "vertical_reversed" : "vertical_inactive";
      }

      String diagnosticsKey = bladeModel + ":" + texturePresent + ":" + contents.name() + ":" + uniqueFrames;
      if (!diagnosticsKey.equals(lastDiagnosticsKey)) {
        System.out.printf(
        "[CCE][SAW-ANIMATION] pos=%s speed=%.3f facing=%s axisAlongFirst=%s flipped=%s model=%s texture=%s texturePresent=%s sprite=%s uniqueFrames=%d atlas=%s%n",
        be.getBlockPos(),
        speed,
        state.getValue(SawBlock.FACING),
        state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE),
        state.getValue(SawBlock.FLIPPED),
        bladeModel,
        SAW_TEXTURE,
        texturePresent,
        contents.name(),
        uniqueFrames,
        atlas.location()
      );
        lastDiagnosticsKey = diagnosticsKey;
      }
    }

    super.renderBlade(be, ms, buffer, light);
  }
}
