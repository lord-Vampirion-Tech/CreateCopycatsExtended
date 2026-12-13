package net.ziftech.copycats_extended.client;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;
import com.simibubi.create.content.kinetics.drill.DrillRenderer;
import com.simibubi.create.content.kinetics.gearbox.GearboxRenderer;
import com.simibubi.create.content.kinetics.gearbox.GearboxVisual;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.saw.SawVisual;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer;
import com.simibubi.create.content.kinetics.transmission.SplitShaftVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;

import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.world.level.block.Block;

import net.createmod.ponder.foundation.PonderTooltipHandler;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.ponder.CopycatsExtendedPonderPlugin;
import net.ziftech.copycats_extended.client.model.*;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.*;
import net.ziftech.copycats_extended.registry.ModBlocks;
import net.ziftech.copycats_extended.block.FunctionalCopycats.ADJUSTABLE_CHAIN_GEARSHIFT.CopycatAdjustableChainGearshiftBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainDriveBlock;
import net.ziftech.copycats_extended.registry.ModBlockEntities;


@EventBusSubscriber(modid = CopycatsExtended.MOD_ID, value = Dist.CLIENT)
public final class CopycatsExtendedClientEvents {
  static {
    CopycatMechanicalPartialModels.init();
  }

  @SubscribeEvent
  public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
    CopycatModelCore pyramidModel = new CopycatPyramid_ModelCore();
    registerModel(event, ModBlocks.COPYCAT_PYRAMID.get(), pyramidModel, true);
    registerModel(event, ModBlocks.COPYCAT_PYRAMID_LAYER.get(), pyramidModel, true);
    registerModel(event, ModBlocks.DOUBLE_BLOCK.get(), new DoubleBlock_ModelCore());
    registerCopycatBaseModel(event);
    registerDrillModel(event);
    registerChainConveyorModel(event);
    registerSawModel(event);
    registerGearboxModel(event);
    registerClutchModel(event);
    registerGearshiftModel(event);
    registerChainDriveModel(event);
    registerAdjustableChainGearshiftModel(event);
    registerMechanicalPressModel(event);
    registerMechanicalMixerModel(event);
  }

  private static void registerCopycatBaseModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_BASE.get();
    ResourceLocation model = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/copycat_base.json"
    );
    var groups = Blockbench_GroupModel.loadModel(model, event.getTextureGetter());

    registerModel(event, block, new CopycatBaseModelCore(groups));
  }

  private static void registerChainConveyorModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_CHAIN_CONVEYOR.get();
    ResourceLocation model = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/chain_conveyor/block.json"
    );
    var groups = Blockbench_GroupModel.loadModel(model, event.getTextureGetter());

    registerModel(event, block, new CopycatChainConveyorModelCore(groups));
  }

  private static void registerDrillModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_DRILL.get();
    ResourceLocation model = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/copycat_drill.json"
    );
    var groups = Blockbench_GroupModel.loadModel(model, event.getTextureGetter());

    registerModel(event, block, new CopycatDrillModelCore(groups));
  }

  private static void registerSawModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_SAW.get();
    ResourceLocation horizontalModel = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/saw/block.json"
    );
    ResourceLocation verticalModel = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/saw/block_vertical.json"
    );

    var horizontalGroups = Blockbench_GroupModel.loadModel(horizontalModel, event.getTextureGetter());
    var verticalGroups = Blockbench_GroupModel.loadModel(verticalModel, event.getTextureGetter());

    for (var state : block.getStateDefinition().getPossibleStates()) {
      var groups = SawBlock.isHorizontal(state) ? horizontalGroups : verticalGroups;
      var location = BlockModelShaper.stateToModelLocation(state);

      event.getModels().computeIfPresent(location, (modelLocation, originalModel) ->
        CopycatModelCore.createModel(
          originalModel,
          new CopycatSawModelCore(groups)
        )
      );
    }
  }

  private static void registerGearboxModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_GEARBOX.get();
    ResourceLocation model = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/copycat_gearbox.json"
    );
    var groups = Blockbench_GroupModel.loadModel(model, event.getTextureGetter());

    registerModel(event, block, new CopycatGearboxModelCore(groups));
  }

  private static void registerClutchModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_CLUTCH.get();
    ResourceLocation unpoweredModel = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/clutch/block.json"
    );
    ResourceLocation poweredModel = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/clutch/block_powered.json"
    );

    var unpoweredGroups = Blockbench_GroupModel.loadModel(unpoweredModel, event.getTextureGetter(), true);
    var poweredGroups = Blockbench_GroupModel.loadModel(poweredModel, event.getTextureGetter(), true);

    for (var state : block.getStateDefinition().getPossibleStates()) {
      var location = BlockModelShaper.stateToModelLocation(state);
      event.getModels().computeIfPresent(location, (modelLocation, originalModel) ->
        CopycatModelCore.createModel(
          originalModel,
          new CopycatClutchModelCore(
            unpoweredGroups,
            poweredGroups.originalModel()
          )
        )
      );
    }
  }

  private static void registerGearshiftModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_GEARSHIFT.get();
    ResourceLocation unpoweredModel = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/gearshift/block.json"
    );
    ResourceLocation poweredModel = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/gearshift/block_powered.json"
    );

    var unpoweredGroups = Blockbench_GroupModel.loadModel(unpoweredModel, event.getTextureGetter(), true);
    var poweredGroups = Blockbench_GroupModel.loadModel(poweredModel, event.getTextureGetter(), true);

    for (var state : block.getStateDefinition().getPossibleStates()) {
      var location = BlockModelShaper.stateToModelLocation(state);
      event.getModels().computeIfPresent(location, (modelLocation, originalModel) ->
        CopycatModelCore.createModel(
          originalModel,
          new CopycatGearshiftModelCore(
            unpoweredGroups,
            poweredGroups.originalModel()
          )
        )
      );
    }
  }

  private static void registerChainDriveModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_CHAIN_DRIVE.get();
    var single = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/encased_chain_drive/single.json"
    ), event.getTextureGetter());
    var endHorizontal = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/encased_chain_drive/end_horizontal.json"
    ), event.getTextureGetter());
    var endVertical = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/encased_chain_drive/end_vertical.json"
    ), event.getTextureGetter());
    var middleHorizontal = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/encased_chain_drive/middle_horizontal.json"
    ), event.getTextureGetter());
    var middleVertical = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/encased_chain_drive/middle_vertical.json"
    ), event.getTextureGetter());

    for (var state : block.getStateDefinition().getPossibleStates()) {
      var part = state.getValue(CopycatChainDriveBlock.PART);
      var groups = switch (part) {
        case NONE -> single;
        case START, END -> state.getValue(CopycatChainDriveBlock.AXIS).isVertical()
          ? endVertical : endHorizontal;
        case MIDDLE -> state.getValue(CopycatChainDriveBlock.AXIS).isVertical()
          ? middleVertical : middleHorizontal;
      };
      var location = BlockModelShaper.stateToModelLocation(state);
      event.getModels().computeIfPresent(location, (modelLocation, originalModel) ->
        CopycatModelCore.createModel(originalModel, new CopycatChainDriveModelCore(groups))
      );
    }
  }


  private static void registerAdjustableChainGearshiftModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT.get();
    var single = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/adjustable_chain_gearshift/single.json"
    ), event.getTextureGetter(), true);
    var singlePowered = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/adjustable_chain_gearshift/single_powered.json"
    ), event.getTextureGetter(), true);
    var endHorizontal = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/adjustable_chain_gearshift/end_horizontal.json"
    ), event.getTextureGetter(), true);
    var endHorizontalPowered = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/adjustable_chain_gearshift/end_horizontal_powered.json"
    ), event.getTextureGetter(), true);
    var endVertical = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/adjustable_chain_gearshift/end_vertical.json"
    ), event.getTextureGetter(), true);
    var endVerticalPowered = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/adjustable_chain_gearshift/end_vertical_powered.json"
    ), event.getTextureGetter(), true);
    var middleHorizontal = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/adjustable_chain_gearshift/middle_horizontal.json"
    ), event.getTextureGetter(), true);
    var middleHorizontalPowered = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/adjustable_chain_gearshift/middle_horizontal_powered.json"
    ), event.getTextureGetter(), true);
    var middleVertical = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/adjustable_chain_gearshift/middle_vertical.json"
    ), event.getTextureGetter(), true);
    var middleVerticalPowered = Blockbench_GroupModel.loadModel(ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/adjustable_chain_gearshift/middle_vertical_powered.json"
    ), event.getTextureGetter(), true);

    for (var state : block.getStateDefinition().getPossibleStates()) {
      var part = state.getValue(ChainDriveBlock.PART);
      boolean vertical = state.getValue(ChainDriveBlock.AXIS).isVertical();
      var groups = switch (part) {
        case NONE -> single;
        case START, END -> vertical ? endVertical : endHorizontal;
        case MIDDLE -> vertical ? middleVertical : middleHorizontal;
      };
      var poweredGroups = switch (part) {
        case NONE -> singlePowered;
        case START, END -> vertical ? endVerticalPowered : endHorizontalPowered;
        case MIDDLE -> vertical ? middleVerticalPowered : middleHorizontalPowered;
      };
      var location = BlockModelShaper.stateToModelLocation(state);
      event.getModels().computeIfPresent(location, (modelLocation, originalModel) ->
        CopycatModelCore.createModel(originalModel,
          new CopycatAdjustableChainGearshiftModelCore(groups, poweredGroups.originalModel()))
      );
    }
  }

  private static void registerMechanicalPressModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_MECHANICAL_PRESS.get();
    ResourceLocation model = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/mechanical_press/block.json"
    );
    var groups = Blockbench_GroupModel.loadModel(model, event.getTextureGetter());

    registerModel(event, block, new CopycatMechanicalPressModelCore(groups));
  }

  private static void registerMechanicalMixerModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_MECHANICAL_MIXER.get();
    ResourceLocation model = ResourceLocation.fromNamespaceAndPath(
      CopycatsExtended.MOD_ID, "models/block/mechanical_mixer/block.json"
    );
    var groups = Blockbench_GroupModel.loadModel(model, event.getTextureGetter());

    registerModel(event, block, new CopycatMechanicalMixerModelCore(groups));
  }

  private static void registerModel(ModelEvent.ModifyBakingResult event, Block block, CopycatModelCore modelCore) {
    for (var state : block.getStateDefinition().getPossibleStates()) {
      var location = BlockModelShaper.stateToModelLocation(state);
      event.getModels().computeIfPresent(location,
        (modelLocation, originalModel) -> CopycatModelCore.createModel(originalModel, modelCore));
    }
  }

  private static void registerModel(ModelEvent.ModifyBakingResult event, Block block,
                                    CopycatModelCore modelCore, boolean adjustSlopeAO) {
    for (var state : block.getStateDefinition().getPossibleStates()) {
      var location = BlockModelShaper.stateToModelLocation(state);
      event.getModels().computeIfPresent(location, (modelLocation, originalModel) -> {
        BakedModel model = CopycatModelCore.createModel(originalModel, modelCore);
        if (adjustSlopeAO)
          model = new PyramidAmbientOcclusionModel(model);
        return model;
      });
    }
  }

  @SubscribeEvent
  public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_DRILL.get(), DrillRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_SAW.get(), CopycatSawRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_GEARBOX.get(), GearboxRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_CHAIN_DRIVE.get(), ShaftRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT.get(), ShaftRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_CLUTCH.get(), SplitShaftRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_GEARSHIFT.get(), SplitShaftRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_MECHANICAL_PRESS.get(), CopycatMechanicalPressRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_MECHANICAL_MIXER.get(), CopycatMechanicalMixerRenderer::new);
  }

  @SubscribeEvent
  public static void registerClientSetup(FMLClientSetupEvent event) {
    PonderIndex.addPlugin(new CopycatsExtendedPonderPlugin());

    event.enqueueWork(() -> {
      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_SAW.get())
        .factory(SawVisual::new)
        .skipVanillaRender(be -> false)
        .apply();

      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_DRILL.get())
        .factory(OrientedRotatingVisual.of(AllPartialModels.DRILL_HEAD))
        .skipVanillaRender(be -> true)
        .apply();

      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_CLUTCH.get())
        .factory(SplitShaftVisual::new)
        .skipVanillaRender(be -> false)
        .apply();

      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_GEARSHIFT.get())
        .factory(SplitShaftVisual::new)
        .skipVanillaRender(be -> false)
        .apply();

      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_GEARBOX.get())
        .factory(GearboxVisual::new)
        .skipVanillaRender(be -> false)
        .apply();

      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_CHAIN_DRIVE.get())
        .factory(SingleAxisRotatingVisual::shaft)
        .skipVanillaRender(be -> false)
        .apply();

      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT.get())
        .factory(SingleAxisRotatingVisual::shaft)
        .skipVanillaRender(be -> false)
        .apply();

      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_MECHANICAL_PRESS.get())
        .factory(CopycatMechanicalPressVisual::new)
        .skipVanillaRender(be -> true)
        .apply();

      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_MECHANICAL_MIXER.get())
        .factory(CopycatMechanicalMixerVisual::new)
        .skipVanillaRender(be -> true)
        .apply();
    });
  }

  // Create and Ponder both insert at index 1; add Ponder after Create so its prompt stays first.
  private static boolean ponderTooltipEnabled;

  @SubscribeEvent(priority = EventPriority.HIGHEST)
  public static void deferPonderTooltip(ItemTooltipEvent event) {
    if (!isCopycatsExtendedItem(event))
      return;

    ponderTooltipEnabled = PonderTooltipHandler.enable;
    PonderTooltipHandler.enable = false;
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void registerPonderTooltip(ItemTooltipEvent event) {
    if (!isCopycatsExtendedItem(event))
      return;

    PonderTooltipHandler.enable = ponderTooltipEnabled;
    if (ponderTooltipEnabled)
      PonderTooltipHandler.addToTooltip(event.getToolTip(), event.getItemStack());
  }

  private static boolean isCopycatsExtendedItem(ItemTooltipEvent event) {
    return CopycatsExtended.MOD_ID.equals(
      BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()).getNamespace()
    );
  }

  @SubscribeEvent
  public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
    event.register(ICopycatBlock.wrappedColor(),
      ModBlocks.COPYCAT_BASE.get(),
      ModBlocks.COPYCAT_PYRAMID.get(),
      ModBlocks.COPYCAT_PYRAMID_LAYER.get(),
      ModBlocks.COPYCAT_CHAIN_CONVEYOR.get(),
      ModBlocks.COPYCAT_DRILL.get(),
      ModBlocks.COPYCAT_SAW.get(),
      ModBlocks.COPYCAT_GEARBOX.get(),
      ModBlocks.COPYCAT_CLUTCH.get(),
      ModBlocks.COPYCAT_GEARSHIFT.get(),
      ModBlocks.COPYCAT_CHAIN_DRIVE.get(),
      ModBlocks.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT.get(),
      ModBlocks.COPYCAT_MECHANICAL_PRESS.get(),
      ModBlocks.COPYCAT_MECHANICAL_MIXER.get()
    );
    event.register(IMultiStateCopycatBlock.wrappedColor(),
      ModBlocks.DOUBLE_BLOCK.get()
    );
  }
}
