package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import com.simibubi.create.AllBlocks;

import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatDepotModelCore extends CopycatFunctionalModelCore {

  @Override
  protected BlockState getOriginalState(BlockState state) {
    return AllBlocks.DEPOT.get().defaultBlockState();
  }

  @Override
  protected AssemblyTransform getTransform(BlockState state) {
    return t -> {};
  }

  @Override
  protected void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    context.assemblePiece(transform, vec3(0, 0, 0), aabb(16, 16, 16), cull(0));
  }

  @Override
  protected void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
  }
}
