package net.ziftech.copycats_extended.client;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;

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
import com.simibubi.create.content.contraptions.wrench.RadialWrenchMenu;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;

import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.world.level.block.Block;

import net.createmod.ponder.foundation.PonderTooltipHandler;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.ModList;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainDriveBlock;
import net.ziftech.copycats_extended.ponder.CopycatsExtendedPonderPlugin;
import net.ziftech.copycats_extended.ponder.CreateConnectedPonderPlugin;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.*;
import net.ziftech.copycats_extended.registry.ModBlocks;
import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatProperties;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatEncasingShaftModelCore;
import net.ziftech.copycats_extended.registry.ModBlockEntities;

public final class CopycatsExtendedClientEvents {
  public static void register(IEventBus modEventBus) {
    if (ModList.get().isLoaded("create_connected"))
      CreateConnectedClientEvents.register(modEventBus);

    modEventBus.addListener(CopycatsExtendedClientEvents::modifyBakingResult);
    modEventBus.addListener(CopycatsExtendedClientEvents::registerBlockEntityRenderers);
    modEventBus.addListener(CopycatsExtendedClientEvents::registerClientSetup);
    modEventBus.addListener(CopycatsExtendedClientEvents::registerBlockColors);

    NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, CopycatsExtendedClientEvents::deferPonderTooltip);
    NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, CopycatsExtendedClientEvents::registerPonderTooltip);
  }
  static {
    CopycatMechanicalPartialModels.init();
  }

  public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
    registerCopycatBaseModel(event);
    registerCopycatEncasingShaftModel(event);
    registerCopycatEncasedCogwheelModels(event);
    registerDrillModel(event);
    registerSawModel(event);
    registerDepotModel(event);
    registerGearboxModel(event);
    registerClutchModel(event);
    registerGearshiftModel(event);
    registerChainDriveModel(event);
    registerAdjustableChainGearshiftModel(event);
    registerMechanicalPressModel(event);
    registerMechanicalMixerModel(event);
  }

  private static Blockbench_GroupModel.GroupModel loadModel(
    ModelEvent.ModifyBakingResult event,
    String path
  ) {
    return Blockbench_GroupModel.loadModel(
      ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "models/block/" + path + ".json"),
      event.getTextureGetter()
    );
  }

  private static Blockbench_GroupModel.GroupModel loadTranslucentModel(
    ModelEvent.ModifyBakingResult event,
    String path
  ) {
    return Blockbench_GroupModel.loadModel(
      ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "models/block/" + path + ".json"),
      event.getTextureGetter(),
      true
    );
  }

  private static void registerCopycatBaseModel(ModelEvent.ModifyBakingResult event) {
    registerModel(event, ModBlocks.COPYCAT_BASE.get(),
      new CopycatBaseModelCore(loadModel(event, "copycat_base")));
  }

  private static void registerCopycatEncasingShaftModel(ModelEvent.ModifyBakingResult event) {
    registerModel(event, ModBlocks.COPYCAT_ENCASING_SHAFT.get(),
      new CopycatEncasingShaftModelCore(loadModel(event, "copycat_encasing_shaft")));
  }

  private static void registerCopycatEncasedCogwheelModels(ModelEvent.ModifyBakingResult event) {
    registerEncasedCogwheelModel(event, ModBlocks.COPYCAT_ENCASED_COGWHEEL.get(),
      "copycat_encased_cogwheel");
    registerEncasedCogwheelModel(event, ModBlocks.COPYCAT_ENCASED_LARGE_COGWHEEL.get(),
      "copycat_encased_large_cogwheel");
  }

  private static void registerEncasedCogwheelModel(
    ModelEvent.ModifyBakingResult event,
    Block block,
    String modelFolder
  ) {
    var noShaft = loadModel(event, modelFolder + "/no_shaft");
    var shaft = loadModel(event, modelFolder + "/shaft");
    var shaftMirrored = loadModel(event, modelFolder + "/shaft_mirrored");
    var doubleShaft = loadModel(event, modelFolder + "/double_shaft");

    registerModel(event, block, state -> {
      boolean top = state.getValue(
        com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock.TOP_SHAFT
      );
      boolean bottom = state.getValue(
        com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock.BOTTOM_SHAFT
      );

      var groups = top
        ? (bottom ? doubleShaft : shaft)
        : (bottom ? shaftMirrored : noShaft);

      return new CopycatEncasedCogwheelModelCore(groups);
    });
  }

  private static void registerDrillModel(ModelEvent.ModifyBakingResult event) {
    registerModel(event, ModBlocks.COPYCAT_DRILL.get(),
      new CopycatDrillModelCore(loadModel(event, "copycat_drill")));
  }

  private static void registerSawModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_SAW.get();
    var horizontal = loadModel(event, "copycat_saw/block");
    var vertical = loadModel(event, "copycat_saw/block_vertical");
    registerModel(event, block, state ->
      new CopycatSawModelCore(SawBlock.isHorizontal(state) ? horizontal : vertical)
    );
  }

  private static void registerDepotModel(ModelEvent.ModifyBakingResult event) {
    registerModel(event, ModBlocks.COPYCAT_DEPOT.get(),
      new CopycatDepotModelCore(loadModel(event, "copycat_depot")));
  }

  private static void registerGearboxModel(ModelEvent.ModifyBakingResult event) {
    registerModel(event, ModBlocks.COPYCAT_GEARBOX.get(),
      new CopycatGearboxModelCore(loadModel(event, "copycat_gearbox")));
  }

  private static void registerClutchModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_CLUTCH.get();
    var unpowered = loadTranslucentModel(event, "copycat_clutch/block");
    var powered = loadTranslucentModel(event, "copycat_clutch/block_powered");
    registerModel(event, block, state ->
      new CopycatClutchModelCore(unpowered, powered.originalModel())
    );
  }

  private static void registerGearshiftModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_GEARSHIFT.get();
    var unpowered = loadTranslucentModel(event, "copycat_gearshift/block");
    var powered = loadTranslucentModel(event, "copycat_gearshift/block_powered");
    registerModel(event, block, state ->
      new CopycatGearshiftModelCore(unpowered, powered.originalModel())
    );
  }

  private static void registerChainDriveModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_CHAIN_DRIVE.get();
    var single = loadTranslucentModel(event, "copycat_encased_chain_drive/single");
    var endHorizontal = loadTranslucentModel(event, "copycat_encased_chain_drive/end_horizontal");
    var endVertical = loadTranslucentModel(event, "copycat_encased_chain_drive/end_vertical");
    var middleHorizontal = loadTranslucentModel(event, "copycat_encased_chain_drive/middle_horizontal");
    var middleVertical = loadTranslucentModel(event, "copycat_encased_chain_drive/middle_vertical");

    registerModel(event, block, state -> {
      var part = state.getValue(ChainDriveBlock.PART);
      var groups = switch (part) {
        case NONE -> single;
        case START, END -> state.getValue(ChainDriveBlock.AXIS).isVertical()
          ? endVertical : endHorizontal;
        case MIDDLE -> state.getValue(CopycatChainDriveBlock.AXIS).isVertical()
          ? middleVertical : middleHorizontal;
      };
      return new CopycatChainDriveModelCore(groups);
    });
  }

  private static void registerAdjustableChainGearshiftModel(ModelEvent.ModifyBakingResult event) {
    var block = ModBlocks.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT.get();
    var single = loadTranslucentModel(event, "copycat_adjustable_chain_gearshift/single");
    var singlePowered = loadTranslucentModel(event, "copycat_adjustable_chain_gearshift/single_powered");
    var endHorizontal = loadTranslucentModel(event, "copycat_adjustable_chain_gearshift/end_horizontal");
    var endHorizontalPowered = loadTranslucentModel(event, "copycat_adjustable_chain_gearshift/end_horizontal_powered");
    var endVertical = loadTranslucentModel(event, "copycat_adjustable_chain_gearshift/end_vertical");
    var endVerticalPowered = loadTranslucentModel(event, "copycat_adjustable_chain_gearshift/end_vertical_powered");
    var middleHorizontal = loadTranslucentModel(event, "copycat_adjustable_chain_gearshift/middle_horizontal");
    var middleHorizontalPowered = loadTranslucentModel(event, "copycat_adjustable_chain_gearshift/middle_horizontal_powered");
    var middleVertical = loadTranslucentModel(event, "copycat_adjustable_chain_gearshift/middle_vertical");
    var middleVerticalPowered = loadTranslucentModel(event, "copycat_adjustable_chain_gearshift/middle_vertical_powered");

    registerModel(event, block, state -> {
      var part = state.getValue(ChainDriveBlock.PART);
      boolean vertical = state.getValue(ChainDriveBlock.AXIS).isVertical();
      var groups = switch (part) {
        case NONE -> single;
        case START, END -> vertical ? endVertical : endHorizontal;
        case MIDDLE -> vertical ? middleVertical : middleHorizontal;
      };
      var powered = switch (part) {
        case NONE -> singlePowered;
        case START, END -> vertical ? endVerticalPowered : endHorizontalPowered;
        case MIDDLE -> vertical ? middleVerticalPowered : middleHorizontalPowered;
      };
      return new CopycatAdjustableChainGearshiftModelCore(groups, powered.originalModel());
    });
  }

  private static void registerMechanicalPressModel(ModelEvent.ModifyBakingResult event) {
    registerModel(event, ModBlocks.COPYCAT_MECHANICAL_PRESS.get(),
      new CopycatMechanicalPressModelCore(loadModel(event, "copycat_mechanical_press/block")));
  }

  private static void registerMechanicalMixerModel(ModelEvent.ModifyBakingResult event) {
    registerModel(event, ModBlocks.COPYCAT_MECHANICAL_MIXER.get(),
      new CopycatMechanicalMixerModelCore(loadModel(event, "copycat_mechanical_mixer/block")));
  }

  private static void registerModel(
    ModelEvent.ModifyBakingResult event,
    Block block,
    CopycatModelCore modelCore
  ) {
    registerModel(event, block, state -> modelCore);
  }

  private static void registerModel(
    ModelEvent.ModifyBakingResult event,
    Block block,
    java.util.function.Function<net.minecraft.world.level.block.state.BlockState, CopycatModelCore> modelFactory
  ) {
    for (var state : block.getStateDefinition().getPossibleStates()) {
      var location = BlockModelShaper.stateToModelLocation(state);
      event.getModels().computeIfPresent(location, (modelLocation, originalModel) ->
        CopycatModelCore.createModel(originalModel, modelFactory.apply(state))
      );
    }
  }

  public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_ENCASING_SHAFT.get(), ShaftRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_ENCASED_COGWHEEL.get(),
      context -> com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogRenderer.small(context));
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_ENCASED_LARGE_COGWHEEL.get(),
      context -> com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogRenderer.large(context));
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_DRILL.get(), DrillRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_SAW.get(), CopycatSawRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_DEPOT.get(), CopycatDepotRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_GEARBOX.get(), GearboxRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_CHAIN_DRIVE.get(), ShaftRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT.get(), ShaftRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_CLUTCH.get(), SplitShaftRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_GEARSHIFT.get(), SplitShaftRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_MECHANICAL_PRESS.get(), CopycatMechanicalPressRenderer::new);
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_MECHANICAL_MIXER.get(), CopycatMechanicalMixerRenderer::new);
  }

  public static void registerClientSetup(FMLClientSetupEvent event) {
    PonderIndex.addPlugin(new CopycatsExtendedPonderPlugin());
    if (ModList.get().isLoaded("create_connected"))
      PonderIndex.addPlugin(new CreateConnectedPonderPlugin());
    RadialWrenchMenu.registerRotationProperty(FunctionalCopycatProperties.SHOW_INDICATORS, "Indicators");

    event.enqueueWork(() -> {
      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_ENCASED_COGWHEEL.get())
        .factory(com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogVisual::small)
        .skipVanillaRender(be -> false)
        .apply();

      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_ENCASED_LARGE_COGWHEEL.get())
        .factory(com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogVisual::large)
        .skipVanillaRender(be -> false)
        .apply();

      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_ENCASING_SHAFT.get())
        .factory(SingleAxisRotatingVisual::shaft)
        .skipVanillaRender(be -> false)
        .apply();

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

  public static void deferPonderTooltip(ItemTooltipEvent event) {
    if (isCopycatsExtendedItem(event))
      return;

    ponderTooltipEnabled = PonderTooltipHandler.enable;
    PonderTooltipHandler.enable = false;
  }

  public static void registerPonderTooltip(ItemTooltipEvent event) {
    if (isCopycatsExtendedItem(event))
      return;

    PonderTooltipHandler.enable = ponderTooltipEnabled;
    if (ponderTooltipEnabled)
      PonderTooltipHandler.addToTooltip(event.getToolTip(), event.getItemStack());
  }

  private static boolean isCopycatsExtendedItem(ItemTooltipEvent event) {
    return !CopycatsExtended.MOD_ID.equals(
      BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()).getNamespace()
    );
  }

  public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
    event.register(ICopycatBlock.wrappedColor(),
      ModBlocks.COPYCAT_BASE.get(),
      ModBlocks.COPYCAT_ENCASING_SHAFT.get(),
      ModBlocks.COPYCAT_ENCASED_COGWHEEL.get(),
      ModBlocks.COPYCAT_ENCASED_LARGE_COGWHEEL.get(),
      ModBlocks.COPYCAT_DRILL.get(),
      ModBlocks.COPYCAT_SAW.get(),
      ModBlocks.COPYCAT_DEPOT.get(),
      ModBlocks.COPYCAT_GEARBOX.get(),
      ModBlocks.COPYCAT_CLUTCH.get(),
      ModBlocks.COPYCAT_GEARSHIFT.get(),
      ModBlocks.COPYCAT_CHAIN_DRIVE.get(),
      ModBlocks.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT.get(),
      ModBlocks.COPYCAT_MECHANICAL_PRESS.get(),
      ModBlocks.COPYCAT_MECHANICAL_MIXER.get()
    );
  }
}
