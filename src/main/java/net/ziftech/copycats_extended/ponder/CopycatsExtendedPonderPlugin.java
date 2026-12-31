package net.ziftech.copycats_extended.ponder;

import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import com.simibubi.create.infrastructure.ponder.scenes.ChainDriveScenes;
import com.simibubi.create.infrastructure.ponder.scenes.KineticsScenes;
import com.simibubi.create.infrastructure.ponder.scenes.MechanicalDrillScenes;
import com.simibubi.create.infrastructure.ponder.scenes.MechanicalSawScenes;
import com.simibubi.create.infrastructure.ponder.scenes.ProcessingScenes;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

import net.ziftech.copycats_extended.CopycatsExtended;
import org.jetbrains.annotations.NotNull;

public class CopycatsExtendedPonderPlugin implements PonderPlugin {
  private static ResourceLocation createScene(String path) {
    return ResourceLocation.fromNamespaceAndPath("create", path);
  }

  @Override
  public @NotNull String getModId() {
    return Create.ID;
  }

  @Override
  public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
    helper.addToTag(AllCreatePonderTags.KINETIC_RELAYS)
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "encased_chain_drive"))
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_gearbox"))
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "vertical_copycat_gearbox"))
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_clutch"))
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_gearshift"))
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_adjustable_chain_gearshift"));

    if (ModList.get().isLoaded("create_connected"))
      helper.addToTag(AllCreatePonderTags.KINETIC_RELAYS)
        .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_inverted_clutch"))
        .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_inverted_gearshift"))
        .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_parallel_gearbox"))
        .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_six_way_gearbox"));

    helper.addToTag(AllCreatePonderTags.KINETIC_APPLIANCES)
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_drill"))
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_saw"))
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_mechanical_press"))
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_mechanical_mixer"));

    helper.addToTag(AllCreatePonderTags.LOGISTICS)
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_depot"));

    helper.addToTag(AllCreatePonderTags.ARM_TARGETS)
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_depot"));

    helper.addToTag(AllCreatePonderTags.DISPLAY_SOURCES)
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_depot"));

    helper.addToTag(AllCreatePonderTags.CONTRAPTION_ACTOR)
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_drill"))
      .add(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_saw"));
  }

  @Override
  public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
    helper.forComponents(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_depot"))
      .addStoryBoard(createScene("depot"), com.simibubi.create.infrastructure.ponder.scenes.BeltScenes::depot,
        AllCreatePonderTags.LOGISTICS, AllCreatePonderTags.ARM_TARGETS, AllCreatePonderTags.DISPLAY_SOURCES);

    helper.forComponents(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_encased_chain_drive"))
      .addStoryBoard(createScene("chain_drive/relay"), ChainDriveScenes::chainDriveAsRelay, AllCreatePonderTags.KINETIC_RELAYS);

    helper.forComponents(
        ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_encased_chain_drive"),
        ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_adjustable_chain_gearshift"))
      .addStoryBoard(createScene("chain_drive/gearshift"), ChainDriveScenes::adjustableChainGearshift);

    helper.forComponents(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_drill"))
      .addStoryBoard(createScene("mechanical_drill/breaker"), MechanicalDrillScenes::breaker, AllCreatePonderTags.KINETIC_APPLIANCES)
      .addStoryBoard(createScene("mechanical_drill/contraption"), MechanicalDrillScenes::contraption, AllCreatePonderTags.CONTRAPTION_ACTOR);

    helper.forComponents(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_saw"))
      .addStoryBoard(createScene("mechanical_saw/processing"), MechanicalSawScenes::processing, AllCreatePonderTags.KINETIC_APPLIANCES)
      .addStoryBoard(createScene("mechanical_saw/breaker"), MechanicalSawScenes::treeCutting)
      .addStoryBoard(createScene("mechanical_saw/contraption"), MechanicalSawScenes::contraption, AllCreatePonderTags.CONTRAPTION_ACTOR);

    helper.forComponents(
        ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_gearbox"),
        ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "vertical_copycat_gearbox"))
      .addStoryBoard(createScene("gearbox"), KineticsScenes::gearbox, AllCreatePonderTags.KINETIC_RELAYS);

    helper.forComponents(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_clutch"))
      .addStoryBoard(createScene("clutch"), KineticsScenes::clutch, AllCreatePonderTags.KINETIC_RELAYS);

    if (ModList.get().isLoaded("create_connected")) {
      addCreateConnectedScene(helper, "copycat_inverted_clutch", "inverted_clutch",
        "InvertedClutchScenes", "invertedClutch");
      addCreateConnectedScene(helper, "copycat_inverted_gearshift", "inverted_gearshift",
        "InvertedGearshiftScenes", "invertedGearshift");
      addCreateConnectedScene(helper, "copycat_parallel_gearbox", "parallel_gearbox",
        "ParallelGearboxScenes", "parallelGearbox");
      addCreateConnectedScene(helper, "copycat_six_way_gearbox", "six_way_gearbox",
        "SixWayGearboxScenes", "sixWayGearbox");
    }

    helper.forComponents(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_gearshift"))
      .addStoryBoard(createScene("gearshift"), KineticsScenes::gearshift, AllCreatePonderTags.KINETIC_RELAYS);

    helper.forComponents(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_mechanical_press"))
      .addStoryBoard(createScene("mechanical_press/pressing"), ProcessingScenes::pressing)
      .addStoryBoard(createScene("mechanical_press/compacting"), ProcessingScenes::compacting);

    helper.forComponents(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "copycat_mechanical_mixer"))
      .addStoryBoard(createScene("mechanical_mixer/mixing"), ProcessingScenes::mixing);
  }
  private static void addCreateConnectedScene(
    PonderSceneRegistrationHelper<ResourceLocation> helper,
    String blockId,
    String sceneId,
    String sceneClass,
    String methodName
  ) {
    helper.forComponents(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, blockId))
      .addStoryBoard(
        ResourceLocation.fromNamespaceAndPath("create_connected", sceneId),
        (builder, util) -> {
          try {
            Class<?> scenes = Class.forName("com.hlysine.create_connected.ponder." + sceneClass);
            scenes.getMethod(methodName,
                net.createmod.ponder.api.scene.SceneBuilder.class,
                net.createmod.ponder.api.scene.SceneBuildingUtil.class)
              .invoke(null, builder, util);
          } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not load Create: Connected Ponder scene " + sceneId, exception);
          }
        },
        AllCreatePonderTags.KINETIC_RELAYS
      );
  }

}
