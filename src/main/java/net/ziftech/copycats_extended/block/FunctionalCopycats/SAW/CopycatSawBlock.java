
package net.ziftech.copycats_extended.block.FunctionalCopycats.SAW;

import com.copycatsplus.copycats.foundation.copycat.CopycatExternalContext;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.utility.InteractionUtils;

import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;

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

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public class CopycatSawBlock extends SawBlock implements ICopycatBlock {

  private static final int PLACEMENT_HELPER_ID =
    PlacementHelpers.register(new PlacementHelper());

  public CopycatSawBlock(Properties properties) {
    super(properties);
  }

  @SuppressWarnings("unchecked")
  @Override
  public Class<SawBlockEntity> getBlockEntityClass() {
    return (Class<SawBlockEntity>) (Class<?>) CopycatSawBlockEntity.class;
  }

  @Override
  public BlockEntityType<? extends SawBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_SAW.get();
  }

  @Override
  public BlockState getAppearance(
    BlockState state,
    BlockAndTintGetter level,
    BlockPos pos,
    Direction side,
    @Nullable BlockState queryState,
    @Nullable BlockPos queryPos
  ) {
    return ICopycatBlock.getAppearance(
      this, state, level, pos, side, queryState, queryPos
    );
  }

  @Override
  public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
    return InteractionUtils.sequential(
      () -> ICopycatBlock.super.onSneakWrenched(state, context),
      () -> super.onSneakWrenched(state, context)
    );
  }

  @Override
  public InteractionResult onWrenched(BlockState state, UseOnContext context) {
    return InteractionUtils.sequential(
      () -> ICopycatBlock.super.onWrenched(state, context),
      () -> super.onWrenched(state, context)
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

  @Override
  public ItemInteractionResult useItemOn(
    ItemStack stack,
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    InteractionHand hand,
    BlockHitResult hit
  ) {
    return InteractionUtils.sequentialItem(
      () -> ICopycatBlock.super.useItemOn(
        stack, state, level, pos, player, hand, hit
      ),
      () -> useSawPlacement(
        stack, state, level, pos, player, hand, hit
      )
    );
  }

  private ItemInteractionResult useSawPlacement(
    ItemStack stack,
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    InteractionHand hand,
    BlockHitResult hit
  ) {
    IPlacementHelper helper = PlacementHelpers.get(PLACEMENT_HELPER_ID);

    if (!player.isShiftKeyDown() && player.mayBuild() && helper.matchesItem(stack)) {
      if (helper.getOffset(player, level, state, pos, hit)
        .placeInWorld(level, (BlockItem) stack.getItem(), player, hand, hit)
        .consumesAction()) {
        return ItemInteractionResult.SUCCESS;
      }
    }

    return super.useItemOn(stack, state, level, pos, player, hand, hit);
  }

  private static class PlacementHelper implements IPlacementHelper {

    @Override
    public Predicate<ItemStack> getItemPredicate() {
      return stack -> stack.is(ModItems.COPYCAT_SAW.get());
    }

    @Override
    public Predicate<BlockState> getStatePredicate() {
      return state -> state.is(ModBlocks.COPYCAT_SAW.get());
    }

    @Override
    public PlacementOffset getOffset(
      Player player,
      Level level,
      BlockState state,
      BlockPos pos,
      BlockHitResult hit
    ) {
      List<Direction> directions = IPlacementHelper.orderedByDistanceExceptAxis(
        pos,
        hit.getLocation(),
        state.getValue(FACING).getAxis(),
        direction -> level.getBlockState(pos.relative(direction)).canBeReplaced()
      );

      if (directions.isEmpty())
        return PlacementOffset.fail();

      return PlacementOffset.success(
        pos.relative(directions.get(0)),
        placed -> placed
          .setValue(FACING, state.getValue(FACING))
          .setValue(AXIS_ALONG_FIRST_COORDINATE,
            state.getValue(AXIS_ALONG_FIRST_COORDINATE))
          .setValue(FLIPPED, state.getValue(FLIPPED))
      );
    }
  }

  @Override
  public SoundType getSoundType(
    BlockState state,
    LevelReader level,
    BlockPos pos,
    @Nullable net.minecraft.world.entity.Entity entity
  ) {
    return ICopycatBlock.getMaterial(level, pos).getSoundType();
  }

  @Override
  public float getFriction(
    BlockState state,
    LevelReader level,
    BlockPos pos,
    net.minecraft.world.entity.Entity entity
  ) {
    return ICopycatBlock.getMaterial(level, pos).getFriction(level, pos, entity);
  }

  @Override
  public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    AuxiliaryLightManager manager = level.getAuxLightManager(pos);

    if (manager != null)
      return manager.getLightAt(pos);

    return super.getLightEmission(state, level, pos);
  }

  @Override
  public boolean canHarvestBlock(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    Player player
  ) {
    return ICopycatBlock.getMaterial(level, pos)
      .canHarvestBlock(level, pos, player);
  }

  @Override
  public float getExplosionResistance(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    Explosion explosion
  ) {
    return ICopycatBlock.getMaterial(level, pos)
      .getExplosionResistance(level, pos, explosion);
  }

  @Override
  public ItemStack getCloneItemStack(
    BlockState state,
    HitResult target,
    LevelReader level,
    BlockPos pos,
    @Nullable Player player
  ) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);

    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material)
      || player != null && player.isShiftKeyDown()) {
      return super.getCloneItemStack(level, pos, state);
    }

    return material.getCloneItemStack(target, level, pos, player);
  }

  @Override
  public boolean addLandingEffects(
    BlockState state,
    ServerLevel level,
    BlockPos pos,
    BlockState state2,
    LivingEntity entity,
    int numberOfParticles
  ) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);

    if (material.addLandingEffects(level, pos, state2, entity, numberOfParticles))
      return true;

    level.sendParticles(
      new BlockParticleOption(ParticleTypes.BLOCK, material).setPos(pos),
      entity.getX(), entity.getY(), entity.getZ(),
      numberOfParticles, 0, 0, 0, 0.15
    );

    return true;
  }

  @Override
  public boolean addRunningEffects(
    BlockState state,
    Level level,
    BlockPos pos,
    net.minecraft.world.entity.Entity entity
  ) {
    return ICopycatBlock.getMaterial(level, pos)
      .addRunningEffects(level, pos, entity);
  }

  @Override
  public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos)
      .getEnchantPowerBonus(level, pos);
  }

  @Override
  public boolean canEntityDestroy(
    BlockState state,
    BlockGetter level,
    BlockPos pos,
    net.minecraft.world.entity.Entity entity
  ) {
    return ICopycatBlock.getMaterial(level, pos)
      .canEntityDestroy(level, pos, entity);
  }

  @Override
  public void fallOn(
    @NotNull Level level,
    @NotNull BlockState state,
    @NotNull BlockPos pos,
    @NotNull net.minecraft.world.entity.Entity entity,
    float fallDistance
  ) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    material.getBlock().fallOn(level, material, pos, entity, fallDistance);
  }

  @Override
  public float getDestroyProgress(
    @NotNull BlockState state,
    @NotNull Player player,
    @NotNull BlockGetter level,
    @NotNull BlockPos pos
  ) {
    return ICopycatBlock.getMaterial(level, pos)
      .getDestroyProgress(player, level, pos);
  }

  @Override
  public void setPlacedBy(
    Level level,
    BlockPos pos,
    BlockState state,
    LivingEntity placer,
    ItemStack stack
  ) {
    super.setPlacedBy(level, pos, state, placer, stack);
    ICopycatBlock.super.setPlacedBy(level, pos, state, placer, stack);
  }

  @Override
  public void onRemove(
    BlockState state,
    Level level,
    BlockPos pos,
    BlockState newState,
    boolean moving
  ) {
    ICopycatBlock.super.onRemove(
      state, level, pos, newState, moving, super::onRemove
    );
  }

  @Override
  public BlockState playerWillDestroy(
    Level level,
    BlockPos pos,
    BlockState state,
    Player player
  ) {
    super.playerWillDestroy(level, pos, state, player);
    ICopycatBlock.super.playerWillDestroy(level, pos, state, player);
    return state;
  }

  @Override
  public boolean isIgnoredConnectivitySide(
    @Nullable BlockAndTintGetter reader,
    @Nullable BlockState state,
    @Nullable Direction face,
    @Nullable BlockPos fromPos,
    @Nullable BlockPos toPos,
    @Nullable BlockState toState
  ) {
    assert state != null;
    assert reader != null;

    if (CopycatExternalContext.isForBlockingLogic())
      return false;

    if (!isCTEnabled(state, reader, fromPos))
      return true;

    return ICopycatBlock.super.isIgnoredConnectivitySide(
      reader, state, face, fromPos, toPos, toState
    );
  }
}
