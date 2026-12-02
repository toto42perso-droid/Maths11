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
