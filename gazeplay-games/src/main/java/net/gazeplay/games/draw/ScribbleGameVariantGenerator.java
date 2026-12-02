package net.gazeplay.games.draw;

import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.gamevariants.generators.IGameVariantGenerator;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Gives the variants of "Gribouille" (maintainer's choices of 12/11/2026): what it draws on as buttons (see
 * {@link ScribbleBackground}), at the top how the line starts and ends (see {@link ScribbleTrace}, 26/11/2026), at the
 * bottom with or without the pen drawn (2/12/2026). The rainbow mode of before is a color of the palette (2/12/2026).
 */
public class ScribbleGameVariantGenerator implements IGameVariantGenerator {

    /**
     * The switch of every variant (tester's feedback of 2/12/2026): with the pen drawn following the line, proposed
     * first, or without it.
     */
    static final String PEN_SHOWN = "ScribblePenShown";
    static final String PEN_HIDDEN = "ScribblePenHidden";
    static final List<String> PEN_OPTIONS = List.of(PEN_SHOWN, PEN_HIDDEN);

    @Override
    public Set<IGameVariant> getVariants() {
        final Set<IGameVariant> variants = new LinkedHashSet<>();
        for (final ScribbleTrace trace : ScribbleTrace.values()) {
            for (final String pen : PEN_OPTIONS) {
                for (final ScribbleBackground background : ScribbleBackground.values()) {
                    variants.add(new GroupedGameVariant(trace.getKey(), pen, background.getKey(), null));
                }
            }
        }
        return variants;
    }
}
