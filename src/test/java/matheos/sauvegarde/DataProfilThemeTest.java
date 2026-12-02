package matheos.sauvegarde;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Le thème du profil reste lisible par MathEOS tout en retenant le choix fait sous Maths11. */
public class DataProfilThemeTest {

    private static DataProfil profil(String theme) {
        return new DataProfil("Durand", "Zoe", 1, "francais", theme, "A");
    }

    @Test
    public void unThemeModerneLaisseUnThemeConnuDansLeChampHistorique() {
        for(String theme : new String[] {"systeme", "clair", "sombre"}) {
            DataProfil p = profil(theme);
            assertEquals(theme, p.getTheme());
            assertEquals("default", p.getElement("theme"));
        }
    }

    @Test
    public void unThemeDOrigineEstEcritDansLesDeuxChamps() {
        DataProfil p = profil("blue");
        assertEquals("blue", p.getTheme());
        assertEquals("blue", p.getElement("theme"));
        p.setTheme("default");
        assertEquals("default", p.getTheme());
        assertEquals("default", p.getElement("theme"));
    }

    @Test
    public void unAncienProfilAuThemeDOriginePasseEnAutomatique() {
        DataProfil p = profil("default");
        p.putElement("_maths11_theme", "");// profil enregistré par MathEOS : pas de choix fait sous Maths11
        assertEquals("systeme", p.getTheme());
    }

    @Test
    public void unAncienProfilGardeLeThemeQuIlAvaitChoisi() {
        DataProfil p = profil("orange");
        p.putElement("_maths11_theme", "");
        assertEquals("orange", p.getTheme());
    }
}
