package matheos.utils.managers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.awt.Color;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.text.Document;
import org.junit.After;
import org.junit.Test;

/** Le changement de thème sur place garde les composants, leur contenu et la position de saisie. */
public class ThemeVivantTest {

    @After
    public void nettoyer() {
        UIManager.put("Panel.background", null);
        UIManager.put("TextField.background", null);
    }

    @Test
    public void lesComposantsHorsFenetreSontRhabillesSansPerdreLeurContenu() throws Exception {
        final JPanel[] barre = new JPanel[1];
        final JTextField[] champ = new JTextField[1];
        final Document[] document = new Document[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                barre[0] = new JPanel();
                champ[0] = new JTextField("douze caractères ici");
                barre[0].add(champ[0]);
                document[0] = champ[0].getDocument();
                champ[0].select(6, 16);
                // Une barre d'outils gardée en réserve n'appartient à aucune fenêtre : elle se déclare.
                ThemeVivant.suivre(barre[0]);

                // Le nouveau thème change les couleurs du look and feel.
                UIManager.put("Panel.background", new ColorUIResource(0x202020));
                UIManager.put("TextField.background", new ColorUIResource(0x1b1b1b));
                ThemeVivant.appliquer();
            }
        });
        assertEquals(new Color(0x202020), barre[0].getBackground());
        assertEquals(new Color(0x1b1b1b), champ[0].getBackground());
        assertEquals("douze caractères ici", champ[0].getText());
        assertSame("le document, et donc l'historique d'annulation, est le même", document[0], champ[0].getDocument());
        assertEquals("début de la sélection", 6, champ[0].getSelectionStart());
        assertEquals("fin de la sélection", 16, champ[0].getSelectionEnd());
        assertEquals(16, champ[0].getCaretPosition());
    }
}
