package net.ziftech.copycats_extended.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_MIXER.CopycatMechanicalMixerBlockEntity;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatMechanicalPartialModels;

public class CopycatMechanicalMixerRenderer extends KineticBlockEntityRenderer<CopycatMechanicalMixerBlockEntity> {
  public CopycatMechanicalMixerRenderer(BlockEntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  public boolean shouldRenderOffScreen(CopycatMechanicalMixerBlockEntity be) {
    return true;
  }

  @Override
  protected void renderSafe(CopycatMechanicalMixerBlockEntity be, float partialTicks, PoseStack ms,
      MultiBufferSource buffer, int light, int overlay) {
    if (VisualizationManager.supportsVisualization(be.getLevel()))
      return;

    BlockState state = be.getBlockState();
    VertexConsumer solid = buffer.getBuffer(RenderType.solid());

    SuperByteBuffer cogwheel = CachedBuffers.partial(AllPartialModels.SHAFTLESS_COGWHEEL, state);
    standardKineticRotationTransform(cogwheel, be, light).renderInto(ms, solid);

    float headOffset = be.getRenderedHeadOffset(partialTicks);
    float speed = be.getRenderedHeadRotationSpeed(partialTicks);
    float time = AnimationTickHolder.getRenderTime(be.getLevel());
    float angle = ((time * speed * 6 / 10f) % 360) / 180 * (float) Math.PI;

    SuperByteBuffer pole = CachedBuffers.partial(CopycatMechanicalPartialModels.MECHANICAL_MIXER_POLE, state);
    pole.translate(0, -headOffset, 0)
      .light(light)
      .renderInto(ms, solid);

    VertexConsumer cutout = buffer.getBuffer(RenderType.cutoutMipped());
    SuperByteBuffer head = CachedBuffers.partial(CopycatMechanicalPartialModels.MECHANICAL_MIXER_HEAD, state);
    head.rotateCentered(angle, Direction.UP)
      .translate(0, -headOffset, 0)
      .light(light)
      .renderInto(ms, cutout);
  }
}
