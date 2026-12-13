package net.ziftech.copycats_extended.registry;

import java.util.function.Function;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.block.FunctionalCopycats.ADJUSTABLE_CHAIN_GEARSHIFT.CopycatAdjustableChainGearshiftBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR.CopycatChainConveyorBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CLUTCH.CopycatClutch;
import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARSHIFT.CopycatGearshift;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainDriveBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX.CopycatGearboxBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_PRESS.CopycatMechanicalPressBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_MIXER.CopycatMechanicalMixerBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.SAW.CopycatSawBlock;
import net.ziftech.copycats_extended.block.Pyramids.*;
import net.ziftech.copycats_extended.block.DoubleBlock;
import net.ziftech.copycats_extended.block.CopycatBaseBlock;

public class ModBlocks {
  public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CopycatsExtended.MOD_ID);

  private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> factory) {
    return BLOCKS.register(name, () -> factory.apply(BlockBehaviour.Properties.of().strength(1.5F, 6.0F)));
  }

  private static <T extends Block> DeferredBlock<T> registerCopycatBlock(String name, Function<BlockBehaviour.Properties, T> factory) {
    return BLOCKS.register(name, () -> factory.apply(BlockBehaviour.Properties.of().strength(1.5F, 6.0F).noOcclusion()));
  }

  public static final DeferredBlock<Block> BASE_BLOCK = registerBlock("base_block", Block::new);\n  public static final DeferredBlock<CopycatBaseBlock> COPYCAT_BASE =\n    registerCopycatBlock("copycat_base", CopycatBaseBlock::new);
  public static final DeferredBlock<BASE_CopycatPyramidBlock> COPYCAT_PYRAMID =
    registerCopycatBlock("copycat_pyramid", CopycatPyramidBase::new);
  public static final DeferredBlock<BASE_CopycatPyramidBlock> COPYCAT_PYRAMID_LAYER =
    registerCopycatBlock("copycat_pyramid_layer", CopycatPyramidLayer::new);
  public static final DeferredBlock<DoubleBlock> DOUBLE_BLOCK =
    registerCopycatBlock("double_copycat", DoubleBlock::new);

  public static final DeferredBlock<CopycatChainConveyorBlock> COPYCAT_CHAIN_CONVEYOR = BLOCKS.register(
    "chain_conveyor",
    () -> new CopycatChainConveyorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );

  public static final DeferredBlock<CopycatDrillBlock> COPYCAT_DRILL = BLOCKS.register(
    "copycat_drill",
    () -> new CopycatDrillBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatSawBlock> COPYCAT_SAW = BLOCKS.register(
    "copycat_saw",
    () -> new CopycatSawBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatGearboxBlock> COPYCAT_GEARBOX = BLOCKS.register(
    "copycat_gearbox",
    () -> new CopycatGearboxBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatClutch> COPYCAT_CLUTCH = BLOCKS.register(
    "copycat_clutch",
    () -> new CopycatClutch(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );

  public static final DeferredBlock<CopycatChainDriveBlock> COPYCAT_CHAIN_DRIVE = BLOCKS.register(
    "encased_chain_drive",
    () -> new CopycatChainDriveBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );

  public static final DeferredBlock<CopycatAdjustableChainGearshiftBlock> COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT = BLOCKS.register(
    "adjustable_chain_gearshift",
    () -> new CopycatAdjustableChainGearshiftBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).strength(1.5F, 6.0F).noOcclusion())
  );

  public static final DeferredBlock<CopycatGearshift> COPYCAT_GEARSHIFT = BLOCKS.register(
    "copycat_gearshift",
    () -> new CopycatGearshift(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatMechanicalPressBlock> COPYCAT_MECHANICAL_PRESS = BLOCKS.register(
    "copycat_mechanical_press",
    () -> new CopycatMechanicalPressBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatMechanicalMixerBlock> COPYCAT_MECHANICAL_MIXER = BLOCKS.register(
    "copycat_mechanical_mixer",
    () -> new CopycatMechanicalMixerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F).noOcclusion())
  );
}