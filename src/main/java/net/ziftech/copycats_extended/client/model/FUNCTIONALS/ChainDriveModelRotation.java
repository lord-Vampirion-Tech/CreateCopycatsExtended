package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableVec3;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;

import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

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
    Rotation rotation = getRotation(state, true);

    return (quad, sprite) -> {
      for (var vertex : quad.vertices) {
        MutableVec3 point = vertex.xyz;
        point.x -= 8;
        point.y -= 8;
        point.z -= 8;
        rotate(point, rotation);
        point.x += 8;
        point.y += 8;
        point.z += 8;
      }
      return true;
    };
  }

  public static AssemblyTransform getCopycatRotation(BlockState state) {
    Rotation rotation = getRotation(state, false);
    return transform -> {
      transform.rotateX(rotation.x());
      transform.rotateY(rotation.y());
      transform.rotateZ(rotation.z());
    };
  }

  private static void rotate(MutableVec3 point, Rotation rotation) {
    double x = point.x;
    double y = point.y;
    double z = point.z;

    if (rotation.x() != 0) {
      double angle = Math.toRadians(rotation.x());
      double sin = Math.sin(angle);
      double cos = Math.cos(angle);
      point.y = y * cos + z * sin;
      point.z = z * cos - y * sin;
      y = point.y;
      z = point.z;
    }

    if (rotation.y() != 0) {
      double angle = Math.toRadians(rotation.y());
      double sin = Math.sin(angle);
      double cos = Math.cos(angle);
      point.x = x * cos - z * sin;
      point.z = z * cos + x * sin;
      x = point.x;
      z = point.z;
    }

    if (rotation.z() != 0) {
      double angle = Math.toRadians(rotation.z());
      double sin = Math.sin(angle);
      double cos = Math.cos(angle);
      point.x = x * cos + y * sin;
      point.y = y * cos - x * sin;
    }
  }

  private static Rotation getRotation(BlockState state, boolean original) {
    Axis axis = state.getValue(ChainDriveBlock.AXIS);
    boolean alongFirst = state.getValue(ChainDriveBlock.CONNECTED_ALONG_FIRST_COORDINATE);
    ChainDriveBlock.Part part = state.getValue(ChainDriveBlock.PART);

    boolean end = part == ChainDriveBlock.Part.END;

    if (original && axis == Axis.Z && alongFirst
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
        0,
        alongFirst && end ? 180 : 0,
        !alongFirst ? (end ? 90 : -90) : 0
      );
    };
  }
}
