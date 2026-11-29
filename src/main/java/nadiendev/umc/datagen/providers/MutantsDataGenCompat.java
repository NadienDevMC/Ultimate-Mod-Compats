package nadiendev.umc.datagen.providers;

import nadiendev.umc.core.registry.UmcFractalTabs;
import nadiendev.umc.datagen.DataModule;
import nadiendev.umc.mutants.MutantsFractalTabs;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** The data shared by the whole mutants compatibility. Each part has its own module next to this one. */
public class MutantsDataGenCompat implements DataModule {

    @Override
    public void addEnglish(LanguageProvider lang) {
        lang.add(UmcFractalTabs.sectionKey(MutantsFractalTabs.ID), "Mutants");
    }

    @Override
    public void addSpanish(LanguageProvider lang) {
        lang.add(UmcFractalTabs.sectionKey(MutantsFractalTabs.ID), "Mutantes");
    }
}
