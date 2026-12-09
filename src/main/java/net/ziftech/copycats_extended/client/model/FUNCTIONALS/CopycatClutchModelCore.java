package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.simibubi.create.content.kinetics.transmission.ClutchBlock;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.CLUTCH.CopycatClutch;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatClutchModelCore extends CopycatFunctionalModelCore {
  private final BakedModel originalUnpowered;
  private final BakedModel originalPowered;
  private final int originalCullMask;
  private final List<Blockbench_GroupModel.Piece> originalPieces;
  private final List<Blockbench_GroupModel.Piece> copycatPieces;

  public CopycatClutchModelCore(
    BakedModel originalUnpowered,
    BakedModel originalPowered,
    List<Blockbench_GroupModel.Piece> originalPieces,
    List<Blockbench_GroupModel.Piece> copycatPieces
  ) {
    this.originalUnpowered = originalUnpowered;
    this.originalPowered = originalPowered;
    this.originalCullMask = originalPieces.stream()
      .mapToInt(Blockbench_GroupModel.Piece::cullMask)
      .reduce(-1, (a, b) -> a & b);
    this.copycatPieces = copycatPieces;
    this.originalPieces = originalPieces;
  }

  private static QuadTransform getOriginalRotation(BlockState state) {
    Direction.Axis axis = state.getValue(ClutchBlock.AXIS);
    return rotate(
      pivot(8, 8, 8),
      angle(axis == Direction.Axis.Z ? 0 : 90, 0, axis == Direction.Axis.Y ? 0 : 90)
    );
  }

  @Override
  protected BlockState getOriginalState(BlockState state) {
    return state;
  }

  @Override
  protected BakedModel getOriginalModel(BlockState state) {
    return state.getValue(ClutchBlock.POWERED) ? originalPowered : originalUnpowered;
  }

  @Override
  protected void emitOriginal(CopycatRenderContext context, BlockState state) {
    double minX = copycatPieces.stream()
      .mapToDouble(Blockbench_GroupModel.Piece::x)
      .min()
      .orElse(0);

    double minY = originalPieces.stream()
      .mapToDouble(Blockbench_GroupModel.Piece::y)
      .min()
      .orElse(0);

    double minZ = originalPieces.stream()
      .mapToDouble(Blockbench_GroupModel.Piece::z)
      .min()
      .orElse(0);

    double maxX = originalPieces.stream()
      .mapToDouble(piece -> piece.x() + piece.sizeX())
      .max()
      .orElse(16);

    double maxY = originalPieces.stream()
      .mapToDouble(piece -> piece.y() + piece.sizeY())
      .max()
      .orElse(16);

    double maxZ = originalPieces.stream()
      .mapToDouble(piece -> piece.z() + piece.sizeZ())
      .max()
      .orElse(16);

    context.assemblePiece(
      AssemblyTransform.IDENTITY,
      vec3(-2, -2, 0),
      aabb(20, 20, 16).move(-2, -2, 0),
      cull(originalCullMask),
      getOriginalRotation(state)
    );
  }

  @Override
  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    boolean trueUv = state.getValue(CopycatClutch.TRUE_UV);

    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      var offset = vec3(piece.x(), piece.y(), piece.z());
      var selection = aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ()).move(piece.x(), piece.y(), piece.z());
      AssemblyTransform transform = t -> {
        Direction.Axis axis = state.getValue(ClutchBlock.AXIS);
        t.rotateX(axis == Direction.Axis.Z ? 0 : 90);
        t.rotateZ(axis == Direction.Axis.Y ? 0 : 90);
      };


      if (trueUv) {
        CopycatFunctionalModelCore.assembleTrueUvPiece(context, transform, piece, 0);
      } else {
        context.assemblePiece(
          transform,
          offset,
          selection,
//          cull(piece.cullMask())
          cull(0)
        );
      }
    }
  }
}
