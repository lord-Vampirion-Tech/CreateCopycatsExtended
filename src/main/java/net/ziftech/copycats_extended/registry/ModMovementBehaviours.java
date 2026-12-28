package net.ziftech.copycats_extended.registry;

import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.content.logistics.depot.MountedDepotInteractionBehaviour;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.drill.DrillMovementBehaviour;
import com.simibubi.create.content.kinetics.saw.SawMovementBehaviour;

import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public final class ModMovementBehaviours {
  private ModMovementBehaviours() {}

  public static void register(FMLCommonSetupEvent event) {
    event.enqueueWork(() -> {
      MovementBehaviour.REGISTRY.register(ModBlocks.COPYCAT_DRILL.get(), new DrillMovementBehaviour());
      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_DRILL.get(), () -> 4.0);

      MovementBehaviour.REGISTRY.register(ModBlocks.COPYCAT_SAW.get(), new SawMovementBehaviour());
      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_SAW.get(), () -> 4.0);

      var depot = ModBlocks.COPYCAT_DEPOT.get();
      MovingInteractionBehaviour.REGISTRY.register(depot, new MountedDepotInteractionBehaviour());
      MountedItemStorageType.REGISTRY.register(depot, AllMountedStorageTypes.DEPOT.get());

      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_GEARBOX.get(), () -> 0.0);
      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_CLUTCH.get(), () -> 0.0);
      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_GEARSHIFT.get(), () -> 0.0);

      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_MECHANICAL_PRESS.get(), () -> 8.0);
      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_MECHANICAL_MIXER.get(), () -> 4.0);
    });
  }
}
