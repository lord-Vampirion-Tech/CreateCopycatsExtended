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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

import org.jetbrains.annotations.NotNull;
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
  public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getSoundType();
  }

  @Override
  public float getFriction(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getFriction(level, pos, entity);
  }

  @Override
  public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    AuxiliaryLightManager lightManager = level.getAuxLightManager(pos);
    if (lightManager != null)
      return lightManager.getLightAt(pos);
    return super.getLightEmission(state, level, pos);
  }

  @Override
  public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
    return ICopycatBlock.getMaterial(level, pos).canHarvestBlock(level, pos, player);
  }

  @Override
  public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos,
      net.minecraft.world.level.Explosion explosion) {
    return ICopycatBlock.getMaterial(level, pos).getExplosionResistance(level, pos, explosion);
  }

  @Override
  public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
      Player player) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return getCloneItemStack(level, pos, state);
    return material.getCloneItemStack(target, level, pos, player);
  }

  @Override
  public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState landingState,
      LivingEntity entity, int particleCount) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (material.addLandingEffects(level, pos, landingState, entity, particleCount))
      return true;
    level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(
      net.minecraft.core.particles.ParticleTypes.BLOCK, material).setPos(pos),
      entity.getX(), entity.getY(), entity.getZ(), particleCount, 0, 0, 0, 0.15);
    return true;
  }

  @Override
  public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).addRunningEffects(level, pos, entity);
  }

  @Override
  public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
    return (int) ICopycatBlock.getMaterial(level, pos).getEnchantPowerBonus(level, pos);
  }

  @Override
  public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).canEntityDestroy(level, pos, entity);
  }

  @Override
  public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    material.getBlock().fallOn(level, material, pos, entity, fallDistance);
  }

  @Override
  public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getDestroyProgress(player, level, pos);
  }

  @SuppressWarnings("unchecked")
  @Override
  public Class<ChainConveyorBlockEntity> getBlockEntityClass() {
    return (Class<ChainConveyorBlockEntity>) (Class<?>) CopycatChainConveyorBlockEntity.class;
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
  public @NotNull BlockState rotate(@NotNull BlockState pState, Rotation pRot) {
    return ICopycatBlock.super.rotate(pState, pRot);
  }

  @Override
  public BlockState mirror(BlockState pState, Mirror pMirror) {
    return ICopycatBlock.super.mirror(pState, pMirror);
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
    ICopycatBlock.super.onRemove(state, level, pos, newState, isMoving,
      (oldState, world, blockPos, replacement, moving) -> super.onRemove(oldState, world, blockPos, replacement, moving));
  }
}
