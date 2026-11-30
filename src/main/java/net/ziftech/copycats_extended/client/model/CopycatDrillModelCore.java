
package net.ziftech.copycats_extended.client.model;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.drill.DrillBlock;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;

import java.util.List;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.*;
import static net.ziftech.copycats_extended.utility.QuadTransformHelper.notFace;

public class CopycatDrillModelCore extends CopycatModelCore {

  private static final String ORIGINAL_KEY = "original";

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

  private static net.minecraft.client.resources.model.BakedModel getOriginalModel(BlockState state) {
    BlockState originalState = AllBlocks.MECHANICAL_DRILL.get()
      .defaultBlockState()
      .setValue(DrillBlock.FACING, state.getValue(CopycatDrillBlock.FACING));

    return Minecraft.getInstance()
      .getBlockRenderer()
      .getBlockModel(originalState);
  }

  @Override
  public void emitCopycatQuads(
    String key,
    BlockState state,
    CopycatRenderContext context,
    BlockState material
  ) {
    Direction facing = state.getValue(CopycatDrillBlock.FACING);
    AssemblyTransform transform = TRANSFORMS[facing.ordinal()];

    if (ORIGINAL_KEY.equals(key)) {
      emitOriginal(context, transform);
    } else if (MATERIAL_KEY.equals(key)) {
      emitCopycat(context, transform);
    }
  }

  private void emitOriginal(CopycatRenderContext context, AssemblyTransform transform) {
    piece(context, transform, 0, 2, 7, 2, 12, 3, 12);

    piece(context, transform, UP, 4, 1, 5, 8, 7, 6);
    piece(context, transform, UP, 5, 1, 4, 6, 7, 8);

    piece(context, transform, UP, 3, 7, 14, 10, 1, 2);
    piece(context, transform, UP, 3, 7, 0, 10, 1, 2);
    piece(context, transform, UP, 0, 7, 3, 2, 1, 10);
    piece(context, transform, UP, 14, 7, 3, 2, 1, 10);

    piece(context, transform, UP, 4, 1, 5, 4, 0, 5, 1, 1, 6);
    piece(context, transform, UP, 4, 1, 5, 11, 0, 5, 1, 1, 6);
    piece(context, transform, UP, 5, 1, 4, 5, 0, 4, 6, 1, 1);
    piece(context, transform, UP, 5, 1, 4, 5, 0, 11, 6, 1, 1);

    piece(context, transform, 0, 0, 8, 0, 16, 2, 16);
  }

  private void emitCopycat(CopycatRenderContext context, AssemblyTransform transform) {
    piece(context, transform, notFace(NORTH, DOWN), 5, 0, 0, 6, 7, 4);
    piece(context, transform, notFace(SOUTH, DOWN), 5, 0, 12, 6, 7, 4);
    piece(context, transform, notFace(WEST, DOWN), 0, 0, 5, 4, 7, 6);
    piece(context, transform, notFace(EAST, DOWN), 12, 0, 5, 4, 7, 6);

    piece(context, transform, notFace(DOWN, WEST, NORTH), 0, 0, 0, 5, 7, 5);
    piece(context, transform, notFace(DOWN, WEST, SOUTH), 0, 0, 11, 5, 7, 5);
    piece(context, transform, notFace(DOWN, EAST, NORTH), 11, 0, 0, 5, 7, 5);
    piece(context, transform, notFace(DOWN, EAST, SOUTH), 11, 0, 11, 5, 7, 5);

    piece(context, transform, notFace(WEST, NORTH), 0, 7, 0, 3, 1, 3);
    piece(context, transform, notFace(WEST, SOUTH), 0, 7, 13, 3, 1, 3);
    piece(context, transform, notFace(EAST, NORTH), 13, 7, 0, 3, 1, 3);
    piece(context, transform, notFace(EAST, SOUTH), 13, 7, 13, 3, 1, 3);
  }

  private void piece(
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

  private void piece(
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
