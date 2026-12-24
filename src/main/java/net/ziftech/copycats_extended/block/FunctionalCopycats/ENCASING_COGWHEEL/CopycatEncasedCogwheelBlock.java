package net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_COGWHEEL;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.api.contraption.transformable.TransformableBlock;
import com.simibubi.create.content.decoration.encasing.EncasedBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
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
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatBlock;
import net.ziftech.copycats_extended.registry.ModBlockEntities;

import org.jetbrains.annotations.Nullable;

public class CopycatEncasedCogwheelBlock extends CogWheelBlock
    implements IBE<SimpleKineticBlockEntity>, ICopycatBlock, EncasedBlock, TransformableBlock {

  public static final BooleanProperty TOP_SHAFT = BooleanProperty.create("top_shaft");
  public static final BooleanProperty BOTTOM_SHAFT = BooleanProperty.create("bottom_shaft");
  private final boolean large;

  public CopycatEncasedCogwheelBlock(boolean large, Properties properties) {
    super(large, properties);
    this.large = large;
    registerDefaultState(defaultBlockState().setValue(TOP_SHAFT, false).setValue(BOTTOM_SHAFT, false));
  }

  public boolean isLargeCog() { return large; }
  public boolean isSmallCog() { return !large; }

  @Override
  protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder.add(TOP_SHAFT, BOTTOM_SHAFT));
  }

  @SuppressWarnings("unchecked")
  @Override public Class<SimpleKineticBlockEntity> getBlockEntityClass() {
    return (Class<SimpleKineticBlockEntity>) (Class<?>) CopycatEncasedCogwheelBlockEntity.class;
  }

  @Override public net.minecraft.world.level.block.entity.BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
    return large ? ModBlockEntities.COPYCAT_ENCASED_LARGE_COGWHEEL.get()
      : ModBlockEntities.COPYCAT_ENCASED_COGWHEEL.get();
  }

  @Override public Block getCasing() { return this; }

  @Override
  public void handleEncasing(BlockState state, Level level, BlockPos pos, ItemStack heldItem,
      Player player, InteractionHand hand, BlockHitResult ray) {
    BlockState encased = defaultBlockState().setValue(AXIS, state.getValue(AXIS));
    for (Direction direction : Iterate.directionsInAxis(state.getValue(AXIS))) {
      BlockPos adjacentPos = pos.relative(direction);
      BlockState adjacent = level.getBlockState(adjacentPos);
      if (!(adjacent.getBlock() instanceof com.simibubi.create.content.kinetics.base.IRotate rotate))
        continue;
      if (!rotate.hasShaftTowards(level, adjacentPos, adjacent, direction.getOpposite()))
        continue;
      encased = encased.setValue(direction.getAxisDirection() == AxisDirection.POSITIVE ? TOP_SHAFT : BOTTOM_SHAFT, true);
    }
    KineticBlockEntity.switchToBlockState(level, pos, encased);
  }

  @Override
  public boolean skipRendering(BlockState state, BlockState adjacent, Direction direction) {
    return state.getBlock() == adjacent.getBlock() && state.getValue(AXIS) == adjacent.getValue(AXIS);
  }

  @Override
  protected boolean areStatesKineticallyEquivalent(BlockState oldState, BlockState newState) {
    if (newState.getBlock() instanceof CopycatEncasedCogwheelBlock
        && oldState.getBlock() instanceof CopycatEncasedCogwheelBlock) {
      if (newState.getValue(TOP_SHAFT) != oldState.getValue(TOP_SHAFT))
        return false;
      if (newState.getValue(BOTTOM_SHAFT) != oldState.getValue(BOTTOM_SHAFT))
        return false;
    }
    return super.areStatesKineticallyEquivalent(oldState, newState);
  }

  @Override
  public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
    return face.getAxis() == state.getValue(AXIS)
      && state.getValue(face.getAxisDirection() == AxisDirection.POSITIVE ? TOP_SHAFT : BOTTOM_SHAFT);
  }

  @Override
  public InteractionResult onWrenched(BlockState state, UseOnContext context) {
    if (context.getClickedFace().getAxis() != state.getValue(AXIS))
      return super.onWrenched(state, context);
    if (context.getLevel().isClientSide)
      return InteractionResult.SUCCESS;
    BlockState next = state.cycle(context.getClickedFace().getAxisDirection() == AxisDirection.POSITIVE ? TOP_SHAFT : BOTTOM_SHAFT);
    KineticBlockEntity.switchToBlockState(context.getLevel(), context.getClickedPos(), next);
    IWrenchable.playRotateSound(context.getLevel(), context.getClickedPos());
    return InteractionResult.SUCCESS;
  }

  @Override
  public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
    if (context.getLevel().isClientSide)
      return InteractionResult.SUCCESS;
    if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof ICopycatBlockEntity copycat
        && copycat.hasCustomMaterial())
      return ICopycatBlock.super.onWrenched(state, context);
    context.getLevel().levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, context.getClickedPos(), Block.getId(state));
    BlockState cog = (large ? AllBlocks.LARGE_COGWHEEL : AllBlocks.COGWHEEL).getDefaultState().setValue(AXIS, state.getValue(AXIS));
    KineticBlockEntity.switchToBlockState(context.getLevel(), context.getClickedPos(), cog);
    return InteractionResult.SUCCESS;
  }

  @Override public BlockState getRotatedBlockState(BlockState state, Direction targetedFace) {
    state = swapShaftsForRotation(state, Rotation.CLOCKWISE_90, targetedFace.getAxis());
    return state.setValue(AXIS, net.createmod.catnip.math.VoxelShaper.axisAsFace(state.getValue(AXIS))
      .getClockWise(targetedFace.getAxis()).getAxis());
  }

  private BlockState swapShafts(BlockState state) {
    boolean top = state.getValue(TOP_SHAFT);
    return state.setValue(TOP_SHAFT, state.getValue(BOTTOM_SHAFT)).setValue(BOTTOM_SHAFT, top);
  }

  private BlockState swapShaftsForRotation(BlockState state, Rotation rotation, Direction.Axis rotationAxis) {
    if (rotation == Rotation.NONE || state.getValue(AXIS) == rotationAxis) return state;
    if (rotation == Rotation.CLOCKWISE_180) return swapShafts(state);
    boolean clockwise = rotation == Rotation.CLOCKWISE_90;
    Direction.Axis axis = state.getValue(AXIS);
    if (rotationAxis == Direction.Axis.X && (axis == Direction.Axis.Z && !clockwise || axis == Direction.Axis.Y && clockwise)
      || rotationAxis == Direction.Axis.Y && (axis == Direction.Axis.X && !clockwise || axis == Direction.Axis.Z && clockwise)
      || rotationAxis == Direction.Axis.Z && (axis == Direction.Axis.Y && !clockwise || axis == Direction.Axis.X && clockwise))
      return swapShafts(state);
    return state;
  }

  @Override public BlockState mirror(BlockState state, Mirror mirror) {
    Direction.Axis axis = state.getValue(AXIS);
    if (axis == Direction.Axis.X && mirror == Mirror.FRONT_BACK || axis == Direction.Axis.Z && mirror == Mirror.LEFT_RIGHT)
      return swapShafts(state);
    return state;
  }

  @Override public BlockState rotate(BlockState state, Rotation rotation) {
    return super.rotate(swapShaftsForRotation(state, rotation, Direction.Axis.Y), rotation);
  }

  @Override public BlockState transform(BlockState state, StructureTransform transform) {
    if (transform.mirror != null) state = mirror(state, transform.mirror);
    if (transform.rotationAxis == Direction.Axis.Y) return rotate(state, transform.rotation);
    state = swapShaftsForRotation(state, transform.rotation, transform.rotationAxis);
    return state.setValue(AXIS, transform.rotateAxis(state.getValue(AXIS)));
  }

  @Override public ItemRequirement getRequiredItems(BlockState state, net.minecraft.world.level.block.entity.BlockEntity be) {
    return ItemRequirement.of(large ? AllBlocks.LARGE_COGWHEEL.getDefaultState() : AllBlocks.COGWHEEL.getDefaultState(), be);
  }

  @Override public ItemRequirement getRequiredItems(BlockState state) {
    return ItemRequirement.of(large ? AllBlocks.LARGE_COGWHEEL.getDefaultState() : AllBlocks.COGWHEEL.getDefaultState());
  }

  @Override public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    return List.of((large ? AllBlocks.LARGE_COGWHEEL : AllBlocks.COGWHEEL).asStack());
  }

  @Override public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, @Nullable Player player) {
    if (target instanceof BlockHitResult hit && hit.getDirection().getAxis() != getRotationAxis(state))
      return (large ? AllBlocks.LARGE_COGWHEEL : AllBlocks.COGWHEEL).asStack();
    return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("copycats", "copycat_block")).getDefaultInstance();
  }

  @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    return ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit);
  }

  @Override public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
      Player player, InteractionHand hand, BlockHitResult hit) {
    return ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hit);
  }

  @Override public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
      @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
    return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
  }

  @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    ICopycatBlock.super.setPlacedBy(level, pos, state, placer, stack);
  }

  @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving, OnRemoveHandler handler) {
    ICopycatBlock.super.onRemove(state, level, pos, newState, moving, handler);
  }

  @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
    ICopycatBlock.super.onRemove(state, level, pos, newState, moving, super::onRemove);
  }

  @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    super.playerWillDestroy(level, pos, state, player);
    ICopycatBlock.super.playerWillDestroy(level, pos, state, player);
    return state;
  }

  @Override public boolean canOcclude(BlockGetter level, BlockState state, BlockPos pos) {
    return FunctionalCopycatBlock.canOcclude(level, state, pos);
  }

  @Override public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable net.minecraft.world.entity.Entity entity) {
    return FunctionalCopycatBlock.getSoundType(state, level, pos, entity);
  }

  @Override public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    return FunctionalCopycatBlock.getLightEmission(level, pos, () -> super.getLightEmission(state, level, pos));
  }

  @Override public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
    return FunctionalCopycatBlock.getExplosionResistance(state, level, pos, explosion);
  }

  @Override public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    return FunctionalCopycatBlock.getDestroyProgress(state, player, level, pos);
  }

  @Override public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
    return FunctionalCopycatBlock.canHarvestBlock(state, level, pos, player);
  }

  @Override public float getFriction(BlockState state, LevelReader level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return FunctionalCopycatBlock.getFriction(state, level, pos, entity);
  }

  @Override public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState state2, LivingEntity entity, int particles) {
    return FunctionalCopycatBlock.addLandingEffects(state, level, pos, state2, entity, particles);
  }

  @Override public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return FunctionalCopycatBlock.addRunningEffects(state, level, pos, entity);
  }

  @Override public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
    return FunctionalCopycatBlock.getEnchantPowerBonus(state, level, pos);
  }

  @Override public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return FunctionalCopycatBlock.canEntityDestroy(state, level, pos, entity);
  }

  @Override public void fallOn(Level level, BlockState state, BlockPos pos, net.minecraft.world.entity.Entity entity, float distance) {
    FunctionalCopycatBlock.fallOn(level, state, pos, entity, distance);
  }
}
