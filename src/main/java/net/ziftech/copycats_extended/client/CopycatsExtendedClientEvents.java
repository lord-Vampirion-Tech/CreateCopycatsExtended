package net.ziftech.copycats_extended.client;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;\nimport com.copycatsplus.copycats.content.copycat.block.CopycatBlockModelCore;\nimport com.simibubi.create.AllPartialModels;\nimport com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;\nimport com.simibubi.create.content.kinetics.drill.DrillRenderer;\nimport dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;

import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.Block;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;\nimport net.neoforged.neoforge.client.event.EntityRenderersEvent;\nimport net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.client.model.*;
import net.ziftech.copycats_extended.registry.ModBlocks;\nimport net.ziftech.copycats_extended.registry.ModBlockEntities;

@EventBusSubscriber(
  modid = CopycatsExtended.MOD_ID,
  value = Dist.CLIENT
)
public final class CopycatsExtendedClientEvents {

  @SubscribeEvent
  public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
    CopycatModelCore pyramidModel = new CopycatPyramid_ModelCore();

    registerModel(event, ModBlocks.COPYCAT_PYRAMID.get(), pyramidModel, true);
    registerModel(event, ModBlocks.COPYCAT_PYRAMID_LAYER.get(), pyramidModel, true);

    registerModel(event, ModBlocks.DOUBLE_BLOCK.get(), new DoubleBlock_ModelCore());\n    registerModel(event, ModBlocks.COPYCAT_DRILL.get(), new CopycatBlockModelCore());
  }

  private static void registerModel(
    ModelEvent.ModifyBakingResult event,
    Block block,
    CopycatModelCore modelCore
  ) {
    for (var state : block.getStateDefinition().getPossibleStates()) {
      var modelLocation = BlockModelShaper.stateToModelLocation(state);

      event.getModels().computeIfPresent(
        modelLocation,
        (location, originalModel) ->
          CopycatModelCore.createModel(originalModel, modelCore)
      );
    }
  }

  private static void registerModel(
    ModelEvent.ModifyBakingResult event,
    Block block,
    CopycatModelCore modelCore,
    boolean adjustSlopeAO
  ) {
    for (var state : block.getStateDefinition().getPossibleStates()) {
      var modelLocation = BlockModelShaper.stateToModelLocation(state);

      event.getModels().computeIfPresent(
        modelLocation,
        (location, originalModel) -> {
          BakedModel model = CopycatModelCore.createModel(originalModel, modelCore);

          if (adjustSlopeAO) {
            model = new PyramidAmbientOcclusionModel(model);
          }

          return model;
        }
      );
    }
  }

  @SubscribeEvent
  public static void registerBlockColors(
    RegisterColorHandlersEvent.Block event
  ) {
    event.register(
      ICopycatBlock.wrappedColor(),
      ModBlocks.COPYCAT_PYRAMID.get(),
      ModBlocks.COPYCAT_PYRAMID_LAYER.get()
    );

    // MultiState Copycat-блоки
    event.register(
      IMultiStateCopycatBlock.wrappedColor(),
      ModBlocks.DOUBLE_BLOCK.get()
    );
  }
}