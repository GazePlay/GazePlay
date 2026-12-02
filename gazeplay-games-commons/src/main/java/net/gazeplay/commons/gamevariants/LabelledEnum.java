package net.gazeplay.commons.gamevariants;

/**
 * An enum whose values give the translation key of their label, for an {@link EnumGameVariant}. The label stays right
 * when the variant is read again from its text (the statistics screen, the replay), which only knows the value: without
 * this, the name of the value itself was translated ("[untranslated!] LEVEL_1", 2/12/2026).
 */
public interface LabelledEnum {

    /**
     * @return the translation key of the label of the value
     */
    String getLabelCode();
}
