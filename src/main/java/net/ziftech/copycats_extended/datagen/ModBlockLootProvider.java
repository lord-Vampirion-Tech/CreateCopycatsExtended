package net.ziftech.copycats_extended.datagen;

import java.util.Set;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraft.data.loot.BlockLootSubProvider;

import net.ziftech.copycats_extended.registry.ModBlocks;
import org.jetbrains.annotations.NotNull;

public final class ModBlockLootProvider extends BlockLootSubProvider {
  public ModBlockLootProvider(HolderLookup.Provider registries) {
    super(Set.<Item>of(), FeatureFlags.REGISTRY.allFlags(), registries);
  }

  @Override
  protected void generate() {
    for (Block block : getKnownBlocks()) {
      if (block == ModBlocks.COPYCAT_ENCASING_SHAFT.get())
        dropOther(block, com.simibubi.create.AllBlocks.SHAFT.get());
      else if (block == ModBlocks.COPYCAT_ENCASED_COGWHEEL.get())
        dropOther(block, com.simibubi.create.AllBlocks.COGWHEEL.get());
      else if (block == ModBlocks.COPYCAT_ENCASED_LARGE_COGWHEEL.get())
        dropOther(block, com.simibubi.create.AllBlocks.LARGE_COGWHEEL.get());
      else
        dropSelf(block);
    }
  }

  @Override
  protected @NotNull Iterable<Block> getKnownBlocks() {
    return ModBlocks.BLOCKS.getEntries().stream()
      .map(entry -> (Block) entry.value())
      .toList();
  }
}
