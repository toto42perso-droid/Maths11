/**
 * Maths11 — couleur d'interface qui suit le thème chargé.
 *
 * Ce fichier fait partie de Maths11, dérivé de MathEOS. Il est distribué
 * sous les termes de la licence publique générale GNU (GPL) version 3, avec
 * les conditions additionnelles de MathEOS (voir LICENSE.TXT et
 * LICENSE_FR.TXT), comme le reste du logiciel.
 */
package matheos.utils.managers;

import java.awt.Color;
import matheos.IHM;

/**
 * Couleur lue dans le fichier de thème à chaque utilisation, et non une fois pour toutes.
 * Un composant qui la reçoit (fond, bordure, texte) change donc de couleur dès qu'un autre thème
 * est chargé : il suffit de le repeindre, sans le reconstruire.
 * <p>
 * Elle est réservée à l'habillage de l'interface (barres, menus, cadres). Les couleurs du contenu
 * des cahiers restent des {@link Color} ordinaires, obtenues par {@link ColorManager#get(String)}.
 */
@SuppressWarnings("serial")
public final class CouleurTheme extends Color {

    /** D'où viennent les valeurs : le fichier de thème chargé, ou une table dans les essais. */
    interface Source {
        /** @return la valeur de la balise, par exemple {@code 0xff202020}, ou null si elle est absente */
        String lire(String balise);
    }

    private static final Source THEME_CHARGE = new Source() {
        @Override
        public String lire(String balise) {return IHM.getThemeElement(balise);}
    };
    private static volatile Source source = THEME_CHARGE;

    /** Remplace la source des valeurs (null rétablit le fichier de thème) et fait relire toutes les couleurs. */
    static void setSource(Source nouvelle) {
        source = nouvelle == null ? THEME_CHARGE : nouvelle;
        themeCharge();
    }

    /** Augmente à chaque chargement de thème : les valeurs mémorisées sont alors relues. */
    private static volatile int generation = 0;

    private final String balise;
    private final int secours;
    private transient int generationLue = -1;
    private transient int valeur;

    CouleurTheme(String balise, int secours) {
        super(secours, true);
        this.balise = balise;
        this.secours = secours;
    }

    /** À appeler après le chargement d'un fichier de thème. */
    public static void themeCharge() {generation++;}

    private int valeur() {
        int g = generation;
        if(generationLue != g) {
            int lue = secours;
            try {
                String s = source.lire(balise);
                if(s != null) {lue = Long.decode(s.trim()).intValue();}
            } catch(RuntimeException ex) {
                lue = secours;
            }
            valeur = lue;
            generationLue = g;
        }
        return valeur;
    }

    @Override public int getRGB() {return valeur();}
    @Override public int getRed() {return (valeur() >> 16) & 0xFF;}
    @Override public int getGreen() {return (valeur() >> 8) & 0xFF;}
    @Override public int getBlue() {return valeur() & 0xFF;}
    @Override public int getAlpha() {return (valeur() >> 24) & 0xFF;}
    @Override public int getTransparency() {
        int alpha = getAlpha();
        return alpha == 0xFF ? OPAQUE : alpha == 0 ? BITMASK : TRANSLUCENT;
    }
    @Override public float[] getRGBComponents(float[] t) {
        float[] f = t == null ? new float[4] : t;
        f[0] = getRed() / 255f; f[1] = getGreen() / 255f; f[2] = getBlue() / 255f; f[3] = getAlpha() / 255f;
        return f;
    }
    @Override public float[] getRGBColorComponents(float[] t) {
        float[] f = t == null ? new float[3] : t;
        f[0] = getRed() / 255f; f[1] = getGreen() / 255f; f[2] = getBlue() / 255f;
        return f;
    }
    @Override public float[] getComponents(float[] t) {return getRGBComponents(t);}
    @Override public float[] getColorComponents(float[] t) {return getRGBColorComponents(t);}
    @Override public boolean equals(Object o) {return o == this;}
    @Override public int hashCode() {return System.identityHashCode(this);}
    @Override public String toString() {return "CouleurTheme[" + balise + "=" + String.format("#%08x", valeur()) + "]";}

    /** Une couleur dérivée est figée : c'est une couleur ordinaire, calculée à partir de la valeur du moment. */
    @Override public Color brighter() {return new Color(valeur(), true).brighter();}
    @Override public Color darker() {return new Color(valeur(), true).darker();}
}
