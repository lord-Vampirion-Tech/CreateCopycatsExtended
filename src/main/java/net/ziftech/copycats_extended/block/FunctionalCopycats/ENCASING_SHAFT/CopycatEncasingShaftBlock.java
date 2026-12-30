package net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_SHAFT;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.decoration.encasing.EncasedBlock;
import com.simibubi.create.content.kinetics.base.AbstractEncasedShaftBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.ziftech.copycats_extended.registry.ModBlockEntities;

import org.jetbrains.annotations.Nullable;

public class CopycatEncasingShaftBlock extends AbstractEncasedShaftBlock
    implements IBE<KineticBlockEntity>, ICopycatBlock, EncasedBlock {

  public CopycatEncasingShaftBlock(Properties properties) {
    super(properties);
  }

  @SuppressWarnings("unchecked")
  @Override
  public Class<KineticBlockEntity> getBlockEntityClass() {
    return (Class<KineticBlockEntity>) (Class<?>) CopycatEncasingShaftBlockEntity.class;
  }

  @Override
  public net.minecraft.world.level.block.entity.BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_ENCASING_SHAFT.get();
  }

  @Override
  public Block getCasing() {
    return this;
  }

  @Override
  public void handleEncasing(BlockState state, Level level, BlockPos pos, ItemStack heldItem,
      Player player, InteractionHand hand, BlockHitResult ray) {
    // The block is created by the Copycat Block item interaction event.
  }

  public ItemRequirement getRequiredItems(BlockState state, net.minecraft.world.level.block.entity.BlockEntity be) {
    return ItemRequirement.of(AllBlocks.SHAFT.get().defaultBlockState(), be);
  }

  @Override
  public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
    if (context.getLevel().isClientSide)
      return InteractionResult.SUCCESS;

    if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof ICopycatBlockEntity copycat
        && copycat.hasCustomMaterial())
      return ICopycatBlock.super.onWrenched(state, context);

    KineticBlockEntity.switchToBlockState(context.getLevel(), context.getClickedPos(),
        AllBlocks.SHAFT.getDefaultState().setValue(AXIS, state.getValue(AXIS)));
    return InteractionResult.SUCCESS;
  }

  @Override
  public InteractionResult onWrenched(BlockState state, UseOnContext context) {
    return super.onWrenched(state, context);
  }

  @Override
  public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
      BlockHitResult hit) {
return InteractionUtils.sequential(
      () -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit),
      () -> super.useWithoutItem(state, level, pos, player, hit)
    );
  }

  @Override
  public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
return InteractionUtils.sequentialItem(
      () -> ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hit),
      () -> super.useItemOn(stack, state, level, pos, player, hand, hit)
    );
  }

  @Override
  public BlockState transform(BlockState state, StructureTransform transform) {
    return state;
  }

  @Override
  public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
      @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
    return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
  }

  @Override
  public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    return List.of(AllBlocks.SHAFT.asStack());
  }

  @Override
  public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
      @Nullable Player player) {
    if (target instanceof BlockHitResult hit && hit.getDirection().getAxis() == getRotationAxis(state))
      return AllBlocks.SHAFT.asStack();

    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("copycats", "copycat_block")).getDefaultInstance();
    return material.getCloneItemStack(target, level, pos, player);
  }

  @Override
  public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    ICopycatBlock.super.setPlacedBy(level, pos, state, placer, stack);
  }

  @Override
  public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving, OnRemoveHandler handler) {
    ICopycatBlock.super.onRemove(state, world, pos, newState, isMoving, handler);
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
  public BlockState mirror(BlockState pState, Mirror pMirror) {
    return ICopycatBlock.super.mirror(pState, pMirror);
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
    ICopycatBlock.getMaterial(level, pos).getBlock().fallOn(level, ICopycatBlock.getMaterial(level, pos), pos, entity, distance);
  }
}
