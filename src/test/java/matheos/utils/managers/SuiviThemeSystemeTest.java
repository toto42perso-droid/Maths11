package matheos.utils.managers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.SwingUtilities;
import org.junit.After;
import org.junit.Test;

/** Le thème automatique suit le système pendant que le logiciel est ouvert. */
public class SuiviThemeSystemeTest {

    @After
    public void nettoyer() {
        System.clearProperty(ThemeSysteme.PROPRIETE_FORCEE);
        ThemeSysteme.oublier();
    }

    @Test
    public void unChangementDuSystemeChangeLeThemeAutomatiqueSansRelancer() throws Exception {
        System.setProperty(ThemeSysteme.PROPRIETE_FORCEE, "clair");
        ThemeSysteme.oublier();
        assertEquals("clair", ThemeSysteme.resoudre(ThemeSysteme.AUTO));

        final List<String> recus = Collections.synchronizedList(new ArrayList<String>());
        final boolean[] dansLeFilDAffichage = {true};
        SuiviThemeSysteme.demarrer(new SuiviThemeSysteme.Ecouteur() {
            @Override
            public void themeSystemeChange(boolean sombre) {
                dansLeFilDAffichage[0] &= SwingUtilities.isEventDispatchThread();
                // L'écouteur relit le thème à charger : il doit déjà voir le nouveau réglage.
                recus.add(sombre + ":" + ThemeSysteme.resoudre(ThemeSysteme.AUTO));
            }
        });
        assertEquals("réglage imposé : aucune surveillance n'est lancée", SuiviThemeSysteme.MODE_FORCE, SuiviThemeSysteme.getMode());

        SuiviThemeSysteme.signaler(true);
        assertEquals("le nouveau réglage est connu tout de suite", "sombre", ThemeSysteme.resoudre(ThemeSysteme.AUTO));
        SuiviThemeSysteme.signaler(false);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {}
        });

        assertEquals(2, recus.size());
        assertEquals("true:", recus.get(0).substring(0, 5));
        assertEquals("false:clair", recus.get(1));
        assertTrue(dansLeFilDAffichage[0]);
        assertEquals("clair", ThemeSysteme.resoudre(ThemeSysteme.AUTO));
    }

    @Test
    public void unThemeChoisiExplicitementNeSuitPasLeSysteme() {
        SuiviThemeSysteme.signaler(true);
        assertEquals("sombre", ThemeSysteme.resoudre(ThemeSysteme.AUTO));
        assertEquals("clair", ThemeSysteme.resoudre("clair"));
        assertEquals("default", ThemeSysteme.resoudre("default"));
        assertFalse(ThemeSysteme.AUTO.equals(ThemeSysteme.resoudre(ThemeSysteme.AUTO)));
    }
}
