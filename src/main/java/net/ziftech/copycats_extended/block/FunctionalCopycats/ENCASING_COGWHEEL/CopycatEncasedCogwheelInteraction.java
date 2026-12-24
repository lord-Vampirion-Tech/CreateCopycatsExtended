package net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_COGWHEEL;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import net.ziftech.copycats_extended.registry.ModBlocks;

public final class CopycatEncasedCogwheelInteraction {
  private static final ResourceLocation COPYCAT_BLOCK_ID =
    ResourceLocation.fromNamespaceAndPath("copycats", "copycat_block");

  private CopycatEncasedCogwheelInteraction() {}

  public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
    if (event.getEntity().isShiftKeyDown())
      return;

    var level = event.getLevel();
    var pos = event.getPos();
    var stack = event.getItemStack();
    var original = level.getBlockState(pos);
    boolean large;

    if (original.is(AllBlocks.COGWHEEL.get()))
      large = false;
    else if (original.is(AllBlocks.LARGE_COGWHEEL.get()))
      large = true;
    else
      return;

    if (stack.getItem() != BuiltInRegistries.ITEM.get(COPYCAT_BLOCK_ID))
      return;

    event.setCanceled(true);
    event.setCancellationResult(InteractionResult.SUCCESS);
    if (!level.isClientSide) {
      var replacement = (large ? ModBlocks.COPYCAT_ENCASED_LARGE_COGWHEEL : ModBlocks.COPYCAT_ENCASED_COGWHEEL)
        .get().defaultBlockState()
        .setValue(com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock.AXIS, original.getValue(
          com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock.AXIS));
      KineticBlockEntity.switchToBlockState(level, pos, replacement);
    }
  }
}
