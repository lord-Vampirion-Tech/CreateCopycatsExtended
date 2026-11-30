package net.ziftech.copycats_extended.registry;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.kinetics.drill.DrillMovementBehaviour;\nimport com.simibubi.create.api.stress.BlockStressValues;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
public final class ModMovementBehaviours {
  private ModMovementBehaviours() {}
  public static void register(FMLCommonSetupEvent event) {
    event.enqueueWork(() -> {\n      MovementBehaviour.REGISTRY.register(ModBlocks.COPYCAT_DRILL.get(), new DrillMovementBehaviour());\n      BlockStressValues.IMPACTS.register(ModBlocks.COPYCAT_DRILL.get(), () -> 4.0);\n    });
  }
}
