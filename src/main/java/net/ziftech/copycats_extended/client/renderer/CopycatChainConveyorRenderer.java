package net.ziftech.copycats_extended.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;

import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR.CopycatChainConveyorBlockEntity;

public class CopycatChainConveyorRenderer extends KineticBlockEntityRenderer<CopycatChainConveyorBlockEntity> {
  public CopycatChainConveyorRenderer(Context context) {
    super(context);
  }

  @Override
  protected void renderSafe(
    CopycatChainConveyorBlockEntity be,
    float partialTicks,
    PoseStack ms,
    MultiBufferSource buffer,
    int light,
    int overlay
  ) {
    renderRotatingBuffer(
      be,
      CachedBuffers.partial(AllPartialModels.CHAIN_CONVEYOR_WHEEL, be.getBlockState()),
      ms,
      buffer.getBuffer(RenderType.cutoutMipped()),
      light
    );
  }
}
