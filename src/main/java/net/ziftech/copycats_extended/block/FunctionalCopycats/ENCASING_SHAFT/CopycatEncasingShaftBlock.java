package net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_SHAFT;

import java.util.List;
import java.util.Optional;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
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

import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatBlock;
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
    return ItemRequirement.of(AllBlocks.SHAFT.getDefaultState(), be);
  }

  @Override
  public @Nullable ICopycatBlockEntity getCopycatBlockEntity(BlockGetter worldIn, BlockPos pos) {
    return ICopycatBlock.super.getCopycatBlockEntity(worldIn, pos);
  }

  @Override
  public boolean canToggleCT(BlockState state, BlockAndTintGetter level, BlockPos pos) {
    return ICopycatBlock.super.canToggleCT(state, level, pos);
  }

  @Override
  public boolean isCTEnabled(BlockState state, BlockAndTintGetter level, @Nullable BlockPos pos) {
    return ICopycatBlock.super.isCTEnabled(state, level, pos);
  }

  @Override
  public InteractionResult toggleCT(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
    return ICopycatBlock.super.toggleCT(state, level, pos, player, hitResult);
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
    return InteractionResult.PASS;
  }

  @Override
  public @Nullable BlockState getAcceptedBlockState(Level pLevel, BlockPos pPos, ItemStack item, Direction face) {
    return ICopycatBlock.super.getAcceptedBlockState(pLevel, pPos, item, face);
  }

  @Override
  public boolean isAcceptedRegardless(BlockState material) {
    return ICopycatBlock.super.isAcceptedRegardless(material);
  }

  @Override
  public BlockState prepareMaterial(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer, InteractionHand pHand, BlockHitResult pHit, BlockState material) {
    return ICopycatBlock.super.prepareMaterial(pLevel, pPos, pState, pPlayer, pHand, pHit, material);
  }

  @Override
  public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
      BlockHitResult hit) {
    return ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit);
  }

  @Override
  public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
    return ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hitResult);
  }

  @Override
  public BlockState transform(BlockState state, StructureTransform transform) {
    return state;
  }

  @Override
  public boolean isIgnoredConnectivitySide(BlockAndTintGetter reader, BlockState fromState, Direction face, BlockPos fromPos, @Nullable BlockPos toPos, @Nullable BlockState toState) {
    return ICopycatBlock.super.isIgnoredConnectivitySide(reader, fromState, face, fromPos, toPos, toState);
  }

  @Override
  public boolean canConnectTexturesToward(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos, BlockState fromState) {
    return ICopycatBlock.super.canConnectTexturesToward(reader, fromPos, toPos, fromState);
  }

  @Override
  public boolean checkConnection(BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos, BlockState fromState) {
    return ICopycatBlock.super.checkConnection(reader, fromPos, toPos, fromState);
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
    return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("copycats", "copycat_block")).getDefaultInstance();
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
    return FunctionalCopycatBlock.canOcclude(level, state, pos);
  }

  @Override
  public Optional<Boolean> shapeCanOccludeNeighbor(BlockGetter level, BlockPos pos, BlockState state, BlockPos neighborPos, Direction dir) {
    return ICopycatBlock.super.shapeCanOccludeNeighbor(level, pos, state, neighborPos, dir);
  }

  @Override
  public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos,
      @Nullable net.minecraft.world.entity.Entity entity) {
    return FunctionalCopycatBlock.getSoundType(state, level, pos, entity);
  }

  @Override
  public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    return FunctionalCopycatBlock.getLightEmission(level, pos, () -> super.getLightEmission(state, level, pos));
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
  public float getFriction(BlockState state, LevelReader level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return FunctionalCopycatBlock.getFriction(state, level, pos, entity);
  }

  @Override
  public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState state2,
      LivingEntity entity, int particles) {
    return FunctionalCopycatBlock.addLandingEffects(state, level, pos, state2, entity, particles);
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
  public void fallOn(Level level, BlockState state, BlockPos pos, net.minecraft.world.entity.Entity entity, float distance) {
    FunctionalCopycatBlock.fallOn(level, state, pos, entity, distance);
  }
}
