package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import java.util.List;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;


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

  protected final AssemblyTransform traceTransform(String part, AssemblyTransform transform) {
    return target -> {
      System.out.println("[CCE][MODEL-TRACE][APPLY] part=" + part
        + " target=" + target.getClass().getName());
      transform.apply(new TransformTraceTarget(part, target));
    };
  }

  private static final class TransformTraceTarget
    implements AssemblyTransform.Transformable<TransformTraceTarget> {
    private final String part;
    private final AssemblyTransform.Transformable<?> target;

    private TransformTraceTarget(String part, AssemblyTransform.Transformable<?> target) {
      this.part = part;
      this.target = target;
    }

    private void log(String operation) {
      System.out.println("[CCE][MODEL-TRACE][OP] part=" + part
        + " target=" + target.getClass().getSimpleName()
        + " operation=" + operation);
    }

    @Override
    public TransformTraceTarget rotateX(int angle) {
      log("rotateX(" + angle + ")");
      target.rotateX(angle);
      return this;
    }

    @Override
    public TransformTraceTarget rotateY(int angle) {
      log("rotateY(" + angle + ")");
      target.rotateY(angle);
      return this;
    }

    @Override
    public TransformTraceTarget rotateZ(int angle) {
      log("rotateZ(" + angle + ")");
      target.rotateZ(angle);
      return this;
    }

    @Override
    public TransformTraceTarget flipX(boolean flip) {
      log("flipX(" + flip + ")");
      target.flipX(flip);
      return this;
    }

    @Override
    public TransformTraceTarget flipY(boolean flip) {
      log("flipY(" + flip + ")");
      target.flipY(flip);
      return this;
    }

    @Override
    public TransformTraceTarget flipZ(boolean flip) {
      log("flipZ(" + flip + ")");
      target.flipZ(flip);
      return this;
    }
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
    AssemblyTransform transform = getTransform(state);
    System.out.println("[CCE][MODEL-TRACE][ENTRY] key=" + key
      + " state=" + state
      + " context=" + context.getClass().getName()
      + " transform=" + transform.getClass().getName()
      + " transformId=" + System.identityHashCode(transform));

    if (ORIGINAL_KEY.equals(key)) {
      emitOriginal(context, state, transform);
    } else if (MATERIAL_KEY.equals(key)) {
      emitCopycat(context, state, transform);
    }
  }

}
