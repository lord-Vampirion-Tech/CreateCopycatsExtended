package net.ziftech.copycats_extended.client.model.FUNCTIONALS;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;
import net.ziftech.copycats_extended.CopycatsExtended;

public final class CopycatMechanicalPartialModels {
  public static final PartialModel MECHANICAL_PRESS_HEAD = partial("copycat_mechanical_press/head");
  public static final PartialModel MECHANICAL_MIXER_POLE = partial("copycat_mechanical_mixer/pole");
  public static final PartialModel MECHANICAL_MIXER_HEAD = partial("copycat_mechanical_mixer/head");

  private static PartialModel partial(String path) {
    return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CopycatsExtended.MOD_ID, "block/" + path));
  }

  public static void init() {}

  private CopycatMechanicalPartialModels() {}
}
