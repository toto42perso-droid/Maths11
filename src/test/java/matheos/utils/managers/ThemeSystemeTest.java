/*
 * Copyright (C) 2026 Les contributeurs de Maths11
 * https://github.com/toto42perso-droid/Maths11
 *
 * This file is part of Maths11, a derivative work of MathEOS
 * (Copyright 2011-2015 François Billioud and Guillaume Varoquaux,
 * original idea by Ludovic Faubourg and Frédéric Marinoni).
 *
 * Maths11 is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Maths11 is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Maths11. If not, see <http://www.gnu.org/licenses/>.
 *
 * The additional terms of MathEOS (section 7 of the GNU GPL version 3,
 * reproduced in LICENSE.TXT and LICENSE_FR.TXT) apply to Maths11.
 */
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
