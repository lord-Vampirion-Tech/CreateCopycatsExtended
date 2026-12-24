package net.ziftech.copycats_extended.compat.jei;


import com.simibubi.create.infrastructure.config.AllConfigs;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.registry.ModItems;
import org.jetbrains.annotations.NotNull;

@JeiPlugin
public class CopycatsExtendedJeiPlugin implements IModPlugin {
  private static final RecipeType<?> PRESSING = recipeType("pressing");
  private static final RecipeType<?> MIXING = recipeType("mixing");
  private static final RecipeType<?> PACKING = recipeType("packing");
  private static final RecipeType<?> AUTOMATIC_PACKING = recipeType("automatic_packing");
  private static final RecipeType<?> AUTOMATIC_SHAPELESS = recipeType("automatic_shapeless");
  private static final RecipeType<?> AUTOMATIC_BREWING = recipeType("automatic_brewing");
  private static final RecipeType<?> SAWING = recipeType("sawing");
  private static final RecipeType<?> BLOCK_CUTTING = recipeType("block_cutting");

  private static RecipeType<?> recipeType(String path) {
    return RecipeType.createRecipeHolderType(
      ResourceLocation.fromNamespaceAndPath("create", path)
    );
  }

  @Override
  public @NotNull ResourceLocation getPluginUid() {
    return ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "jei_plugin");
  }

  @Override
  public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
    ItemStack press = new ItemStack(ModItems.COPYCAT_MECHANICAL_PRESS.get());
    registration.addRecipeCatalyst(press, PRESSING, PACKING);

    if (AllConfigs.server().recipes.allowShapedSquareInPress.get())
      registration.addRecipeCatalyst(press, AUTOMATIC_PACKING);

    ItemStack mixer = new ItemStack(ModItems.COPYCAT_MECHANICAL_MIXER.get());
    registration.addRecipeCatalyst(mixer, MIXING);

    if (AllConfigs.server().recipes.allowShapelessInMixer.get())
      registration.addRecipeCatalyst(mixer, AUTOMATIC_SHAPELESS);

    if (AllConfigs.server().recipes.allowBrewingInMixer.get())
      registration.addRecipeCatalyst(mixer, AUTOMATIC_BREWING);

    ItemStack saw = new ItemStack(ModItems.COPYCAT_SAW.get());
    registration.addRecipeCatalyst(saw, SAWING);

    if (AllConfigs.server().recipes.allowStonecuttingOnSaw.get())
      registration.addRecipeCatalyst(saw, BLOCK_CUTTING);
  }
}
