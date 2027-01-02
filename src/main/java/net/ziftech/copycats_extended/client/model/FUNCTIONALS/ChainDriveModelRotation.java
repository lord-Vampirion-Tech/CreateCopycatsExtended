package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;

import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.angle;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.pivot;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.rotate;

public final class ChainDriveModelRotation {
  private ChainDriveModelRotation() {
  }

  private record Rotation(int x, int y, int z) {
  }

  public static QuadTransform getOriginalRotation(BlockState state) {
    Rotation rotation = getRotation(state, true);
    return rotate(pivot(8, 8, 8), angle(rotation.x(), rotation.y(), rotation.z()));
  }

  public static AssemblyTransform getCopycatRotation(BlockState state) {
    Rotation rotation = getRotation(state, false);
    return transform -> {
      transform.rotateX(rotation.x());
      transform.rotateY(rotation.y());
      transform.rotateZ(rotation.z());
    };
  }

  private static Rotation getRotation(BlockState state, boolean original) {
    Axis axis = state.getValue(ChainDriveBlock.AXIS);
    boolean alongFirst = state.getValue(ChainDriveBlock.CONNECTED_ALONG_FIRST_COORDINATE);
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
    int z = 0;

    switch (axis) {
      case X -> {
        x = 90;
        z = 90;
        if (alongFirst) {
          y = part == ChainDriveBlock.Part.END ? 0 : 180;
        }else {
          y = part == ChainDriveBlock.Part.END ? -90 : 90;
        }
      }
      case Y -> {
        x = 90;
        if (alongFirst) {
          if (part == ChainDriveBlock.Part.END)
            z = 180;
        } else {
          y = part == ChainDriveBlock.Part.END ? 270 : 90;
        }
      }
      case Z -> {
        if (alongFirst) {
          if (part == ChainDriveBlock.Part.END)
            y = 180;
        } else
          z = part == ChainDriveBlock.Part.END ? 90 : -90;
      }
    }


    return new Rotation(Math.floorMod(x, 360), Math.floorMod(y, 360), Math.floorMod(z, 360));
  }
}
