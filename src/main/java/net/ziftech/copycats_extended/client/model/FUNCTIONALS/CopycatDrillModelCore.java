package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

import net.ziftech.copycats_extended.block.FunctionalCopycats.DRILL.CopycatDrillBlock;

public class CopycatDrillModelCore extends CopycatModelCore {
  private static final String ORIGINAL_KEY = "original";

  private final BakedModel originalGroup;
  private final BakedModel copycatGroup;

  public CopycatDrillModelCore(BakedModel originalGroup, BakedModel copycatGroup) {
    this.originalGroup = originalGroup;
    this.copycatGroup = copycatGroup;
  }

  @Override
  public void registerModels(List<ModelEntry> entries) {
    entries.add(new ModelEntry(
      ORIGINAL_KEY,
      (state, material) -> originalGroup,
      this,
      EntryType.STATIC
    ));

    entries.add(new ModelEntry(
      MATERIAL_KEY,
      (state, material) -> copycatGroup,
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
    Direction facing = state.getValue(CopycatDrillBlock.FACING);

    if (ORIGINAL_KEY.equals(key)) {
      context.assemblePiece(
        AssemblyTransform.IDENTITY,
        vec3(0, 0, 0),
        aabb(16, 16, 16),
        cull(0),
        getFacingTransform(facing)
      );
    } else if (MATERIAL_KEY.equals(key)) {
      context.assemblePiece(
        getFacingAssemblyTransform(facing),
        vec3(0, 0, 0),
        aabb(16, 16, 16),
        cull(0)
      );
    }
  }

  private static QuadTransform getFacingTransform(Direction facing) {
    return switch (facing) {
      case DOWN -> (quad, sprite) -> {
        quad.flipY(true);
        return true;
      };
      case UP -> (quad, sprite) -> true;
      case NORTH -> rotate(pivot(8, 8, 8), angle(-90, 0, 0));
      case SOUTH -> rotate(pivot(8, 8, 8), angle(90, 0, 0));
      case WEST -> rotate(pivot(8, 8, 8), angle(0, 0, 90));
      case EAST -> rotate(pivot(8, 8, 8), angle(0, 0, -90));
    };
  }

  private static AssemblyTransform getFacingAssemblyTransform(Direction facing) {
    return switch (facing) {
      case DOWN -> transform -> transform.flipY(true);
      case UP -> transform -> {};
      case NORTH -> transform -> transform.rotateX(90);
      case SOUTH -> transform -> transform.rotateX(-90);
      case WEST -> transform -> transform.rotateZ(-90);
      case EAST -> transform -> transform.rotateZ(90);
    };
  }
}
