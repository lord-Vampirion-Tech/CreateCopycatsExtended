package net.ziftech.copycats_extended.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.copycatsplus.copycats.foundation.tooltip.CopycatCharacteristics;
import com.copycatsplus.copycats.foundation.tooltip.CopycatDescription;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX.VerticalCopycatGearboxItem;
import net.ziftech.copycats_extended.registry.tooltip.CopycatSlopeTooltip;
import net.ziftech.copycats_extended.registry.tooltip.ModCharacteristics;

public final class ModItems {
  public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CopycatsExtended.MOD_ID);

  private static void registerCharacteristics(BlockItem item, Object... characteristics) {
    List<CopycatCharacteristics> copycatCharacteristics = new ArrayList<>();
    List<ModCharacteristics> modCharacteristics = new ArrayList<>();
    for (Object characteristic : characteristics) {
      if (characteristic instanceof CopycatCharacteristics copycat)
        copycatCharacteristics.add(copycat);
      else if (characteristic instanceof ModCharacteristics mod)
        modCharacteristics.add(mod);
      else
        throw new IllegalArgumentException("Unsupported characteristic: " + characteristic);
    }
    if (!copycatCharacteristics.isEmpty() || !modCharacteristics.isEmpty()) {
      if (!modCharacteristics.isEmpty())
        ModCharacteristics.register(item, modCharacteristics.toArray(new ModCharacteristics[0]));
      CopycatDescription.register(item, copycatCharacteristics.toArray(new CopycatCharacteristics[0]));
      CopycatSlopeTooltip.register(item);
    }
  }

  private static DeferredItem<BlockItem> newItem(String name, Supplier<? extends Block> block, Object... characteristics) {
    return ITEMS.register(name, () -> {
      BlockItem item = new BlockItem(block.get(), new Item.Properties());
      registerCharacteristics(item, characteristics);
      return item;
    });
  }

  public static final DeferredItem<BlockItem> BASE_BLOCK = newItem(ModRegistryNames.BASE_BLOCK, ModBlocks.BASE_BLOCK);
  public static final DeferredItem<BlockItem> COPYCAT_PYRAMID = newItem(ModRegistryNames.COPYCAT_PYRAMID, ModBlocks.COPYCAT_PYRAMID,
    CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE);
  public static final DeferredItem<BlockItem> COPYCAT_PYRAMID_LAYER = newItem(ModRegistryNames.COPYCAT_PYRAMID_LAYER, ModBlocks.COPYCAT_PYRAMID_LAYER,
    CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE, CopycatCharacteristics.STACKABLE);
  public static final DeferredItem<BlockItem> DOUBLE_COPYCAT = newItem(ModRegistryNames.DOUBLE_COPYCAT, ModBlocks.DOUBLE_BLOCK,
    CopycatCharacteristics.COPYCAT, CopycatCharacteristics.CT_TOGGLE);
  public static final DeferredItem<BlockItem> COPYCAT_DRILL = newItem(ModRegistryNames.COPYCAT_DRILL, ModBlocks.COPYCAT_DRILL,
    CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL);
  public static final DeferredItem<BlockItem> COPYCAT_SAW = newItem(ModRegistryNames.COPYCAT_SAW, ModBlocks.COPYCAT_SAW,
    CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL);
  public static final DeferredItem<BlockItem> COPYCAT_GEARBOX = newItem(ModRegistryNames.COPYCAT_GEARBOX, ModBlocks.COPYCAT_GEARBOX,
    CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL);
  public static final DeferredItem<VerticalCopycatGearboxItem> VERTICAL_COPYCAT_GEARBOX = ITEMS.register(
    ModRegistryNames.VERTICAL_COPYCAT_GEARBOX,
    () -> {
      VerticalCopycatGearboxItem item = new VerticalCopycatGearboxItem(new Item.Properties());
      registerCharacteristics(item, CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL);
      return item;
    }
  );
  public static final DeferredItem<BlockItem> COPYCAT_CLUTCH = newItem(ModRegistryNames.COPYCAT_CLUTCH, ModBlocks.COPYCAT_CLUTCH,
    CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL);
  public static final DeferredItem<AssemblyOperatorBlockItem> COPYCAT_MECHANICAL_PRESS = ITEMS.register(
    ModRegistryNames.COPYCAT_MECHANICAL_PRESS,
    () -> {
      AssemblyOperatorBlockItem item = new AssemblyOperatorBlockItem(ModBlocks.COPYCAT_MECHANICAL_PRESS.get(), new Item.Properties());
      registerCharacteristics(item, CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL);
      return item;
    }
  );
  public static final DeferredItem<AssemblyOperatorBlockItem> COPYCAT_MECHANICAL_MIXER = ITEMS.register(
    ModRegistryNames.COPYCAT_MECHANICAL_MIXER,
    () -> {
      AssemblyOperatorBlockItem item = new AssemblyOperatorBlockItem(ModBlocks.COPYCAT_MECHANICAL_MIXER.get(), new Item.Properties());
      registerCharacteristics(item, CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL);
      return item;
    }
  );

  public static List<Item> getCreativeTabItems() {
    return List.of(BASE_BLOCK.get(), COPYCAT_PYRAMID.get(), COPYCAT_PYRAMID_LAYER.get(),
      DOUBLE_COPYCAT.get(), COPYCAT_DRILL.get(), COPYCAT_SAW.get(), COPYCAT_GEARBOX.get(),
      VERTICAL_COPYCAT_GEARBOX.get(), COPYCAT_CLUTCH.get(), COPYCAT_MECHANICAL_PRESS.get(), COPYCAT_MECHANICAL_MIXER.get());
  }
}
