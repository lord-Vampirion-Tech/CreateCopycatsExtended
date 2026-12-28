package net.ziftech.copycats_extended.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.content.logistics.depot.DepotRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DEPOT.CopycatDepotBlockEntity;

public class CopycatDepotRenderer extends SafeBlockEntityRenderer<CopycatDepotBlockEntity> {
  public CopycatDepotRenderer(BlockEntityRendererProvider.Context context) {}

  @Override
  protected void renderSafe(CopycatDepotBlockEntity be, float partialTicks, PoseStack ms,
      MultiBufferSource buffer, int light, int overlay) {
    DepotRenderer.renderItemsOf(be, partialTicks, ms, buffer, light, overlay,
      be.getBehaviour(DepotBehaviour.TYPE));
  }
}
