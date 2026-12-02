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
import static org.junit.Assert.assertSame;

import java.awt.Color;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.text.Document;
import org.junit.After;
import org.junit.Test;

/** Le changement de thème sur place garde les composants, leur contenu et la position de saisie. */
public class ThemeVivantTest {

    @After
    public void nettoyer() {
        UIManager.put("Panel.background", null);
        UIManager.put("TextField.background", null);
    }

    @Test
    public void lesComposantsHorsFenetreSontRhabillesSansPerdreLeurContenu() throws Exception {
        final JPanel[] barre = new JPanel[1];
        final JTextField[] champ = new JTextField[1];
        final Document[] document = new Document[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                barre[0] = new JPanel();
                champ[0] = new JTextField("douze caractères ici");
                barre[0].add(champ[0]);
                document[0] = champ[0].getDocument();
                champ[0].select(6, 16);
                // Une barre d'outils gardée en réserve n'appartient à aucune fenêtre : elle se déclare.
                ThemeVivant.suivre(barre[0]);

                // Le nouveau thème change les couleurs du look and feel.
                UIManager.put("Panel.background", new ColorUIResource(0x202020));
                UIManager.put("TextField.background", new ColorUIResource(0x1b1b1b));
                ThemeVivant.appliquer();
            }
        });
        assertEquals(new Color(0x202020), barre[0].getBackground());
        assertEquals(new Color(0x1b1b1b), champ[0].getBackground());
        assertEquals("douze caractères ici", champ[0].getText());
        assertSame("le document, et donc l'historique d'annulation, est le même", document[0], champ[0].getDocument());
        assertEquals("début de la sélection", 6, champ[0].getSelectionStart());
        assertEquals("fin de la sélection", 16, champ[0].getSelectionEnd());
        assertEquals(16, champ[0].getCaretPosition());
    }
}
