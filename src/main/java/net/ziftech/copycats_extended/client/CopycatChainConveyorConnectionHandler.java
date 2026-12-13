package net.ziftech.copycats_extended.client;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.equipment.blueprint.BlueprintOverlayRenderer;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionPacket;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class CopycatChainConveyorConnectionHandler {
  private static BlockPos firstPos;
  private static ResourceKey<Level> firstDim;

  private CopycatChainConveyorConnectionHandler() {
  }

  public static void onItemUsedOnBlock(PlayerInteractEvent.RightClickBlock event) {
    ItemStack chain = event.getItemStack();
    if (!chain.is(Items.CHAIN))
      return;

    Level level = event.getLevel();
    BlockPos pos = event.getPos();
    Player player = event.getEntity();

    if (!(level.getBlockEntity(pos) instanceof ChainConveyorBlockEntity conveyor))
      return;
    if (!player.mayBuild() || player instanceof FakePlayer)
      return;

    event.setCanceled(true);
    event.setCancellationResult(InteractionResult.CONSUME);

    if (level.isClientSide()) {
      if (conveyor.connections.size() >= AllConfigs.server().kinetics.maxChainConveyorConnections.get()) {
        CreateLang.translate("chain_conveyor.cannot_add_more_connections")
          .style(ChatFormatting.RED)
          .sendStatus(player);
        return;
      }

      if (firstPos == null || firstDim != level.dimension()) {
        firstPos = pos;
        firstDim = level.dimension();
        player.swing(event.getHand());
        return;
      }

      boolean success = validateAndConnect(level, pos, player, chain, false);
      firstPos = null;
      firstDim = null;

      if (!success) {
        AllSoundEvents.DENY.play(level, player, pos);
        return;
      }

      SoundType soundType = Blocks.CHAIN.defaultBlockState().getSoundType();
      if (soundType != null)
        level.playSound(player, pos, soundType.getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS,
          (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
    }
  }

  private static boolean validateAndConnect(LevelAccessor level, BlockPos pos, Player player, ItemStack chain,
      boolean simulate) {
    if (firstPos == null || pos.equals(firstPos))
      return fail(player, "chain_conveyor.blocks_invalid");
    if (player.isShiftKeyDown() && !simulate) {
      CreateLang.translate("chain_conveyor.selection_cleared").sendStatus(player);
      return false;
    }
    if (!pos.closerThan(firstPos, AllConfigs.server().kinetics.maxChainConveyorLength.get()))
      return fail(player, "chain_conveyor.too_far");
    if (pos.closerThan(firstPos, 2.5))
      return fail(player, "chain_conveyor.too_close");

    Vec3 diff = Vec3.atLowerCornerOf(pos.subtract(firstPos));
    double horizontalDistance = diff.multiply(1, 0, 1).length() - 1.5;
    if (horizontalDistance <= 0)
      return fail(player, "chain_conveyor.cannot_connect_vertically");
    if (Math.abs(diff.y) / horizontalDistance > 1)
      return fail(player, "chain_conveyor.too_steep");

    if (!(level.getBlockEntity(firstPos) instanceof ChainConveyorBlockEntity source)
        || !(level.getBlockEntity(pos) instanceof ChainConveyorBlockEntity target))
      return fail(player, "chain_conveyor.blocks_invalid");

    int maxConnections = AllConfigs.server().kinetics.maxChainConveyorConnections.get();
    if (source.connections.size() >= maxConnections || target.connections.size() >= maxConnections)
      return fail(player, "chain_conveyor.cannot_add_more_connections");
    if (source.connections.contains(pos.subtract(firstPos))
        || target.connections.contains(firstPos.subtract(pos)))
      return fail(player, "chain_conveyor.already_connected");

    if (!player.isCreative()) {
      int chainCost = ChainConveyorBlockEntity.getChainCost(pos.subtract(firstPos));
      boolean hasEnough = ChainConveyorBlockEntity.getChainsFromInventory(player, chain, chainCost, true);
      if (simulate)
        BlueprintOverlayRenderer.displayChainRequirements(chain.getItem(), chainCost, hasEnough);
      if (!hasEnough)
        return fail(player, "chain_conveyor.not_enough_chains");
    }

    if (simulate)
      return true;

    CatnipServices.NETWORK.sendToServer(new ChainConveyorConnectionPacket(firstPos, pos, chain, true));
    CreateLang.text("").sendStatus(player);
    return true;
  }

  private static boolean fail(Player player, String message) {
    CreateLang.translate(message).style(ChatFormatting.RED).sendStatus(player);
    return false;
  }
}
