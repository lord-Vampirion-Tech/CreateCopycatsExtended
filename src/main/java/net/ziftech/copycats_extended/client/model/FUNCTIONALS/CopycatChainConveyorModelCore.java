package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.GroupModel;
import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel.Piece;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatChainConveyorModelCore extends _CopycatFunctionalModelCore {
  public CopycatChainConveyorModelCore(GroupModel groups) {
    super(groups, null, null);
  }

  @Override
  public void emitCopycatQuads(
    String key,
    BlockState state,
    CopycatRenderContext context,
    BlockState material
  ) {
    if (ORIGINAL_KEY.equals(key)) {
      super.emitCopycatQuads(key, state, context, material);
    } else if (MATERIAL_KEY.equals(key)) {
      emitCopycat(context, state);
    }
  }

  @Override
  protected void emitCopycat(CopycatRenderContext context, BlockState state) {
    for (Piece piece : groups.copycatPieces()) {
      var offset = vec3(piece.pos_x(), piece.pos_y(), piece.pos_z());
      var selection = aabb(piece.size_x(), piece.size_y(), piece.size_z());
      var selection_offset = selection.move(piece.move_x(), piece.move_y(), piece.move_z());

      context.assemblePiece(
        AssemblyTransform.IDENTITY,
        offset,
        selection_offset,
        cull(piece.cullMask()),
        piece.transform(false)
      );
    }
  }

}
