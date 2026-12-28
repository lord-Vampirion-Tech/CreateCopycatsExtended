package net.ziftech.copycats_extended.block.FunctionalCopycats.DEPOT;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.content.logistics.depot.DepotBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatBlock;
import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatProperties;
import net.ziftech.copycats_extended.registry.ModBlockEntities;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CopycatDepotBlock extends DepotBlock implements ICopycatBlock {
  public CopycatDepotBlock(Properties properties) {
    super(properties);
  }

  @Override
  @SuppressWarnings("unchecked")
  public Class<com.simibubi.create.content.logistics.depot.DepotBlockEntity> getBlockEntityClass() {
    return (Class<com.simibubi.create.content.logistics.depot.DepotBlockEntity>) (Class<?>) CopycatDepotBlockEntity.class;
  }

  @Override
  public net.minecraft.world.level.block.entity.BlockEntityType<? extends com.simibubi.create.content.logistics.depot.DepotBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_DEPOT.get();
  }

  @Override
  public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
      @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
    return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
  }

  @Override
  public InteractionResult onWrenched(BlockState state, UseOnContext context) {
    return FunctionalCopycatProperties.onWrenched(
      () -> super.onWrenched(state, context)
    );
  }

  @Override
  public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
    return FunctionalCopycatProperties.onSneakWrenched(
      state,
      context,
      () -> ICopycatBlock.super.onWrenched(state, context),
      () -> super.onSneakWrenched(state, context)
    );
  }

  @Override
  public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    if (hit.getDirection() == Direction.UP) {
      return InteractionUtils.sequential(
        () -> super.useWithoutItem(state, level, pos, player, hit),
        () -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit)
      );
    }
    return InteractionUtils.sequential(
      () -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit),
      () -> super.useWithoutItem(state, level, pos, player, hit)
    );
  }

  @Override
  public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
      Player player, InteractionHand hand, BlockHitResult hit) {
    if (hit.getDirection() == Direction.UP) {
      return InteractionUtils.sequentialItem(
        () -> super.useItemOn(stack, state, level, pos, player, hand, hit),
        () -> ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hit)
      );
    }
    return InteractionUtils.sequentialItem(
      () -> ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hit),
      () -> super.useItemOn(stack, state, level, pos, player, hand, hit)
    );
  }

  @Override
  public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    ICopycatBlock.super.setPlacedBy(level, pos, state, placer, stack);
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
    ICopycatBlock.super.onRemove(state, level, pos, newState, moving, super::onRemove);
  }

  @Override
  public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    super.playerWillDestroy(level, pos, state, player);
    ICopycatBlock.super.playerWillDestroy(level, pos, state, player);
    return state;
  }

  @Override
  public @NotNull BlockState rotate(@NotNull BlockState state, Rotation rotation) {
    return ICopycatBlock.super.rotate(state, rotation);
  }

  @Override
  public BlockState mirror(BlockState state, Mirror mirror) {
    return ICopycatBlock.super.mirror(state, mirror);
  }

  @Override
  public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
      @Nullable Player player) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return super.getCloneItemStack(level, pos, state);
    return material.getCloneItemStack(target, level, pos, player);
  }

  @Override
  public boolean canToggleCT(BlockState state, BlockAndTintGetter level, BlockPos pos) {
    return FunctionalCopycatBlock.canToggleCT(state, level, pos);
  }

  @Override
  public boolean isIgnoredConnectivitySide(BlockAndTintGetter reader, BlockState state, Direction face,
      BlockPos fromPos, @Nullable BlockPos toPos, @Nullable BlockState toState) {
    return FunctionalCopycatBlock.isIgnoredConnectivitySide(reader, state, face, fromPos, toPos, toState);
  }
}
