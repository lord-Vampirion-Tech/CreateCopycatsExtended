package net.ziftech.copycats_extended.block.FunctionalCopycats.PARALLEL_GEARBOX;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.AbstractInstance;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.model.Models;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public class CopycatParallelGearboxVisual extends KineticBlockEntityVisual<CopycatParallelGearboxBlockEntity> {
  protected final EnumMap<Direction, RotatingInstance> shafts = new EnumMap<>(Direction.class);
  protected Direction sourceFacing;

  public CopycatParallelGearboxVisual(VisualizationContext context, CopycatParallelGearboxBlockEntity be, float partialTick) {
    super(context, be, partialTick);
    updateSourceFacing();
    var instancer = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT_HALF));
    Direction.Axis boxAxis = blockState.getValue(BlockStateProperties.AXIS);
    for (Direction direction : Iterate.directions) {
      if (direction.getAxis() == boxAxis) continue;
      RotatingInstance instance = instancer.createInstance();
      instance.setup(be, direction.getAxis(), getSpeed(direction))
        .setPosition(getVisualPosition()).rotateToFace(Direction.SOUTH, direction).setChanged();
      shafts.put(direction, instance);
    }
  }

  private float getSpeed(Direction direction) {
    return blockEntity.getSpeed() * (sourceFacing == null ? 1 :
      CopycatParallelGearboxBlockEntity.getParallelModifier(direction, sourceFacing));
  }

  private void updateSourceFacing() {
    sourceFacing = blockEntity.hasSource() ? blockEntity.getSourceFacing() : null;
  }

  @Override public void update(float pt) {
    updateSourceFacing();
    for (Map.Entry<Direction, RotatingInstance> entry : shafts.entrySet())
      entry.getValue().setup(blockEntity, entry.getKey().getAxis(), getSpeed(entry.getKey())).setChanged();
  }
  @Override public void updateLight(float pt) { relight(shafts.values().toArray(FlatLit[]::new)); }
  @Override protected void _delete() { shafts.values().forEach(AbstractInstance::delete); shafts.clear(); }
  @Override public void collectCrumblingInstances(Consumer<Instance> consumer) { shafts.values().forEach(consumer); }
}
