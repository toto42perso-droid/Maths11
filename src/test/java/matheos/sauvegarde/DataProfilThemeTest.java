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
package matheos.sauvegarde;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Le thème du profil reste lisible par MathEOS tout en retenant le choix fait sous Maths11. */
public class DataProfilThemeTest {

    private static DataProfil profil(String theme) {
        return new DataProfil("Durand", "Zoe", 1, "francais", theme, "A");
    }

    @Test
    public void unThemeModerneLaisseUnThemeConnuDansLeChampHistorique() {
        for(String theme : new String[] {"systeme", "clair", "sombre"}) {
            DataProfil p = profil(theme);
            assertEquals(theme, p.getTheme());
            assertEquals("default", p.getElement("theme"));
        }
    }

    @Test
    public void unThemeDOrigineEstEcritDansLesDeuxChamps() {
        DataProfil p = profil("blue");
        assertEquals("blue", p.getTheme());
        assertEquals("blue", p.getElement("theme"));
        p.setTheme("default");
        assertEquals("default", p.getTheme());
        assertEquals("default", p.getElement("theme"));
    }

    @Test
    public void unAncienProfilAuThemeDOriginePasseEnAutomatique() {
        DataProfil p = profil("default");
        p.putElement("_maths11_theme", "");// profil enregistré par MathEOS : pas de choix fait sous Maths11
        assertEquals("systeme", p.getTheme());
    }

    @Test
    public void unAncienProfilGardeLeThemeQuIlAvaitChoisi() {
        DataProfil p = profil("orange");
        p.putElement("_maths11_theme", "");
        assertEquals("orange", p.getTheme());
    }
}
