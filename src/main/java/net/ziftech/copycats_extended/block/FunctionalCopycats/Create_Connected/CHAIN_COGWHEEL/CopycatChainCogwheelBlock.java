package net.ziftech.copycats_extended.block.FunctionalCopycats.Create_Connected.CHAIN_COGWHEEL;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.player.Player;

import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainDriveBlock;
import net.ziftech.copycats_extended.registry.CreateConnectedRegistration;

import org.jetbrains.annotations.Nullable;

public class CopycatChainCogwheelBlock extends CopycatChainDriveBlock implements ICogWheel {
  public CopycatChainCogwheelBlock(Properties properties) { super(properties); }

  @SuppressWarnings("unchecked")
  @Override
  public Class<KineticBlockEntity> getBlockEntityClass() {
    return (Class<KineticBlockEntity>) (Class<?>) CopycatChainCogwheelEntity.class;
  }

  @Override
  public net.minecraft.world.level.block.entity.BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
    return CreateConnectedRegistration.COPYCAT_CHAIN_COGWHEEL_ENTITY.get();
  }

  @Override
  protected boolean areStatesKineticallyEquivalent(BlockState oldState, BlockState newState) {
    if (!super.areStatesKineticallyEquivalent(oldState, newState))
      return false;
    return !chainShapeChanged(oldState, newState);
  }

  private static boolean chainShapeChanged(BlockState previous, BlockState current) {
    if (!(current.getBlock() instanceof CopycatChainCogwheelBlock) || !previous.is(current.getBlock()))
      return false;
    ChainDriveBlock.Part previousPart = previous.getValue(PART);
    ChainDriveBlock.Part currentPart = current.getValue(PART);
    return previousPart != currentPart || (currentPart != ChainDriveBlock.Part.NONE
      && previous.getValue(CONNECTED_ALONG_FIRST_COORDINATE)
      != current.getValue(CONNECTED_ALONG_FIRST_COORDINATE));
  }

  @Override
  public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    return List.of(new ItemStack(CreateConnectedRegistration.COPYCAT_CHAIN_COGWHEEL_ITEM.get()));
  }

  @Override
  public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
      @Nullable Player player) {
    BlockState material = ICopycatBlock.getMaterial(level, pos);
    if (AllBlocks.COPYCAT_BASE.has(material) || player != null && player.isShiftKeyDown())
      return new ItemStack(CreateConnectedRegistration.COPYCAT_CHAIN_COGWHEEL_ITEM.get());
    return material.getCloneItemStack(target, level, pos, player);
  }
}
