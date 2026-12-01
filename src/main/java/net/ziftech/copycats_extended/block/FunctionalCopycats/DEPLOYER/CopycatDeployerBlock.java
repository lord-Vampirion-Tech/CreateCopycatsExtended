package net.ziftech.copycats_extended.block.FunctionalCopycats.DEPLOYER;

import java.util.List;
import java.util.function.Predicate;

import com.copycatsplus.copycats.foundation.copycat.CopycatExternalContext;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

import net.ziftech.copycats_extended.registry.ModBlocks;
import net.ziftech.copycats_extended.registry.ModBlockEntities;
import net.ziftech.copycats_extended.registry.ModItems;

import org.jetbrains.annotations.Nullable;

public class CopycatDeployerBlock extends DeployerBlock implements ICopycatBlock {
  private static final int PLACEMENT_HELPER_ID = PlacementHelpers.register(new PlacementHelper());

  public CopycatDeployerBlock(Properties properties) { super(properties); }

  @SuppressWarnings("unchecked")
  @Override public Class<DeployerBlockEntity> getBlockEntityClass() {
    return (Class<DeployerBlockEntity>) (Class<?>) CopycatDeployerBlockEntity.class;
  }
  @Override public BlockEntityType<? extends DeployerBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_DEPLOYER.get();
  }

  @Override
  public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
      @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
    return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
  }

  @Override public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
    return InteractionUtils.sequential(() -> ICopycatBlock.super.onSneakWrenched(state, context),
      () -> super.onSneakWrenched(state, context));
  }
  @Override public InteractionResult onWrenched(BlockState state, UseOnContext context) {
    return InteractionUtils.sequential(() -> ICopycatBlock.super.onWrenched(state, context),
      () -> super.onWrenched(state, context));
  }

  @Override
  public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
      Player player, InteractionHand hand, BlockHitResult hit) {
    return InteractionUtils.sequentialItem(
      () -> ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hit),
      () -> useDeployerInteraction(stack, state, level, pos, player, hand, hit)
    );
  }

  @Override
  public InteractionResult useWithoutItem(
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    BlockHitResult hit
  ) {
    return InteractionUtils.sequential(
      () -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit),
      () -> super.useWithoutItem(state, level, pos, player, hit)
    );
  }

  private ItemInteractionResult useDeployerInteraction(ItemStack stack, BlockState state, Level level,
      BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    ItemStack heldByPlayer = stack.copy();
    IPlacementHelper helper = PlacementHelpers.get(PLACEMENT_HELPER_ID);

    if (!player.isShiftKeyDown() && player.mayBuild() && helper.matchesItem(heldByPlayer)) {
      if (helper.getOffset(player, level, state, pos, hit)
          .placeInWorld(level, (BlockItem) heldByPlayer.getItem(), player, hand, hit)
          .consumesAction())
        return ItemInteractionResult.SUCCESS;
    }

    if (AllItems.WRENCH.isIn(heldByPlayer))
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

    net.minecraft.world.phys.Vec3 normal = net.minecraft.world.phys.Vec3.atLowerCornerOf(state.getValue(FACING).getNormal());
    net.minecraft.world.phys.Vec3 location = hit.getLocation()
      .subtract(net.minecraft.world.phys.Vec3.atCenterOf(pos).subtract(normal.scale(.5)))
      .multiply(normal);
    if (location.length() < .75f)
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    if (level.isClientSide)
      return ItemInteractionResult.SUCCESS;

    withBlockEntityDo(level, pos, be -> {
      if (be.getPlayer() == null)
        return;
      ItemStack heldByDeployer = be.getPlayer().getMainHandItem().copy();
      if (heldByDeployer.isEmpty() && heldByPlayer.isEmpty())
        return;
      player.setItemInHand(hand, heldByDeployer);
      be.getPlayer().setItemInHand(InteractionHand.MAIN_HAND, heldByPlayer);
      be.notifyUpdate();
    });
    return ItemInteractionResult.SUCCESS;
  }

  private static class PlacementHelper implements IPlacementHelper {
    @Override public Predicate<ItemStack> getItemPredicate() {
      return stack -> stack.is(ModItems.COPYCAT_DEPLOYER.get());
    }
    @Override public Predicate<BlockState> getStatePredicate() {
      return state -> state.is(ModBlocks.COPYCAT_DEPLOYER.get());
    }
    @Override
    public PlacementOffset getOffset(Player player, Level level, BlockState state, BlockPos pos, BlockHitResult hit) {
      List<Direction> directions = IPlacementHelper.orderedByDistanceExceptAxis(
        pos, hit.getLocation(), state.getValue(FACING).getAxis(),
        direction -> level.getBlockState(pos.relative(direction)).canBeReplaced()
      );
      if (directions.isEmpty())
        return PlacementOffset.fail();
      return PlacementOffset.success(pos.relative(directions.get(0)), placed -> placed
        .setValue(FACING, state.getValue(FACING))
        .setValue(AXIS_ALONG_FIRST_COORDINATE, state.getValue(AXIS_ALONG_FIRST_COORDINATE)));
    }
  }

  @Override public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getSoundType();
  }
  @Override public float getFriction(BlockState state, LevelReader level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getFriction(level, pos, entity);
  }
  @Override public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    AuxiliaryLightManager manager = level.getAuxLightManager(pos);
    return manager == null ? super.getLightEmission(state, level, pos) : manager.getLightAt(pos);
  }
  @Override public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
    return ICopycatBlock.getMaterial(level, pos).canHarvestBlock(level, pos, player);
  }
  @Override public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
    return ICopycatBlock.getMaterial(level, pos).getExplosionResistance(level, pos, explosion);
  }
  @Override public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, @Nullable Player player) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return super.getCloneItemStack(level, pos, state);
    return material.getCloneItemStack(target, level, pos, player);
  }
  @Override public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState state2, LivingEntity entity, int count) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (material.addLandingEffects(level, pos, state2, entity, count))
      return true;
    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, material).setPos(pos),
      entity.getX(), entity.getY(), entity.getZ(), count, 0, 0, 0, .15);
    return true;
  }
  @Override public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).addRunningEffects(level, pos, entity);
  }
  @Override public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getEnchantPowerBonus(level, pos);
  }
  @Override public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getDestroyProgress(player, level, pos);
  }
  @Override public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).canEntityDestroy(level, pos, entity);
  }
  @Override public void fallOn(Level level, BlockState state, BlockPos pos, net.minecraft.world.entity.Entity entity, float fallDistance) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    material.getBlock().fallOn(level, material, pos, entity, fallDistance);
  }
  @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    ICopycatBlock.super.setPlacedBy(level, pos, state, placer, stack);
  }
  @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
    ICopycatBlock.super.onRemove(state, level, pos, next, moving, super::onRemove);
  }
  @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    super.playerWillDestroy(level, pos, state, player);
    ICopycatBlock.super.playerWillDestroy(level, pos, state, player);
    return state;
  }
  @Override public boolean isIgnoredConnectivitySide(@Nullable BlockAndTintGetter reader, @Nullable BlockState state,
      @Nullable Direction face, @Nullable BlockPos fromPos, @Nullable BlockPos toPos, @Nullable BlockState toState) {
    if (CopycatExternalContext.isForBlockingLogic())
      return false;
    assert state != null;
    assert reader != null;
    return !isCTEnabled(state, reader, fromPos)
      || ICopycatBlock.super.isIgnoredConnectivitySide(reader, state, face, fromPos, toPos, toState);
  }
}
