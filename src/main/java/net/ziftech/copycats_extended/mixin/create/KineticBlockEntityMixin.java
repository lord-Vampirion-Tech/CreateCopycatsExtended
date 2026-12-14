package net.ziftech.copycats_extended.mixin.create;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.world.level.block.Block;

import net.ziftech.copycats_extended.registry.ModBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = KineticBlockEntity.class, remap = false)
public abstract class KineticBlockEntityMixin {

  @Inject(method = "getStressConfigKey", at = @At("HEAD"), cancellable = true)
  private void copycatsExtended$useChainConveyorStressValues(CallbackInfoReturnable<Block> cir) {
    if (((KineticBlockEntity) (Object) this).getBlockState().getBlock()
      == ModBlocks.COPYCAT_CHAIN_CONVEYOR.get())
      cir.setReturnValue(AllBlocks.CHAIN_CONVEYOR.get());
  }
}