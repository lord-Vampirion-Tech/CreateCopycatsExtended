package net.ziftech.copycats_extended.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.fml.ModList;

import net.ziftech.copycats_extended.registry.ModItems;
import net.ziftech.copycats_extended.registry.CreateConnectedRegistration;
import org.jetbrains.annotations.NotNull;

public class ModRecipeProvider extends RecipeProvider {
  private static final Item COPYCAT_BLOCK = BuiltInRegistries.ITEM.get(
    ResourceLocation.fromNamespaceAndPath("copycats", "copycat_block")
  );

  public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(@NotNull RecipeOutput output) {
    List<Map.Entry<? extends DeferredItem<?>, String>> recipes = new ArrayList<>(List.of(
      Map.entry(ModItems.COPYCAT_DRILL, "create:mechanical_drill"),
      Map.entry(ModItems.COPYCAT_SAW, "create:mechanical_saw"),
      Map.entry(ModItems.COPYCAT_DEPOT, "create:depot"),
      Map.entry(ModItems.COPYCAT_GEARBOX, "create:gearbox"),
      Map.entry(ModItems.VERTICAL_COPYCAT_GEARBOX, "create:vertical_gearbox"),
      Map.entry(ModItems.COPYCAT_CLUTCH, "create:clutch"),
      Map.entry(ModItems.COPYCAT_CHAIN_DRIVE, "create:encased_chain_drive"),
      Map.entry(ModItems.COPYCAT_GEARSHIFT, "create:gearshift"),
      Map.entry(ModItems.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT, "create:adjustable_chain_gearshift"),
      Map.entry(ModItems.COPYCAT_MECHANICAL_PRESS, "create:mechanical_press"),
      Map.entry(ModItems.COPYCAT_MECHANICAL_MIXER, "create:mechanical_mixer")
    ));

    if (ModList.get().isLoaded("create_connected")) {
      recipes.addAll(List.of(
        Map.entry(CreateConnectedRegistration.COPYCAT_CHAIN_COGWHEEL_ITEM, "create_connected:encased_chain_cogwheel"),
        Map.entry(CreateConnectedRegistration.COPYCAT_INVERTED_CLUTCH_ITEM, "create_connected:inverted_clutch"),
        Map.entry(CreateConnectedRegistration.COPYCAT_INVERTED_GEARSHIFT_ITEM, "create_connected:inverted_gearshift"),
        Map.entry(CreateConnectedRegistration.COPYCAT_PARALLEL_GEARBOX_ITEM, "create_connected:parallel_gearbox"),
        Map.entry(CreateConnectedRegistration.VERTICAL_COPYCAT_PARALLEL_GEARBOX_ITEM, "create_connected:vertical_parallel_gearbox"),
        Map.entry(CreateConnectedRegistration.COPYCAT_SIX_WAY_GEARBOX_ITEM, "create_connected:six_way_gearbox"),
        Map.entry(CreateConnectedRegistration.VERTICAL_COPYCAT_SIX_WAY_GEARBOX_ITEM, "create_connected:vertical_six_way_gearbox")
      ));
    }

    generateCopycatRecipes(recipes, output);
  }

  private void generateCopycatRecipes(
    List<? extends Map.Entry<? extends DeferredItem<?>, String>> blocks,
    RecipeOutput output
  ) {
    for (Map.Entry<? extends DeferredItem<?>, String> entry : blocks) {
      ResourceLocation originalId = ResourceLocation.parse(entry.getValue());
      Item original = BuiltInRegistries.ITEM.get(originalId);
      Item result = entry.getKey().get();

      if (!BuiltInRegistries.ITEM.containsKey(originalId)) {
        throw new IllegalStateException("Unknown recipe ingredient: " + originalId);
      }

      ResourceLocation recipeId = BuiltInRegistries.ITEM.getKey(result);

      ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
        .requires(original)
        .requires(COPYCAT_BLOCK)
        .unlockedBy("has_original_block", has(original))
        .unlockedBy("has_copycat_block", has(COPYCAT_BLOCK))
        .save(output, recipeId);
    }
  }
}
