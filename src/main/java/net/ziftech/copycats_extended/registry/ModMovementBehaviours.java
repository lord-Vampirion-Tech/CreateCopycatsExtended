package net.ziftech.copycats_extended.registry;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.drill.DrillMovementBehaviour;

import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public final class ModMovementBehaviours {
  private ModMovementBehaviours() {}

  public static void register(FMLCommonSetupEvent event) {
    event.enqueueWork(() -> {
      MovementBehaviour.REGISTRY.register(ModBlocks.COPYCAT_DRILL.get(), new DrillMovementBehaviour());
      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_DRILL.get(), () -> 4.0);
    });
  }
}
