package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

import com.simibubi.create.content.kinetics.saw.SawBlock;

import net.ziftech.copycats_extended.client.model.BlockbenchGroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatSawModelCore extends CopycatFunctionalModelCore {
  private static final Set<String> ORIGINAL_EMIT_LOGGED = ConcurrentHashMap.newKeySet();
  private final BakedModel originalGroup;
  private final List<BlockbenchGroupModel.Piece> copycatPieces;

  public CopycatSawModelCore(
    BakedModel originalGroup,
    List<BlockbenchGroupModel.Piece> copycatPieces
  ) {
    this.originalGroup = originalGroup;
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
  protected AssemblyTransform getTransform(BlockState state) {
    return AssemblyTransform.IDENTITY;
  }

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    String orientation = SawBlock.isHorizontal(state) ? "HORIZONTAL" : "VERTICAL";
    if (ORIGINAL_EMIT_LOGGED.add(orientation)) {
      System.out.println("[CCE][SAW] emitOriginal called"
        + " | orientation=" + orientation
        + " | state=" + state
        + " | originalGroup=" + originalGroup.getClass().getName());
    }

    context.assemblePiece(
      AssemblyTransform.IDENTITY,
      vec3(0, 0, 0),
      aabb(16, 16, 16),
      cull(0),
      (quad, sprite) -> true
    );
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    for (BlockbenchGroupModel.Piece piece : copycatPieces) {
      context.assemblePiece(
        AssemblyTransform.IDENTITY,
        vec3(piece.x(), piece.y(), piece.z()),
        aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
          .move(piece.x(), piece.y(), piece.z()),
        cull(piece.cullMask()),
        manualCull((lightFace, previousCullFace) -> piece.cullFaces().get(lightFace))
      );
    }
  }
}
