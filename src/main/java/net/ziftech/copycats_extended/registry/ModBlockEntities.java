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
import net.ziftech.copycats_extended.block.DoubleBlock_Entity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.SAW.CopycatSawBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.DEPLOYER.CopycatDeployerBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.DEPOT.CopycatDepotBlockEntity;
import net.ziftech.copycats_extended.block.Pyramids.CopycatPyramid_Entity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX.CopycatGearboxBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.TRANSMISSION.CopycatClutchBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.TRANSMISSION.CopycatGearshiftBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainDriveBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainGearshiftBlockEntity;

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

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatPyramid_Entity>> COPYCAT_PYRAMID =
    registerBlockEntity(ModRegistryNames.COPYCAT_PYRAMID, CopycatPyramid_Entity::new,
      ModBlocks.COPYCAT_PYRAMID, ModBlocks.COPYCAT_PYRAMID_LAYER);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DoubleBlock_Entity>> DOUBLE_COPYCAT =
    registerBlockEntity(ModRegistryNames.DOUBLE_COPYCAT, DoubleBlock_Entity::new, ModBlocks.DOUBLE_BLOCK);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatDrillBlockEntity>> COPYCAT_DRILL =
    registerBlockEntity(ModRegistryNames.COPYCAT_DRILL, CopycatDrillBlockEntity::new, ModBlocks.COPYCAT_DRILL);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatSawBlockEntity>> COPYCAT_SAW =
    registerBlockEntity(ModRegistryNames.COPYCAT_SAW, CopycatSawBlockEntity::new, ModBlocks.COPYCAT_SAW);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatDeployerBlockEntity>> COPYCAT_DEPLOYER =
    registerBlockEntity(ModRegistryNames.COPYCAT_DEPLOYER, CopycatDeployerBlockEntity::new, ModBlocks.COPYCAT_DEPLOYER);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatDepotBlockEntity>> COPYCAT_DEPOT =
    registerBlockEntity(ModRegistryNames.COPYCAT_DEPOT, CopycatDepotBlockEntity::new, ModBlocks.COPYCAT_DEPOT);

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatGearboxBlockEntity>> COPYCAT_GEARBOX =
    registerBlockEntity(ModRegistryNames.COPYCAT_GEARBOX, CopycatGearboxBlockEntity::new, ModBlocks.COPYCAT_GEARBOX);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatClutchBlockEntity>> COPYCAT_CLUTCH =
    registerBlockEntity(ModRegistryNames.COPYCAT_CLUTCH, CopycatClutchBlockEntity::new, ModBlocks.COPYCAT_CLUTCH);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatGearshiftBlockEntity>> COPYCAT_GEARSHIFT =
    registerBlockEntity(ModRegistryNames.COPYCAT_GEARSHIFT, CopycatGearshiftBlockEntity::new, ModBlocks.COPYCAT_GEARSHIFT);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatChainDriveBlockEntity>> COPYCAT_CHAIN_DRIVE =
    registerBlockEntity(ModRegistryNames.COPYCAT_CHAIN_DRIVE, CopycatChainDriveBlockEntity::new, ModBlocks.COPYCAT_CHAIN_DRIVE);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatChainGearshiftBlockEntity>> COPYCAT_CHAIN_GEARSHIFT =
    registerBlockEntity(ModRegistryNames.COPYCAT_CHAIN_GEARSHIFT, CopycatChainGearshiftBlockEntity::new, ModBlocks.COPYCAT_CHAIN_GEARSHIFT);
}
