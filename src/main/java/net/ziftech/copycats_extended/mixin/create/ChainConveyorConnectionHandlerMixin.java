package net.ziftech.copycats_extended.mixin.create;

import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionHandler;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

import net.ziftech.copycats_extended.registry.ModBlocks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ChainConveyorConnectionHandler.class, remap = false)
public abstract class ChainConveyorConnectionHandlerMixin {

  @WrapOperation(
    method = "onItemUsedOnBlock",
    at = @At(
      value = "INVOKE",
      target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"
    )
  )
  private static boolean copycatsExtended$allowChainConveyor(
      BlockEntry<?> entry,
      BlockState state,
      Operation<Boolean> original
  ) {
    return original.call(entry, state)
      || state.getBlock() == ModBlocks.COPYCAT_CHAIN_CONVEYOR.get();
  }
}
