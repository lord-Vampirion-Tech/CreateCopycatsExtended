package net.ziftech.copycats_extended.client;

import java.util.function.Consumer;

import org.joml.Quaternionf;

import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.ShaftVisual;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;

import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_PRESS.CopycatMechanicalPressBlockEntity;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatMechanicalPartialModels;

public class CopycatMechanicalPressVisual extends ShaftVisual<CopycatMechanicalPressBlockEntity> implements SimpleDynamicVisual {
  private final OrientedInstance pressHead;

  public CopycatMechanicalPressVisual(VisualizationContext context, CopycatMechanicalPressBlockEntity blockEntity,
      float partialTick) {
    super(context, blockEntity, partialTick);

    pressHead = instancerProvider()
      .instancer(InstanceTypes.ORIENTED, Models.partial(CopycatMechanicalPartialModels.MECHANICAL_PRESS_HEAD))
      .createInstance();

    Quaternionf rotation = Axis.YP.rotationDegrees(
      AngleHelper.horizontalAngle(blockState.getValue(MechanicalPressBlock.HORIZONTAL_FACING))
    );
    pressHead.rotation(rotation);

    transformModels(partialTick);
  }

  @Override
  public void beginFrame(DynamicVisual.Context context) {
    transformModels(context.partialTick());
  }

  private void transformModels(float partialTick) {
    pressHead.position(getVisualPosition())
      .translatePosition(0, -getRenderedHeadOffset(partialTick), 0)
      .setChanged();
  }

  private float getRenderedHeadOffset(float partialTick) {
    PressingBehaviour behaviour = blockEntity.getPressingBehaviour();
    return behaviour.getRenderedHeadOffset(partialTick) * behaviour.mode.headOffset;
  }

  @Override
  public void updateLight(float partialTick) {
    super.updateLight(partialTick);
    relight(pressHead);
  }

  @Override
  protected void _delete() {
    super._delete();
    pressHead.delete();
  }

  @Override
  public void collectCrumblingInstances(Consumer<Instance> consumer) {
    super.collectCrumblingInstances(consumer);
    consumer.accept(pressHead);
  }
}
