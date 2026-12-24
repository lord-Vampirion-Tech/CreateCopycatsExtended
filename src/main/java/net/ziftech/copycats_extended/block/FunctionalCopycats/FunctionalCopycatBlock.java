package net.ziftech.copycats_extended.block.FunctionalCopycats;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/**
 * Shared material-dependent behaviour for functional copycat blocks.
 *
 * The interface deliberately does not extend ICopycatBlock so implementing
 * blocks can keep ICopycatBlock as a direct superinterface for its super calls.
 */
public interface FunctionalCopycatBlock {
  default BlockState getAppearance(
    BlockState state,
    BlockAndTintGetter level,
    BlockPos pos,
    Direction side,
    @Nullable BlockState queryState,
    @Nullable BlockPos queryPos
  ) {
    return ICopycatBlock.getAppearance((ICopycatBlock) this, state, level, pos, side, queryState, queryPos);
  }

  default boolean canToggleCT(BlockState state, BlockAndTintGetter level, BlockPos pos) {
    return false;
  }

  default boolean isIgnoredConnectivitySide(
    BlockAndTintGetter reader,
    BlockState state,
    Direction face,
    BlockPos fromPos,
    @Nullable BlockPos toPos,
    @Nullable BlockState toState
  ) {
    return true;
  }

  default boolean canOcclude(BlockGetter level, BlockState state, BlockPos pos) {
    return false;
  }

  default net.minecraft.world.level.block.SoundType getSoundType(
    BlockState state,
    LevelReader level,
    BlockPos pos,
    @Nullable Entity entity
  ) {
    return ICopycatBlock.getMaterial(level, pos).getSoundType();
  }

  default float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
    return ICopycatBlock.getMaterial(level, pos).getExplosionResistance(level, pos, explosion);
  }

  default float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getDestroyProgress(player, level, pos);
  }

  default boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
    return ICopycatBlock.getMaterial(level, pos).canHarvestBlock(level, pos, player);
  }

  default float getFriction(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getFriction(level, pos, entity);
  }

  default boolean addLandingEffects(
    BlockState state,
    ServerLevel level,
    BlockPos pos,
    BlockState state2,
    LivingEntity entity,
    int numberOfParticles
  ) {
    return ICopycatBlock.getMaterial(level, pos).addLandingEffects(level, pos, state2, entity, numberOfParticles);
  }

  default boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).addRunningEffects(level, pos, entity);
  }

  default float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getEnchantPowerBonus(level, pos);
  }

  default boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).canEntityDestroy(level, pos, entity);
  }

  default void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    material.getBlock().fallOn(level, material, pos, entity, fallDistance);
  }
}
