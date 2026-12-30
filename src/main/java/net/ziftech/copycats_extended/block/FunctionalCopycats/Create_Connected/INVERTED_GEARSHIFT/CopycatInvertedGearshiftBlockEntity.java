package net.ziftech.copycats_extended.block.FunctionalCopycats.Create_Connected.INVERTED_GEARSHIFT;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.model.neoforge.CopycatModelNeoForge;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.data.ModelData;

import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatInvertedGearshiftBlockEntity extends GearshiftBlockEntity implements ICopycatBlockEntity {
  protected BlockState material;
  protected ItemStack consumedItem;

  public CopycatInvertedGearshiftBlockEntity(BlockPos pos, BlockState state) {
    super(net.ziftech.copycats_extended.registry.CreateConnectedRegistration.COPYCAT_INVERTED_GEARSHIFT_ENTITY.get(), pos, state);
    ICopycatBlockEntity.super.init();
  }

  @Override
  public float getRotationSpeedModifier(Direction face) {
    if (hasSource() && face != getSourceFacing()
        && !getBlockState().getValue(BlockStateProperties.POWERED))
      return -1;
    return 1;
  }

  @Override public BlockState getMaterial() { return material; }
  @Override public ItemStack getConsumedItem() { return consumedItem; }
  @Override public boolean isCTEnabled() { return false; }
  @Override public void setMaterialInternal(BlockState value) { material = value; }
  @Override public void setConsumedItemInternal(ItemStack value) { consumedItem = value; }
  @Override public void setCTEnabledInternal(boolean value) {}
  @Override public void onLoad() { super.onLoad(); ICopycatBlockEntity.super.onLoad(); }

  @Override
  public ItemRequirement getRequiredItems(BlockState state) {
    return ICopycatBlockEntity.super.getRequiredItems(state).union(super.getRequiredItems(state));
  }

  @Override
  public ModelData getModelData() {
    return ModelData.builder().with(CopycatModelNeoForge.MATERIAL_PROPERTY, getMaterial()).build();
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
  public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
    super.write(tag, registries, clientPacket);
    ICopycatBlockEntity.write(this, tag, registries, clientPacket);
  }
}
