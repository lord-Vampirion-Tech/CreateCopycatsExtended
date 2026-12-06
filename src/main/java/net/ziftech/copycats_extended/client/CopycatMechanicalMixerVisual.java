package net.ziftech.copycats_extended.client;

import java.util.function.Consumer;

import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;

import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_MIXER.CopycatMechanicalMixerBlockEntity;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatMechanicalPartialModels;

public class CopycatMechanicalMixerVisual extends SingleAxisRotatingVisual<CopycatMechanicalMixerBlockEntity>
    implements SimpleDynamicVisual {
  private final RotatingInstance mixerHead;
  private final OrientedInstance mixerPole;
  private final CopycatMechanicalMixerBlockEntity mixer;

  public CopycatMechanicalMixerVisual(VisualizationContext context, CopycatMechanicalMixerBlockEntity blockEntity,
      float partialTick) {
    super(context, blockEntity, partialTick, Models.partial(AllPartialModels.SHAFTLESS_COGWHEEL));
    this.mixer = blockEntity;

    mixerHead = instancerProvider()
      .instancer(AllInstanceTypes.ROTATING, Models.partial(CopycatMechanicalPartialModels.MECHANICAL_MIXER_HEAD))
      .createInstance();
    mixerHead.setRotationAxis(Direction.Axis.Y);

    mixerPole = instancerProvider()
      .instancer(InstanceTypes.ORIENTED, Models.partial(CopycatMechanicalPartialModels.MECHANICAL_MIXER_POLE))
      .createInstance();

    animate(partialTick);
  }

  @Override
  public void beginFrame(DynamicVisual.Context context) {
    animate(context.partialTick());
  }

  private void animate(float partialTick) {
    float headOffset = mixer.getRenderedHeadOffset(partialTick);
    transformPole(headOffset);
    transformHead(headOffset, partialTick);
  }

  private void transformHead(float headOffset, float partialTick) {
    float speed = mixer.getRenderedHeadRotationSpeed(partialTick);
    mixerHead.setPosition(getVisualPosition())
      .nudge(0, -headOffset, 0)
      .setRotationalSpeed(speed * 2 * RotatingInstance.SPEED_MULTIPLIER)
      .setChanged();
  }

  private void transformPole(float headOffset) {
    mixerPole.position(getVisualPosition())
      .translatePosition(0, -headOffset, 0)
      .setChanged();
  }

  @Override
  public void updateLight(float partialTick) {
    super.updateLight(partialTick);
    relight(pos.below(), mixerHead);
    relight(mixerPole);
  }

  @Override
  protected void _delete() {
    super._delete();
    mixerHead.delete();
    mixerPole.delete();
  }

  @Override
  public void collectCrumblingInstances(Consumer<Instance> consumer) {
    super.collectCrumblingInstances(consumer);
    consumer.accept(mixerHead);
    consumer.accept(mixerPole);
  }
}
