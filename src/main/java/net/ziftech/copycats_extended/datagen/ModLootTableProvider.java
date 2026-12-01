package net.ziftech.copycats_extended.datagen;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.ziftech.copycats_extended.registry.ModBlocks;
import org.jetbrains.annotations.NotNull;

public final class ModLootTableProvider extends LootTableProvider {
  public ModLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
    super(output, Set.of(), List.of(new SubProviderEntry(ModBlockLootTables::new, LootContextParamSets.BLOCK)), lookupProvider);
  }

  private static final class ModBlockLootTables extends BlockLootSubProvider {
    private ModBlockLootTables(HolderLookup.Provider lookupProvider) {
      super(Set.of(), FeatureFlags.DEFAULT_FLAGS, lookupProvider);
    }

    @Override
    protected void generate() {
      dropSelf(ModBlocks.COPYCAT_PYRAMID.get());
      dropSelf(ModBlocks.COPYCAT_PYRAMID_LAYER.get());
      dropSelf(ModBlocks.DOUBLE_BLOCK.get());
      dropSelf(ModBlocks.COPYCAT_DRILL.get());
      dropSelf(ModBlocks.COPYCAT_SAW.get());
      dropSelf(ModBlocks.COPYCAT_DEPLOYER.get());
      dropSelf(ModBlocks.COPYCAT_DEPOT.get());
      dropSelf(ModBlocks.COPYCAT_GEARBOX.get());
      dropSelf(ModBlocks.COPYCAT_CLUTCH.get());
      dropSelf(ModBlocks.COPYCAT_GEARSHIFT.get());
      dropSelf(ModBlocks.COPYCAT_CHAIN_DRIVE.get());
      dropSelf(ModBlocks.COPYCAT_CHAIN_GEARSHIFT.get());
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
      return List.of(ModBlocks.COPYCAT_PYRAMID.get(), ModBlocks.COPYCAT_PYRAMID_LAYER.get(),
        ModBlocks.DOUBLE_BLOCK.get(), ModBlocks.COPYCAT_DRILL.get(), ModBlocks.COPYCAT_SAW.get(),
        ModBlocks.COPYCAT_DEPLOYER.get(), ModBlocks.COPYCAT_DEPOT.get(), ModBlocks.COPYCAT_GEARBOX.get(),
        ModBlocks.COPYCAT_CLUTCH.get(), ModBlocks.COPYCAT_GEARSHIFT.get(), ModBlocks.COPYCAT_CHAIN_DRIVE.get(),
        ModBlocks.COPYCAT_CHAIN_GEARSHIFT.get());
    }
  }
}
