package net.ziftech.copycats_extended.datagen;

import java.util.List;
import java.util.Set;

import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class ModDataGenerators {
  public static void gatherData(GatherDataEvent event) {
    DataGenerator generator = event.getGenerator();
    PackOutput output = generator.getPackOutput();

    generator.addProvider(
      event.includeServer(),
      new ModRecipeProvider(output, event.getLookupProvider())
    );

    generator.addProvider(
      event.includeServer(),
      new ModLootTableProvider(output, Set.of(), List.of(
        new LootTableProvider.SubProviderEntry(ModBlockLootProvider::new, LootContextParamSets.BLOCK)
      ), event.getLookupProvider())
    );
  }
}
