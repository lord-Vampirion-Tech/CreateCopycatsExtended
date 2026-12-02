package net.ziftech.copycats_extended.client.model.TEST_FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.CopycatsExtended;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public abstract class TEST_CopycatFunctionalModelCore extends CopycatModelCore {
  public static final ModelResourceLocation TEST_ORIGINAL_MODEL = ModelResourceLocation.standalone(
    ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "block/test_drill_original")
  );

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
      "TEST_original",
      (state, material) -> Minecraft.getInstance().getModelManager().getModel(TEST_ORIGINAL_MODEL),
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

  @Override
  public void emitCopycatQuads(
    String key,
    BlockState state,
    CopycatRenderContext context,
    BlockState material
  ) {
    AssemblyTransform transform = getTransform(state);

    if ("TEST_original".equals(key)) {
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
    context.assemblePiece(
      transform,
      vec3(x, y, z),
      aabb(sizeX, sizeY, sizeZ).move(x, y, z),
      cull(cullFacing)
    );
  }
}
