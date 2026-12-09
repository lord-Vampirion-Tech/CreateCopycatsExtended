package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.transmission.ClutchBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.CLUTCH.CopycatClutch;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatClutchModelCore extends _CopycatFunctionalModelCore {
  private final BakedModel originalUnpowered;
  private final BakedModel originalPowered;

  public CopycatClutchModelCore(GroupModel unpoweredGroups, BakedModel originalPowered) {
    super(unpoweredGroups, CopycatClutch.TRUE_UV,
      CopycatClutchModelCore::getOriginalRotation,
      CopycatClutchModelCore::getCopycatRotation);
    this.originalUnpowered = unpoweredGroups.originalModel();
    this.originalPowered = originalPowered;
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    Direction.Axis axis = state.getValue(ClutchBlock.AXIS);
    return rotate(pivot(8, 8, 8),
      angle(axis == Direction.Axis.Z ? 0 : 90, 0, axis == Direction.Axis.Y ? 0 : 90));
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    Direction.Axis axis = state.getValue(ClutchBlock.AXIS);
    return transform -> {
      transform.rotateX(axis == Direction.Axis.Z ? 0 : 90);
      transform.rotateZ(axis == Direction.Axis.Y ? 0 : 90);
    };
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return state.getValue(ClutchBlock.POWERED) ? originalPowered : originalUnpowered;
  }
}
