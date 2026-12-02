package matheos.utils.managers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.awt.Color;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JPanel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Une couleur d'habillage suit le thème chargé sans que le composant qui la porte soit reconstruit. */
public class CouleurThemeTest {

    private final Map<String, String> theme = new HashMap<>();

    @Before
    public void preparer() {
        theme.clear();
        theme.put("color tool bar background", "0xfffbfbfb");
        CouleurTheme.setSource(new CouleurTheme.Source() {
            @Override
            public String lire(String balise) {return theme.get(balise);}
        });
    }

    @After
    public void nettoyer() {
        CouleurTheme.setSource(null);
    }

    private void charger(String valeur) {
        theme.put("color tool bar background", valeur);
        CouleurTheme.themeCharge();
    }

    @Test
    public void laCouleurChangeAvecLeTheme() {
        Color couleur = new CouleurTheme("color tool bar background", 0xff000000);
        assertEquals(0xfffbfbfb, couleur.getRGB());
        assertEquals(0xfb, couleur.getRed());

        charger("0xff2b2b2b");
        assertEquals(0xff2b2b2b, couleur.getRGB());
        assertEquals(0x2b, couleur.getRed());
        assertEquals(0x2b, couleur.getGreen());
        assertEquals(0x2b, couleur.getBlue());
        assertEquals(255, couleur.getAlpha());
        assertEquals(Transparency.OPAQUE, couleur.getTransparency());
        assertEquals(0x2b / 255f, couleur.getRGBComponents(null)[0], 1e-6);
    }

    @Test
    public void laValeurNEstReluQuAuChargementDUnTheme() {
        Color couleur = new CouleurTheme("color tool bar background", 0xff000000);
        assertEquals(0xfffbfbfb, couleur.getRGB());
        theme.put("color tool bar background", "0xff2b2b2b");
        assertEquals("sans chargement de thème, la valeur mémorisée est gardée", 0xfffbfbfb, couleur.getRGB());
        CouleurTheme.themeCharge();
        assertEquals(0xff2b2b2b, couleur.getRGB());
    }

    @Test
    public void uneBaliseAbsenteOuIllisibleGardeLaCouleurDeSecours() {
        assertEquals(0xff123456, new CouleurTheme("color inconnue", 0xff123456).getRGB());
        Color couleur = new CouleurTheme("color tool bar background", 0xff123456);
        charger("pas une couleur");
        assertEquals(0xff123456, couleur.getRGB());
    }

    @Test
    public void laTransparenceEstRespectee() {
        Color couleur = new CouleurTheme("color tool bar background", 0xff000000);
        charger("0x80ffffff");
        assertEquals(0x80, couleur.getAlpha());
        assertEquals(Transparency.TRANSLUCENT, couleur.getTransparency());
    }

    @Test
    public void unComposantDejaConstruitEstRepeintDansLaNouvelleCouleur() {
        JPanel barre = new JPanel();
        barre.setOpaque(true);
        barre.setSize(8, 8);
        barre.setBackground(new CouleurTheme("color tool bar background", 0xff000000));

        assertEquals(0xfffbfbfb, peindre(barre));
        charger("0xff2b2b2b");
        assertEquals("le même composant, sans nouvel appel à setBackground", 0xff2b2b2b, peindre(barre));
    }

    @Test
    public void lesCouleursDeriveesSontFigees() {
        Color couleur = new CouleurTheme("color tool bar background", 0xff000000);
        Color sombre = couleur.darker();
        charger("0xff2b2b2b");
        assertNotEquals(couleur.getRGB(), sombre.getRGB());
        assertEquals(new Color(0xfbfbfb).darker(), sombre);
    }

    private static int peindre(JPanel panneau) {
        BufferedImage image = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = image.createGraphics();
        panneau.paint(g);
        g.dispose();
        return image.getRGB(4, 4);
    }
}
