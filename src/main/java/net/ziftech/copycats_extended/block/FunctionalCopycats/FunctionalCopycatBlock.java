package net.ziftech.copycats_extended.block.FunctionalCopycats;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.function.IntSupplier;

import org.jetbrains.annotations.Nullable;

import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

/** Shared material-dependent operations for functional copycat blocks. */
public final class FunctionalCopycatBlock {
  private FunctionalCopycatBlock() {}

  public static BlockState getAppearance(
    ICopycatBlock block, BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
    @Nullable BlockState queryState, @Nullable BlockPos queryPos
  ) {
    return ICopycatBlock.getAppearance(block, state, level, pos, side, queryState, queryPos);
  }

  public static boolean canToggleCT(BlockState state, BlockAndTintGetter level, BlockPos pos) {
    return false;
  }

  public static boolean isIgnoredConnectivitySide(
    BlockAndTintGetter reader, BlockState state, Direction face, BlockPos fromPos,
    @Nullable BlockPos toPos, @Nullable BlockState toState
  ) {
    return true;
  }

  public static boolean canOcclude(BlockGetter level, BlockState state, BlockPos pos) {
    return false;
  }

  public static SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getSoundType();
  }

  public static int getLightEmission(BlockGetter level, BlockPos pos, IntSupplier fallback) {
    AuxiliaryLightManager manager = level.getAuxLightManager(pos);
    return manager != null ? manager.getLightAt(pos) : fallback.getAsInt();
  }

  public static float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
    return ICopycatBlock.getMaterial(level, pos).getExplosionResistance(level, pos, explosion);
  }

  public static float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getDestroyProgress(player, level, pos);
  }

  public static boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
    return ICopycatBlock.getMaterial(level, pos).canHarvestBlock(level, pos, player);
  }

  public static float getFriction(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).getFriction(level, pos, entity);
  }

  public static boolean addLandingEffects(
    BlockState state, ServerLevel level, BlockPos pos, BlockState state2, LivingEntity entity, int numberOfParticles
  ) {
    return ICopycatBlock.getMaterial(level, pos).addLandingEffects(level, pos, state2, entity, numberOfParticles);
  }

  public static boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).addRunningEffects(level, pos, entity);
  }

  public static float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
    return ICopycatBlock.getMaterial(level, pos).getEnchantPowerBonus(level, pos);
  }

  public static boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
    return ICopycatBlock.getMaterial(level, pos).canEntityDestroy(level, pos, entity);
  }

  public static List<ItemStack> getDrops(Item item) {
    return List.of(new ItemStack(item));
  }

  public static ItemStack getCloneItemStack(
    Item selfItem,
    HitResult target,
    LevelReader level,
    BlockPos pos,
    @Nullable Player player
  ) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return new ItemStack(selfItem);
    return material.getCloneItemStack(target, level, pos, player);
  }

  public static void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    material.getBlock().fallOn(level, material, pos, entity, fallDistance);
  }
}
