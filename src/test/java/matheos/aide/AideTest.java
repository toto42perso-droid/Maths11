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
package matheos.aide;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.junit.Test;
import static org.junit.Assert.*;

/** L'aide livrée est complète dans chaque langue : pages, liens, images, et rien qui demande le réseau. */
public class AideTest {

    private static final String[] LANGUES = {"fr", "en"};
    private static final String[] THEMES = {"clair", "sombre"};
    private static final Pattern BALISE_IMAGE = Pattern.compile("<img\\s[^>]*>", Pattern.CASE_INSENSITIVE);

    private static Aide aide(String langue) throws Exception {
        File dossier = Aide.trouver("Langues", langue + "/");
        assertNotNull("dossier d'aide de la langue " + langue, dossier);
        assertEquals(new File("Langues/" + langue + "/aide").getCanonicalFile(), dossier.getCanonicalFile());
        return Aide.charger(dossier);
    }

    private static String attribut(String balise, String nom) {
        Matcher m = Pattern.compile(nom + "=\"([^\"]*)\"").matcher(balise);
        return m.find() ? m.group(1) : null;
    }

    @Test
    public void chaqueLangueALesMemesPagesDansLeMemeOrdre() throws Exception {
        List<String> reference = null;
        for(String langue : LANGUES) {
            Aide aide = aide(langue);
            List<String> fichiers = new ArrayList<>();
            for(Aide.Page page : aide.pages()) {
                fichiers.add(page.fichier);
                assertFalse(langue + " : titre de " + page.fichier, page.titre.isEmpty());
                String html = aide.lire(page);
                assertTrue(langue + "/" + page.fichier + " : le titre du sommaire est celui de la page",
                        html.contains("<title>" + page.titre + "</title>") && html.contains("<h1>" + page.titre + "</h1>"));
                assertTrue(langue + "/" + page.fichier + " : page écrite en UTF-8 sans caractère abîmé", !html.contains("\ufffd") && !html.contains("Ã"));
                assertTrue(langue + "/" + page.fichier + " : fin de page", html.contains("</body>"));
            }
            assertTrue(langue + " : au moins huit pages", fichiers.size() >= 8);
            assertEquals(langue + " : une page par ligne du sommaire", fichiers.size(), new HashSet<>(fichiers).size());
            // Toute page du dossier figure au sommaire.
            Set<String> presentes = new HashSet<>();
            for(File f : aide.dossier().listFiles()) {
                if(f.getName().endsWith(".html")) {presentes.add(f.getName());}
            }
            assertEquals(langue + " : pages du dossier et pages du sommaire", presentes, new HashSet<>(fichiers));
            if(reference == null) {reference = fichiers;}
            else {assertEquals("mêmes pages en " + langue + " qu'en " + LANGUES[0], reference, fichiers);}
        }
    }

    @Test
    public void lesLiensMenentQuelquePart() throws Exception {
        for(String langue : LANGUES) {
            Aide aide = aide(langue);
            for(Aide.Page page : aide.pages()) {
                String html = aide.lire(page);
                for(String lien : Aide.liens(html)) {
                    String ou = langue + "/" + page.fichier + " -> " + lien;
                    if(Aide.estExterne(lien)) {
                        assertTrue(ou + " : seul le dépôt de Maths11 est cité", lien.startsWith("https://github.com/toto42perso-droid/Maths11"));
                        continue;
                    }
                    if(lien.equals(FenetreAide.LIEN_LICENCE)) {continue;}
                    int i = lien.indexOf('#');
                    String fichier = i < 0 ? lien : lien.substring(0, i);
                    String ancre = i < 0 ? null : lien.substring(i + 1);
                    String cible = html;
                    if(!fichier.isEmpty()) {
                        File f = new File(aide.dossier(), fichier);
                        assertTrue(ou + " : fichier absent", f.isFile());
                        if(!fichier.endsWith(".html")) {continue;}
                        assertTrue(ou + " : page hors sommaire", aide.rang(fichier) >= 0);
                        cible = aide.lire(aide.pages().get(aide.rang(fichier)));
                    }
                    if(ancre != null) {assertTrue(ou + " : ancre absente", cible.contains("<a name=\"" + ancre + "\">"));}
                }
            }
        }
    }

    @Test
    public void lesImagesExistentDansLesDeuxThemesALaTailleAnnoncee() throws Exception {
        for(String langue : LANGUES) {
            Aide aide = aide(langue);
            Set<String> citees = new HashSet<>();
            for(Aide.Page page : aide.pages()) {
                String html = aide.lire(page);
                Matcher m = BALISE_IMAGE.matcher(html);
                while(m.find()) {
                    String balise = m.group(), source = attribut(balise, "src");
                    String ou = langue + "/" + page.fichier + " : " + source;
                    assertNotNull(ou, source);
                    assertTrue(ou + " : l'image suit le thème", source.startsWith("images/{theme}/"));
                    assertNotNull(ou + " : texte de remplacement", attribut(balise, "alt"));
                    for(String theme : THEMES) {
                        boolean sombre = theme.equals("sombre");
                        String chemin = Aide.preparer(source, sombre, "1.0");
                        File f = new File(aide.dossier(), chemin);
                        assertTrue(ou + " : absente pour le thème " + theme, f.isFile());
                        citees.add(f.getCanonicalPath());
                        BufferedImage image = ImageIO.read(f);
                        assertNotNull(ou, image);
                        assertEquals(ou + " (" + theme + ") : largeur annoncée", String.valueOf(image.getWidth()), attribut(balise, "width"));
                        assertEquals(ou + " (" + theme + ") : hauteur annoncée", String.valueOf(image.getHeight()), attribut(balise, "height"));
                        assertTrue(ou + " : trop large pour la fenêtre d'aide", image.getWidth() <= 700);
                        // L'image du thème sombre est bien une capture sombre, et inversement.
                        int p = image.getRGB(3, image.getHeight() - 4);
                        int clarte = ((p >> 16) & 0xFF) + ((p >> 8) & 0xFF) + (p & 0xFF);
                        assertEquals(ou + " (" + theme + ") : capture du bon thème", sombre, clarte < 380);
                    }
                }
            }
            // Aucune image livrée n'est inutilisée.
            for(String theme : THEMES) {
                File[] fichiers = new File(aide.dossier(), "images/" + theme).listFiles();
                assertNotNull(langue + " : dossier d'images " + theme, fichiers);
                for(File f : fichiers) {assertTrue(f + " n'est citée par aucune page", citees.contains(f.getCanonicalPath()));}
            }
        }
    }

