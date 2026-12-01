package net.ziftech.copycats_extended.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.ziftech.copycats_extended.CopycatsExtended;

import static net.ziftech.copycats_extended.registry.ModRegistryNames.*;

public final class ModLanguageProvider extends LanguageProvider {
  private static final String RU_LOCALE = "ru_ru";
  private static final String EN_LOCALE = "en_us";
  private final String locale;

  private ModLanguageProvider(PackOutput output, String locale) {
    super(output, CopycatsExtended.MOD_ID, locale);
    this.locale = locale;
  }

  public static void register(DataGenerator generator, PackOutput output, boolean includeClient) {
    generator.addProvider(includeClient, new ModLanguageProvider(output, EN_LOCALE));
    generator.addProvider(includeClient, new ModLanguageProvider(output, RU_LOCALE));
  }

  private record Translation(String locale, String value) {}
  private static Translation RU(String value) { return new Translation(RU_LOCALE, value); }
  private static Translation EN(String value) { return new Translation(EN_LOCALE, value); }

  private void add(String key, Translation... translations) {
    for (Translation translation : translations)
      if (translation.locale().equals(locale))
        super.add(key, translation.value());
  }

  @Override
  protected void addTranslations() {
    add("block.copycats_extended." + BASE_BLOCK, RU("Тестовый Блок"), EN("Test Block"));
    add("block.copycats_extended." + COPYCAT_PYRAMID, RU("Пирамида"), EN("Pyramid"));
    add("block.copycats_extended." + COPYCAT_PYRAMID_LAYER, RU("Слоистая пирамида"), EN("Layer's Pyramid"));
    add("block.copycats_extended." + DOUBLE_COPYCAT, RU("Двойной Блок"), EN("Double Block"));
    add("block.copycats_extended." + COPYCAT_DRILL, RU("Копикат-бур"), EN("Copycat Drill"));
    add("block.copycats_extended." + COPYCAT_SAW, RU("Копикат-пила"), EN("Copycat Saw"));
    add("block.copycats_extended." + COPYCAT_DEPLOYER, RU("Копикат-деплоер"), EN("Copycat Deployer"));
    add("block.copycats_extended." + COPYCAT_DEPOT, RU("Копикат-депо"), EN("Copycat Depot"));
    add("item.copycats_extended." + COPYCAT_KEY, RU("Ключ Copycat"), EN("Copycat Key"));
    add("block.copycats_extended." + COPYCAT_GEARBOX, RU("Копикат-редуктор"), EN("Copycat Gearbox"));
    add("item.copycats_extended." + COPYCAT_VERTICAL_GEARBOX, RU("Копикат-вертикальный редуктор"), EN("Copycat Vertical Gearbox"));
    add("block.copycats_extended." + COPYCAT_CLUTCH, RU("Копикат-муфта"), EN("Copycat Clutch"));
    add("block.copycats_extended." + COPYCAT_GEARSHIFT, RU("Копикат-переключатель"), EN("Copycat Gearshift"));
    add("block.copycats_extended." + COPYCAT_CHAIN_DRIVE, RU("Копикат-закрытый цепной привод"), EN("Copycat Encased Chain Drive"));
    add("block.copycats_extended." + COPYCAT_CHAIN_GEARSHIFT, RU("Копикат-регулируемый цепной редуктор"), EN("Copycat Adjustable Chain Gearshift"));
    add("itemGroup.copycats_extended." + MOD_NAME_MENU, RU("Copycat+ | Расширенный"), EN("Copycats+ | Extended"));
  }
}
