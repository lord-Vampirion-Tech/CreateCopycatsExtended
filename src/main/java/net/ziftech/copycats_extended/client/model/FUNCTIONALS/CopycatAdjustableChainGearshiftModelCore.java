package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;
import com.simibubi.create.content.kinetics.chainDrive.ChainGearshiftBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.ADJUSTABLE_CHAIN_GEARSHIFT.CopycatAdjustableChainGearshiftBlock;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.angle;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.pivot;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.rotate;

public class CopycatAdjustableChainGearshiftModelCore extends _CopycatFunctionalModelCore {
  private final BakedModel originalPowered;

  public CopycatAdjustableChainGearshiftModelCore(GroupModel unpoweredGroups, BakedModel originalPowered) {
    super(unpoweredGroups, CopycatAdjustableChainGearshiftBlock.TRUE_UV,
      CopycatAdjustableChainGearshiftModelCore::getOriginalRotation,
      CopycatAdjustableChainGearshiftModelCore::getCopycatRotation);
    this.originalPowered = originalPowered;
  }

  private record Rotation(int x, int y) {}

  private static Rotation getRot(BlockState state, boolean original) {
    final Axis axis = state.getValue(ChainDriveBlock.AXIS);
    final boolean alongFirst = state.getValue(ChainDriveBlock.CONNECTED_ALONG_FIRST_COORDINATE);
    ChainDriveBlock.Part part = state.getValue(ChainDriveBlock.PART);

    if (original && axis == Axis.Z && alongFirst) {
      part = switch (part) {
        case START -> ChainDriveBlock.Part.END;
        case END -> ChainDriveBlock.Part.START;
        default -> part;
      };
    }

    int x = 0;
    int y = 0;

    switch (axis) {
      case X -> {
        if (part == ChainDriveBlock.Part.NONE) {
          y = 90;
        } else if (alongFirst) {
          x = part == ChainDriveBlock.Part.START ? -90 : 90;
        } else {
          x = part == ChainDriveBlock.Part.START ? 180 : 0;
        }
      }
      case Y -> {
        if (part == ChainDriveBlock.Part.NONE) {
          x = 90;
        } else if (alongFirst) {
          y = part == ChainDriveBlock.Part.START ? 270 : 90;
        } else if (part == ChainDriveBlock.Part.END) {
          y = 180;
        }
      }
      case Z -> {
        if (part != ChainDriveBlock.Part.NONE) {
          if (alongFirst) {
            y = part == ChainDriveBlock.Part.END ? 270 : 90;
          } else {
            x = part == ChainDriveBlock.Part.START ? 270 : 90;
            y = 90;
          }
        }
      }
    }

    if (original && (part == ChainDriveBlock.Part.START || part == ChainDriveBlock.Part.END)) {
      if ((axis == Axis.Z && !alongFirst) || (alongFirst && axis == Axis.X)) {
        x += 180;
      } else if (alongFirst && axis == Axis.Y) {
        y += 180;
      }
    }

    return new Rotation(Math.floorMod(x, 360), Math.floorMod(y, 360));
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    Rotation rotation = getRot(state, true);
    return rotate(pivot(8, 8, 8), angle(rotation.x(), rotation.y(), 0));
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    Rotation rotation = getRot(state, false);
    return transform -> {
      transform.rotateX(rotation.x());
      transform.rotateY(rotation.y());
    };
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return state.getValue(ChainGearshiftBlock.POWERED) ? originalPowered : super.getOriginalModel(state);
  }
}
