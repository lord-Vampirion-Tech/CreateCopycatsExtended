package net.ziftech.copycats_extended.block.FunctionalCopycats;

import java.util.function.Supplier;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public final class FunctionalCopycatProperties {
  public static final BooleanProperty SHOW_INDICATORS = BooleanProperty.create("show_indicators");

  private FunctionalCopycatProperties() {}

  public static InteractionResult onWrenched(Supplier<InteractionResult> createAction) {
    return createAction.get();
  }

  public static InteractionResult onSneakWrenched(BlockState state, UseOnContext context,
      Supplier<InteractionResult> removeMaterialAction, Supplier<InteractionResult> removeBlockAction) {
    if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof ICopycatBlockEntity copycat
        && copycat.hasCustomMaterial())
      return removeMaterialAction.get();

    return removeBlockAction.get();
  }
}
