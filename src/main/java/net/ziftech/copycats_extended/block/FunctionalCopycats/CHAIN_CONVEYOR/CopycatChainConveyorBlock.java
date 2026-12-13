package net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.jetbrains.annotations.Nullable;

import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatChainConveyorBlock extends ChainConveyorBlock implements ICopycatBlock {

  public CopycatChainConveyorBlock(Properties properties) {
    super(properties);
  }

  @Override
  public BlockState transform(BlockState blockState, StructureTransform structureTransform) {
    return blockState;
  }

  @Override
  public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
      @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
    return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
  }

  @Override
  public Class<ChainConveyorBlockEntity> getBlockEntityClass() {
    return ChainConveyorBlockEntity.class;
  }

  @Override
  public BlockEntityType<? extends ChainConveyorBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_CHAIN_CONVEYOR.get();
  }

  @Override
  public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
      Player player, InteractionHand hand, BlockHitResult hitResult) {
    if (stack.is(Items.CHAIN) || AllBlocks.PACKAGE_FROGPORT.isIn(stack))
      return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    return ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hitResult);
  }

  @Override
  public net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
      Player player, BlockHitResult hitResult) {
    return ICopycatBlock.super.useWithoutItem(state, level, pos, player, hitResult);
  }

  @Override
  public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    ICopycatBlock.super.setPlacedBy(level, pos, state, placer, stack);
    super.setPlacedBy(level, pos, state, placer, stack);
  }

  @Override
  public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    ICopycatBlock.super.playerWillDestroy(level, pos, state, player);
    return super.playerWillDestroy(level, pos, state, player);
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
    ICopycatBlock.super.onRemove(state, level, pos, newState, isMoving,
      (oldState, world, blockPos, replacement, moving) -> super.onRemove(oldState, world, blockPos, replacement, moving));
  }
}
