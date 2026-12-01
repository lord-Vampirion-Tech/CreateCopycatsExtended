package net.ziftech.copycats_extended.client.model;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.simibubi.create.AllBlocks;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatDepotModelCore extends CopycatModelCore {
  private static final String ORIGINAL_KEY = "original";

  @Override
  public void registerModels(List<ModelEntry> entries) {
    entries.add(new ModelEntry(ORIGINAL_KEY,
      (state, material) -> Minecraft.getInstance().getBlockRenderer()
        .getBlockModel(AllBlocks.DEPOT.get().defaultBlockState()),
      this, EntryType.STATIC));
    entries.add(new ModelEntry(MATERIAL_KEY, ModelGetter.MATERIAL, this, EntryType.COPYCAT));
  }

  @Override
  public void emitCopycatQuads(String key, BlockState state, CopycatRenderContext context, BlockState material) {
    AssemblyTransform transform = t -> {};
    if (ORIGINAL_KEY.equals(key)) {
      context.assemblePiece(transform, vec3(0, 0, 0), aabb(16, 16, 16), cull(0));
    } else if (MATERIAL_KEY.equals(key)) {
      emitCopycat(context, transform);
    }
  }

  private void emitCopycat(CopycatRenderContext context, AssemblyTransform transform) {
  }
}
