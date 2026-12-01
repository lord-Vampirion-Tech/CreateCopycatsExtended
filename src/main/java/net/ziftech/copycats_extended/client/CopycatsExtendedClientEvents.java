package net.ziftech.copycats_extended.client;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.simibubi.create.content.kinetics.deployer.DeployerRenderer;
import com.simibubi.create.content.kinetics.deployer.DeployerVisual;
import com.simibubi.create.content.kinetics.drill.DrillRenderer;
import com.simibubi.create.content.kinetics.saw.SawRenderer;
import com.simibubi.create.content.kinetics.saw.SawVisual;
import com.simibubi.create.content.kinetics.gearbox.GearboxRenderer;
import com.simibubi.create.content.kinetics.gearbox.GearboxVisual;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer;
import com.simibubi.create.content.kinetics.transmission.SplitShaftVisual;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.client.model.*;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatDeployerModelCore;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatDepotModelCore;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatDrillModelCore;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatSawModelCore;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatGearshiftModelCore;
import net.ziftech.copycats_extended.client.model.FUNCTIONALS.CopycatClutchModelCore;
import net.ziftech.copycats_extended.client.renderer.CopycatDepotRenderer;
import net.ziftech.copycats_extended.registry.ModBlocks;
import net.ziftech.copycats_extended.registry.ModBlockEntities;

@EventBusSubscriber(modid = CopycatsExtended.MOD_ID,  value = Dist.CLIENT)
public final class CopycatsExtendedClientEvents {
  @SubscribeEvent
  public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
    CopycatModelCore pyramidModel = new CopycatPyramid_ModelCore();
    registerModel(event, ModBlocks.COPYCAT_PYRAMID.get(), pyramidModel, true);
    registerModel(event, ModBlocks.COPYCAT_PYRAMID_LAYER.get(), pyramidModel, true);
    registerModel(event, ModBlocks.DOUBLE_BLOCK.get(), new DoubleBlock_ModelCore());
    registerModel(event, ModBlocks.COPYCAT_DRILL.get(), new CopycatDrillModelCore());
    registerModel(event, ModBlocks.COPYCAT_SAW.get(), new CopycatSawModelCore());
    registerModel(event, ModBlocks.COPYCAT_DEPLOYER.get(), new CopycatDeployerModelCore());
    registerModel(event, ModBlocks.COPYCAT_DEPOT.get(), new CopycatDepotModelCore());
    registerModel(event, ModBlocks.COPYCAT_GEARSHIFT.get(), new CopycatGearshiftModelCore());
    registerModel(event, ModBlocks.COPYCAT_CLUTCH.get(), new CopycatClutchModelCore());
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
  public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
    registerAdditionalModel(event, "block/mechanical_drill/block");
    registerAdditionalModel(event, "block/mechanical_saw/horizontal");
    registerAdditionalModel(event, "block/mechanical_saw/vertical");
    registerAdditionalModel(event, "block/deployer/horizontal");
    registerAdditionalModel(event, "block/deployer/vertical");
    registerAdditionalModel(event, "block/depot/block");
  }

  private static void registerAdditionalModel(ModelEvent.RegisterAdditional event, String path) {
    event.register(ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("create", path)));
  }

  @SubscribeEvent public static void registerDrillRenderer(EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_DRILL.get(), DrillRenderer::new);
  }
  @SubscribeEvent public static void registerSawRenderer(EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_SAW.get(), SawRenderer::new);
  }
  @SubscribeEvent public static void registerDeployerRenderer(EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_DEPLOYER.get(), DeployerRenderer::new);
  }
  @SubscribeEvent public static void registerGearboxRenderer(EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_GEARBOX.get(), GearboxRenderer::new);
  }
  @SubscribeEvent public static void registerGearshiftRenderer(EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_GEARSHIFT.get(), SplitShaftRenderer::new);
  }
  @SubscribeEvent public static void registerClutchRenderer(EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_CLUTCH.get(), SplitShaftRenderer::new);
  }
  @SubscribeEvent public static void registerDepotRenderer(EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(ModBlockEntities.COPYCAT_DEPOT.get(), CopycatDepotRenderer::new);
  }

  @SubscribeEvent
  public static void registerDrillVisual(FMLClientSetupEvent event) {
    event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_DRILL.get())
      .factory(OrientedRotatingVisual.of(AllPartialModels.DRILL_HEAD)).skipVanillaRender(be -> true).apply());
  }
  @SubscribeEvent
  public static void registerSawVisual(FMLClientSetupEvent event) {
    event.enqueueWork(() -> {
      ItemBlockRenderTypes.setRenderLayer(ModBlocks.COPYCAT_SAW.get(), RenderType.cutoutMipped());
      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_SAW.get())
        .factory(SawVisual::new).skipVanillaRender(be -> false).apply();
    });
  }
  @SubscribeEvent
  public static void registerDeployerVisual(FMLClientSetupEvent event) {
    event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_DEPLOYER.get())
      .factory(DeployerVisual::new)
      .skipVanillaRender(be -> false)
      .apply());
  }

  @SubscribeEvent
  public static void registerGearboxVisual(FMLClientSetupEvent event) {
    event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_GEARBOX.get())
      .factory(GearboxVisual::new).skipVanillaRender(be -> false).apply());
  }

  @SubscribeEvent
  public static void registerTransmissionVisuals(FMLClientSetupEvent event) {
    event.enqueueWork(() -> {
      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_GEARSHIFT.get())
        .factory(SplitShaftVisual::new).skipVanillaRender(be -> false).apply();
      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_CLUTCH.get())
        .factory(SplitShaftVisual::new).skipVanillaRender(be -> false).apply();
      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_CHAIN_DRIVE.get())
        .factory(SingleAxisRotatingVisual::shaft).skipVanillaRender(be -> false).apply();
      SimpleBlockEntityVisualizer.builder(ModBlockEntities.COPYCAT_CHAIN_GEARSHIFT.get())
        .factory(SingleAxisRotatingVisual::shaft).skipVanillaRender(be -> false).apply();
    });
  }

  @SubscribeEvent
  public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
    event.register(ICopycatBlock.wrappedColor(),
      ModBlocks.COPYCAT_PYRAMID.get(), ModBlocks.COPYCAT_PYRAMID_LAYER.get(),
      ModBlocks.COPYCAT_DRILL.get(), ModBlocks.COPYCAT_SAW.get(),
      ModBlocks.COPYCAT_DEPLOYER.get(), ModBlocks.COPYCAT_DEPOT.get(),
      ModBlocks.COPYCAT_GEARBOX.get(), ModBlocks.COPYCAT_CLUTCH.get(), ModBlocks.COPYCAT_GEARSHIFT.get(),
      ModBlocks.COPYCAT_CHAIN_DRIVE.get(), ModBlocks.COPYCAT_CHAIN_GEARSHIFT.get());
    event.register(IMultiStateCopycatBlock.wrappedColor(), ModBlocks.DOUBLE_BLOCK.get());
  }
}
