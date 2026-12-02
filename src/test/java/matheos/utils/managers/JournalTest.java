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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.file.Files;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Journal de séance : il remplace la fenêtre de terminal, qui n'accompagne plus Maths11. */
public class JournalTest {

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private File dossier;
    private File journal;
    private PrintStream sortie;
    private PrintStream erreur;
    private String proprieteInitiale;

    @Before
    public void preparer() throws Exception {
        dossier = Files.createTempDirectory("maths11-journal-").toFile();
        journal = new File(new File(dossier, "sous-dossier"), "maths11.log");
        sortie = System.out;
        erreur = System.err;
        proprieteInitiale = System.getProperty(Journal.PROPRIETE);
        System.setProperty(Journal.PROPRIETE, journal.getPath());
    }

    @After
    public void nettoyer() {
        Journal.desinstaller();
        System.setOut(sortie);
        System.setErr(erreur);
        if(proprieteInitiale == null) {System.clearProperty(Journal.PROPRIETE);} else {System.setProperty(Journal.PROPRIETE, proprieteInitiale);}
        File[] fichiers = journal.getParentFile().listFiles();
        if(fichiers != null) {for(File f : fichiers) {f.delete();}}
        journal.getParentFile().delete();
        dossier.delete();
    }

    private String contenu(File fichier) throws Exception {
        return new String(Files.readAllBytes(fichier.toPath()), UTF8);
    }

    @Test
    public void laConsoleEstAussiEcriteDansLeFichier() throws Exception {
        assertEquals(journal.getAbsoluteFile(), Journal.installer());
        assertEquals(journal.getAbsoluteFile(), Journal.fichier());
        System.out.println("interface ready");
        System.err.println("Avertissement : thème « élève » illisible");
        new IllegalStateException("erreur d'essai").printStackTrace();
        System.out.flush();
        System.err.flush();
        String texte = contenu(journal);
        assertTrue(texte, texte.startsWith("Maths11 - journal du "));
        assertTrue(texte, texte.contains("interface ready"));
        assertTrue("les accents sont écrits en UTF-8", texte.contains("Avertissement : thème « élève » illisible"));
        assertTrue(texte, texte.contains("java.lang.IllegalStateException: erreur d'essai"));
        assertTrue(texte, texte.contains("at matheos.utils.managers.JournalTest."));
    }

    @Test
    public void leJournalPrecedentEstGarde() throws Exception {
        Journal.installer();
        System.out.println("premiere seance");
        Journal.desinstaller();
        assertSame("la console est rendue telle quelle", sortie, System.out);
        assertSame(erreur, System.err);
        assertNull(Journal.fichier());

        Journal.installer();
        System.out.println("deuxieme seance");
        Journal.desinstaller();
        Journal.installer();
        System.out.println("troisieme seance");
        Journal.desinstaller();

        File precedent = Journal.precedent(journal.getAbsoluteFile());
        assertEquals("maths11-precedent.log", precedent.getName());
        assertTrue(contenu(journal).contains("troisieme seance"));
        assertFalse(contenu(journal).contains("deuxieme seance"));
        assertTrue(contenu(precedent).contains("deuxieme seance"));
        assertFalse(contenu(precedent).contains("premiere seance"));
    }

    @Test
    public void leJournalPeutEtreDesactive() {
        System.setProperty(Journal.PROPRIETE, "non");
        assertNull(Journal.emplacement());
        assertNull(Journal.installer());
        assertSame(sortie, System.out);
        assertFalse(journal.exists());
    }

    @Test
    public void unEmplacementImpossibleNEmpechePasDeDemarrer() throws Exception {
        // Un fichier à la place du dossier : le journal ne peut pas être créé, sans erreur pour autant.
        File obstacle = new File(dossier, "obstacle");
        assertTrue(obstacle.createNewFile());
        try {
            System.setProperty(Journal.PROPRIETE, new File(obstacle, "maths11.log").getPath());
            assertNull(Journal.installer());
            assertSame(sortie, System.out);
        } finally {
            assertTrue(obstacle.delete());
        }
    }

    @Test
    public void lEchecDeDemarrageEstExpliqueAvecLeCheminDuJournal() {
        Throwable erreur = new ExceptionInInitializerError(new IllegalStateException("Themes/clair.th introuvable"));
        String message = Journal.messageEchec(erreur, journal);
        assertTrue(message, message.startsWith("Maths11 n'a pas pu démarrer."));
        assertTrue(message, message.contains("IllegalStateException : Themes/clair.th introuvable"));
        assertTrue(message, message.contains(journal.getAbsolutePath()));
        assertTrue(message, message.contains("Maths11 could not start."));
        String sansJournal = Journal.messageEchec(new RuntimeException(), null);
        assertNotNull(sansJournal);
        assertTrue(sansJournal, sansJournal.contains("RuntimeException"));
        assertFalse(sansJournal, sansJournal.contains("file above"));
    }
}
