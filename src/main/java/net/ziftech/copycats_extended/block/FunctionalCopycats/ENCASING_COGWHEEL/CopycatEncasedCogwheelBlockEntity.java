package net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_COGWHEEL;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.model.neoforge.CopycatModelNeoForge;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatEncasedCogwheelBlockEntity extends SimpleKineticBlockEntity implements ICopycatBlockEntity {
  protected BlockState material;
  protected net.minecraft.world.item.ItemStack consumedItem;
  protected boolean enableCT = true;

  public CopycatEncasedCogwheelBlockEntity(BlockPos pos, BlockState state) {
    super(state.getBlock() instanceof CopycatEncasedCogwheelBlock block
      ? block.isLargeCog() ? ModBlockEntities.COPYCAT_ENCASED_LARGE_COGWHEEL.get()
        : ModBlockEntities.COPYCAT_ENCASED_COGWHEEL.get()
      : ModBlockEntities.COPYCAT_ENCASED_COGWHEEL.get(), pos, state);
    ICopycatBlockEntity.super.init();
  }

  @Override public BlockState getMaterial() { return material; }
  @Override public net.minecraft.world.item.ItemStack getConsumedItem() { return consumedItem; }
  @Override public boolean isCTEnabled() { return enableCT; }
  @Override public void setMaterialInternal(BlockState value) { material = value; }
  @Override public void setConsumedItemInternal(net.minecraft.world.item.ItemStack value) { consumedItem = value; }
  @Override public void setCTEnabledInternal(boolean value) { enableCT = value; }
  @Override public void onLoad() { super.onLoad(); ICopycatBlockEntity.super.onLoad(); }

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
