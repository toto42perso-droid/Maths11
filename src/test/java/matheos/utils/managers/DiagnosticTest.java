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

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class DiagnosticTest {

    @Rule
    public TemporaryFolder dossier = new TemporaryFolder();

    @After
    public void nettoyer() {
        System.clearProperty(Diagnostic.PROPRIETE);
    }

    @Test
    public void inactifSansDemande() {
        System.setProperty(Diagnostic.PROPRIETE, "false");
        assertFalse(Diagnostic.demande());
        System.setProperty(Diagnostic.PROPRIETE, "true");
        assertTrue(Diagnostic.demande());
        assertTrue(Diagnostic.estOui(" 1 "));
        assertTrue(Diagnostic.estOui("Oui"));
        assertFalse(Diagnostic.estOui("0"));
    }

    @Test
    public void chaqueMesureAjouteUneLigneComplete() throws Exception {
        Diagnostic diagnostic = new Diagnostic(dossier.getRoot());
        diagnostic.preparer();
        diagnostic.echantillonner();
        diagnostic.echantillonner();
        List<String> lignes = Files.readAllLines(diagnostic.fichierMesures().toPath(), StandardCharsets.UTF_8);
        assertEquals(3, lignes.size());
        assertEquals(Diagnostic.EN_TETE, lignes.get(0));
        int colonnes = Diagnostic.EN_TETE.split(",").length;
        for(String ligne : lignes) {
            assertEquals(ligne, colonnes, ligne.split(",", -1).length);
        }
    }

    @Test
    public void lesMesuresSontPlausibles() {
        Diagnostic diagnostic = new Diagnostic(dossier.getRoot());
        Diagnostic.Mesure mesure = diagnostic.mesurer();
        assertTrue(mesure.tasUtiliseMo > 0);
        assertTrue(mesure.tasReserveMo >= mesure.tasUtiliseMo);
        assertTrue(mesure.fils >= 1);
        assertTrue(mesure.coeurs >= 1);
        assertEquals(0, mesure.erreurs);
        // La première mesure n'a pas de mesure précédente : la part de processeur est inconnue.
        assertTrue(mesure.cpuPct < 0);
        if(Diagnostic.tempsProcesseurNs() >= 0) {
            assertTrue(diagnostic.mesurer().cpuPct >= 0);
        }
    }

    @Test
    public void lesErreursSontComptesEtCopiees() throws Exception {
        Diagnostic diagnostic = new Diagnostic(dossier.getRoot());
        diagnostic.preparer();
        diagnostic.noterErreur("fil-test", new IllegalStateException("panne simulee"));
        assertEquals(1, diagnostic.mesurer().erreurs);
        String journal = new String(Files.readAllBytes(diagnostic.fichierErreurs().toPath()), StandardCharsets.UTF_8);
        assertTrue(journal.contains("panne simulee"));
        assertTrue(journal.contains("fil-test"));
        diagnostic.ecrireResume();
        File resume = diagnostic.fichierResume();
        String texte = new String(Files.readAllBytes(resume.toPath()), StandardCharsets.UTF_8);
        assertTrue(texte.contains("erreurs=1"));
    }
}
