package net.ziftech.copycats_extended.client.model;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DEPLOYER.CopycatDeployerBlock;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

public class CopycatDeployerModelCore extends CopycatModelCore {
  private static final String ORIGINAL_KEY = "original";

  @Override
  public void registerModels(List<ModelEntry> entries) {
    entries.add(new ModelEntry(ORIGINAL_KEY, (state, material) -> getOriginalModel(state), this, EntryType.STATIC));
    entries.add(new ModelEntry(MATERIAL_KEY, ModelGetter.MATERIAL, this, EntryType.COPYCAT));
  }

  private static net.minecraft.client.resources.model.BakedModel getOriginalModel(BlockState state) {
    BlockState originalState = AllBlocks.DEPLOYER.get().defaultBlockState()
      .setValue(DeployerBlock.FACING, state.getValue(CopycatDeployerBlock.FACING))
      .setValue(DeployerBlock.AXIS_ALONG_FIRST_COORDINATE,
        state.getValue(CopycatDeployerBlock.AXIS_ALONG_FIRST_COORDINATE));
    return Minecraft.getInstance().getBlockRenderer().getBlockModel(originalState);
  }

  private AssemblyTransform getTransform(BlockState state) {
    Direction facing = state.getValue(DeployerBlock.FACING);
    boolean alongFirst = state.getValue(DeployerBlock.AXIS_ALONG_FIRST_COORDINATE);
    int x = 0;
    int y = 0;

    if (!alongFirst) {
      switch (facing) {
        case DOWN -> { x = 270; y = 90; }
        case EAST -> y = 270;
        case NORTH -> y = 180;
        case UP -> { x = 90; y = 90; }
        case WEST -> y = 90;
        default -> {}
      }
    } else {
      switch (facing) {
        case DOWN -> x = 270;
        case EAST -> y = 270;
        case NORTH -> y = 180;
        case UP -> x = 90;
        case WEST -> y = 90;
        default -> {}
      }
    }

    final int rotationX = x;
    final int rotationY = y;
    return t -> {
      if (rotationX != 0)
        t.rotateX(rotationX);
      if (rotationY != 0)
        t.rotateY(rotationY);
    };
  }

  @Override
  public void emitCopycatQuads(String key, BlockState state, CopycatRenderContext context, BlockState material) {
    AssemblyTransform transform = getTransform(state);
    if (ORIGINAL_KEY.equals(key)) {
      context.assemblePiece(transform, vec3(0, 0, 0), aabb(16, 16, 16), cull(0));
    } else if (MATERIAL_KEY.equals(key)) {
      emitCopycat(context, transform);
    }
  }

  private void emitCopycat(CopycatRenderContext context, AssemblyTransform transform) {
  }
}
