package net.gazeplay.commons.gamevariants;

import lombok.Data;
import net.gazeplay.commons.ui.Translator;

import java.util.Objects;
import java.util.function.Function;

/**
 * Variant given by a value of an enum of the game; its label is the translation of the text given by a function of the
 * value (by default its name).
 */
@Data
public class EnumGameVariant<K extends Enum<K>> implements IGameVariant {

    private final K enumValue;
    private final Function<K, String> extractLabelCodeFunction;

    /**
     * @param enumValue the value of the variant, {@code extractLabelCodeFunction} the translation key of its label
     */
    public EnumGameVariant(K enumValue, Function<K, String> extractLabelCodeFunction) {
        this.enumValue = enumValue;
        this.extractLabelCodeFunction = extractLabelCodeFunction;
    }

    /**
     * @param enumValue the value of the variant, whose translation key of its label is given by the value itself
     *   ({@link LabelledEnum}), else is its name
     */
    public EnumGameVariant(K enumValue) {
        this.enumValue = enumValue;
        this.extractLabelCodeFunction = value -> value instanceof LabelledEnum labelled ? labelled.getLabelCode()
            : Objects.toString(value);
    }

    @Override
    public String getLabel(final Translator translator) {
        return translator.translate(extractLabelCodeFunction.apply(enumValue));
    }

    @Override
    public String toString() {
        return "EnumGameVariant:" + enumValue.getClass().getName() + ":" + enumValue;
    }

}
