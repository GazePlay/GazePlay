package net.gazeplay.commons.gamevariants.generators;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.gamevariants.IntGameVariant;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Proposes one variant per number of a list.
 */
@ToString
@EqualsAndHashCode
public class IntListVariantGenerator implements IGameVariantGenerator {

    @Getter
    private final String variantChooseText;

    @Getter
    private final int[] values;

    /**
     * @param variantChooseText the translation key of the title of the window of the variants, {@code values} the
     *   numbers proposed
     */
    public IntListVariantGenerator(final String variantChooseText, final int... values) {
        this.variantChooseText = variantChooseText;
        this.values = values;
    }

    @Override
    public Set<IGameVariant> getVariants() {
        final LinkedHashSet<IGameVariant> result = new LinkedHashSet<>();
        for (final int i : values) {
            result.add(new IntGameVariant(i));
        }
        return result;
    }
}
