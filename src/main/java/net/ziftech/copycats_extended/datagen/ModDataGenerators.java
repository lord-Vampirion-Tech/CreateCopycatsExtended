package net.ziftech.copycats_extended.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class ModDataGenerators {
  public static void gatherData(GatherDataEvent event) {
    DataGenerator generator = event.getGenerator();
    PackOutput output = generator.getPackOutput();
    ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

    generator.addProvider(
      event.includeClient(),
      new ModBlockStateProvider(output, existingFileHelper)
    );

    generator.addProvider(
      event.includeClient(),
      new ModItemModelProvider(output, existingFileHelper)
    );

    generator.addProvider(
      event.includeServer(),
      new ModRecipeProvider(output, event.getLookupProvider())
    );
  }
}
