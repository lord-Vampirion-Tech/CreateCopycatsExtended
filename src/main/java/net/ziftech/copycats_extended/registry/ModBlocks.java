package net.ziftech.copycats_extended.registry;

import java.util.function.Function;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.ziftech.copycats_extended.CopycatsExtended;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CLUTCH.CopycatClutch;
import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX.CopycatGearboxBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_PRESS.CopycatMechanicalPressBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.MECHANICAL_MIXER.CopycatMechanicalMixerBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.SAW.CopycatSawBlock;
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
  public static final DeferredBlock<CopycatGearboxBlock> COPYCAT_GEARBOX = BLOCKS.register(
    ModRegistryNames.COPYCAT_GEARBOX,
    () -> new CopycatGearboxBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatClutch> COPYCAT_CLUTCH = BLOCKS.register(
    ModRegistryNames.COPYCAT_CLUTCH,
    () -> new CopycatClutch(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatMechanicalPressBlock> COPYCAT_MECHANICAL_PRESS = BLOCKS.register(
    ModRegistryNames.COPYCAT_MECHANICAL_PRESS,
    () -> new CopycatMechanicalPressBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(1.5F, 6.0F).noOcclusion())
  );
  public static final DeferredBlock<CopycatMechanicalMixerBlock> COPYCAT_MECHANICAL_MIXER = BLOCKS.register(
    ModRegistryNames.COPYCAT_MECHANICAL_MIXER,
    () -> new CopycatMechanicalMixerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F).noOcclusion())
  );
}