package net.ziftech.copycats_extended.mixin.create;

import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionHandler;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ChainConveyorConnectionHandler.class, remap = false)
public abstract class ChainConveyorConnectionHandlerMixin {

  @Redirect(
    method = "onItemUsedOnBlock",
    at = @At(
      value = "INVOKE",
      target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"
    )
  )
  private static boolean copycatsExtended$allowChainConveyorSubclasses(
      BlockEntry<?> entry,
      BlockState state
  ) {
    return state.getBlock() instanceof ChainConveyorBlock;
  }
}
