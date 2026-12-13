package net.ziftech.copycats_extended.datagen;

import java.util.Set;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraft.data.loot.BlockLootSubProvider;

import net.ziftech.copycats_extended.registry.ModBlocks;

public final class ModBlockLootProvider extends BlockLootSubProvider {
  public ModBlockLootProvider(HolderLookup.Provider registries) {
    super(Set.<Item>of(), FeatureFlags.REGISTRY.allFlags(), registries);
  }

  @Override
  protected void generate() {
    for (Block block : getKnownBlocks())
      dropSelf(block);
  }

  @Override
  protected Iterable<Block> getKnownBlocks() {
    return ModBlocks.BLOCKS.getEntries().stream()
      .map(Holder::value)
      .toList();
  }
}
