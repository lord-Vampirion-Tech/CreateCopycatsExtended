package net.ziftech.copycats_extended.mixin.kinetics;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;

import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.block.FunctionalCopycats.CHAIN_CONVEYOR.CopycatChainConveyorBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionHandler.class, remap = false)
public abstract class ChainConveyorConnectionHandlerMixin {
  @Redirect(
    method = "onItemUsedOnBlock",
    at = @At(
      value = "INVOKE",
      target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"
    )
  )
  private static boolean acceptCopycatChainConveyor(BlockEntry<ChainConveyorBlock> entry, BlockState state) {
    return entry.has(state) || state.getBlock() instanceof CopycatChainConveyorBlock;
  }
}
