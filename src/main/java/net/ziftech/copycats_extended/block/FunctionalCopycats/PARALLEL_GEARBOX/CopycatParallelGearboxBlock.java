package net.ziftech.copycats_extended.block.FunctionalCopycats.COPYCATPARALLELGEARBOX;

import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX.CopycatGearboxBlock;
import net.ziftech.copycats_extended.registry.CreateConnectedRegistration;

public class CopycatParallelGearboxBlock extends CopycatGearboxBlock {
  public CopycatParallelGearboxBlock(Properties properties) { super(properties); }

  @SuppressWarnings("unchecked")
  @Override public Class<GearboxBlockEntity> getBlockEntityClass() {
    return (Class<GearboxBlockEntity>) (Class<?>) CopycatParallelGearboxBlockEntity.class;
  }
  @Override public net.minecraft.world.level.block.entity.BlockEntityType<? extends GearboxBlockEntity> getBlockEntityType() {
    return CreateConnectedRegistration.COPYCAT_PARALLEL_GEARBOX_ENTITY.get();
  }
  @Override public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
    return face.getAxis() != state.getValue(AXIS);
  }
}
