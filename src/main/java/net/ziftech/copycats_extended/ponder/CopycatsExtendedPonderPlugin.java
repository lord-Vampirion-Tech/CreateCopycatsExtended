package net.ziftech.copycats_extended.ponder;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import com.simibubi.create.infrastructure.ponder.scenes.ChainDriveScenes;
import com.simibubi.create.infrastructure.ponder.scenes.KineticsScenes;
import com.simibubi.create.infrastructure.ponder.scenes.MechanicalDrillScenes;
import com.simibubi.create.infrastructure.ponder.scenes.MechanicalSawScenes;
import com.simibubi.create.infrastructure.ponder.scenes.ProcessingScenes;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

import net.ziftech.copycats_extended.CopycatsExtended;

public class CopycatsExtendedPonderPlugin implements PonderPlugin {
  private static ResourceLocation id(String path) {
    return ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, path);
  }

  @Override
  public String getModId() {
    return CopycatsExtended.MOD_ID;
  }

  @Override
  public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
    helper.forComponents(id("encased_chain_drive"))
      .addStoryBoard("chain_drive/relay", ChainDriveScenes::chainDriveAsRelay, AllCreatePonderTags.KINETIC_RELAYS)
      .addStoryBoard("chain_drive/gearshift", ChainDriveScenes::adjustableChainGearshift);

    helper.forComponents(id("copycat_drill"))
      .addStoryBoard("mechanical_drill/breaker", MechanicalDrillScenes::breaker, AllCreatePonderTags.KINETIC_APPLIANCES)
      .addStoryBoard("mechanical_drill/contraption", MechanicalDrillScenes::contraption, AllCreatePonderTags.CONTRAPTION_ACTOR);

    helper.forComponents(id("copycat_saw"))
      .addStoryBoard("mechanical_saw/processing", MechanicalSawScenes::processing, AllCreatePonderTags.KINETIC_APPLIANCES)
      .addStoryBoard("mechanical_saw/breaker", MechanicalSawScenes::treeCutting)
      .addStoryBoard("mechanical_saw/contraption", MechanicalSawScenes::contraption, AllCreatePonderTags.CONTRAPTION_ACTOR);

    helper.forComponents(id("copycat_gearbox"), id("vertical_copycat_gearbox"))
      .addStoryBoard("gearbox", KineticsScenes::gearbox, AllCreatePonderTags.KINETIC_RELAYS);

    helper.forComponents(id("copycat_clutch"))
      .addStoryBoard("clutch", KineticsScenes::clutch, AllCreatePonderTags.KINETIC_RELAYS);

    helper.forComponents(id("copycat_gearshift"))
      .addStoryBoard("gearshift", KineticsScenes::gearshift, AllCreatePonderTags.KINETIC_RELAYS);

    helper.forComponents(id("copycat_mechanical_press"))
      .addStoryBoard("mechanical_press/pressing", ProcessingScenes::pressing)
      .addStoryBoard("mechanical_press/compacting", ProcessingScenes::compacting);

    helper.forComponents(id("copycat_mechanical_mixer"))
      .addStoryBoard("mechanical_mixer/mixing", ProcessingScenes::mixing);
  }
}
