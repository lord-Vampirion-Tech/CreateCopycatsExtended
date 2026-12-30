package net.ziftech.copycats_extended.block.FunctionalCopycats.Create_Connected.INVERTED_CLUTCH;

import java.util.List;

import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;

import net.ziftech.copycats_extended.block.FunctionalCopycats.CLUTCH.CopycatClutch;
import net.ziftech.copycats_extended.registry.CreateConnectedRegistration;

import org.jetbrains.annotations.Nullable;

public class CopycatInvertedClutchBlock extends CopycatClutch {
  public CopycatInvertedClutchBlock(Properties properties) {
    super(properties);
  }

  @SuppressWarnings("unchecked")
  @Override
  public Class<SplitShaftBlockEntity> getBlockEntityClass() {
    return (Class<SplitShaftBlockEntity>) (Class<?>) CopycatInvertedClutchBlockEntity.class;
  }

  @Override
  public net.minecraft.world.level.block.entity.BlockEntityType<? extends SplitShaftBlockEntity> getBlockEntityType() {
    return CreateConnectedRegistration.COPYCAT_INVERTED_CLUTCH_ENTITY.get();
  }

  @Override
  public void neighborChanged(BlockState state, Level level, BlockPos pos,
      net.minecraft.world.level.block.Block block, BlockPos fromPos, boolean isMoving) {
    if (level.isClientSide)
      return;

    boolean previouslyPowered = state.getValue(POWERED);
    if (previouslyPowered != level.hasNeighborSignal(pos)) {
      level.setBlock(pos, state.cycle(POWERED), 2 | 16);
      detachKinetics(level, pos, !previouslyPowered);
    }
  }

  @Override
  public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    return List.of(new ItemStack(CreateConnectedRegistration.COPYCAT_INVERTED_CLUTCH_ITEM.get()));
  }

  @Override
  public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level,
      BlockPos pos, @Nullable Player player) {
    BlockState material = com.copycatsplus.copycats.foundation.copycat.ICopycatBlock.getMaterial(level, pos);
    if (com.simibubi.create.AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return new ItemStack(CreateConnectedRegistration.COPYCAT_INVERTED_CLUTCH_ITEM.get());
    return material.getCloneItemStack(target, level, pos, player);
  }
}
