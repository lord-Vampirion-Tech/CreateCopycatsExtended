package net.ziftech.copycats_extended.registry;

import com.simibubi.create.AllDisplaySources;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.deployer.DeployerMovementBehaviour;
import com.simibubi.create.content.kinetics.deployer.DeployerMovingInteraction;
import com.simibubi.create.content.kinetics.drill.DrillMovementBehaviour;
import com.simibubi.create.content.kinetics.saw.SawMovementBehaviour;
import com.simibubi.create.content.logistics.depot.MountedDepotInteractionBehaviour;

import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public final class ModMovementBehaviours {
  private ModMovementBehaviours() {}

  public static void register(FMLCommonSetupEvent event) {
    event.enqueueWork(() -> {
      MovementBehaviour.REGISTRY.register(ModBlocks.COPYCAT_DRILL.get(), new DrillMovementBehaviour());
      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_DRILL.get(), () -> 4.0);
      MovementBehaviour.REGISTRY.register(ModBlocks.COPYCAT_SAW.get(), new SawMovementBehaviour());
      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_SAW.get(), () -> 4.0);
      MovementBehaviour.REGISTRY.register(ModBlocks.COPYCAT_DEPLOYER.get(), new DeployerMovementBehaviour());
      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_DEPLOYER.get(), () -> 4.0);

      MovingInteractionBehaviour.REGISTRY.register(
        ModBlocks.COPYCAT_DEPLOYER.get(),
        new DeployerMovingInteraction()
      );

      DisplaySource.BY_BLOCK.add(ModBlocks.COPYCAT_DEPOT.get(), AllDisplaySources.ITEM_NAMES.get());
      MountedItemStorageType.REGISTRY.register(ModBlocks.COPYCAT_DEPOT.get(), AllMountedStorageTypes.DEPOT.get());
      MovingInteractionBehaviour.REGISTRY.register(
        ModBlocks.COPYCAT_DEPOT.get(),
        new MountedDepotInteractionBehaviour()
      );
    });
  }
}
