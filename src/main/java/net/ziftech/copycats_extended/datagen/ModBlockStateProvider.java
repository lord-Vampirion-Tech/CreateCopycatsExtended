package net.ziftech.copycats_extended.datagen;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;

import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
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

  private void registerAirState(Block block) {
    getVariantBuilder(block).partialState().setModels(
      ConfiguredModel.builder().modelFile(models().getExistingFile(mcLoc("block/air"))).build());
  }
}
