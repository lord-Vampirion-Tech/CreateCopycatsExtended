package net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.model.neoforge.CopycatModelNeoForge;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatChainDriveEntity extends KineticBlockEntity implements ICopycatBlockEntity {
  protected BlockState material;
  protected ItemStack consumedItem;
  protected boolean enableCT = true;

  public CopycatChainDriveEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.COPYCAT_CHAIN_DRIVE.get(), pos, state);
    ICopycatBlockEntity.super.init();
  }

  @Override public BlockState getMaterial() { return material; }
  @Override public ItemStack getConsumedItem() { return consumedItem; }
  @Override public boolean isCTEnabled() { return enableCT; }
  @Override public void setMaterialInternal(BlockState value) { material = value; }
  @Override public void setConsumedItemInternal(ItemStack value) { consumedItem = value; }
  @Override public void setCTEnabledInternal(boolean value) { enableCT = value; }
  @Override public void onLoad() { super.onLoad(); ICopycatBlockEntity.super.onLoad(); }

  @Override
  public float propagateRotationTo(KineticBlockEntity target, BlockState stateFrom, BlockState stateTo,
      BlockPos diff, boolean connectedViaAxes, boolean connectedViaCogs) {
    if (!(stateTo.getBlock() instanceof com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock))
      return super.propagateRotationTo(target, stateFrom, stateTo, diff, connectedViaAxes, connectedViaCogs);

    Direction direction = Direction.getNearest(diff.getX(), diff.getY(), diff.getZ());
    return com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock.areBlocksConnected(
        stateFrom, stateTo, direction)
        ? com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock.getRotationSpeedModifier(this, target)
        : 0;
  }

  @Override
  public boolean isCustomConnection(KineticBlockEntity other, BlockState state, BlockState otherState) {
    return (otherState.getBlock() instanceof com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock
        || otherState.getBlock() instanceof CopycatChainDriveBlock)
        && com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock.areBlocksConnected(
            state, otherState, Direction.getNearest(
                other.getBlockPos().getX() - getBlockPos().getX(),
                other.getBlockPos().getY() - getBlockPos().getY(),
                other.getBlockPos().getZ() - getBlockPos().getZ()));
  }

  @Override
  public ItemRequirement getRequiredItems(BlockState state) {
    return ICopycatBlockEntity.super.getRequiredItems(state).union(super.getRequiredItems(state));
  }

  @Override
  public ModelData getModelData() {
    return ModelData.builder().with(CopycatModelNeoForge.MATERIAL_PROPERTY, getMaterial()).build();
  }

  @Override public void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
    super.read(tag, registries, clientPacket);
    ICopycatBlockEntity.read(this, tag, registries, clientPacket);
  }
  @Override public void writeSafe(CompoundTag tag, HolderLookup.Provider registries) {
    super.writeSafe(tag, registries);
    ICopycatBlockEntity.writeSafe(this, tag, registries);
  }
  @Override public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
    super.write(tag, registries, clientPacket);
    ICopycatBlockEntity.write(this, tag, registries, clientPacket);
  }
}
