
package net.ziftech.copycats_extended.client.model;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;

import java.util.List;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatDrillModelCore extends CopycatModelCore {

  private static final AssemblyTransform[] TRANSFORMS = {
    t -> t.flipY(true), // DOWN
    t -> {}, // UP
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

  private static final String ORIGINAL_KEY = "original";

  private static final ResourceLocation ORIGINAL_MODEL_ID =
    ResourceLocation.fromNamespaceAndPath(
      "create",
      "block/mechanical_drill/block"
    );

  private static final ModelResourceLocation ORIGINAL_MODEL =
    ModelResourceLocation.standalone(ORIGINAL_MODEL_ID);

  @Override
  public void registerModels(List<ModelEntry> entries) {
    entries.add(new ModelEntry(
      ORIGINAL_KEY,
      (state, material) ->
        Minecraft.getInstance()
          .getModelManager()
          .getModel(ORIGINAL_MODEL),
      this,
      EntryType.STATIC
    ));
  }

  @Override
  public void emitCopycatQuads(
    String key,
    BlockState state,
    CopycatRenderContext context,
    BlockState material
  ) {
    if (!ORIGINAL_KEY.equals(key))
      return;

    AssemblyTransform transform =
      TRANSFORMS[state.getValue(CopycatDrillBlock.FACING).ordinal()];

    // Body
    piece(context, transform, 2, 0.95, 2, 12, 8.1, 12);

    // Bottom
    piece(context, transform, 0, 0, 14, 16, 10, 2);

    // Top
    piece(context, transform, 0, 0, 0, 16, 10, 2);

    // Side Left
    piece(context, transform, 0, 0, 2, 2, 10, 12);

    // Side Right
    piece(context, transform, 14, 0, 2, 2, 10, 12);
  }

  private void piece(
    CopycatRenderContext context,
    AssemblyTransform transform,
    double x,
    double y,
    double z,
    double sizeX,
    double sizeY,
    double sizeZ
  ) {
    context.assemblePiece(
      transform,
      vec3(x, y, z),
      aabb(sizeX, sizeY, sizeZ).move(x, y, z),
      cull(0)
    );
  }
}
