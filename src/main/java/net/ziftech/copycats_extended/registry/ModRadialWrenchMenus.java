package net.ziftech.copycats_extended.registry;

import com.simibubi.create.content.contraptions.wrench.RadialWrenchMenu;

import net.ziftech.copycats_extended.block.DoubleBlock;

public final class ModRadialWrenchMenus {

  public static void register() {
    // Boolean: 2 состояния
    RadialWrenchMenu.registerRotationProperty(
      DoubleBlock.CONNECT_HALF,
      "Connect Half"
    );

    // Integer: 7 состояний (1–7)
    RadialWrenchMenu.registerRotationProperty(
      DoubleBlock.SLICE_Y,
      "Slice Y"
    );

  }

  private ModRadialWrenchMenus() {}
}