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
package matheos.utils.fichiers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.List;
import org.junit.Assume;
import org.junit.Test;

/** Ligne de commande du dialogue de fichiers de Windows : aucun argument vide, messages lisibles. */
public class WindowsProfileDialogTest {

    private static final File SCRIPT = new File("scripts/profile-file-dialog.ps1");
    private static final File RESULTAT = new File("resultat.txt");

    @Test
    public void ouvrirSansNomDeFichierNEnvoieAucunArgumentVide() {
        // « Changer d'utilisateur » ouvre le dialogue sans nom de fichier : Windows PowerShell refuse un argument vide.
        for(String nom : new String[] {null, "", "   "}) {
            List<String> commande = WindowsProfileDialog.command(SCRIPT, false, null, nom, "Ouvrir un profil Maths11",
                    "Profils (*.mts)|*.mts", RESULTAT, false);
            for(String argument : commande) {
                assertFalse("argument vide dans " + commande, argument == null || argument.trim().isEmpty());
            }
            assertFalse(commande.contains("-FileName"));
            assertFalse(commande.contains("-InitialDirectory"));
            assertFalse(commande.contains("-CheckOnly"));
            assertEquals("Open", commande.get(commande.indexOf("-Mode") + 1));
            assertEquals(RESULTAT.getAbsolutePath(), commande.get(commande.indexOf("-ResultPath") + 1));
        }
    }

    @Test
    public void enregistrerTransmetLeDossierEtLeNom() {
        File dossier = new File(System.getProperty("java.io.tmpdir"));
        List<String> commande = WindowsProfileDialog.command(SCRIPT, true, dossier, "Durand_Zoé_5A.mts", null, null, RESULTAT, true);
        assertEquals("Save", commande.get(commande.indexOf("-Mode") + 1));
        assertEquals(dossier.getAbsolutePath(), commande.get(commande.indexOf("-InitialDirectory") + 1));
        assertEquals("Durand_Zoé_5A.mts", commande.get(commande.indexOf("-FileName") + 1));
        assertFalse("un titre absent est laissé au script", commande.contains("-Title"));
        assertFalse("un filtre absent est laissé au script", commande.contains("-Filter"));
        assertTrue(commande.contains("-CheckOnly"));
        assertEquals(SCRIPT.getAbsolutePath(), commande.get(commande.indexOf("-File") + 1));
    }

    @Test
    public void leScriptAccepteDesParametresAbsents() throws Exception {
        String script = new String(Files.readAllBytes(SCRIPT.toPath()), Charset.forName("US-ASCII"));
        String parametres = script.substring(script.indexOf("param("), script.indexOf("$ErrorActionPreference"));
        for(String nom : new String[] {"$Mode", "$ResultPath"}) {
            assertTrue(nom, parametres.contains("[string]" + nom));
        }
        for(String nom : new String[] {"$InitialDirectory", "$FileName", "$Title", "$Filter"}) {
            assertTrue(nom + " doit pouvoir être vide ou absent", parametres.contains("    [AllowEmptyString()][string]" + nom + " = ''"));
        }
    }

    @Test
    public void lesMessagesDeWindowsSontLisibles() throws Exception {
        Charset utf8 = Charset.forName("UTF-8");
        assertEquals("paramètre « FileName »", WindowsProfileDialog.decode("paramètre « FileName »".getBytes(utf8)));
        assertEquals("", WindowsProfileDialog.decode(new byte[0]));
        Assume.assumeTrue(Charset.isSupported("IBM850"));
        // Message de Windows PowerShell tel qu'il arrive sur un Windows français (page de codes 850).
        assertEquals("paramètre «FileName», chaîne vide",
                WindowsProfileDialog.decode("paramètre «FileName», chaîne vide".getBytes(Charset.forName("IBM850"))));
    }

    @Test
    public void leResultatEstLuSansFinDeLigne() throws Exception {
        File fichier = File.createTempFile("maths11-dialogue-", ".txt");
        try {
            Files.write(fichier.toPath(), "C:\\Users\\Zoé\\profil.mts\r\n".getBytes(Charset.forName("UTF-8")));
            assertEquals("C:\\Users\\Zoé\\profil.mts", WindowsProfileDialog.readResult(fichier));
            Files.write(fichier.toPath(), new byte[0]);
            assertEquals("", WindowsProfileDialog.readResult(fichier));
        } finally {
            assertTrue(fichier.delete());
        }
    }
}
