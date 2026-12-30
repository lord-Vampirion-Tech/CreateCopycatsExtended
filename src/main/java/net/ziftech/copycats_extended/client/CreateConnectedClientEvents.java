package net.ziftech.copycats_extended.client;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import net.ziftech.copycats_extended.block.FunctionalCopycats.PARALLEL_GEARBOX.CopycatParallelGearboxRenderer;
import net.ziftech.copycats_extended.block.FunctionalCopycats.PARALLEL_GEARBOX.CopycatParallelGearboxVisual;
import net.ziftech.copycats_extended.block.FunctionalCopycats.SIX_WAY_GEARBOX.CopycatSixWayGearboxRenderer;
import net.ziftech.copycats_extended.block.FunctionalCopycats.SIX_WAY_GEARBOX.CopycatSixWayGearboxVisual;
import net.ziftech.copycats_extended.block.FunctionalCopycats.PARALLEL_GEARBOX.CopycatParallelGearboxRenderer;
import net.ziftech.copycats_extended.block.FunctionalCopycats.PARALLEL_GEARBOX.CopycatParallelGearboxVisual;
import net.ziftech.copycats_extended.block.FunctionalCopycats.SIX_WAY_GEARBOX.CopycatSixWayGearboxRenderer;
import net.ziftech.copycats_extended.block.FunctionalCopycats.SIX_WAY_GEARBOX.CopycatSixWayGearboxVisual;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer;
import com.simibubi.create.content.kinetics.transmission.SplitShaftVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;

import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.Create_Connected.INVERTED_CLUTCH.CopycatInvertedClutchModelCore;
import net.ziftech.copycats_extended.registry.CreateConnectedRegistration;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatInvertedGearshiftModelCore;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatGearboxModelCore;

public final class CreateConnectedClientEvents {
  private CreateConnectedClientEvents() {}

  public static void register(IEventBus modEventBus) {
    modEventBus.addListener(CreateConnectedClientEvents::modifyBakingResult);
    modEventBus.addListener(CreateConnectedClientEvents::registerRenderers);
    modEventBus.addListener(CreateConnectedClientEvents::registerClientSetup);
    modEventBus.addListener(CreateConnectedClientEvents::registerBlockColors);
  }

  private static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
    var gearshiftUnpowered = Blockbench_GroupModel.loadModel(
      ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID,
        "models/block/create_connected/inverted_gearshift/block.json"),
      event.getTextureGetter(),
      true
    );
    var gearshiftPowered = Blockbench_GroupModel.loadModel(
      ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID,
        "models/block/create_connected/inverted_gearshift/block_powered.json"),
      event.getTextureGetter(),
      true
    );
    Block gearshiftBlock = CreateConnectedRegistration.COPYCAT_INVERTED_GEARSHIFT.get();
    CopycatInvertedGearshiftModelCore gearshiftCore =
      new CopycatInvertedGearshiftModelCore(gearshiftUnpowered, gearshiftPowered.originalModel());
    for (BlockState state : gearshiftBlock.getStateDefinition().getPossibleStates()) {
      var location = BlockModelShaper.stateToModelLocation(state);
      event.getModels().computeIfPresent(location, (modelLocation, originalModel) ->
        CopycatModelCore.createModel(originalModel, gearshiftCore)
      );
    }
    registerGearboxModel(event, CreateConnectedRegistration.COPYCAT_PARALLEL_GEARBOX.get(), "parallel_gearbox");
    registerGearboxModel(event, CreateConnectedRegistration.COPYCAT_SIX_WAY_GEARBOX.get(), "six_way_gearbox");

    var unpowered = Blockbench_GroupModel.loadModel(
      ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID,
        "models/block/create_connected/inverted_clutch/block.json"),
      event.getTextureGetter(),
      true
    );
    var powered = Blockbench_GroupModel.loadModel(
      ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID,
        "models/block/create_connected/inverted_clutch/block_powered.json"),
      event.getTextureGetter(),
      true
    );

    Block block = CreateConnectedRegistration.COPYCAT_INVERTED_CLUTCH.get();
    CopycatInvertedClutchModelCore modelCore =
      new CopycatInvertedClutchModelCore(unpowered, powered.originalModel());

    for (BlockState state : block.getStateDefinition().getPossibleStates()) {
      var location = BlockModelShaper.stateToModelLocation(state);
      event.getModels().computeIfPresent(location, (modelLocation, originalModel) ->
        CopycatModelCore.createModel(originalModel, modelCore)
      );
    }
  }

  private static void registerGearboxModel(ModelEvent.ModifyBakingResult event, Block block, String name) {
    var groups = Blockbench_GroupModel.loadModel(
      ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID,
        "models/block/create_connected/" + name + "/block.json"),
      event.getTextureGetter()
    );
    CopycatGearboxModelCore core = new CopycatGearboxModelCore(groups);
    for (BlockState state : block.getStateDefinition().getPossibleStates()) {
      var location = BlockModelShaper.stateToModelLocation(state);
      event.getModels().computeIfPresent(location, (modelLocation, originalModel) ->
        CopycatModelCore.createModel(originalModel, core)
      );
    }
  }

  private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(CreateConnectedRegistration.COPYCAT_PARALLEL_GEARBOX_ENTITY.get(), CopycatParallelGearboxRenderer::new);
    event.registerBlockEntityRenderer(CreateConnectedRegistration.COPYCAT_SIX_WAY_GEARBOX_ENTITY.get(), CopycatSixWayGearboxRenderer::new);
    event.registerBlockEntityRenderer(
      CreateConnectedRegistration.COPYCAT_INVERTED_GEARSHIFT_ENTITY.get(),
      SplitShaftRenderer::new
    );
    event.registerBlockEntityRenderer(
      CreateConnectedRegistration.COPYCAT_INVERTED_CLUTCH_ENTITY.get(),
      SplitShaftRenderer::new
    );
  }

  private static void registerClientSetup(FMLClientSetupEvent event) {
    event.enqueueWork(() -> {
      SimpleBlockEntityVisualizer.builder(CreateConnectedRegistration.COPYCAT_PARALLEL_GEARBOX_ENTITY.get())
        .factory(CopycatParallelGearboxVisual::new)
        .skipVanillaRender(be -> false)
        .apply();\n      SimpleBlockEntityVisualizer.builder(CreateConnectedRegistration.COPYCAT_SIX_WAY_GEARBOX_ENTITY.get())\n        .factory(SplitShaftVisual::new)\n        .skipVanillaRender(be -> false)\n        .apply();\n      SimpleBlockEntityVisualizer.builder(CreateConnectedRegistration.COPYCAT_INVERTED_GEARSHIFT_ENTITY.get())
        .factory(SplitShaftVisual::new)
        .skipVanillaRender(be -> false)
        .apply();
      SimpleBlockEntityVisualizer.builder(CreateConnectedRegistration.COPYCAT_INVERTED_CLUTCH_ENTITY.get())
        .factory(SplitShaftVisual::new)
        .skipVanillaRender(be -> false)
        .apply();
    });
  }

  private static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
    event.register(ICopycatBlock.wrappedColor(),
      CreateConnectedRegistration.COPYCAT_INVERTED_CLUTCH.get(),
      CreateConnectedRegistration.COPYCAT_INVERTED_GEARSHIFT.get(),
      CreateConnectedRegistration.COPYCAT_PARALLEL_GEARBOX.get(),
      CreateConnectedRegistration.COPYCAT_SIX_WAY_GEARBOX.get());
  }
}
