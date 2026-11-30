package net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.content.kinetics.drill.DrillBlock;
import com.simibubi.create.content.kinetics.drill.DrillBlockEntity;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.world.item.BlockItem;
import java.util.List;
import java.util.function.Predicate;
import net.ziftech.copycats_extended.registry.ModItems;\nimport net.ziftech.copycats_extended.registry.ModBlocks;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.ziftech.copycats_extended.registry.ModBlockEntities;
import org.jetbrains.annotations.Nullable;

public class CopycatDrillBlock extends DrillBlock implements ICopycatBlock {
  private static final int PLACEMENT_HELPER_ID = PlacementHelpers.register(new PlacementHelper());

  public CopycatDrillBlock(Properties properties) { super(properties); }
  @Override public Class<CopycatDrillBlockEntity> getBlockEntityClass() { return CopycatDrillBlockEntity.class; }
  @Override public BlockEntityType<? extends DrillBlockEntity> getBlockEntityType() { return ModBlockEntities.COPYCAT_DRILL.get(); }

  @Override
  public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
      @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
    return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
  }
  @Override public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
    return InteractionUtils.sequential(() -> ICopycatBlock.super.onSneakWrenched(state, context), () -> super.onSneakWrenched(state, context));
  }
  @Override public InteractionResult onWrenched(BlockState state, UseOnContext context) {
    return InteractionUtils.sequential(() -> ICopycatBlock.super.onWrenched(state, context), () -> super.onWrenched(state, context));
  }
  @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    return InteractionUtils.sequential(() -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit), () -> super.useWithoutItem(state, level, pos, player, hit));
  }
  @Override public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    return InteractionUtils.sequentialItem(() -> ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hit), () -> useDrillPlacement(stack, state, level, pos, player, hand, hit));
  }
  private ItemInteractionResult useDrillPlacement(ItemStack stack, BlockState state, Level level,
      BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    IPlacementHelper helper = PlacementHelpers.get(PLACEMENT_HELPER_ID);
    if (!player.isShiftKeyDown() && player.mayBuild() && helper.matchesItem(stack)) {
      helper.getOffset(player, level, state, pos, hit)
        .placeInWorld(level, (BlockItem) stack.getItem(), player, hand, hit);
      return ItemInteractionResult.SUCCESS;
    }
    return super.useItemOn(stack, state, level, pos, player, hand, hit);
  }

  private static class PlacementHelper implements IPlacementHelper {
    @Override
    public Predicate<ItemStack> getItemPredicate() {
      return stack -> stack.is(ModItems.COPYCAT_DRILL.get());
    }

    @Override
    public Predicate<BlockState> getStatePredicate() {
      return ModBlocks.COPYCAT_DRILL::has;
    }

    @Override
    public PlacementOffset getOffset(Player player, Level level, BlockState state, BlockPos pos,
        BlockHitResult hit) {
      List<Direction> directions = IPlacementHelper.orderedByDistanceExceptAxis(
        pos, hit.getLocation(), state.getValue(FACING).getAxis(),
        direction -> level.getBlockState(pos.relative(direction)).canBeReplaced()
      );
      if (directions.isEmpty())
        return PlacementOffset.fail();
      return PlacementOffset.success(pos.relative(directions.get(0)),
        placed -> placed.setValue(FACING, state.getValue(FACING)));
    }
  }

  @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    ICopycatBlock.super.setPlacedBy(level, pos, state, placer, stack);
  }
  @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
    ICopycatBlock.super.onRemove(state, level, pos, newState, moving, super::onRemove);
  }
  @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    super.playerWillDestroy(level, pos, state, player);
    ICopycatBlock.super.playerWillDestroy(level, pos, state, player);
    return state;
  }
}
