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

import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import matheos.utils.fichiers.Adresse;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** Cahiers multiples : indépendance des contenus, compatibilité avec les anciens profils, persistance. */
public class DataProfilCahiersTest {
    private static final String[] ONGLETS = {"notebook", "workbook", "evaluation", "rules"};

    private static DataProfil profilAvecUnCahier() {
        DataProfil profil = new DataProfil("Durand", "Zoé", 1, "francais", "default", "A");
        for(String onglet : ONGLETS) {profil.setCahier(onglet, new DataCahier());}
        return profil;
    }

    private static void ajouterChapitre(DataProfil profil, String onglet, String titre, String html) {
        DataCahier cahier = profil.getCahier(onglet);
        cahier.addChapitre(titre, new DataTexte(html));
        cahier.setIndexCourant(cahier.nbChapitres() - 1);
        profil.setCahier(onglet, cahier);
    }

    private static DataProfil relire(DataProfil profil) throws Exception {
        File dossier = Files.createTempDirectory("maths11-cahiers-").toFile();
        File fichier = new File(dossier, "eleve.mts");
        profil.setAdresseProfil(fichier.getAbsolutePath());
        assertTrue("Le profil doit s'enregistrer", profil.sauvegarder());
        Object relu = new Adresse(fichier).chargement();
        assertTrue("Le fichier doit se relire comme un profil", relu instanceof DataProfil);
        return (DataProfil) relu;
    }

    @Test
    public void unAncienProfilPossedeUnSeulCahierSansChangerDeFormat() {
        DataProfil profil = profilAvecUnCahier();
        ajouterChapitre(profil, "notebook", "Fractions", "<p>un demi</p>");

        assertArrayEquals(new String[] {"0"}, profil.getCahierIds());
        assertEquals("0", profil.getCahierActifId());
        assertEquals(DataProfil.DEFAULT_NOTEBOOK_NAME, profil.getCahierNom("0"));
        assertEquals(DataProfil.DEFAULT_SUBJECT_NAME, profil.getCahierMatiere("0"));
        assertFalse(profil.aPlusieursCahiers());
        assertEquals(1, profil.nbChapitres("0", "notebook"));
        // Consulter les cahiers ne doit rien ajouter au fichier d'un élève qui n'en a qu'un.
        assertFalse("Aucun index ne doit être créé par une simple lecture", profil.containsDataKey(DataProfil.CAHIERS));
        assertTrue(profil.activerCahier("0", ONGLETS));
        assertFalse(profil.containsDataKey(DataProfil.CAHIERS));
    }

    @Test
    public void lesCahiersOntDesChapitresIndependants() {
        DataProfil profil = profilAvecUnCahier();
        ajouterChapitre(profil, "notebook", "Fractions", "<p>un demi</p>");
        ajouterChapitre(profil, "workbook", "Fractions", "<p>exercice 1</p>");

        String physique = profil.creerCahier("Physique-Chimie", "Cahier de l'année", ONGLETS);
        assertEquals("Créer un cahier ne doit pas l'ouvrir", "0", profil.getCahierActifId());
        assertEquals(0, profil.nbChapitres(physique, "notebook"));

        assertTrue(profil.activerCahier(physique, ONGLETS));
        assertEquals(physique, profil.getCahierActifId());
        for(String onglet : ONGLETS) {
            assertEquals("Un nouveau cahier est vide : " + onglet, 0, profil.getCahier(onglet).nbChapitres());
            assertEquals(-1, profil.getCahier(onglet).getIndexCourant());
        }
        ajouterChapitre(profil, "notebook", "Circuits", "<p>une pile</p>");
        ajouterChapitre(profil, "notebook", "Lumière", "<p>un rayon</p>");

        assertEquals("Le cahier fermé reste consultable", 1, profil.nbChapitres("0", "notebook"));
        assertEquals(1, profil.nbChapitres("0", "workbook"));
        assertEquals(2, profil.nbChapitres(physique, "notebook"));

        assertTrue(profil.activerCahier("0", ONGLETS));
        assertArrayEquals(new String[] {"Fractions"}, profil.getCahier("notebook").getTitres());
        assertEquals("<p>un demi</p>", profil.getCahier("notebook").getContenuCourant().getContenuHTML());
        assertArrayEquals(new String[] {"Fractions"}, profil.getCahier("workbook").getTitres());

        assertTrue(profil.activerCahier(physique, ONGLETS));
        assertArrayEquals(new String[] {"Circuits", "Lumière"}, profil.getCahier("notebook").getTitres());
        assertEquals("Le chapitre courant est propre à chaque cahier", 1, profil.getCahier("notebook").getIndexCourant());
        assertEquals(0, profil.getCahier("workbook").nbChapitres());
    }

