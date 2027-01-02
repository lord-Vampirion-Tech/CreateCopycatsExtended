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
    private Rotation {
      x = Math.floorMod(x, 360);
      y = Math.floorMod(y, 360);
      z = Math.floorMod(z, 360);
    }
  }

  public static QuadTransform getOriginalRotation(BlockState state) {
    Rotation rotation = getRotation(state);
    return rotate(
      pivot(8, 8, 8),
      angle(-rotation.x(), -rotation.y(), -rotation.z())
    );
  }

  public static AssemblyTransform getCopycatRotation(BlockState state) {
    Rotation rotation = getRotation(state);
    return transform -> {
      transform.rotateX(rotation.x());
      transform.rotateY(rotation.y());
      transform.rotateZ(rotation.z());
    };
  }

  private static Rotation getRotation(BlockState state) {
    Axis axis = state.getValue(ChainDriveBlock.AXIS);
    boolean alongFirst = state.getValue(ChainDriveBlock.CONNECTED_ALONG_FIRST_COORDINATE);
    ChainDriveBlock.Part part = state.getValue(ChainDriveBlock.PART);

    boolean end = part == ChainDriveBlock.Part.END;
    boolean start = part == ChainDriveBlock.Part.START;

    if (axis == Axis.Z && alongFirst
      && (part == ChainDriveBlock.Part.START || part == ChainDriveBlock.Part.END)) {
      end = !end;
    }

    return switch (axis) {
      case X -> new Rotation(
        90,
        alongFirst ? (end ? 0 : 180) : (end ? -90 : 90),
        90
      );

      case Y -> new Rotation(
        alongFirst ? (end ? 270 : 90) : 90,
        alongFirst ? 0 : (end ? 270 : 90),
        alongFirst && end ? 180 : 0
      );

      case Z -> new Rotation(
        0, 0, alongFirst ? (end ? 0 : 180) : (start ? -90 : 90)
      );

//      case Z -> new Rotation(
//        alongFirst && start ? 180 : 0,
//        alongFirst && end ? 180 : 0,
//        !alongFirst ? (end ? 90 : -90) : 0
//      );
    };
  }
}
