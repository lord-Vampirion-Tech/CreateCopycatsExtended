package net.ziftech.copycats_extended.registry;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.block.CopycatBaseBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_SHAFT.CopycatEncasingShaftBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_COGWHEEL.CopycatEncasedCogwheelBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.ADJUSTABLE_CHAIN_GEARSHIFT.CopycatAdjustableChainGearshiftBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CLUTCH.CopycatClutchEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARSHIFT.CopycatGearshiftEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainDriveEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX.CopycatGearboxBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_PRESS.CopycatMechanicalPressBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_MIXER.CopycatMechanicalMixerBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.SAW.CopycatSawBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.DEPOT.CopycatDepotBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR.CopycatChainConveyorBlockEntity;

public final class ModBlockEntities {
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
    DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CopycatsExtended.MOD_ID);

  @SafeVarargs
  private static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> registerBlockEntity(
    String name, BlockEntitySupplier<T> factory, Supplier<? extends Block>... validBlocks) {
    return BLOCK_ENTITIES.register(name, () -> {
      Block[] blocks = new Block[validBlocks.length];
      for (int i = 0; i < validBlocks.length; i++)
        blocks[i] = validBlocks[i].get();
      return BlockEntityType.Builder.of(factory, blocks).build(null);
    });
  }

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatChainConveyorBlockEntity>> COPYCAT_CHAIN_CONVEYOR =
    registerBlockEntity("copycat_chain_conveyor", CopycatChainConveyorBlockEntity::new, ModBlocks.COPYCAT_CHAIN_CONVEYOR);

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatBaseBlockEntity>> COPYCAT_BASE =
    registerBlockEntity("copycat_base", CopycatBaseBlockEntity::new, ModBlocks.COPYCAT_BASE);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatEncasingShaftBlockEntity>> COPYCAT_ENCASING_SHAFT =
    registerBlockEntity("copycat_encasing_shaft", CopycatEncasingShaftBlockEntity::new, ModBlocks.COPYCAT_ENCASING_SHAFT);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatEncasedCogwheelBlockEntity>> COPYCAT_ENCASED_COGWHEEL =
    registerBlockEntity("copycat_encased_cogwheel", CopycatEncasedCogwheelBlockEntity::new, ModBlocks.COPYCAT_ENCASED_COGWHEEL);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatEncasedCogwheelBlockEntity>> COPYCAT_ENCASED_LARGE_COGWHEEL =
    registerBlockEntity("copycat_encased_large_cogwheel", CopycatEncasedCogwheelBlockEntity::new, ModBlocks.COPYCAT_ENCASED_LARGE_COGWHEEL);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatDrillBlockEntity>> COPYCAT_DRILL =
    registerBlockEntity("copycat_drill", CopycatDrillBlockEntity::new, ModBlocks.COPYCAT_DRILL);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatSawBlockEntity>> COPYCAT_SAW =
    registerBlockEntity("copycat_saw", CopycatSawBlockEntity::new, ModBlocks.COPYCAT_SAW);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatDepotBlockEntity>> COPYCAT_DEPOT =
    registerBlockEntity("copycat_depot", CopycatDepotBlockEntity::new, ModBlocks.COPYCAT_DEPOT);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatGearboxBlockEntity>> COPYCAT_GEARBOX =
    registerBlockEntity("copycat_gearbox", CopycatGearboxBlockEntity::new, ModBlocks.COPYCAT_GEARBOX);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatClutchEntity>> COPYCAT_CLUTCH =
    registerBlockEntity("copycat_clutch", CopycatClutchEntity::new, ModBlocks.COPYCAT_CLUTCH);

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatChainDriveEntity>> COPYCAT_CHAIN_DRIVE =
    registerBlockEntity("encased_chain_drive", CopycatChainDriveEntity::new, ModBlocks.COPYCAT_CHAIN_DRIVE);

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatAdjustableChainGearshiftBlockEntity>> COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT =
    registerBlockEntity("adjustable_chain_gearshift", CopycatAdjustableChainGearshiftBlockEntity::new, ModBlocks.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT);

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatGearshiftEntity>> COPYCAT_GEARSHIFT =
    registerBlockEntity("copycat_gearshift", CopycatGearshiftEntity::new, ModBlocks.COPYCAT_GEARSHIFT);

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatMechanicalPressBlockEntity>> COPYCAT_MECHANICAL_PRESS =
    registerBlockEntity("copycat_mechanical_press", CopycatMechanicalPressBlockEntity::new, ModBlocks.COPYCAT_MECHANICAL_PRESS);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatMechanicalMixerBlockEntity>> COPYCAT_MECHANICAL_MIXER =
    registerBlockEntity("copycat_mechanical_mixer", CopycatMechanicalMixerBlockEntity::new, ModBlocks.COPYCAT_MECHANICAL_MIXER);
}