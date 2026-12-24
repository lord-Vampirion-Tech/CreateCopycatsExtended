package net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatProperties;
import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatBlock;
import net.ziftech.copycats_extended.registry.ModBlockEntities;
import net.ziftech.copycats_extended.registry.ModItems;

import org.jetbrains.annotations.Nullable;

public class CopycatGearboxBlock extends GearboxBlock implements ICopycatBlock {

  public CopycatGearboxBlock(Properties properties) {
    super(properties);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
  }

  @SuppressWarnings("unchecked")
  @Override
  public Class<GearboxBlockEntity> getBlockEntityClass() {
    return (Class<GearboxBlockEntity>) (Class<?>) CopycatGearboxBlockEntity.class;
  }

  @Override
  public net.minecraft.world.level.block.entity.BlockEntityType<? extends GearboxBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_GEARBOX.get();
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
  public InteractionResult onWrenched(BlockState state, UseOnContext context) {
    return FunctionalCopycatProperties.onWrenched(
      () -> super.onWrenched(state, context)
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
      InteractionHand hand, BlockHitResult hitResult) {
    return ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hitResult);
  }

  @Override
  public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    ICopycatBlock.super.setPlacedBy(level, pos, state, placer, stack);
  }

  @Override
  public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving,
      OnRemoveHandler handler) {
    ICopycatBlock.super.onRemove(state, world, pos, newState, isMoving, handler);
  }

  @Override
  public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    ItemStack item = state.getValue(AXIS).isVertical()
      ? new ItemStack(ModItems.COPYCAT_GEARBOX.get())
      : new ItemStack(ModItems.VERTICAL_COPYCAT_GEARBOX.get());
    return List.of(item);
  }

  @Override
  public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
      @Nullable Player player) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown()) {
      return state.getValue(AXIS).isVertical()
        ? new ItemStack(ModItems.COPYCAT_GEARBOX.get())
        : new ItemStack(ModItems.VERTICAL_COPYCAT_GEARBOX.get());
    }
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
  public BlockState mirror(BlockState state, Mirror mirror) {
    return ICopycatBlock.super.mirror(state, mirror);
  }





  @Override
  public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    AuxiliaryLightManager lightManager = level.getAuxLightManager(pos);
    if (lightManager != null)
      return lightManager.getLightAt(pos);
    return super.getLightEmission(state, level, pos);
  }










  @Override
  public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
      @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
    return FunctionalCopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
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

  @Override
  public boolean canOcclude(BlockGetter level, BlockState state, BlockPos pos) {
    return FunctionalCopycatBlock.canOcclude(level, state, pos);
  }

  @Override
  public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos,
      @Nullable net.minecraft.world.entity.Entity entity) {
    return FunctionalCopycatBlock.getSoundType(state, level, pos, entity);
  }

  @Override
  public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
    return FunctionalCopycatBlock.getExplosionResistance(state, level, pos, explosion);
  }

  @Override
  public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    return FunctionalCopycatBlock.getDestroyProgress(state, player, level, pos);
  }

  @Override
  public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
    return FunctionalCopycatBlock.canHarvestBlock(state, level, pos, player);
  }

  @Override
  public float getFriction(BlockState state, LevelReader level, BlockPos pos,
      net.minecraft.world.entity.Entity entity) {
    return FunctionalCopycatBlock.getFriction(state, level, pos, entity);
  }

  @Override
  public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState state2,
      LivingEntity entity, int numberOfParticles) {
    return FunctionalCopycatBlock.addLandingEffects(state, level, pos, state2, entity, numberOfParticles);
  }

  @Override
  public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return FunctionalCopycatBlock.addRunningEffects(state, level, pos, entity);
  }

  @Override
  public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
    return FunctionalCopycatBlock.getEnchantPowerBonus(state, level, pos);
  }

  @Override
  public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return FunctionalCopycatBlock.canEntityDestroy(state, level, pos, entity);
  }

  @Override
  public void fallOn(Level level, BlockState state, BlockPos pos, net.minecraft.world.entity.Entity entity, float fallDistance) {
    FunctionalCopycatBlock.fallOn(level, state, pos, entity, fallDistance);
  }

}