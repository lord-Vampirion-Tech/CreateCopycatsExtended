package net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.CopycatExternalContext;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.api.contraption.transformable.TransformableBlock;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

import net.ziftech.copycats_extended.block.FunctionalCopycats.FunctionalCopycatProperties;
import net.ziftech.copycats_extended.registry.ModBlockEntities;
import net.ziftech.copycats_extended.registry.ModItems;

import org.jetbrains.annotations.Nullable;

public class CopycatChainDriveBlock extends RotatedPillarKineticBlock
    implements IBE<KineticBlockEntity>, ICopycatBlock, TransformableBlock {
  public static final net.minecraft.world.level.block.state.properties.Property<ChainDriveBlock.Part> PART = ChainDriveBlock.PART;
  public static final net.minecraft.world.level.block.state.properties.BooleanProperty CONNECTED_ALONG_FIRST_COORDINATE =
      ChainDriveBlock.CONNECTED_ALONG_FIRST_COORDINATE;
  public static final net.minecraft.world.level.block.state.properties.BooleanProperty TRUE_UV =
      FunctionalCopycatProperties.TRUE_UV;

  public CopycatChainDriveBlock(Properties properties) {
    super(properties);
    registerDefaultState(defaultBlockState()
        .setValue(PART, ChainDriveBlock.Part.NONE)
        .setValue(TRUE_UV, false));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
    super.createBlockStateDefinition(builder.add(PART, CONNECTED_ALONG_FIRST_COORDINATE, TRUE_UV));
  }

  @SuppressWarnings("unchecked")
  @Override
  public Class<KineticBlockEntity> getBlockEntityClass() {
    return (Class<KineticBlockEntity>) (Class<?>) CopycatChainDriveEntity.class;
  }

  @Override
  public net.minecraft.world.level.block.entity.BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_CHAIN_DRIVE.get();
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    Axis placedAxis = context.getNearestLookingDirection().getAxis();
    Axis axis = context.getPlayer() != null && context.getPlayer().isShiftKeyDown()
        ? placedAxis : getPreferredAxis(context);
    if (axis == null)
      axis = placedAxis;

    BlockState state = defaultBlockState().setValue(AXIS, axis);
    for (Direction facing : Iterate.directions) {
      if (facing.getAxis() == axis)
        continue;
      BlockPos pos = context.getClickedPos();
      BlockPos offset = pos.relative(facing);
      state = updateShape(state, facing, context.getLevel().getBlockState(offset),
          context.getLevel(), pos, offset);
    }
    return state;
  }

  @Override
  public BlockState updateShape(BlockState state, Direction face, BlockState neighbour,
      LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
    ChainDriveBlock.Part part = state.getValue(PART);
    Axis axis = state.getValue(AXIS);
    boolean alongFirst = state.getValue(CONNECTED_ALONG_FIRST_COORDINATE);
    Axis connectionAxis = alongFirst
        ? (axis == Axis.X ? Axis.Y : Axis.X)
        : (axis == Axis.Z ? Axis.Y : Axis.Z);
    Axis faceAxis = face.getAxis();
    boolean facingAlongFirst = axis == Axis.X ? faceAxis.isVertical() : faceAxis == Axis.X;
    boolean positive = face.getAxisDirection() == AxisDirection.POSITIVE;

    if (axis == faceAxis)
      return state;

    if (!(neighbour.getBlock() instanceof CopycatChainDriveBlock)
        && !(neighbour.getBlock() instanceof ChainDriveBlock)) {
      if (facingAlongFirst != alongFirst || part == ChainDriveBlock.Part.NONE)
        return state;
      if (part == ChainDriveBlock.Part.MIDDLE)
        return state.setValue(PART, positive ? ChainDriveBlock.Part.END : ChainDriveBlock.Part.START);
      if ((part == ChainDriveBlock.Part.START) == positive)
        return state.setValue(PART, ChainDriveBlock.Part.NONE);
      return state;
    }

    ChainDriveBlock.Part otherPart = neighbour.getValue(PART);
    Axis otherAxis = neighbour.getValue(AXIS);
    boolean otherAlongFirst = neighbour.getValue(CONNECTED_ALONG_FIRST_COORDINATE);
    Axis otherConnectionAxis = otherAlongFirst
        ? (otherAxis == Axis.X ? Axis.Y : Axis.X)
        : (otherAxis == Axis.Z ? Axis.Y : Axis.Z);

    if (otherAxis == faceAxis)
      return state;
    if (otherPart != ChainDriveBlock.Part.NONE && otherConnectionAxis != faceAxis)
      return state;

    if (part == ChainDriveBlock.Part.NONE) {
      part = positive ? ChainDriveBlock.Part.START : ChainDriveBlock.Part.END;
      alongFirst = axis == Axis.X ? faceAxis.isVertical() : faceAxis == Axis.X;
    } else if (connectionAxis != faceAxis) {
      return state;
    }

    if ((part == ChainDriveBlock.Part.START) != positive)
      part = ChainDriveBlock.Part.MIDDLE;

    return state.setValue(PART, part).setValue(CONNECTED_ALONG_FIRST_COORDINATE, alongFirst);
  }

  @Override
  public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
    return face.getAxis() == state.getValue(AXIS);
  }

  @Override
  public Axis getRotationAxis(BlockState state) {
    return state.getValue(AXIS);
  }

  @Override
  public boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side) {
    return false;
  }

  @Override
  public PushReaction getPistonPushReaction(BlockState state) {
    return PushReaction.NORMAL;
  }

  @Override
  public BlockState getRotatedBlockState(BlockState state, Direction targetedFace) {
    if (state.getValue(PART) == ChainDriveBlock.Part.NONE)
      return super.getRotatedBlockState(state, targetedFace);
    Axis connectionAxis = getConnectionAxis(state);
    return super.getRotatedBlockState(state, Direction.fromAxisAndDirection(connectionAxis, AxisDirection.POSITIVE));
  }

  @Override
  public BlockState updateAfterWrenched(BlockState newState, UseOnContext context) {
    Axis axis = newState.getValue(AXIS);
    newState = defaultBlockState().setValue(AXIS, axis).setValue(TRUE_UV, newState.getValue(TRUE_UV));
    if (newState.hasProperty(BlockStateProperties.POWERED))
      newState = newState.setValue(BlockStateProperties.POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    for (Direction facing : Iterate.directions) {
      if (facing.getAxis() == axis)
        continue;
      BlockPos pos = context.getClickedPos();
      BlockPos offset = pos.relative(facing);
      newState = updateShape(newState, facing, context.getLevel().getBlockState(offset), context.getLevel(), pos, offset);
    }
    return newState;
  }

  @Override
  public BlockState rotate(BlockState state, Rotation rotation) {
    return rotate(state, rotation, Axis.Y);
  }

  protected BlockState rotate(BlockState state, Rotation rotation, Axis rotationAxis) {
    Axis connectionAxis = getConnectionAxis(state);
    Direction direction = Direction.fromAxisAndDirection(connectionAxis, AxisDirection.POSITIVE);
    Direction normal = Direction.fromAxisAndDirection(state.getValue(AXIS), AxisDirection.POSITIVE);
    for (int i = 0; i < rotation.ordinal(); i++) {
      direction = direction.getClockWise(rotationAxis);
      normal = normal.getClockWise(rotationAxis);
    }
    if (direction.getAxisDirection() == AxisDirection.NEGATIVE)
      state = reversePart(state);
    Axis newAxis = normal.getAxis();
    Axis newConnectionAxis = direction.getAxis();
    boolean alongFirst = newAxis == Axis.X && newConnectionAxis == Axis.Y
        || newAxis != Axis.X && newConnectionAxis == Axis.X;
    return state.setValue(AXIS, newAxis).setValue(CONNECTED_ALONG_FIRST_COORDINATE, alongFirst);
  }

  @Override
  public BlockState mirror(BlockState state, Mirror mirror) {
    Axis connectionAxis = getConnectionAxis(state);
    if (mirror.mirror(Direction.fromAxisAndDirection(connectionAxis, AxisDirection.POSITIVE))
        .getAxisDirection() == AxisDirection.POSITIVE)
      return state;
    return reversePart(state);
  }

  private static Axis getConnectionAxis(BlockState state) {
    Axis axis = state.getValue(AXIS);
    boolean alongFirst = state.getValue(CONNECTED_ALONG_FIRST_COORDINATE);
    return alongFirst ? (axis == Axis.X ? Axis.Y : Axis.X) : (axis == Axis.Z ? Axis.Y : Axis.Z);
  }

  private BlockState reversePart(BlockState state) {
    ChainDriveBlock.Part part = state.getValue(PART);
    if (part == ChainDriveBlock.Part.START)
      return state.setValue(PART, ChainDriveBlock.Part.END);
    if (part == ChainDriveBlock.Part.END)
      return state.setValue(PART, ChainDriveBlock.Part.START);
    return state;
  }

  @Override
  public BlockState transform(BlockState state, StructureTransform transform) {
    return rotate(mirror(state, transform.mirror), transform.rotation, transform.rotationAxis);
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
  @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    return InteractionUtils.sequential(() -> ICopycatBlock.super.useWithoutItem(state, level, pos, player, hit),
        () -> super.useWithoutItem(state, level, pos, player, hit));
  }
  @Override public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
      Player player, InteractionHand hand, BlockHitResult hit) {
    return ICopycatBlock.super.useItemOn(stack, state, level, pos, player, hand, hit);
  }
  @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    ICopycatBlock.super.setPlacedBy(level, pos, state, placer, stack);
  }
  @Override public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    return List.of(new ItemStack(ModItems.COPYCAT_CHAIN_DRIVE.get()));
  }
  @Override public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, @Nullable Player player) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return new ItemStack(ModItems.COPYCAT_CHAIN_DRIVE.get());
    return material.getCloneItemStack(target, level, pos, player);
  }
  @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
    ICopycatBlock.super.onRemove(state, level, pos, newState, moving, super::onRemove);
  }
  @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    super.playerWillDestroy(level, pos, state, player);
    ICopycatBlock.super.playerWillDestroy(level, pos, state, player);
    return state;
  }
  @Override public boolean canToggleCT(BlockState state, BlockAndTintGetter level, BlockPos pos) { return true; }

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
    if (targetState.getBlock() instanceof ChainDriveBlock)
      return true;
    if (!(targetState.getBlock() instanceof CopycatChainDriveBlock))
      return false;
    if (!(reader.getBlockEntity(fromPos) instanceof ICopycatBlockEntity from)
        || !(reader.getBlockEntity(toPos) instanceof ICopycatBlockEntity to))
      return false;
    return from.isCTEnabled() && to.isCTEnabled()
        && from.getMaterial().equals(to.getMaterial());
  }
  @Override public boolean canOcclude(BlockGetter level, BlockState state, BlockPos pos) { return false; }
  @Override public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getSoundType();
  }
  @Override public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    AuxiliaryLightManager manager = level.getAuxLightManager(pos);
    return manager != null ? manager.getLightAt(pos) : super.getLightEmission(state, level, pos);
  }
  @Override public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
    return ICopycatBlock.getMaterial(level, pos).getExplosionResistance(level, pos, explosion);
  }
  @Override public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getDestroyProgress(player, level, pos);
  }
  @Override public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
    return ICopycatBlock.getMaterial(level, pos).canHarvestBlock(level, pos, player);
  }
  @Override public float getFriction(BlockState state, LevelReader level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getFriction(level, pos, entity);
  }
  @Override public boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState state2, LivingEntity entity, int particles) {
    return ICopycatBlock.getMaterial(level, pos).addLandingEffects(level, pos, state2, entity, particles);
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
  @Override public void fallOn(Level level, BlockState state, BlockPos pos, net.minecraft.world.entity.Entity entity, float distance) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    material.getBlock().fallOn(level, material, pos, entity, distance);
  }
}
