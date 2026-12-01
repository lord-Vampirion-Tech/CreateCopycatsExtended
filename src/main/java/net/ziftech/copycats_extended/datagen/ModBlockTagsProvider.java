package net.ziftech.copycats_extended.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.List;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.registry.ModBlocks;
import org.jetbrains.annotations.NotNull;

public final class ModBlockTagsProvider extends BlockTagsProvider {
  public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
      ExistingFileHelper existingFileHelper) {
    super(output, lookupProvider, CopycatsExtended.MOD_ID, existingFileHelper);
  }

  @Override
  protected void addTags(HolderLookup.@NotNull Provider provider) {
    List<Block> ironPickaxeBlocks = List.of(
      ModBlocks.COPYCAT_PYRAMID.get(),
      ModBlocks.COPYCAT_PYRAMID_LAYER.get(),
      ModBlocks.DOUBLE_BLOCK.get()
    );

    var pickaxeTag = tag(BlockTags.MINEABLE_WITH_PICKAXE);
    var ironToolTag = tag(BlockTags.NEEDS_IRON_TOOL);
    var axeTag = tag(BlockTags.MINEABLE_WITH_AXE);

    axeTag.add(
      ModBlocks.COPYCAT_DRILL.get(),
      ModBlocks.COPYCAT_SAW.get(),
      ModBlocks.COPYCAT_DEPLOYER.get(),
      ModBlocks.COPYCAT_DEPOT.get()
    );
    pickaxeTag.add(
      ModBlocks.COPYCAT_DRILL.get(),
      ModBlocks.COPYCAT_SAW.get(),
      ModBlocks.COPYCAT_DEPLOYER.get(),
      ModBlocks.COPYCAT_DEPOT.get()
    );

    for (Block block : ironPickaxeBlocks) {
      pickaxeTag.add(block);
      ironToolTag.add(block);
    }
  }
}
