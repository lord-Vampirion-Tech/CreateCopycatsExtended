package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.ziftech.copycats_extended.client.model.Blockbench_GroupModel;

import static com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

public abstract class CopycatFunctionalModelCore extends CopycatModelCore {
  protected static final String ORIGINAL_KEY = "original";

  protected static void assembleTrueUvPiece(
    CopycatRenderContext context,
    AssemblyTransform transform,
    Blockbench_GroupModel.Piece piece
  ) {
    assembleTrueUvPiece(context, transform, piece, piece.cullMask());
  }

  protected static void assembleTrueUvPiece(
    CopycatRenderContext context,
    AssemblyTransform transform,
    Blockbench_GroupModel.Piece piece,
    int cullMask
  ) {
    var offset = vec3(piece.x(), piece.y(), piece.z());
    var selection = aabb(piece.sizeX(), piece.sizeY(), piece.sizeZ())
      .move(piece.originX(), piece.originY(), piece.originZ());

    System.out.printf(
      java.util.Locale.ROOT,
      "[CCE][UV-TRACE][TRUE-UV-MOVE] element=%s index=%d elementFrom=(%.3f,%.3f,%.3f) rotationOrigin=(%.3f,%.3f,%.3f) move=(%.3f,%.3f,%.3f) size=(%.3f,%.3f,%.3f)%n",
      piece.elementName(),
      piece.elementIndex(),
      piece.x(),
      piece.y(),
      piece.z(),
      piece.originX(),
      piece.originY(),
      piece.originZ(),
      piece.originX() / 16.0,
      piece.originY() / 16.0,
      piece.originZ() / 16.0,
      piece.sizeX(),
      piece.sizeY(),
      piece.sizeZ()
    );

    context.assemblePiece(
      transform,
      offset,
      selection,
      cull(cullMask)
    );
  }

  protected abstract BlockState getOriginalState(BlockState state);
  protected abstract void emitOriginal(
    CopycatRenderContext context,
    BlockState state
  );

  protected abstract void emitCopycat(
    CopycatRenderContext context,
    BlockState state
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

  protected BakedModel getOriginalModel(BlockState state) {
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

    if (ORIGINAL_KEY.equals(key)) {
      emitOriginal(context, state);
    } else if (MATERIAL_KEY.equals(key)) {
      emitCopycat(context, state);
    }
  }
}
