package matheos.utils.managers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FontManagerEchelleTest {

    @Test
    public void lesPolicesDuContenuNeSuiventPasLaPreference() {
        assertTrue(FontManager.estPoliceDeContenu("font text editor"));
        assertTrue(FontManager.estPoliceDeContenu("font text editor title"));
        assertTrue(FontManager.estPoliceDeContenu("font math component"));
        assertTrue(FontManager.estPoliceDeContenu("font graphic text component"));
        assertTrue(FontManager.estPoliceDeContenu("font table"));
        assertFalse(FontManager.estPoliceDeContenu("font menu menubar"));
        assertFalse(FontManager.estPoliceDeContenu("font tab"));
        assertFalse(FontManager.estPoliceDeContenu("font dialog"));
        assertFalse(FontManager.estPoliceDeContenu("font toolbar button"));
    }

    @Test
    public void echelleAppliqueeEtBornee() {
        assertEquals(20, FontManager.appliquerEchelle(20, 100));
        assertEquals(17, FontManager.appliquerEchelle(20, 85));
        assertEquals(26, FontManager.appliquerEchelle(20, 130));
        assertEquals(8, FontManager.appliquerEchelle(6, 85));
    }

    @Test
    public void lesElementsDeMenuNeSontPasAgrandis() {
        assertEquals(100, FontManager.echellePour("font item menubar", 130));
        assertEquals(85, FontManager.echellePour("font item menubar", 85));
        assertEquals(130, FontManager.echellePour("font menu menubar", 130));
    }
}
