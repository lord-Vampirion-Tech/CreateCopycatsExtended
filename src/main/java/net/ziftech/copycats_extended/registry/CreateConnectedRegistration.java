package net.ziftech.copycats_extended.registry;

import net.minecraft.core.registries.Registries;
import com.copycatsplus.copycats.foundation.tooltip.CopycatCharacteristics;
import com.copycatsplus.copycats.foundation.tooltip.CopycatDescription;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.block.FunctionalCopycats.Create_Connected.INVERTED_CLUTCH.CopycatInvertedClutchBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.Create_Connected.INVERTED_CLUTCH.CopycatInvertedClutchBlockEntity;
import net.ziftech.copycats_extended.registry.tooltip.CopycatSlopeTooltip;
import net.ziftech.copycats_extended.block.FunctionalCopycats.Create_Connected.INVERTED_GEARSHIFT.CopycatInvertedGearshiftBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.Create_Connected.INVERTED_GEARSHIFT.CopycatInvertedGearshiftBlockEntity;

public final class CreateConnectedRegistration {
  public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CopycatsExtended.MOD_ID);
  public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CopycatsExtended.MOD_ID);
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
    DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CopycatsExtended.MOD_ID);

  public static final DeferredBlock<CopycatInvertedClutchBlock> COPYCAT_INVERTED_CLUTCH = BLOCKS.register(
    "copycat_inverted_clutch",
    () -> new CopycatInvertedClutchBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.PODZOL)
        .strength(1.5F, 6.0F).noOcclusion()
    )
  );

  public static final DeferredItem<BlockItem> COPYCAT_INVERTED_CLUTCH_ITEM = ITEMS.register(
    "copycat_inverted_clutch",
    () -> {
      BlockItem item = new BlockItem(COPYCAT_INVERTED_CLUTCH.get(), new Item.Properties());
      CopycatDescription.register(item, CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL);
      CopycatSlopeTooltip.register(item);
      return item;
    }
  );

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatInvertedClutchBlockEntity>>
      COPYCAT_INVERTED_CLUTCH_ENTITY = BLOCK_ENTITIES.register(
        "copycat_inverted_clutch",
        () -> BlockEntityType.Builder.of(CopycatInvertedClutchBlockEntity::new,
          COPYCAT_INVERTED_CLUTCH.get()).build(null)
      );

  public static final DeferredBlock<CopycatInvertedGearshiftBlock> COPYCAT_INVERTED_GEARSHIFT = BLOCKS.register(
    "copycat_inverted_gearshift",
    () -> new CopycatInvertedGearshiftBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.PODZOL)
        .strength(1.5F, 6.0F).noOcclusion()
    )
  );

  public static final DeferredItem<BlockItem> COPYCAT_INVERTED_GEARSHIFT_ITEM = ITEMS.register(
    "copycat_inverted_gearshift",
    () -> {
      BlockItem item = new BlockItem(COPYCAT_INVERTED_GEARSHIFT.get(), new Item.Properties());
      CopycatDescription.register(item, CopycatCharacteristics.COPYCAT, CopycatCharacteristics.FUNCTIONAL);
      CopycatSlopeTooltip.register(item);
      return item;
    }
  );

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatInvertedGearshiftBlockEntity>>
      COPYCAT_INVERTED_GEARSHIFT_ENTITY = BLOCK_ENTITIES.register(
        "copycat_inverted_gearshift",
        () -> BlockEntityType.Builder.of(CopycatInvertedGearshiftBlockEntity::new,
          COPYCAT_INVERTED_GEARSHIFT.get()).build(null)
      );

  private CreateConnectedRegistration() {}

  public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
    BLOCKS.register(modEventBus);
    ITEMS.register(modEventBus);
    BLOCK_ENTITIES.register(modEventBus);
  }
}
