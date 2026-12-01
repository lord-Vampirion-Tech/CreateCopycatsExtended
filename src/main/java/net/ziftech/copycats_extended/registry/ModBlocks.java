package net.ziftech.copycats_extended.registry;

import java.util.function.Function;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.SAW.CopycatSawBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.DEPLOYER.CopycatDeployerBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.DEPOT.CopycatDepotBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX.CopycatGearboxBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.TRANSMISSION.CopycatClutchBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.TRANSMISSION.CopycatGearshiftBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainDriveBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainGearshiftBlock;
import net.ziftech.copycats_extended.block.Pyramids.*;
import net.ziftech.copycats_extended.block.DoubleBlock;

public class ModBlocks {
  public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CopycatsExtended.MOD_ID);

  private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> factory) {
    return BLOCKS.register(name, () -> factory.apply(BlockBehaviour.Properties.of().strength(1.5F, 6.0F)));
  }

  private static <T extends Block> DeferredBlock<T> registerCopycatBlock(String name, Function<BlockBehaviour.Properties, T> factory) {
    return BLOCKS.register(name, () -> factory.apply(BlockBehaviour.Properties.of().strength(1.5F, 6.0F).noOcclusion()));
  }

  public static final DeferredBlock<Block> BASE_BLOCK = registerBlock(ModRegistryNames.BASE_BLOCK, Block::new);
  public static final DeferredBlock<BASE_CopycatPyramidBlock> COPYCAT_PYRAMID =
    registerCopycatBlock(ModRegistryNames.COPYCAT_PYRAMID, CopycatPyramidBase::new);
  public static final DeferredBlock<BASE_CopycatPyramidBlock> COPYCAT_PYRAMID_LAYER =
    registerCopycatBlock(ModRegistryNames.COPYCAT_PYRAMID_LAYER, CopycatPyramidLayer::new);
  public static final DeferredBlock<DoubleBlock> DOUBLE_BLOCK =
    registerCopycatBlock(ModRegistryNames.DOUBLE_COPYCAT, DoubleBlock::new);

  public static final DeferredBlock<CopycatDrillBlock> COPYCAT_DRILL = BLOCKS.register(
    ModRegistryNames.COPYCAT_DRILL,
    () -> new CopycatDrillBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatSawBlock> COPYCAT_SAW = BLOCKS.register(
    ModRegistryNames.COPYCAT_SAW,
    () -> new CopycatSawBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatDeployerBlock> COPYCAT_DEPLOYER = BLOCKS.register(
    ModRegistryNames.COPYCAT_DEPLOYER,
    () -> new CopycatDeployerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatDepotBlock> COPYCAT_DEPOT = BLOCKS.register(
    ModRegistryNames.COPYCAT_DEPOT,
    () -> new CopycatDepotBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5F, 6.0F).noOcclusion())
  );

  public static final DeferredBlock<CopycatGearboxBlock> COPYCAT_GEARBOX =
    registerCopycatBlock(ModRegistryNames.COPYCAT_GEARBOX, CopycatGearboxBlock::new);
  public static final DeferredBlock<CopycatClutchBlock> COPYCAT_CLUTCH =
    registerCopycatBlock(ModRegistryNames.COPYCAT_CLUTCH, CopycatClutchBlock::new);
  public static final DeferredBlock<CopycatGearshiftBlock> COPYCAT_GEARSHIFT =
    registerCopycatBlock(ModRegistryNames.COPYCAT_GEARSHIFT, CopycatGearshiftBlock::new);
  public static final DeferredBlock<CopycatChainDriveBlock> COPYCAT_CHAIN_DRIVE =
    registerCopycatBlock(ModRegistryNames.COPYCAT_CHAIN_DRIVE, CopycatChainDriveBlock::new);
  public static final DeferredBlock<CopycatChainGearshiftBlock> COPYCAT_CHAIN_GEARSHIFT =
    registerCopycatBlock(ModRegistryNames.COPYCAT_CHAIN_GEARSHIFT, CopycatChainGearshiftBlock::new);
}
