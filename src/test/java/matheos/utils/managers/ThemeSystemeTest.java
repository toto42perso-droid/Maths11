package matheos.utils.managers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.After;
import org.junit.Test;

public class ThemeSystemeTest {

    private static final String ENTETE = "\r\nHKEY_CURRENT_USER\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize\r\n";

    @After
    public void nettoyer() {
        System.clearProperty(ThemeSysteme.PROPRIETE_FORCEE);
        ThemeSysteme.oublier();
    }

    @Test
    public void registreWindowsModeSombre() {
        assertEquals(Boolean.TRUE, ThemeSysteme.lireRegistreWindows(ENTETE + "    AppsUseLightTheme    REG_DWORD    0x0\r\n\r\n"));
    }

    @Test
    public void registreWindowsModeClair() {
        assertEquals(Boolean.FALSE, ThemeSysteme.lireRegistreWindows(ENTETE + "    AppsUseLightTheme    REG_DWORD    0x1\r\n\r\n"));
    }

    @Test
    public void registreWindowsValeurAbsente() {
        assertNull(ThemeSysteme.lireRegistreWindows("ERROR: The system was unable to find the specified registry key or value.\r\n"));
        assertNull(ThemeSysteme.lireRegistreWindows(""));
        assertNull(ThemeSysteme.lireRegistreWindows(null));
        assertNull(ThemeSysteme.lireRegistreWindows(ENTETE + "    AppsUseLightTheme    REG_SZ    oui\r\n"));
    }

    @Test
    public void registreWindowsIgnoreLesAutresValeurs() {
        assertEquals(Boolean.FALSE, ThemeSysteme.lireRegistreWindows(ENTETE
                + "    SystemUsesLightTheme    REG_DWORD    0x0\r\n    AppsUseLightTheme    REG_DWORD    0x1\r\n"));
    }

    @Test
    public void macEtGnome() {
        assertEquals(Boolean.TRUE, ThemeSysteme.lireMacOS("Dark\n"));
        assertEquals(Boolean.FALSE, ThemeSysteme.lireMacOS(""));
        assertEquals(Boolean.TRUE, ThemeSysteme.lireGnome("'prefer-dark'\n"));
        assertEquals(Boolean.FALSE, ThemeSysteme.lireGnome("'default'\n"));
        assertNull(ThemeSysteme.lireGnome(""));
    }

    @Test
    public void leThemeAutomatiqueSuitLeSysteme() {
        System.setProperty(ThemeSysteme.PROPRIETE_FORCEE, "sombre");
        ThemeSysteme.oublier();
        assertEquals("sombre", ThemeSysteme.resoudre(ThemeSysteme.AUTO));
        System.setProperty(ThemeSysteme.PROPRIETE_FORCEE, "clair");
        ThemeSysteme.oublier();
        assertEquals("clair", ThemeSysteme.resoudre(ThemeSysteme.AUTO));
    }

    @Test
    public void lesAutresThemesNeSontPasModifies() {
        assertEquals("blue", ThemeSysteme.resoudre("blue"));
        assertEquals("default", ThemeSysteme.resoudre("default"));
    }
}
