package net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.StateType;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.content.contraptions.StructureTransform;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatProperties;
import net.ziftech.copycats_extended.registry.ModBlockEntities;
import net.ziftech.copycats_extended.registry.ModItems;

import org.jetbrains.annotations.Nullable;

public class CopycatGearboxBlock extends GearboxBlock implements ICopycatBlock {
  public static final BooleanProperty TRUE_UV = FunctionalCopycatProperties.TRUE_UV;

  public CopycatGearboxBlock(Properties properties) {
    super(properties);
    registerDefaultState(defaultBlockState().setValue(TRUE_UV, false));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(TRUE_UV);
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
  public void withBlockEntityDo(BlockGetter world, BlockPos pos, Consumer<GearboxBlockEntity> action) {
    super.withBlockEntityDo(world, pos, action);
  }

  @Override
  public InteractionResult onBlockEntityUse(BlockGetter world, BlockPos pos, Function<GearboxBlockEntity, InteractionResult> action) {
    return super.onBlockEntityUse(world, pos, action);
  }

  @Override
  public ItemInteractionResult onBlockEntityUseItemOn(BlockGetter world, BlockPos pos, Function<GearboxBlockEntity, ItemInteractionResult> action) {
    return super.onBlockEntityUseItemOn(world, pos, action);
  }

  @Override
  public Optional<GearboxBlockEntity> getBlockEntityOptional(BlockGetter world, BlockPos pos) {
    return super.getBlockEntityOptional(world, pos);
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos p_153215_, BlockState p_153216_) {
    return super.newBlockEntity(p_153215_, p_153216_);
  }

  @Override
  public <S extends BlockEntity> BlockEntityTicker<S> getTicker(Level p_153212_, BlockState p_153213_, BlockEntityType<S> p_153214_) {
    return super.getTicker(p_153212_, p_153213_, p_153214_);
  }

  @Override
  public @Nullable <T extends BlockEntity> GameEventListener getListener(ServerLevel p_221121_, T p_221122_) {
    return super.getListener(p_221121_, p_221122_);
  }

  @Override
  public @Nullable GearboxBlockEntity getBlockEntity(BlockGetter worldIn, BlockPos pos) {
    return super.getBlockEntity(worldIn, pos);
  }

  @Override
  public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
      @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
    return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
  }

  @Override
  public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
    return InteractionUtils.sequential(
      () -> ICopycatBlock.super.onSneakWrenched(state, context),
      () -> super.onSneakWrenched(state, context)
    );
  }

  @Override
  public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
    return super.getRotatedBlockState(originalState, targetedFace);
  }

  @Override
  public InteractionResult onWrenched(BlockState state, UseOnContext context) {
    return InteractionUtils.sequential(
      () -> ICopycatBlock.super.onWrenched(state, context),
      () -> super.onWrenched(state, context)
    );
  }

  @Override
  public BlockState updateAfterWrenched(BlockState newState, UseOnContext context) {
    return super.updateAfterWrenched(newState, context);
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
  public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    return InteractionUtils.sequential(
      () -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit),
      () -> super.useWithoutItem(state, level, pos, player, hit)
    );
  }

  @Override
  public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
    return ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hitResult);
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
  public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    return List.of(new ItemStack(ModItems.COPYCAT_GEARBOX.get()));
  }

  @Override
  public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
      @Nullable Player player) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return super.getCloneItemStack(state, target, level, pos, player);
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
  public BlockState mirror(BlockState pState, Mirror pMirror) {
    return ICopycatBlock.super.mirror(pState, pMirror);
  }

  @Override
  public BlockState transform(BlockState state, StructureTransform transform) {
    return ICopycatBlock.super.transform(state, transform);
  }

  @Override
  public @Nullable ICopycatBlockEntity getCopycatBlockEntity(BlockGetter worldIn, BlockPos pos) {
    return ICopycatBlock.super.getCopycatBlockEntity(worldIn, pos);
  }

  @Override
  public boolean canToggleCT(BlockState state, BlockAndTintGetter level, BlockPos pos) {
    return false;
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
  public boolean isIgnoredConnectivitySide(@Nullable BlockAndTintGetter reader, @Nullable BlockState state,
      @Nullable Direction face, @Nullable BlockPos fromPos, @Nullable BlockPos toPos, @Nullable BlockState toState) {
    return true;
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
  public boolean canOcclude(BlockGetter level, BlockState state, BlockPos pos) {
    return ICopycatBlock.super.canOcclude(level, state, pos);
  }

  @Override
  public Optional<Boolean> shapeCanOccludeNeighbor(BlockGetter level, BlockPos pos, BlockState state, BlockPos neighborPos, Direction dir) {
    return ICopycatBlock.super.shapeCanOccludeNeighbor(level, pos, state, neighborPos, dir);
  }

  @Override
  public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos,
      @Nullable net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getSoundType();
  }

  @Override
  public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    AuxiliaryLightManager lightManager = level.getAuxLightManager(pos);
    if (lightManager != null)
      return lightManager.getLightAt(pos);
    return super.getLightEmission(state, level, pos);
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
  public float getFriction(BlockState state, LevelReader level, BlockPos pos,
      net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getFriction(level, pos, entity);
  }

  @Override
  public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState state2,
      LivingEntity entity, int numberOfParticles) {
    return ICopycatBlock.getMaterial(level, pos).addLandingEffects(level, pos, state2, entity, numberOfParticles);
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
  public void fallOn(Level level, BlockState state, BlockPos pos, net.minecraft.world.entity.Entity entity, float fallDistance) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    material.getBlock().fallOn(level, material, pos, entity, fallDistance);
  }

  @Override
  public StateType stateType() {
    return ICopycatBlock.super.stateType();
  }

  @Override
  public SpeedLevel getMinimumRequiredSpeedLevel() {
    return super.getMinimumRequiredSpeedLevel();
  }

  @Override
  public boolean hideStressImpact() {
    return super.hideStressImpact();
  }

  @Override
  public boolean showCapacityWithAnnotation() {
    return super.showCapacityWithAnnotation();
  }
}