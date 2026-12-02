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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.SwingUtilities;
import org.junit.After;
import org.junit.Test;

/** Le thème automatique suit le système pendant que le logiciel est ouvert. */
public class SuiviThemeSystemeTest {

    @After
    public void nettoyer() {
        System.clearProperty(ThemeSysteme.PROPRIETE_FORCEE);
        ThemeSysteme.oublier();
    }

    @Test
    public void unChangementDuSystemeChangeLeThemeAutomatiqueSansRelancer() throws Exception {
        System.setProperty(ThemeSysteme.PROPRIETE_FORCEE, "clair");
        ThemeSysteme.oublier();
        assertEquals("clair", ThemeSysteme.resoudre(ThemeSysteme.AUTO));

        final List<String> recus = Collections.synchronizedList(new ArrayList<String>());
        final List<String> accents = Collections.synchronizedList(new ArrayList<String>());
        final boolean[] dansLeFilDAffichage = {true};
        SuiviThemeSysteme.demarrer(new SuiviThemeSysteme.Ecouteur() {
            @Override
            public void themeSystemeChange(boolean sombre) {
                dansLeFilDAffichage[0] &= SwingUtilities.isEventDispatchThread();
                // L'écouteur relit le thème à charger : il doit déjà voir le nouveau réglage.
                recus.add(sombre + ":" + ThemeSysteme.resoudre(ThemeSysteme.AUTO));
            }
            @Override
            public void accentSystemeChange(Integer couleur) {
                dansLeFilDAffichage[0] &= SwingUtilities.isEventDispatchThread();
                // L'écouteur relit la couleur à appliquer : il doit déjà voir la nouvelle.
                accents.add(couleur + ":" + ThemeSysteme.accent());
            }
        });
        assertEquals("réglage imposé : aucune surveillance n'est lancée", SuiviThemeSysteme.MODE_FORCE, SuiviThemeSysteme.getMode());

        SuiviThemeSysteme.signaler(true);
        assertEquals("le nouveau réglage est connu tout de suite", "sombre", ThemeSysteme.resoudre(ThemeSysteme.AUTO));
        SuiviThemeSysteme.signaler(false);
        SuiviThemeSysteme.signalerAccent(0x107c10);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {}
        });

        assertEquals(2, recus.size());
        assertEquals("true:", recus.get(0).substring(0, 5));
        assertEquals("false:clair", recus.get(1));
        assertTrue(dansLeFilDAffichage[0]);
        assertEquals("clair", ThemeSysteme.resoudre(ThemeSysteme.AUTO));
        assertEquals("la couleur d'accentuation du système est annoncée de la même façon",
                Collections.singletonList(0x107c10 + ":" + 0x107c10), accents);
        ThemeSysteme.oublierAccent();
    }

    @Test
    public void unThemeChoisiExplicitementNeSuitPasLeSysteme() {
        SuiviThemeSysteme.signaler(true);
        assertEquals("sombre", ThemeSysteme.resoudre(ThemeSysteme.AUTO));
        assertEquals("clair", ThemeSysteme.resoudre("clair"));
        assertEquals("default", ThemeSysteme.resoudre("default"));
        assertFalse(ThemeSysteme.AUTO.equals(ThemeSysteme.resoudre(ThemeSysteme.AUTO)));
    }
}
