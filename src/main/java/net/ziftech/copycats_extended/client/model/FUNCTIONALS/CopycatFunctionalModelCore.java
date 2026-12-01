package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public abstract class CopycatFunctionalModelCore extends CopycatModelCore {
  protected static final String ORIGINAL_KEY = "original";

  protected abstract BlockState getOriginalState(BlockState state);

  protected abstract AssemblyTransform getTransform(BlockState state);

  protected abstract void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  );

  protected abstract void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  );

  @Override
  public void registerModels(List<ModelEntry> entries) {
    entries.add(new ModelEntry(
      ORIGINAL_KEY,
      (state, material) -> getOriginalModel(state),
      this,
      EntryType.STATIC
    ));

    entries.add(new ModelEntry(
      MATERIAL_KEY,
      ModelGetter.MATERIAL,
      this,
      EntryType.COPYCAT
    ));
  }

  private BakedModel getOriginalModel(BlockState state) {
    return Minecraft.getInstance()
      .getBlockRenderer()
      .getBlockModel(getOriginalState(state));
  }

  @Override
  public void emitCopycatQuads(
    String key,
    BlockState state,
    CopycatRenderContext context,
    BlockState material
  ) {
    AssemblyTransform transform = getTransform(state);

    if (ORIGINAL_KEY.equals(key)) {
      emitOriginal(context, state, transform);
    } else if (MATERIAL_KEY.equals(key)) {
      emitCopycat(context, state, transform);
    }
  }

  protected void piece(
    CopycatRenderContext context,
    AssemblyTransform transform,
    int cullFacing,
    double x, double y, double z,
    double sizeX, double sizeY, double sizeZ
  ) {
    piece(
      context, transform, cullFacing,
      x, y, z,
      x, y, z,
      sizeX, sizeY, sizeZ
    );
  }

  protected void piece(
    CopycatRenderContext context,
    AssemblyTransform transform,
    int cullFacing,
    double x, double y, double z,
    double posX, double posY, double posZ,
    double sizeX, double sizeY, double sizeZ
  ) {
    context.assemblePiece(
      transform,
      vec3(posX, posY, posZ),
      aabb(sizeX, sizeY, sizeZ).move(x, y, z),
      cull(cullFacing)
    );
  }
}
