package net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_SHAFT;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import net.ziftech.copycats_extended.registry.ModBlocks;

public final class CopycatEncasingShaftInteraction {
  private static final ResourceLocation COPYCAT_BLOCK_ID = ResourceLocation.fromNamespaceAndPath("copycats", "copycat_block");

  private CopycatEncasingShaftInteraction() {}

  public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
    if (event.getEntity().isShiftKeyDown() || event.getHand() != event.getEntity().getUsedItemHand())
      return;

    var level = event.getLevel();
    var pos = event.getPos();
    var stack = event.getItemStack();
    if (level.getBlockState(pos).getBlock() != AllBlocks.SHAFT.get())
      return;
    if (stack.getItem() != BuiltInRegistries.ITEM.get(COPYCAT_BLOCK_ID))
      return;

    event.setCanceled(true);
    event.setCancellationResult(InteractionResult.SUCCESS);
    if (!level.isClientSide)
      KineticBlockEntity.switchToBlockState(level, pos,
          ModBlocks.COPYCAT_ENCASING_SHAFT.getDefaultState()
              .setValue(com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock.AXIS,
                  level.getBlockState(pos).getValue(com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock.AXIS)));
  }
}