    @Test
    public void plusieursCahiersParMatiere() {
        DataProfil profil = profilAvecUnCahier();
        String geometrie = profil.creerCahier("Mathématiques", "Géométrie", ONGLETS);
        String physique = profil.creerCahier("Physique-Chimie", "Cahier principal", ONGLETS);

        assertArrayEquals(new String[] {"0", geometrie, physique}, profil.getCahierIds());
        assertArrayEquals(new String[] {"Mathématiques", "Physique-Chimie"}, profil.getMatieres());
        assertTrue(profil.aPlusieursCahiers());
        assertEquals("Le même nom est permis dans deux matières", "Cahier principal", profil.getCahierNom(physique));
        assertEquals(geometrie, profil.chercherCahier(" mathématiques ", "GÉOMÉTRIE"));
        assertNull(profil.chercherCahier("Physique-Chimie", "Géométrie"));
    }

    @Test
    public void lesNomsVidesOuEnDoubleSontRefuses() {
        DataProfil profil = profilAvecUnCahier();
        String geometrie = profil.creerCahier("Mathématiques", "Géométrie", ONGLETS);

        attendreRefus(profil, "Mathématiques", "  ", DataProfil.NOM_VIDE);
        attendreRefus(profil, "", "Algèbre", DataProfil.NOM_VIDE);
        attendreRefus(profil, "mathématiques", "géométrie", DataProfil.NOM_DEJA_UTILISE);
        attendreRefus(profil, "Mathématiques", DataProfil.DEFAULT_NOTEBOOK_NAME, DataProfil.NOM_DEJA_UTILISE);
        assertEquals("Un refus ne doit créer aucun cahier", 2, profil.getCahierIds().length);

        try {
            profil.renommerCahier(geometrie, "Mathématiques", DataProfil.DEFAULT_NOTEBOOK_NAME);
            fail("Renommer vers un nom déjà pris doit être refusé");
        } catch(IllegalArgumentException attendu) {
            assertEquals(DataProfil.NOM_DEJA_UTILISE, attendu.getMessage());
        }
        assertTrue("Changer seulement la casse de son propre nom est permis", profil.renommerCahier(geometrie, "Mathématiques", "GÉOMÉTRIE"));
        assertEquals("GÉOMÉTRIE", profil.getCahierNom(geometrie));
        assertTrue(profil.renommerCahier(geometrie, "  Physique   Chimie ", " Optique "));
        assertEquals("Physique Chimie", profil.getCahierMatiere(geometrie));
        assertEquals("Optique", profil.getCahierNom(geometrie));
        assertFalse(profil.renommerCahier("42", "Mathématiques", "Inconnu"));
    }

    private static void attendreRefus(DataProfil profil, String matiere, String nom, String raison) {
        try {
            profil.creerCahier(matiere, nom, ONGLETS);
            fail("La création de « " + matiere + " / " + nom + " » aurait dû être refusée");
        } catch(IllegalArgumentException attendu) {
            assertEquals(raison, attendu.getMessage());
        }
    }

