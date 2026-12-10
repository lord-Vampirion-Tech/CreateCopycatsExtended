package net.ziftech.copycats_extended.ponder;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import com.simibubi.create.infrastructure.ponder.scenes.ChainDriveScenes;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

import net.ziftech.copycats_extended.CopycatsExtended;

public class CopycatsExtendedPonderPlugin implements PonderPlugin {
  @Override
  public String getModId() {
    return CopycatsExtended.MOD_ID;
  }

  @Override
  public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
    helper.forComponents(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "encased_chain_drive"))
      .addStoryBoard("chain_drive/relay", ChainDriveScenes::chainDriveAsRelay, AllCreatePonderTags.KINETIC_RELAYS);
  }
}
