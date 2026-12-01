package net.ziftech.copycats_extended.item;

import java.util.Map;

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

import com.simibubi.create.content.kinetics.base.IRotate;

import net.ziftech.copycats_extended.registry.ModBlocks;

public class CopycatVerticalGearboxItem extends BlockItem {
  public CopycatVerticalGearboxItem(Properties properties) {
    super(ModBlocks.COPYCAT_GEARBOX.get(), properties);
  }

  @Override
  public String getDescriptionId() {
    return "item.copycats_extended.copycat_vertical_gearbox";
  }

  @Override
  public void registerBlocks(Map<Block, Item> blocks, Item item) {
  }

  @Override
  protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, Player player, ItemStack stack, BlockState state) {
    Axis preferredAxis = null;

    for (Direction side : Iterate.horizontalDirections) {
      BlockPos neighbourPos = pos.relative(side);
      BlockState neighbour = level.getBlockState(neighbourPos);

      if (neighbour.getBlock() instanceof IRotate rotate
          && rotate.hasShaftTowards(level, neighbourPos, neighbour, side.getOpposite())) {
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