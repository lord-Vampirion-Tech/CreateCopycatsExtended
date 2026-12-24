package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_DRIVE.CopycatChainDriveBlock;
import net.ziftech.copycats_extended.client.model.Blockbench.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model._CopycatFunctionalModelCore;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.angle;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.pivot;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.rotate;

public class CopycatChainDriveModelCore extends _CopycatFunctionalModelCore {

  public CopycatChainDriveModelCore(GroupModel groups) {
    super(groups, CopycatChainDriveModelCore::getOriginalRotation,
      CopycatChainDriveModelCore::getCopycatRotation);
  }

  private record Rotation(int x, int y) {}

  private static Rotation getRot(BlockState state, boolean original) {
    final Axis axis = state.getValue(CopycatChainDriveBlock.AXIS);
    final boolean alongFirst = state.getValue(CopycatChainDriveBlock.CONNECTED_ALONG_FIRST_COORDINATE);
    ChainDriveBlock.Part part = state.getValue(CopycatChainDriveBlock.PART);

    // Для original при axis == Z && alongFirst меняем START/END местами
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
          x = (part == ChainDriveBlock.Part.START) ? -90 : 90;
        } else {
          x = (part == ChainDriveBlock.Part.START) ? 180 : 0;
        }
      }
      case Y -> {
        if (part == ChainDriveBlock.Part.NONE) {
          x = 90;
        } else if (alongFirst) {
          y = (part == ChainDriveBlock.Part.START) ? 270 : 90;
        } else if (part == ChainDriveBlock.Part.END) {
          y = 180;
        }
      }
      case Z -> {
        if (part != ChainDriveBlock.Part.NONE) {
          if (alongFirst) {
            y = (part == ChainDriveBlock.Part.END) ? 270 : 90;
          } else {
            x = (part == ChainDriveBlock.Part.START) ? 270 : 90;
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
    final Rotation r = getRot(state, true);
    return rotate(pivot(8, 8, 8), angle(r.x(), r.y(), 0));
  }

  private static AssemblyTransform getCopycatRotation(BlockState state) {
    final Rotation r = getRot(state, false);
    return transform -> {
      transform.rotateX(r.x());
      transform.rotateY(r.y());
    };
  }
}