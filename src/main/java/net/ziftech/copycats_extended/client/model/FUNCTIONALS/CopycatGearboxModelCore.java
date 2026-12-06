package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.GEARBOX.CopycatGearboxBlock;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatGearboxModelCore extends CopycatFunctionalModelCore {
  private final BakedModel originalGroup;
  private final int originalCullMask;
  private final List<Blockbench_GroupModel.Piece> copycatPieces;

  public CopycatGearboxModelCore(
    BakedModel originalGroup,
    List<Blockbench_GroupModel.Piece> originalPieces,
    List<Blockbench_GroupModel.Piece> copycatPieces
  ) {
    this.originalGroup = originalGroup;
    this.originalCullMask = originalPieces.stream()
      .mapToInt(Blockbench_GroupModel.Piece::cullMask)
      .reduce(-1, (a, b) -> a & b);
    this.copycatPieces = copycatPieces;
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    Direction.Axis axis = state.getValue(GearboxBlock.AXIS);
    return rotate(
      pivot(8, 8, 8),
      angle(axis == Direction.Axis.Y ? 0 : 90,
        axis == Direction.Axis.X ? 90 : axis == Direction.Axis.Z ? 180 : 0, 0)
    );
  }

  @Override
  protected BlockState getOriginalState(BlockState state) {
    return state;
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return originalGroup;
  }

  @Override
  protected void emitOriginal(CopycatRenderContext context, BlockState state) {
    context.assemblePiece(
      AssemblyTransform.IDENTITY,
      vec3(0, 0, 0),
      aabb(16, 16, 16),
      cull(originalCullMask),
      getOriginalRotation(state)
    );
  }

  @Override
  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    boolean trueUv = state.getValue(CopycatGearboxBlock.TRUE_UV);

    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      var offset = vec3(piece.x(), piece.y(), piece.z());
      var selection = aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
        .move(piece.x(), piece.y(), piece.z());

      if (trueUv) {
        CopycatFunctionalModelCore.assembleTrueUvPiece(context, transform -> {
          Direction.Axis axis = state.getValue(GearboxBlock.AXIS);
          transform.rotateX(axis == Direction.Axis.Y ? 0 : 90);
          transform.rotateY(axis == Direction.Axis.X ? 90 : axis == Direction.Axis.Z ? 180 : 0);
        }, piece, 0);
      } else {
        context.assemblePiece(
          transform -> {
            Direction.Axis axis = state.getValue(GearboxBlock.AXIS);
            transform.rotateX(axis == Direction.Axis.Y ? 0 : 90);
            transform.rotateY(axis == Direction.Axis.X ? 90 : axis == Direction.Axis.Z ? 180 : 0);
          },
          offset,
          selection,
          cull(piece.cullMask() )
        );
      }
    }
  }
}