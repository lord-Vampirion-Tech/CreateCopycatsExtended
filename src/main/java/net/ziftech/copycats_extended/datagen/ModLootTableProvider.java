package net.ziftech.copycats_extended.datagen;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public final class ModLootTableProvider extends LootTableProvider {
  public ModLootTableProvider(
    PackOutput output,
    Set<ResourceLocation> requiredTables,
    List<SubProviderEntry> subProviders,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, requiredTables, subProviders, registries);
  }
}
