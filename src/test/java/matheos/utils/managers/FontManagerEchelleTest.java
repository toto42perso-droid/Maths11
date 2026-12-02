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
