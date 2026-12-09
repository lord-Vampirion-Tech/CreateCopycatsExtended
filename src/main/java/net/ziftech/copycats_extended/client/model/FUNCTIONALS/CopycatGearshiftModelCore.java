package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARSHIFT.CopycatGearshift;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatGearshiftModelCore extends _CopycatFunctionalModelCore {
  private final BakedModel originalUnpowered;
  private final BakedModel originalPowered;

  public CopycatGearshiftModelCore(GroupModel unpoweredGroups, BakedModel originalPowered) {
    super(unpoweredGroups, CopycatGearshift.TRUE_UV,
      CopycatGearshiftModelCore::getOriginalRotation,
      CopycatGearshiftModelCore::getCopycatRotation);
    this.originalUnpowered = unpoweredGroups.originalModel();
    this.originalPowered = originalPowered;
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    Direction.Axis axis = state.getValue(GearshiftBlock.AXIS);
    return rotate(pivot(8, 8, 8),
      angle(axis == Direction.Axis.Z ? 0 : 90, 0, axis == Direction.Axis.Y ? 0 : 90));
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    Direction.Axis axis = state.getValue(GearshiftBlock.AXIS);
    return transform -> {
      transform.rotateX(axis == Direction.Axis.Z ? 0 : 90);
      transform.rotateZ(axis == Direction.Axis.Y ? 0 : 90);
    };
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return state.getValue(GearshiftBlock.POWERED) ? originalPowered : originalUnpowered;
  }
}
