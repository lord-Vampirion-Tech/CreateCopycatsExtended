package net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_COGWHEEL;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.ziftech.copycats_extended.registry.ModBlockEntities;
import net.ziftech.copycats_extended.registry.ModBlocks;

import org.jetbrains.annotations.Nullable;

public class CopycatEncasedCogwheelBlock extends EncasedCogwheelBlock
    implements IBE<SimpleKineticBlockEntity>, ICopycatBlock {

  public CopycatEncasedCogwheelBlock(boolean large, Properties properties) {
    super(properties, large, () -> (large
      ? ModBlocks.COPYCAT_ENCASED_LARGE_COGWHEEL
      : ModBlocks.COPYCAT_ENCASED_COGWHEEL).get());
  }

  @SuppressWarnings("unchecked")
  @Override
  public Class<SimpleKineticBlockEntity> getBlockEntityClass() {
    return (Class<SimpleKineticBlockEntity>) (Class<?>) CopycatEncasedCogwheelBlockEntity.class;
  }

  @Override
  public net.minecraft.world.level.block.entity.BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
    return isLargeCog() ? ModBlockEntities.COPYCAT_ENCASED_LARGE_COGWHEEL.get()
      : ModBlockEntities.COPYCAT_ENCASED_COGWHEEL.get();
  }

  @Override
  public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
    if (context.getLevel().isClientSide)
      return InteractionResult.SUCCESS;

    if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof ICopycatBlockEntity copycat
        && copycat.hasCustomMaterial())
      return ICopycatBlock.super.onWrenched(state, context);

    return super.onSneakWrenched(state, context);
  }

  @Override
  public ItemRequirement getRequiredItems(BlockState state, net.minecraft.world.level.block.entity.BlockEntity be) {
    return super.getRequiredItems(state, be);
  }

  @Override
  public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    return List.of((isLargeCog() ? AllBlocks.LARGE_COGWHEEL : AllBlocks.COGWHEEL).asStack());
  }

  @Override
  public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
      @Nullable Player player) {
    if (target instanceof BlockHitResult hit && hit.getDirection().getAxis() != getRotationAxis(state))
      return (isLargeCog() ? AllBlocks.LARGE_COGWHEEL : AllBlocks.COGWHEEL).asStack();

    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("copycats", "copycat_block")).getDefaultInstance();
    return material.getCloneItemStack(target, level, pos, player);
  }

  @Override
  public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    return InteractionUtils.sequential(
      () -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit),
      () -> super.useWithoutItem(state, level, pos, player, hit)
    );
  }

  @Override
  public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
      Player player, InteractionHand hand, BlockHitResult hit) {
    return InteractionUtils.sequentialItem(
      () -> ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hit),
      () -> super.useItemOn(stack, state, level, pos, player, hand, hit)
    );
  }

  @Override
  public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, net.minecraft.core.Direction side,
      @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
    return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
  }

  @Override
  public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    ICopycatBlock.super.setPlacedBy(level, pos, state, placer, stack);
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving, OnRemoveHandler handler) {
    ICopycatBlock.super.onRemove(state, level, pos, newState, moving, handler);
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
  public boolean canOcclude(BlockGetter level, BlockState state, BlockPos pos) {
    return false;
  }

  @Override
  public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getSoundType();
  }

  @Override
  public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    return level.getAuxLightManager(pos) != null ? level.getAuxLightManager(pos).getLightAt(pos) : super.getLightEmission(state, level, pos);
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
  public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState state2, LivingEntity entity, int particles) {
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
    ICopycatBlock.getMaterial(level, pos).getBlock().fallOn(level, ICopycatBlock.getMaterial(level, pos), pos, entity, distance);
  }
}
