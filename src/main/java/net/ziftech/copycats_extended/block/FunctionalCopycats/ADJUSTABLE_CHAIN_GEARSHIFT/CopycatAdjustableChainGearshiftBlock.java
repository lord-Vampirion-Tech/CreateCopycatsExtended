package net.ziftech.copycats_extended.block.FunctionalCopycats.ADJUSTABLE_CHAIN_GEARSHIFT;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.CopycatExternalContext;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;
import com.simibubi.create.content.kinetics.chainDrive.ChainGearshiftBlock;

import net.minecraft.core.BlockPos;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatProperties;
import net.ziftech.copycats_extended.registry.ModBlockEntities;
import net.ziftech.copycats_extended.registry.ModItems;

import org.jetbrains.annotations.Nullable;

public class CopycatAdjustableChainGearshiftBlock extends ChainGearshiftBlock implements ICopycatBlock {

  public CopycatAdjustableChainGearshiftBlock(Properties properties) {
    super(properties);
    registerDefaultState(defaultBlockState().setValue(FunctionalCopycatProperties.SHOW_INDICATORS, true));
  }

  @Override
  protected void createBlockStateDefinition(
      net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(FunctionalCopycatProperties.SHOW_INDICATORS);
  }

  @SuppressWarnings("unchecked")
  @Override
  public Class<KineticBlockEntity> getBlockEntityClass() {
    return (Class<KineticBlockEntity>) (Class<?>) CopycatAdjustableChainGearshiftBlockEntity.class;
  }

  @Override
  public net.minecraft.world.level.block.entity.BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT.get();
  }


  @Override
  public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
      @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
    return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
  }

  @Override
  public BlockState updateAfterWrenched(BlockState newState, UseOnContext context) {
    Axis axis = newState.getValue(AXIS);
    boolean showIndicators = newState.getValue(FunctionalCopycatProperties.SHOW_INDICATORS);
    newState = defaultBlockState()
        .setValue(AXIS, axis)
        .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()))
        .setValue(FunctionalCopycatProperties.SHOW_INDICATORS, showIndicators);

    for (Direction facing : Iterate.directions) {
      if (facing.getAxis() == axis)
        continue;
      BlockPos pos = context.getClickedPos();
      BlockPos offset = pos.relative(facing);
      newState = updateShape(newState, facing, context.getLevel().getBlockState(offset),
          context.getLevel(), pos, offset);
    }
    return newState;
  }

  @Override
  public InteractionResult onWrenched(BlockState state, UseOnContext context) {
    return super.onWrenched(state, context);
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
    return InteractionUtils.sequential(
      () -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit),
      () -> super.useWithoutItem(state, level, pos, player, hit)
    );
  }

  @Override
  public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
      InteractionHand hand, BlockHitResult hit) {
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
  public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    return List.of(new ItemStack(ModItems.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT.get()));
  }

  @Override
  public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
      @Nullable Player player) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return new ItemStack(ModItems.COPYCAT_ADJUSTABLE_CHAIN_GEARSHIFT.get());
    return material.getCloneItemStack(target, level, pos, player);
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
  public boolean canToggleCT(BlockState state, BlockAndTintGetter level, BlockPos pos) {
    return true;
  }

  @Override
  public boolean isIgnoredConnectivitySide(BlockAndTintGetter reader, BlockState state, Direction face,
      BlockPos fromPos, @Nullable BlockPos toPos, @Nullable BlockState toState) {
    if (CopycatExternalContext.isForBlockingLogic())
      return false;
    if (toPos == null || !hasMatchingChainDriveMaterial(reader, fromPos, toPos))
      return true;
    return ICopycatBlock.super.isIgnoredConnectivitySide(reader, state, face, fromPos, toPos, toState);
  }

  @Override
  public boolean canConnectTexturesToward(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos,
      BlockState fromState) {
    return hasMatchingChainDriveMaterial(reader, fromPos, toPos)
      && ICopycatBlock.super.canConnectTexturesToward(reader, fromPos, toPos, fromState);
  }

  private static boolean hasMatchingChainDriveMaterial(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos) {
    BlockState targetState = reader.getBlockState(toPos);
    if (!(targetState.getBlock() instanceof ChainDriveBlock))
      return false;

    if (reader.getBlockEntity(toPos) instanceof ICopycatBlockEntity to) {
      if (!(reader.getBlockEntity(fromPos) instanceof ICopycatBlockEntity from))
        return false;
      return from.isCTEnabled() && to.isCTEnabled() && from.getMaterial().equals(to.getMaterial());
    }

    return true;
  }

  @Override
  public boolean canOcclude(BlockGetter level, BlockState state, BlockPos pos) {
    return false;
  }

  @Override
  public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos,
      @Nullable net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getSoundType();
  }

  @Override
  public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    AuxiliaryLightManager manager = level.getAuxLightManager(pos);
    return manager != null ? manager.getLightAt(pos) : super.getLightEmission(state, level, pos);
  }

  @Override
  public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
    return ICopycatBlock.getMaterial(level, pos).getExplosionResistance(level, pos, explosion);
  }

  @Override
  public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getDestroyProgress(player, level, pos);
  }

  @Override
  public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
    return ICopycatBlock.getMaterial(level, pos).canHarvestBlock(level, pos, player);
  }

  @Override
  public float getFriction(BlockState state, LevelReader level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getFriction(level, pos, entity);
  }

  @Override
  public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState state2,
      LivingEntity entity, int particles) {
    return ICopycatBlock.getMaterial(level, pos).addLandingEffects(level, pos, state2, entity, particles);
  }

  @Override
  public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).addRunningEffects(level, pos, entity);
  }

  @Override
  public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getEnchantPowerBonus(level, pos);
  }

  @Override
  public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).canEntityDestroy(level, pos, entity);
  }

  @Override
  public void fallOn(Level level, BlockState state, BlockPos pos, net.minecraft.world.entity.Entity entity, float distance) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    material.getBlock().fallOn(level, material, pos, entity, distance);
  }
}
