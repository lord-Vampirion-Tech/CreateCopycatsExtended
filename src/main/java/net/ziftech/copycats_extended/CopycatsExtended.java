package net.ziftech.copycats_extended;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import net.neoforged.neoforge.common.NeoForge;

import net.ziftech.copycats_extended.datagen.ModDataGenerators;
import net.ziftech.copycats_extended.client.CopycatsExtendedClientEvents;
import net.ziftech.copycats_extended.registry.*;
import net.ziftech.copycats_extended.registry.CreateConnectedRegistration;

@Mod(CopycatsExtended.MOD_ID)
public final class CopycatsExtended {
  public static final String MOD_ID = "copycats_extended";

  public CopycatsExtended(IEventBus modEventBus) {
    if (FMLEnvironment.dist == Dist.CLIENT) {
      CopycatsExtendedClientEvents.register(modEventBus);
    }

    if (ModList.get().isLoaded("create_connected"))
      CreateConnectedRegistration.register(modEventBus);

    ModBlocks.BLOCKS.register(modEventBus);
    ModItems.ITEMS.register(modEventBus);
    ModCreativeModeTabs.TABS.register(modEventBus);
    ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
    modEventBus.addListener(ModMovementBehaviours::register);
    NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, true, net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock.class,
      net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_SHAFT.CopycatEncasingShaftInteraction::onRightClickBlock);
    NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, true, net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock.class,
      net.ziftech.copycats_extended.block.FunctionalCopycats.ENCASING_COGWHEEL.CopycatEncasedCogwheelInteraction::onRightClickBlock);
    modEventBus.addListener(this::registerCapabilities);
    modEventBus.addListener(ModDataGenerators::gatherData);
  }

  private void registerCapabilities(RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntities.COPYCAT_SAW.get(),
      (be, context) -> context != net.minecraft.core.Direction.DOWN ? be.inventory : null
    );
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      ModBlockEntities.COPYCAT_DEPOT.get(),
      (be, context) -> be.getBehaviour(DepotBehaviour.TYPE).itemHandler
    );
  }
}
