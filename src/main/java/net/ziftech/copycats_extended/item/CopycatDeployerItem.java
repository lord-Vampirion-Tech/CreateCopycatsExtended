package net.ziftech.copycats_extended.item;

import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;

import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.registry.ModBlocks;

public class CopycatDeployerItem extends AssemblyOperatorBlockItem {
  public CopycatDeployerItem(net.minecraft.world.level.block.Block block, Properties properties) {
    super(block, properties);
  }

  @Override
  protected boolean operatesOn(LevelReader world, BlockPos pos, BlockState placedOnState) {
    return super.operatesOn(world, pos, placedOnState)
      || placedOnState.is(ModBlocks.COPYCAT_DEPOT.get());
  }
}
