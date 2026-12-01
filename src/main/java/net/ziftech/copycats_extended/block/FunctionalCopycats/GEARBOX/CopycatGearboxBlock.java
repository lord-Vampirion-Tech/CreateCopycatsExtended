package net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX;

import com.copycatsplus.copycats.foundation.copycat.CopycatExternalContext;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.utility.InteractionUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

import org.jetbrains.annotations.Nullable;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;
import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX.CopycatGearboxBlockEntity;
import net.ziftech.copycats_extended.registry.ModBlockEntities;
import net.ziftech.copycats_extended.registry.ModItems;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;



public class CopycatGearboxBlock extends GearboxBlock implements ICopycatBlock {
  public CopycatGearboxBlock(Properties properties) { super(properties); }


  @SuppressWarnings("unchecked")
  @Override public Class<GearboxBlockEntity> getBlockEntityClass() {
    return (Class<GearboxBlockEntity>) (Class<?>) CopycatGearboxBlockEntity.class;
  }
  @Override public BlockEntityType<? extends GearboxBlockEntity> getBlockEntityType() { return ModBlockEntities.COPYCAT_GEARBOX.get(); }

  @Override public java.util.List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
    if (state.getValue(AXIS).isVertical()) return super.getDrops(state, builder);
    return java.util.List.of(new ItemStack(ModItems.COPYCAT_VERTICAL_GEARBOX.get()));
  }

  @Override public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, @Nullable Player player) {
    if (!state.getValue(AXIS).isVertical())
      return new ItemStack(ModItems.COPYCAT_VERTICAL_GEARBOX.get());
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return super.getCloneItemStack(state, target, level, pos, player);
    return material.getCloneItemStack(target, level, pos, player);
  }

  @Override
  public BlockState mirror(BlockState state, Mirror mirror) {
    return super.mirror(state, mirror);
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
      () -> super.useItemOn(stack, state, level, pos, player, hand, hit)
    );
  }

  @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    return InteractionUtils.sequential(() -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit),
      () -> super.useWithoutItem(state, level, pos, player, hit));
  }

  @Override public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getSoundType();
  }

  @Override public float getFriction(BlockState state, LevelReader level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getFriction(level, pos, entity);
  }

  @Override public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    AuxiliaryLightManager manager = level.getAuxLightManager(pos);
    return manager != null ? manager.getLightAt(pos) : super.getLightEmission(state, level, pos);
  }

  @Override public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
    return ICopycatBlock.getMaterial(level, pos).canHarvestBlock(level, pos, player);
  }

  @Override public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
    return ICopycatBlock.getMaterial(level, pos).getExplosionResistance(level, pos, explosion);
  }

  @Override public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState state2,
      LivingEntity entity, int numberOfParticles) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (material.addLandingEffects(level, pos, state2, entity, numberOfParticles))
      return true;
    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, material).setPos(pos),
      entity.getX(), entity.getY(), entity.getZ(), numberOfParticles, 0, 0, 0, 0.15);
    return true;
  }

  @Override public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).addRunningEffects(level, pos, entity);
  }

  @Override public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getEnchantPowerBonus(level, pos);
  }

  @Override public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).canEntityDestroy(level, pos, entity);
  }

  @Override public void fallOn(Level level, BlockState state, BlockPos pos, net.minecraft.world.entity.Entity entity, float fallDistance) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    material.getBlock().fallOn(level, material, pos, entity, fallDistance);
  }

  @Override public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getDestroyProgress(player, level, pos);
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

  @Override public boolean isIgnoredConnectivitySide(@Nullable BlockAndTintGetter reader, @Nullable BlockState state,
      @Nullable Direction face, @Nullable BlockPos fromPos, @Nullable BlockPos toPos, @Nullable BlockState toState) {
    if (CopycatExternalContext.isForBlockingLogic())
      return false;
    if (!isCTEnabled(state, reader, fromPos))
      return true;
    return ICopycatBlock.super.isIgnoredConnectivitySide(reader, state, face, fromPos, toPos, toState);
  }
}
