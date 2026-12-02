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

    @Test
    public void lesCouleursSurchargeesExistentDansLeThemeDeBase() throws IOException {
        Map<String, String> base = lire("default");
        for(String theme : new String[] {"clair", "sombre"}) {
            for(Map.Entry<String, String> entree : lire(theme).entrySet()) {
                String cle = entree.getKey();
                if(!cle.startsWith("color ") || cle.equals("color button tile")) {continue;}
                assertTrue(theme + " : clé inconnue du thème de base : " + cle, base.containsKey(cle));
                assertTrue(theme + " : couleur mal formée pour " + cle, entree.getValue().matches("0x[0-9a-fA-F]{8}"));
            }
        }
    }

    @Test
    public void seulLeThemeSombreDemandeUnContenuClair() throws IOException {
        assertEquals("light", lire("sombre").get("content palette"));
        assertTrue(lire("sombre").containsKey("color button tile"));
        assertTrue(!lire("clair").containsKey("content palette"));
        assertTrue(!lire("default").containsKey("content palette"));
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
