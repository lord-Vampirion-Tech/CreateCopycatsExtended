
package net.ziftech.copycats_extended.client.model;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.saw.SawBlock;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.SAW.CopycatSawBlock;

import java.util.List;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;
import static com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace.*;

public class CopycatSawModelCore extends CopycatModelCore {

  private static final String ORIGINAL_KEY = "original";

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

  private static net.minecraft.client.resources.model.BakedModel getOriginalModel(
    BlockState state
  ) {
    BlockState originalState = AllBlocks.MECHANICAL_SAW.get()
      .defaultBlockState()
      .setValue(SawBlock.FACING,
        state.getValue(CopycatSawBlock.FACING))
      .setValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE,
        state.getValue(CopycatSawBlock.AXIS_ALONG_FIRST_COORDINATE))
      .setValue(SawBlock.FLIPPED,
        state.getValue(CopycatSawBlock.FLIPPED));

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
    AssemblyTransform transform = getTransform(state);

    if (ORIGINAL_KEY.equals(key)) {
      emitOriginal(context, state, transform);
    } else if (MATERIAL_KEY.equals(key)) {
      emitCopycat(context, state, transform);
    }
  }

  private AssemblyTransform getTransform(BlockState state) {
    Direction facing = state.getValue(SawBlock.FACING);
    boolean alongFirst = state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE);
    boolean flipped = state.getValue(SawBlock.FLIPPED);

    return t -> {
      if (facing.getAxis().isHorizontal()) {
        switch (facing) {
          case SOUTH -> {
          }
          case WEST -> t.rotateY(90);
          case NORTH -> t.rotateY(180);
          case EAST -> t.rotateY(270);
          default -> {
          }
        }
        return;
      }

      if (facing == Direction.DOWN)
        t.rotateX(180);

      if (alongFirst)
        t.rotateY(flipped ? 90 : 270);
      else if (flipped)
        t.rotateY(180);
    };
  }

  private void emitOriginal(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    if (SawBlock.isHorizontal(state)) {
      emitHorizontal(context, transform);
    } else {
      emitVertical(context, transform);
    }
  }

  private void emitHorizontal(CopycatRenderContext context, AssemblyTransform transform) {
    // Bottom [0, 0, 0] -> [16, 2, 12]
    piece(context, transform, 0, 0, 0, 16, 2, 12);

    // Top [0, 14, 0] -> [16, 16, 12]
    piece(context, transform, 0, 14, 0, 16, 16, 12);

    // Back [0, 2, 0] -> [2, 14, 2]
    piece(context, transform, 0, 2, 0, 2, 14, 2);

    // Inner [0, 2, 2] -> [16, 14, 11.025]
    piece(context, transform, 0, 2, 2, 16, 14, 11.025);

    // Back [14, 2, 0] -> [16, 14, 2]
    piece(context, transform, 14, 2, 0, 16, 14, 2);

    // Back [2, 2, 0.95] -> [14, 14, 1.95]
    piece(context, transform, 2, 2, 0.95, 14, 14, 1.95);
  }
  private void emitVertical(CopycatRenderContext context, AssemblyTransform transform) {
    // Bottom [0, 0, 0] -> [16, 2, 16]
    piece(context, transform, 0, 0, 0, 16, 2, 16);

    // Inner [2, 2, 0.95] -> [14, 12, 15.05]
    piece(context, transform, 2, 2, 0.95, 14, 12, 15.05);

    // Side [0, 2, 0] -> [2, 12, 16]
    piece(context, transform, 0, 2, 0, 2, 12, 16);

    // Side2 [14, 2, 0] -> [16, 12, 16]
    piece(context, transform, 14, 2, 0, 16, 12, 16);

    // Top [0, 12, 1.95] -> [16, 13, 14.05]
    piece(context, transform, 0, 12, 1.95, 16, 13, 14.05);
  }

  private void emitCopycat(
    CopycatRenderContext context,
    BlockState state,
    AssemblyTransform transform
  ) {
    // Copycat geometry will be added here.
  }

  private void piece(
    CopycatRenderContext context,
    AssemblyTransform transform,
    double x1,
    double y1,
    double z1,
    double x2,
    double y2,
    double z2
  ) {
    context.assemblePiece(
      transform,
      vec3(x1, y1, z1),
      aabb(x2 - x1, y2 - y1, z2 - z1)
        .move(x1, y1, z1),
      cull(0)
    );
  }
}
