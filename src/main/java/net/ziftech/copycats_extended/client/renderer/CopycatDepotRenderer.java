package net.ziftech.copycats_extended.client.renderer;

import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.content.logistics.depot.DepotRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DEPOT.CopycatDepotBlockEntity;

public class CopycatDepotRenderer extends SafeBlockEntityRenderer<CopycatDepotBlockEntity> {
  public CopycatDepotRenderer(BlockEntityRendererProvider.Context context) {}

  @Override
  protected void renderSafe(CopycatDepotBlockEntity be, float partialTicks, PoseStack poseStack,
      MultiBufferSource buffer, int light, int overlay) {
    DepotBehaviour behaviour = be.getBehaviour(DepotBehaviour.TYPE);
    if (behaviour == null)
      return;
    DepotRenderer.renderItemsOf(be, partialTicks, poseStack, buffer, light, overlay, behaviour);
  }
}
