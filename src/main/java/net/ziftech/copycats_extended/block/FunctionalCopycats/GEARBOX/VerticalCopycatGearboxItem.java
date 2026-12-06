package net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX;

import java.util.Map;

import com.simibubi.create.content.kinetics.base.IRotate;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import net.ziftech.copycats_extended.registry.ModBlocks;

public class VerticalCopycatGearboxItem extends BlockItem {
  public VerticalCopycatGearboxItem(Properties properties) {
    super(ModBlocks.COPYCAT_GEARBOX.get(), properties);
  }

  @Override
  public String getDescriptionId() {
    return "item.copycats_extended.vertical_copycat_gearbox";
  }

  @Override
  public void registerBlocks(Map<Block, Item> blocksToItems, Item item) {
  }

  @Override
  protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, Player player, ItemStack stack, BlockState state) {
    Axis preferredAxis = null;

    for (Direction side : Iterate.horizontalDirections) {
      BlockPos adjacentPos = pos.relative(side);
      BlockState adjacentState = level.getBlockState(adjacentPos);
      if (adjacentState.getBlock() instanceof IRotate rotate
          && rotate.hasShaftTowards(level, adjacentPos, adjacentState, side.getOpposite())) {
        if (preferredAxis != null && preferredAxis != side.getAxis()) {
          preferredAxis = null;
          break;
        }
        preferredAxis = side.getAxis();
      }
    }

    Axis axis = preferredAxis == null
      ? player.getDirection().getClockWise().getAxis()
      : preferredAxis == Axis.X ? Axis.Z : Axis.X;

    level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.AXIS, axis));
    return super.updateCustomBlockEntityTag(pos, level, player, stack, state);
  }
}