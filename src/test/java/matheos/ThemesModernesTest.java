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
package matheos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/** Vérifie les fichiers des thèmes clair et sombre et la liste proposée dans le dialogue « Affichage ». */
public class ThemesModernesTest {

    /** Lit les lignes « clé::valeur » d'un fichier de thème, y compris celles des blocs. */
    private static Map<String, String> lire(String theme) throws IOException {
        Map<String, String> valeurs = new LinkedHashMap<>();
        for(String ligne : Files.readAllLines(Paths.get("Themes", theme + ".th"), StandardCharsets.UTF_8)) {
            String[] morceaux = ligne.split("::");
            if(morceaux.length == 2) {valeurs.put(morceaux[0].trim(), morceaux[1].trim());}
        }
        return valeurs;
    }

    @Test
    public void lesThemesModernesUtilisentLeBonLookAndFeel() throws IOException {
        assertEquals("flatlaf-light", lire("clair").get("laf"));
        assertEquals("flatlaf-dark", lire("sombre").get("laf"));
    }

    /** Couleurs propres au style plat des thèmes modernes : le thème de base, en relief, n'en a pas besoin. */
    private static final List<String> COULEURS_DU_STYLE_PLAT = Arrays.asList(
            "color button hover", "color button pressed", "color button selected", "color button selected border",
            "color button fill", "color button border");

    @Test
    public void lesCouleursSurchargeesExistentDansLeThemeDeBase() throws IOException {
        Map<String, String> base = lire("default");
        for(String theme : new String[] {"clair", "sombre"}) {
            Map<String, String> valeurs = lire(theme);
            for(Map.Entry<String, String> entree : valeurs.entrySet()) {
                String cle = entree.getKey();
                if(!cle.startsWith("color ")) {continue;}
                assertTrue(theme + " : clé inconnue du thème de base : " + cle, base.containsKey(cle) || COULEURS_DU_STYLE_PLAT.contains(cle));
                assertTrue(theme + " : couleur mal formée pour " + cle, entree.getValue().matches("0x[0-9a-fA-F]{8}"));
            }
            assertEquals(theme, "flat", valeurs.get("button style"));
            for(String cle : COULEURS_DU_STYLE_PLAT) {assertTrue(theme + " : " + cle, valeurs.containsKey(cle));}
            assertTrue(theme + " : les tuiles claires derrière les icônes ont été remplacées par de vraies icônes",
                    !valeurs.containsKey("color button tile") && !valeurs.containsKey("color button background"));
        }
    }

    @Test
    public void leContenuDesCahiersResteClairDansLesDeuxThemes() throws IOException {
        assertEquals("light", lire("sombre").get("content palette"));
        assertEquals("light", lire("clair").get("content palette"));
        assertTrue(!lire("default").containsKey("content palette"));
    }

    /** Lit les clés d'une sous-section « -- nom -- » d'un fichier de thème. */
    private static Map<String, String> lireSection(String theme, String section) throws IOException {
        Map<String, String> valeurs = new LinkedHashMap<>();
        boolean dedans = false;
        for(String ligne : Files.readAllLines(Paths.get("Themes", theme + ".th"), StandardCharsets.UTF_8)) {
            if(ligne.startsWith("-- ") || ligne.startsWith("==")) {dedans = ligne.trim().equals("-- " + section + " --"); continue;}
            String[] morceaux = ligne.split("::");
            if(dedans && morceaux.length == 2) {valeurs.put(morceaux[0].trim(), morceaux[1].trim());}
        }
        return valeurs;
    }

    /**
     * Le passage du clair au sombre se fait sans reconstruire l'interface : il ne doit donc changer
     * que l'habillage. Les deux fichiers ont les mêmes clés, le même contenu et aucune police propre.
     */
    @Test
    public void clairEtSombreNeDifferentQueParLHabillage() throws IOException {
        Map<String, String> clair = lire("clair"), sombre = lire("sombre");
        assertEquals("mêmes clés dans les deux thèmes", clair.keySet(), sombre.keySet());

        Map<String, String> contenu = lireSection("clair", "contenu");
        assertTrue("la section du contenu existe", !contenu.isEmpty());
        assertEquals("le contenu des cahiers est identique", contenu, lireSection("sombre", "contenu"));

        Map<String, String> interfaceClaire = lireSection("clair", "interface"), lafClair = lireSection("clair", "laf");
        for(Map.Entry<String, String> entree : clair.entrySet()) {
            String cle = entree.getKey(), autre = sombre.get(cle);
            assertTrue("pas de police propre à un thème moderne : " + cle, !cle.startsWith("font "));
            if(entree.getValue().equals(autre)) {continue;}
            boolean icone = entree.getValue().startsWith("images/moderne/clair/")
                    && autre.equals(entree.getValue().replace("images/moderne/clair/", "images/moderne/sombre/"));
            assertTrue("différence inattendue entre clair et sombre : " + cle,
                    icone || cle.equals("laf") || cle.equals("accent") || interfaceClaire.containsKey(cle) || lafClair.containsKey(cle));
        }
    }

    @Test
    public void chaqueIconeDesThemesModernesExiste() throws IOException {
        Map<String, String> base = lire("default");
        for(String theme : new String[] {"clair", "sombre"}) {
            int icones = 0;
            for(Map.Entry<String, String> entree : lire(theme).entrySet()) {
                String chemin = entree.getValue();
                if(!chemin.startsWith("images/")) {continue;}
                icones++;
                assertTrue(theme + " : image absente pour « " + entree.getKey() + " » : " + chemin, Files.isRegularFile(Paths.get(chemin)));
            }
            assertTrue(theme + " : jeu d'icônes incomplet (" + icones + ")", icones >= 120);
            // Aucune icône de bouton du thème de base ne doit rester visible : dessinées en noir, elles disparaîtraient sur fond sombre.
            for(Map.Entry<String, String> entree : base.entrySet()) {
                String cle = entree.getKey(), chemin = entree.getValue();
                boolean imageDeBase = chemin.startsWith("images/") && (chemin.endsWith(".png") || chemin.endsWith(".jpg"));
                if(!imageDeBase || !Files.isRegularFile(Paths.get(chemin))) {continue;}
                assertTrue(theme + " : l'icône « " + cle + " » vient encore du thème de base", lire(theme).containsKey(cle));
            }
        }
    }

    @Test
    public void laPageResteBlancheDansLesDeuxThemes() throws IOException {
        for(String theme : new String[] {"clair", "sombre"}) {
            Map<String, String> valeurs = lire(theme);
            assertEquals(theme, "#ffffff", valeurs.get("TextPane.background"));
            assertEquals(theme, "#000000", valeurs.get("TextPane.foreground"));
        }
    }

    @Test
    public void laListeCommenceParAutomatiqueClairSombre() {
        List<String> themes = PreferencesAffichage.themesProposes(new String[] {"orange", "sombre", "default", "clair", "blue", "matheos"});
        assertEquals(Arrays.asList("systeme", "clair", "sombre", "blue", "default", "matheos", "orange"), themes);
        assertEquals(Arrays.asList("systeme", "clair", "sombre"), PreferencesAffichage.themesProposes(null));
    }
}
