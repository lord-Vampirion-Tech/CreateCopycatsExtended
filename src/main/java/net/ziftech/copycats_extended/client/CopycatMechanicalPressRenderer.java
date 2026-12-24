package net.ziftech.copycats_extended.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_PRESS.CopycatMechanicalPressBlockEntity;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatMechanicalPartialModels;
import org.jetbrains.annotations.NotNull;

public class CopycatMechanicalPressRenderer extends KineticBlockEntityRenderer<CopycatMechanicalPressBlockEntity> {
  public CopycatMechanicalPressRenderer(BlockEntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  public boolean shouldRenderOffScreen(@NotNull CopycatMechanicalPressBlockEntity be) {
    return true;
  }

  @Override
  protected void renderSafe(CopycatMechanicalPressBlockEntity be, float partialTicks, PoseStack ms,
      MultiBufferSource buffer, int light, int overlay) {
    super.renderSafe(be, partialTicks, ms, buffer, light, overlay);

    if (VisualizationManager.supportsVisualization(be.getLevel()))
      return;

    BlockState state = be.getBlockState();
    PressingBehaviour pressingBehaviour = be.getPressingBehaviour();
    float headOffset = pressingBehaviour.getRenderedHeadOffset(partialTicks) * pressingBehaviour.mode.headOffset;

    SuperByteBuffer head = CachedBuffers.partialFacing(
      CopycatMechanicalPartialModels.MECHANICAL_PRESS_HEAD,
      state,
      state.getValue(MechanicalPressBlock.HORIZONTAL_FACING)
    );
    head.translate(0, -headOffset, 0)
      .light(light)
      .renderInto(ms, buffer.getBuffer(RenderType.solid()));
  }

  @Override
  protected BlockState getRenderedBlockState(CopycatMechanicalPressBlockEntity be) {
    return shaft(getRotationAxisOf(be));
  }
}