    @Test
    public void supprimerUnCahierNeToucheNiLeCahierOuvertNiLesAutres() {
        DataProfil profil = profilAvecUnCahier();
        ajouterChapitre(profil, "notebook", "Fractions", "<p>un demi</p>");
        String physique = profil.creerCahier("Physique-Chimie", "Cahier de l'année", ONGLETS);
        String svt = profil.creerCahier("SVT", "Cahier de l'année", ONGLETS);

        assertFalse("Le cahier ouvert ne se supprime pas", profil.supprimerCahier("0"));
        assertFalse(profil.supprimerCahier("42"));
        assertTrue(profil.supprimerCahier(physique));
        assertArrayEquals(new String[] {"0", svt}, profil.getCahierIds());
        assertNull(profil.getCahierNom(physique));
        assertFalse(profil.activerCahier(physique, ONGLETS));
        assertEquals(1, profil.getCahier("notebook").nbChapitres());

        String nouveau = profil.creerCahier("Physique-Chimie", "Cahier de l'année", ONGLETS);
        assertFalse("Un identifiant supprimé n'est jamais réutilisé", Arrays.asList(physique, svt, "0").contains(nouveau));

        assertTrue(profil.activerCahier(svt, ONGLETS));
        assertTrue("L'ancien cahier ouvert devient supprimable une fois fermé", profil.supprimerCahier("0"));
        assertArrayEquals(new String[] {svt, nouveau}, profil.getCahierIds());
        assertEquals(svt, profil.getCahierActifId());
    }

    @Test
    public void lesCahiersSurviventALEnregistrement() throws Exception {
        DataProfil profil = profilAvecUnCahier();
        ajouterChapitre(profil, "notebook", "Fractions", "<p>un demi</p>");
        String physique = profil.creerCahier("Physique-Chimie", "Cahier de l'année", ONGLETS);
        assertTrue(profil.activerCahier(physique, ONGLETS));
        ajouterChapitre(profil, "notebook", "Circuits", "<p>une pile</p>");
        ajouterChapitre(profil, "evaluation", "Contrôle 1", "<p>sujet</p>");

        DataProfil relu = relire(profil);

        assertArrayEquals(new String[] {"0", physique}, relu.getCahierIds());
        assertEquals(physique, relu.getCahierActifId());
        assertEquals("Physique-Chimie", relu.getCahierMatiere(physique));
        assertEquals("Cahier de l'année", relu.getCahierNom(physique));
        assertArrayEquals(new String[] {"Circuits"}, relu.getCahier("notebook").getTitres());
        assertEquals(1, relu.nbChapitres("0", "notebook"));
        assertEquals(1, relu.nbChapitres(physique, "evaluation"));

        assertTrue(relu.activerCahier("0", ONGLETS));
        assertArrayEquals(new String[] {"Fractions"}, relu.getCahier("notebook").getTitres());
        assertEquals("<p>un demi</p>", relu.getCahier("notebook").getContenuChapitre(0).getContenuHTML());

        DataProfil reluDeuxFois = relire(relu);
        assertEquals("0", reluDeuxFois.getCahierActifId());
        assertTrue(reluDeuxFois.activerCahier(physique, ONGLETS));
        assertArrayEquals(new String[] {"Circuits"}, reluDeuxFois.getCahier("notebook").getTitres());
        assertArrayEquals(new String[] {"Contrôle 1"}, reluDeuxFois.getCahier("evaluation").getTitres());
        assertEquals("<p>une pile</p>", reluDeuxFois.getCahier("notebook").getContenuChapitre(0).getContenuHTML());
    }

    @Test
    public void uneAncienneVersionVoitLeCahierOuvertSousLesClesHistoriques() throws Exception {
        DataProfil profil = profilAvecUnCahier();
        ajouterChapitre(profil, "notebook", "Fractions", "<p>un demi</p>");
        String physique = profil.creerCahier("Physique-Chimie", "Cahier de l'année", ONGLETS);
        assertTrue(profil.activerCahier(physique, ONGLETS));
        ajouterChapitre(profil, "notebook", "Circuits", "<p>une pile</p>");

        DataProfil relu = relire(profil);

        // MathEOS d'origine ne connaît que ces clés : il doit y trouver un cahier complet et cohérent.
        for(String onglet : ONGLETS) {
            Data brut = relu.getData(onglet);
            assertTrue("Clé historique présente : " + onglet, brut != null);
            assertTrue(brut.getElement("size") != null && brut.getElement("indexCourant") != null);
        }
        assertEquals("1", relu.getData("notebook").getElement("size"));
        assertEquals("Circuits", relu.getData("notebook").getData("0").getElement("title"));
    }
}
