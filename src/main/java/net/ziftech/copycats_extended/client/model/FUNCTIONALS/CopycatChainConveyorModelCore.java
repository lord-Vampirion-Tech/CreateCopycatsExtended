package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR.CopycatChainConveyorBlock;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.MoveMetadata;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.Piece;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatChainConveyorModelCore extends _CopycatFunctionalModelCore {
  public CopycatChainConveyorModelCore(GroupModel groups) {
    super(groups, CopycatChainConveyorBlock.TRUE_UV, null, null);
  }

  @Override
  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    boolean trueUv = trueUvProperty != null && state.getValue(trueUvProperty);

    for (Piece piece : groups.copycatPieces()) {
      var offset = vec3(piece.x(), piece.y(), piece.z());
      boolean hasElementRotation = piece.rotationAxis() != null;
      double sourceX = clampSelection(hasElementRotation ? piece.originX() : piece.x(), piece.sizeX());
      double sourceY = clampSelection(hasElementRotation ? piece.originY() : piece.y(), piece.sizeY());
      double sourceZ = clampSelection(hasElementRotation ? piece.originZ() : piece.z(), piece.sizeZ());

      MoveMetadata move = piece.metadata().move();
      double moveX = move == null ? sourceX : move.x();
      double moveY = move == null ? sourceY : move.y();
      double moveZ = move == null ? sourceZ : move.z();

      var selection = aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
        .move(moveX, moveY, moveZ);

      context.assemblePiece(
        AssemblyTransform.IDENTITY,
        offset,
        selection,
        cull(piece.cullMask()),
        piece.rotationTransform(trueUv)
      );
    }
  }

  private static double clampSelection(double position, double size) {
    return Math.max(0, Math.min(position, 16 - size));
  }
}
