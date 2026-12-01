package net.ziftech.copycats_extended.datagen;

import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;

import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.registry.ModBlocks;

public final class ModBlockStateProvider extends BlockStateProvider {
  public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
    super(output, CopycatsExtended.MOD_ID, existingFileHelper);
  }

  @Override
  protected void registerStatesAndModels() {
    registerAirState(ModBlocks.COPYCAT_PYRAMID.get());
    registerAirState(ModBlocks.COPYCAT_PYRAMID_LAYER.get());
    registerAirState(ModBlocks.DOUBLE_BLOCK.get());
    registerDrillState();
    registerSawState();
    registerDeployerState();
    registerDepotState();
  }

  private void registerDrillState() {
    var model = models().getExistingFile(ResourceLocation.fromNamespaceAndPath("create", "block/mechanical_drill/block"));
    getVariantBuilder(ModBlocks.COPYCAT_DRILL.get()).forAllStates(state -> {
      Direction facing = state.getValue(DirectionalKineticBlock.FACING);
      int x = 0, y = 0;
      switch (facing) {
        case DOWN -> x = 180;
        case NORTH -> x = 90;
        case SOUTH -> { x = 90; y = 180; }
        case EAST -> { x = 90; y = 90; }
        case WEST -> { x = 90; y = 270; }
        default -> {}
      }
      return ConfiguredModel.builder().modelFile(model).rotationX(x).rotationY(y).build();
    });
  }

  private void registerSawState() {
    ModelFile horizontal = models().getExistingFile(ResourceLocation.fromNamespaceAndPath("create", "block/mechanical_saw/horizontal"));
    ModelFile vertical = models().getExistingFile(ResourceLocation.fromNamespaceAndPath("create", "block/mechanical_saw/vertical"));
    getVariantBuilder(ModBlocks.COPYCAT_SAW.get()).forAllStates(state -> {
      Direction facing = state.getValue(SawBlock.FACING);
      boolean alongFirst = state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE);
      boolean flipped = state.getValue(SawBlock.FLIPPED);
      int x = 0, y = 0;
      ModelFile model;
      if (facing.getAxis().isHorizontal()) {
        model = horizontal;
        y = switch (facing) { case SOUTH -> 0; case WEST -> 90; case NORTH -> 180; case EAST -> 270; default -> 0; };
      } else {
        model = vertical;
        x = facing == Direction.DOWN ? 180 : 0;
        y = alongFirst ? (flipped ? 90 : 270) : (flipped ? 180 : 0);
      }
      return ConfiguredModel.builder().modelFile(model).rotationX(x).rotationY(y).build();
    });
  }

  private void registerDeployerState() {
    ModelFile horizontal = models().getExistingFile(ResourceLocation.fromNamespaceAndPath("create", "block/deployer/horizontal"));
    ModelFile vertical = models().getExistingFile(ResourceLocation.fromNamespaceAndPath("create", "block/deployer/vertical"));
    getVariantBuilder(ModBlocks.COPYCAT_DEPLOYER.get()).forAllStates(state -> {
      Direction facing = state.getValue(com.simibubi.create.content.kinetics.deployer.DeployerBlock.FACING);
      boolean alongFirst = state.getValue(com.simibubi.create.content.kinetics.deployer.DeployerBlock.AXIS_ALONG_FIRST_COORDINATE);
      ModelFile model;
      int x = 0, y = 0;

      if (!alongFirst) {
        switch (facing) {
          case DOWN -> { model = horizontal; x = 270; y = 90; }
          case EAST -> { model = horizontal; y = 270; }
          case NORTH -> { model = vertical; y = 180; }
          case SOUTH -> model = vertical;
          case UP -> { model = horizontal; x = 90; y = 90; }
          case WEST -> { model = horizontal; y = 90; }
          default -> model = horizontal;
        }
      } else {
        switch (facing) {
          case DOWN -> { model = horizontal; x = 270; }
          case EAST -> { model = vertical; y = 270; }
          case NORTH -> { model = horizontal; y = 180; }
          case SOUTH -> model = horizontal;
          case UP -> { model = horizontal; x = 90; }
          case WEST -> { model = vertical; y = 90; }
          default -> model = horizontal;
        }
      }

      return ConfiguredModel.builder().modelFile(model).rotationX(x).rotationY(y).build();
    });
  }

  private void registerDepotState() {
    ModelFile model = models().getExistingFile(ResourceLocation.fromNamespaceAndPath("create", "block/depot/block"));
    getVariantBuilder(ModBlocks.COPYCAT_DEPOT.get()).forAllStates(state ->
      ConfiguredModel.builder().modelFile(model).build());
  }

  private void registerAirState(Block block) {
    getVariantBuilder(block).partialState().setModels(
      ConfiguredModel.builder().modelFile(models().getExistingFile(mcLoc("block/air"))).build());
  }
}
