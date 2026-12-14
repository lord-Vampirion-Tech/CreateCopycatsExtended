package net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.model.neoforge.CopycatModelNeoForge;
import com.copycatsplus.copycats.utility.neoforge.ModelDataUtils;

import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatChainConveyorBlockEntity extends ChainConveyorBlockEntity implements ICopycatBlockEntity {
  protected BlockState material;
  protected ItemStack consumedItem;
  protected boolean enableCT;

  public CopycatChainConveyorBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.COPYCAT_CHAIN_CONVEYOR.get(), pos, state);
    ICopycatBlockEntity.super.init();
  }

  @Override
  public Level getLevel() {
    return super.getLevel();
  }

  @Override
  public BlockPos getBlockPos() {
    return super.getBlockPos();
  }

  @Override
  public BlockState getBlockState() {
    return super.getBlockState();
  }

  @Override
  public HolderGetter<Block> blockHolderGetter() {
    return super.blockHolderGetter();
  }

  @Override
  public void setBlockState(BlockState blockState) {
    super.setBlockState(blockState);
  }

  @Override
  public void setLevel(Level level) {
    super.setLevel(level);
  }

  @Override
  public BlockState getMaterial() {
    return material;
  }

  @Override
  public ItemStack getConsumedItem() {
    return consumedItem;
  }

  @Override
  public boolean isCTEnabled() {
    return enableCT;
  }

  @Override
  public void setMaterialInternal(BlockState material) {
    this.material = material;
  }

  @Override
  public void setConsumedItemInternal(ItemStack consumedItem) {
    this.consumedItem = consumedItem;
  }

  @Override
  public void setCTEnabledInternal(boolean value) {
    enableCT = value;
  }

  @Override
  public void onLoad() {
    super.onLoad();
    ICopycatBlockEntity.super.onLoad();
  }

  @Override
  public ModelData getModelData() {
    return ModelDataUtils.mergeData(
      super.getModelData(),
      ModelData.builder()
        .with(CopycatModelNeoForge.MATERIAL_PROPERTY, getMaterial())
        .build()
    ).build();
  }

  @Override
  public ItemRequirement getRequiredItems(BlockState state) {
    return ICopycatBlockEntity.super.getRequiredItems(state).union(super.getRequiredItems(state));
  }

  @Override
  public void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
    super.read(tag, registries, clientPacket);
    ICopycatBlockEntity.read(this, tag, registries, clientPacket);
  }

  @Override
  public void writeSafe(CompoundTag tag, HolderLookup.Provider registries) {
    super.writeSafe(tag, registries);
    ICopycatBlockEntity.writeSafe(this, tag, registries);
  }

  @Override
  protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
    super.write(tag, registries, clientPacket);
    ICopycatBlockEntity.write(this, tag, registries, clientPacket);
  }

  @Override
  public void transform(net.minecraft.world.level.block.entity.BlockEntity blockEntity, StructureTransform transform) {
    super.transform(blockEntity, transform);
    ICopycatBlockEntity.super.transform(blockEntity, transform);
  }
}
