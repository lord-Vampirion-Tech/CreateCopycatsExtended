package net.ziftech.copycats_extended.block.FunctionalCopycats.DEPLOYER;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.model.neoforge.CopycatModelNeoForge;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerItemHandler;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatDeployerBlockEntity extends DeployerBlockEntity implements ICopycatBlockEntity {
  protected BlockState material;
  protected ItemStack consumedItem;
  protected boolean enableCT;

  public CopycatDeployerBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.COPYCAT_DEPLOYER.get(), pos, state);
    ICopycatBlockEntity.super.init();
  }

  public static void registerCapabilities(RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntities.COPYCAT_DEPLOYER.get(),
      (be, side) -> be.getPlayer() == null ? null : new DeployerItemHandler(be)
    );
  }

  @Override public Level getLevel() { return super.getLevel(); }
  @Override public BlockPos getBlockPos() { return super.getBlockPos(); }
  @Override public BlockState getBlockState() { return super.getBlockState(); }
  @Override public HolderGetter<Block> blockHolderGetter() { return super.blockHolderGetter(); }
  @Override public void setBlockState(BlockState state) { super.setBlockState(state); }
  @Override public void setLevel(Level level) { super.setLevel(level); }
  @Override public BlockState getMaterial() { return material; }
  @Override public ItemStack getConsumedItem() { return consumedItem; }
  @Override public boolean isCTEnabled() { return enableCT; }
  @Override public void setMaterialInternal(BlockState value) { material = value; }
  @Override public void setConsumedItemInternal(ItemStack value) { consumedItem = value; }
  @Override public void setCTEnabledInternal(boolean value) { enableCT = value; }

  @Override public void onLoad() {
    super.onLoad();
    ICopycatBlockEntity.super.onLoad();
  }

  @Override public ItemRequirement getRequiredItems(BlockState state) {
    return ICopycatBlockEntity.super.getRequiredItems(state).union(super.getRequiredItems(state));
  }

  @Override public ModelData getModelData() {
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

  @Override
  protected net.minecraft.world.phys.Vec3 getMovementVector() {
    return net.minecraft.world.phys.Vec3.atLowerCornerOf(
      getBlockState().getValue(com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING).getNormal()
    );
  }
}
