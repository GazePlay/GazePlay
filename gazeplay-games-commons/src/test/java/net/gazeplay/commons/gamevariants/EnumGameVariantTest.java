package net.gazeplay.commons.gamevariants;

import net.gazeplay.commons.ui.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

enum TestEnum {
    TEST1, TEST2
}

class EnumGameVariantTest {

    @Mock
    private Translator translator;

    @BeforeEach
    void setup() {
        MockitoAnnotations.initMocks(this);
        when(translator.translate(anyString())).thenReturn("translation");
    }

    @Test
    void givenTranslatorShouldTranslateLabel() {
        EnumGameVariant<TestEnum> gameVariant = new EnumGameVariant<>(TestEnum.TEST1, Object::toString);
        assertEquals("translation", gameVariant.getLabel(translator));
        verify(translator, times(1)).translate("TEST1");
    }

    /**
     * Read again from its text (statistics screen, replay), a variant of an enum that gives its labels keeps them.
     */
    @Test
    void shouldKeepTheLabelOfALabelledEnumReadFromItsText() {
        final EnumGameVariant<TestLabelledEnum> written = new EnumGameVariant<>(TestLabelledEnum.FIRST,
            TestLabelledEnum::getLabelCode);
        final IGameVariant read = IGameVariant.toGameVariant(written.toString());
        read.getLabel(translator);
        verify(translator).translate("TestLabelFirst");
    }
}

enum TestLabelledEnum implements LabelledEnum {
    FIRST;

    @Override
    public String getLabelCode() {
        return "TestLabelFirst";
    }
}