    @Test
    public void laRechercheIgnoreLesAccentsEtLaCasse() throws Exception {
        Aide aide = aide("fr");
        assertEquals("ecrire a l'ecole", Aide.simplifier("Écrire à l\u2019école"));
        assertEquals("même longueur que l'original", "Thème\u00a0: général".length(), Aide.simplifier("Thème\u00a0: général").length());

        List<String> pages = fichiers(aide.chercher("THEME sombre"));
        assertTrue(pages.toString(), pages.contains("affichage.html"));
        assertTrue("« accentuation » sans accent ni majuscule", fichiers(aide.chercher("Accentuation")).contains("affichage.html"));
        assertTrue(fichiers(aide.chercher("markdown")).contains("fichiers.html"));
        assertTrue(fichiers(aide.chercher("proportionnalite")).contains("outils.html"));
        assertTrue(fichiers(aide.chercher("diagnostic")).contains("depannage.html"));
        assertTrue("le titre compte aussi", fichiers(aide.chercher("raccourcis clavier")).contains("raccourcis.html"));
        assertTrue(aide.chercher("zzzz introuvable").isEmpty());
        assertEquals("une recherche vide garde toutes les pages", aide.pages().size(), aide.chercher("  ").size());
        // Les balises et les adresses ne sont pas du texte.
        assertTrue(aide.chercher("cellspacing").isEmpty());
        assertEquals("a < b & c", Aide.texte("<html><head><title>x</title></head><body><p>a &lt; b &amp;\n c</p></body></html>"));

        assertTrue(fichiers(aide("en").chercher("accent colour")).contains("affichage.html"));
    }

    @Test
    public void lAideDecritCeQueLaVersionApporte() throws Exception {
        for(String langue : LANGUES) {
            Aide aide = aide(langue);
            String tout = "";
            for(Aide.Page page : aide.pages()) {tout += Aide.texte(aide.lire(page)) + "\n";}
            for(String attendu : new String[] {"Markdown", "MATHS11_DIAGNOSTIC", "Autosave-Maths11", "Ctrl+F", "F1", "MathEOS",
                    "François Billioud", "Guillaume Varoquaux", "Ludovic Faubourg", "Frédéric Marinoni",
                    "2026", "https://github.com/toto42perso-droid/Maths11", "{version}"}) {
                assertTrue(langue + " : « " + attendu + " » absent de l'aide", tout.contains(attendu));
            }
            assertFalse(langue + " : aucun nom de titulaire autre que les contributeurs", tout.contains("toto42perso-droid ") );
        }
        String fr = "";
        for(Aide.Page page : aide("fr").pages()) {fr += Aide.texte(aide("fr").lire(page)) + "\n";}
        for(String attendu : Arrays.asList("Mes cahiers", "Couleur d'accentuation", "Encadrer les boutons", "Celle de Windows",
                "Automatique", "Règles personnelles", "Les contributeurs de Maths11")) {
            assertTrue("« " + attendu + " » absent de l'aide en français", fr.contains(attendu));
        }
        assertEquals("version 1.4 — clair", Aide.preparer("version {version} — {theme}", false, "1.4"));
        assertEquals("images/sombre/a.png", Aide.preparer("images/{theme}/a.png", true, null));
    }

    @Test
    public void laFenetreAProposCiteMaths11EtLesAuteursDeMathEOS() throws Exception {
        for(String langue : new String[] {"francais", "english"}) {
            String message = null;
            for(String ligne : new String(java.nio.file.Files.readAllBytes(new File("Langues/" + langue + ".lang").toPath()),
                    java.nio.charset.StandardCharsets.UTF_8).split("\\r?\\n")) {
                if(ligne.startsWith("about message::")) {message = ligne;}
            }
            assertNotNull(langue, message);
            for(String attendu : new String[] {"Copyright © 2026 Les contributeurs de Maths11", "https://github.com/toto42perso-droid/Maths11",
                    "MathEOS", "François Billioud", "Guillaume Varoquaux", "Ludovic Faubourg", "Frédéric Marinoni", "%s"}) {
                assertTrue(langue + " : « " + attendu + " » absent de la fenêtre À propos", message.contains(attendu));
            }
        }
    }

    @Test
    public void uneLangueSansAideRetombeSurLeFrancais() throws Exception {
        File dossier = Aide.trouver("Langues", "xx/");
        assertNotNull(dossier);
        assertEquals(new File("Langues/fr/aide").getCanonicalFile(), dossier.getCanonicalFile());
        assertNull(Aide.trouver("dossier-qui-n-existe-pas", "fr/"));
    }

    private static List<String> fichiers(List<Aide.Page> pages) {
        List<String> l = new ArrayList<>();
        for(Aide.Page p : pages) {l.add(p.fichier);}
        return l;
    }
}
