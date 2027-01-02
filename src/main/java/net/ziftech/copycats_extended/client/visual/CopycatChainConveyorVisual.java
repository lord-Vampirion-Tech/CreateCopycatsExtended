package net.ziftech.copycats_extended.client.visual;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR.CopycatChainConveyorBlockEntity;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;

public class CopycatChainConveyorVisual extends SingleAxisRotatingVisual<CopycatChainConveyorBlockEntity> {
  public CopycatChainConveyorVisual(
    VisualizationContext context,
    CopycatChainConveyorBlockEntity blockEntity,
    float partialTick
  ) {
    super(context, blockEntity, partialTick, Models.partial(AllPartialModels.CHAIN_CONVEYOR_WHEEL));
  }
}
