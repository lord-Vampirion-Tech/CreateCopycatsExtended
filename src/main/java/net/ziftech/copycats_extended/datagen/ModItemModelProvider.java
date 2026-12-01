package net.ziftech.copycats_extended.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;

import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.registry.ModBlocks;

public final class ModItemModelProvider extends ItemModelProvider {
  private static final ResourceLocation COPYCAT_BLOCK_MODEL = ResourceLocation.fromNamespaceAndPath("copycats", "item/copycat_block");

  public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
    super(output, CopycatsExtended.MOD_ID, existingFileHelper);
  }

  @Override
  protected void registerModels() {
    registerBlockItem(ModBlocks.COPYCAT_PYRAMID.get());
    registerBlockItem(ModBlocks.COPYCAT_PYRAMID_LAYER.get());
    registerBlockItem(ModBlocks.DOUBLE_BLOCK.get());
    getBuilder("copycat_drill").parent(new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("create", "block/mechanical_drill/item")));
    getBuilder("copycat_saw").parent(new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("create", "block/mechanical_saw/item")));
    getBuilder("copycat_deployer").parent(new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("create", "block/deployer/item")));
    getBuilder("copycat_depot").parent(new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("create", "block/depot/block")));
    registerCreateItem("copycat_gearbox", "gearbox");
    registerCreateItem("copycat_vertical_gearbox", "vertical_gearbox");
    registerCreateItem("copycat_clutch", "clutch");
    registerCreateItem("copycat_gearshift", "gearshift");
    registerCreateItem("copycat_chain_drive", "encased_chain_drive");
    registerCreateItem("copycat_chain_gearshift", "adjustable_chain_gearshift");
  }

  private void registerCreateItem(String name, String createItemModel) {
    getBuilder(name).parent(new ModelFile.UncheckedModelFile(
      ResourceLocation.fromNamespaceAndPath("create", "item/" + createItemModel)
    ));
  }

  private void registerBlockItem(Block block) {
    String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
    getBuilder(name).parent(new ModelFile.UncheckedModelFile(COPYCAT_BLOCK_MODEL));
  }
}
