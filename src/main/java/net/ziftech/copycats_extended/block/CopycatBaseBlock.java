package net.ziftech.copycats_extended.block;

import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.CCWaterloggedCopycatBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.ziftech.copycats_extended.registry.ModBlockEntities;
import org.jetbrains.annotations.NotNull;

public class CopycatBaseBlock extends CCWaterloggedCopycatBlock {
  public CopycatBaseBlock(Properties properties) {
    super(properties);
  }

  @Override
  public @NotNull BlockEntityType<? extends CCCopycatBlockEntity> getBlockEntityType() {
    return ModBlockEntities.COPYCAT_BASE.get();
  }
}
