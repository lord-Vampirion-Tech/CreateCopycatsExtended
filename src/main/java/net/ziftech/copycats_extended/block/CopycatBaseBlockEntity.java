package net.ziftech.copycats_extended.block;

import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.ziftech.copycats_extended.registry.ModBlockEntities;

public class CopycatBaseBlockEntity extends CCCopycatBlockEntity {
  public CopycatBaseBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.COPYCAT_BASE.get(), pos, state);
  }
}
