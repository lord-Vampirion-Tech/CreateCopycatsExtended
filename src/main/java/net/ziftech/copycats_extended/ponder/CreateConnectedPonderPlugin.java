package net.ziftech.copycats_extended.ponder;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import net.ziftech.copycats_extended.CopycatsExtended;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import org.jetbrains.annotations.NotNull;

public class CreateConnectedPonderPlugin implements PonderPlugin {
  private static ResourceLocation component(String path) {
    return ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, path);
  }

  private static ResourceLocation scene(String path) {
    return ResourceLocation.fromNamespaceAndPath("create_connected", path);
  }

  @Override
  public @NotNull String getModId() {
    return "create_connected";
  }

  @Override
  public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
    helper.addToTag(com.simibubi.create.infrastructure.ponder.AllCreatePonderTags.KINETIC_RELAYS)
      .add(component("copycat_inverted_clutch"))
      .add(component("copycat_inverted_gearshift"))
      .add(component("copycat_parallel_gearbox"))
      .add(component("vertical_copycat_parallel_gearbox"))
      .add(component("copycat_six_way_gearbox"))
      .add(component("vertical_copycat_six_way_gearbox"));
  }

  @Override
  public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
    addScene(helper, new String[]{"copycat_encased_chain_cogwheel"}, "chain_cogwheel",
      "ChainCogwheelScenes", "chainCogwheelAsRelay");
    addScene(helper, new String[]{"copycat_inverted_clutch"}, "inverted_clutch",
      "InvertedClutchScenes", "invertedClutch");
    addScene(helper, new String[]{"copycat_inverted_gearshift"}, "inverted_gearshift",
      "InvertedGearshiftScenes", "invertedGearshift");
    addScene(helper, new String[]{"copycat_parallel_gearbox", "vertical_copycat_parallel_gearbox"},
      "parallel_gearbox", "ParallelGearboxScenes", "parallelGearbox");
    addScene(helper, new String[]{"copycat_six_way_gearbox", "vertical_copycat_six_way_gearbox"},
      "six_way_gearbox", "SixWayGearboxScenes", "sixWayGearbox");
  }

  private static void addScene(
    PonderSceneRegistrationHelper<ResourceLocation> helper,
    String[] components,
    String sceneId,
    String sceneClass,
    String methodName
  ) {
    ResourceLocation[] ids = java.util.Arrays.stream(components).map(CreateConnectedPonderPlugin::component)
      .toArray(ResourceLocation[]::new);
    helper.forComponents(ids).addStoryBoard(
      scene(sceneId),
      (builder, util) -> invokeScene(sceneClass, methodName, builder, util),
      com.simibubi.create.infrastructure.ponder.AllCreatePonderTags.KINETIC_RELAYS
    );
  }

  private static void invokeScene(
    String sceneClass,
    String methodName,
    SceneBuilder builder,
    SceneBuildingUtil util
  ) {
    try {
      Class<?> scenes = Class.forName("com.hlysine.create_connected.ponder." + sceneClass);
      scenes.getMethod(methodName, SceneBuilder.class, SceneBuildingUtil.class).invoke(null, builder, util);
    } catch (ReflectiveOperationException exception) {
      throw new IllegalStateException("Could not load Create: Connected Ponder scene " + sceneClass, exception);
    }
  }
}
