package net.ziftech.copycats_extended.block.FunctionalCopycats.PARALLEL_GEARBOX;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class CopycatParallelGearboxRenderer extends KineticBlockEntityRenderer<CopycatParallelGearboxBlockEntity> {
  public CopycatParallelGearboxRenderer(BlockEntityRendererProvider.Context context) { super(context); }

  @Override protected void renderSafe(CopycatParallelGearboxBlockEntity be, float partialTicks, PoseStack ms,
      MultiBufferSource buffer, int light, int overlay) {
    if (VisualizationManager.supportsVisualization(be.getLevel())) return;
    Axis boxAxis = be.getBlockState().getValue(BlockStateProperties.AXIS);
    BlockPos pos = be.getBlockPos();
    float time = AnimationTickHolder.getRenderTime(be.getLevel());
    for (Direction direction : Iterate.directions) {
      Axis axis = direction.getAxis();
      if (boxAxis == axis) continue;
      SuperByteBuffer shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, be.getBlockState(), direction);
      float angle = (time * be.getSpeed() * 3f / 10) % 360;
      if (be.getSpeed() != 0 && be.hasSource())
        angle *= CopycatParallelGearboxBlockEntity.getParallelModifier(direction, be.getSourceFacing());
      angle += getRotationOffsetForPosition(be, pos, axis);
      angle = angle / 180f * (float) Math.PI;
      kineticRotationTransform(shaft, be, axis, angle, light);
      shaft.renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }
  }
}
