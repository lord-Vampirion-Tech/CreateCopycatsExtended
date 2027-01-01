package net.ziftech.copycats_extended.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.fml.ModList;

import net.ziftech.copycats_extended.CopycatsExtended;


public class ModCreativeModeTabs {

  public static final DeferredRegister<CreativeModeTab> TABS =
    DeferredRegister.create(
      Registries.CREATIVE_MODE_TAB,
      CopycatsExtended.MOD_ID
    );

  public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
    TABS.register("main", () -> CreativeModeTab.builder()
      .title(Component.translatable("itemGroup.copycats_extended.mod_name"))
      .icon(() -> new ItemStack(ModItems.COPYCAT_DRILL.get()))
      .displayItems((parameters, output) -> {
        ModItems.getCreativeTabItems().forEach(output::accept);
        if (ModList.get().isLoaded("create_connected")) {
          output.accept(CreateConnectedRegistration.COPYCAT_CHAIN_COGWHEEL_ITEM.get());
          output.accept(CreateConnectedRegistration.COPYCAT_INVERTED_CLUTCH_ITEM.get());
          output.accept(CreateConnectedRegistration.COPYCAT_INVERTED_GEARSHIFT_ITEM.get());
          output.accept(CreateConnectedRegistration.COPYCAT_PARALLEL_GEARBOX_ITEM.get());
          output.accept(CreateConnectedRegistration.VERTICAL_COPYCAT_PARALLEL_GEARBOX_ITEM.get());
          output.accept(CreateConnectedRegistration.COPYCAT_SIX_WAY_GEARBOX_ITEM.get());
          output.accept(CreateConnectedRegistration.VERTICAL_COPYCAT_SIX_WAY_GEARBOX_ITEM.get());
        }
      })
      .build()
    );

}