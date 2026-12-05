package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableVec3;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadUVUpdate;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatDrillModelCore extends CopycatFunctionalModelCore {
  private final BakedModel originalGroup;
  private final List<Blockbench_GroupModel.Piece> originalPieces;
  private final List<Blockbench_GroupModel.Piece> copycatPieces;

  private static final AssemblyTransform[] TRANSFORMS = {
    t -> t.flipY(true), // DOWN
    t -> {
    }, // UP
    t -> t.rotateX(90), // NORTH
    t -> {
      t.rotateX(-90);
      t.rotateZ(180);
    }, // SOUTH
    t -> {
      t.rotateZ(-90);
      t.rotateX(90);
    }, // WEST
    t -> {
      t.rotateZ(90);
      t.rotateX(90);
    } // EAST
  };

  public CopycatDrillModelCore(
    BakedModel originalGroup,
    List<Blockbench_GroupModel.Piece> originalPieces,
    List<Blockbench_GroupModel.Piece> copycatPieces
  ) {
    this.originalGroup = originalGroup;
    this.originalPieces = originalPieces;
    this.copycatPieces = copycatPieces;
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
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state
  ) {
    Direction facing = state.getValue(CopycatDrillBlock.FACING);
    AssemblyTransform facingTransform = TRANSFORMS[facing.ordinal()];

    for (Blockbench_GroupModel.Piece piece : originalPieces) {
      context.assemblePiece(
        facingTransform,
        vec3(piece.x(), piece.y(), piece.z()),
        aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
          .move(piece.x(), piece.y(), piece.z()),
        cull(piece.cullMask()),
        (quad, sprite) -> updateOriginalUV(quad, sprite, facingTransform)
      );
    }
  }

  private static boolean updateOriginalUV(
    com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableQuad quad,
    TextureAtlasSprite sprite,
    AssemblyTransform transform
  ) {
    List<MutableVec3> originalPositions = quad.vertices.stream()
      .map(vertex -> vertex.xyz.copy())
      .toList();

    for (var vertex : quad.vertices) {
      transform.apply(vertex.xyz);
    }

    QuadUVUpdate.updateUV(quad, sprite, originalPositions);

    for (int i = 0; i < quad.vertices.size(); i++) {
      MutableVec3 original = originalPositions.get(i);
      quad.vertices.get(i).xyz.set(original.x, original.y, original.z);
    }

    return true;
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state
  ) {
    Direction facing = state.getValue(CopycatDrillBlock.FACING);
    AssemblyTransform facingTransform = TRANSFORMS[facing.ordinal()];

    for (Blockbench_GroupModel.Piece piece : copycatPieces) {
      context.assemblePiece(
        facingTransform,
        vec3(piece.x(), piece.y(), piece.z()),
        aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
          .move(piece.x(), piece.y(), piece.z()),
        cull(piece.cullMask())
      );
    }
  }
}
