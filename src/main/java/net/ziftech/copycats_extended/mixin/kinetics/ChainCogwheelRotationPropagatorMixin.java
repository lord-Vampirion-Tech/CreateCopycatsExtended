package net.ziftech.copycats_extended.mixin.kinetics;

import net.ziftech.copycats_extended.block.FunctionalCopycats.Create_Connected.CHAIN_COGWHEEL.CopycatChainCogwheelBlock;

import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RotationPropagator.class, remap = false)
public abstract class ChainCogwheelRotationPropagatorMixin {
  @Inject(
    method = "getRotationSpeedModifier(Lcom/simibubi/create/content/kinetics/base/KineticBlockEntity;Lcom/simibubi/create/content/kinetics/base/KineticBlockEntity;)F",
    at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/kinetics/chainDrive/ChainDriveBlock;areBlocksConnected(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"),
    cancellable = true
  )
  private static void handleChainCogwheels(KineticBlockEntity from, KineticBlockEntity to,
      CallbackInfoReturnable<Float> cir) {
    BlockState stateFrom = from.getBlockState();
    BlockState stateTo = to.getBlockState();
    Block fromBlock = stateFrom.getBlock();
    Block toBlock = stateTo.getBlock();
    BlockPos diff = to.getBlockPos().subtract(from.getBlockPos());
    Direction direction = Direction.fromDelta(diff.getX(), diff.getY(), diff.getZ());

    if (fromBlock instanceof CopycatChainCogwheelBlock && toBlock instanceof CopycatChainCogwheelBlock) {
      if (direction == null) {
        cir.setReturnValue(0f);
        return;
      }
      IRotate definitionFrom = (IRotate) fromBlock;
      IRotate definitionTo = (IRotate) toBlock;
      boolean connected = ChainDriveBlock.areBlocksConnected(stateFrom, stateTo, direction);
      if (!connected) {
        if (direction.getAxis() == definitionFrom.getRotationAxis(stateFrom)) {
          cir.setReturnValue(0f);
          return;
        }
        if (definitionFrom.getRotationAxis(stateFrom) == definitionTo.getRotationAxis(stateTo)) {
          cir.setReturnValue(-1f);
          return;
        }
        cir.setReturnValue(0f);
      }
    } else if (fromBlock instanceof ChainDriveBlock && toBlock instanceof ChainDriveBlock && direction == null) {
      cir.setReturnValue(0f);
    }
  }
}
