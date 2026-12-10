package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;

import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;

import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainDriveBlock;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatChainDriveModelCore extends _CopycatFunctionalModelCore {
  public CopycatChainDriveModelCore(GroupModel groups) {
    super(groups, CopycatChainDriveBlock.TRUE_UV,
      CopycatChainDriveModelCore::getOriginalRotation,
      CopycatChainDriveModelCore::getCopycatRotation);
  }

  private static int[] getRotation(BlockState state) {
    Axis axis = state.getValue(CopycatChainDriveBlock.AXIS);
    boolean alongFirst = state.getValue(CopycatChainDriveBlock.CONNECTED_ALONG_FIRST_COORDINATE);
    var part = state.getValue(CopycatChainDriveBlock.PART);

    if (axis == Axis.X) {
      if (!alongFirst) {
        return switch (part) {
          case NONE -> new int[]{0, 90};
          case START -> new int[]{180, 0};
          case MIDDLE, END -> new int[]{0, 0};
        };
      }
      return switch (part) {
        case NONE -> new int[]{0, 90};
        case START -> new int[]{-90, 0};
        case MIDDLE -> new int[]{90, 0};
        case END -> new int[]{90, 0};
      };
    }

    if (axis == Axis.Y) {
      if (!alongFirst) {
        return switch (part) {
          case NONE -> new int[]{90, 0};
          case START -> new int[]{0, 0};
          case MIDDLE -> new int[]{0, 0};
          case END -> new int[]{0, 180};
        };
      }
      return switch (part) {
        case NONE -> new int[]{90, 0};
        case START -> new int[]{0, 270};
        case MIDDLE -> new int[]{0, 90};
        case END -> new int[]{0, 90};
      };
    }

    if (!alongFirst) {
      return switch (part) {
        case NONE -> new int[]{0, 0};
        case START -> new int[]{270, 90};
        case MIDDLE, END -> new int[]{90, 90};
      };
    }

    return switch (part) {
      case NONE -> new int[]{0, 0};
      case START -> new int[]{0, 90};
      case MIDDLE -> new int[]{0, 90};
      case END -> new int[]{0, 270};
    };
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    int[] rotation = getRotation(state);
    Axis axis = state.getValue(CopycatChainDriveBlock.AXIS);
    boolean alongFirst = state.getValue(CopycatChainDriveBlock.CONNECTED_ALONG_FIRST_COORDINATE);
    var part = state.getValue(CopycatChainDriveBlock.PART);

    if (axis == Axis.Z && alongFirst) {
      if (part == ChainDriveBlock.Part.START)
        rotation = new int[]{0, 270};
      else if (part == ChainDriveBlock.Part.END)
        rotation = new int[]{0, 90};
    }

    if (part == ChainDriveBlock.Part.START || part == ChainDriveBlock.Part.END) {
      boolean reverse = (axis == Axis.Z && !alongFirst)
        || (alongFirst && (axis == Axis.X || axis == Axis.Y));
      if (reverse) {
        rotation[0] = Math.floorMod(rotation[0] + (axis == Axis.X || (axis == Axis.Z && !alongFirst) ? 180 : 0), 360);
        rotation[1] = Math.floorMod(rotation[1] + (axis == Axis.Y || (axis == Axis.Z && alongFirst) ? 180 : 0), 360);
      }
    }

    return rotate(pivot(8, 8, 8), angle(rotation[0], rotation[1], 0));
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    int[] rotation = getRotation(state);
    return transform -> {
      transform.rotateX(rotation[0]);
      transform.rotateY(rotation[1]);
    };
  }
}
