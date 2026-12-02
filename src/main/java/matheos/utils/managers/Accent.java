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
package matheos.utils.managers;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Locale;
import matheos.utils.fichiers.FichierML;

/**
 * Couleur d'accentuation des thèmes modernes : celle des onglets, des boutons sélectionnés,
 * des cadres de saisie et des touches de couleur des icônes.
 * <p>
 * La préférence vaut {@link #SYSTEME} (la couleur choisie dans les paramètres du système, suivie
 * pendant que le logiciel est ouvert), {@link #THEME} (la couleur prévue par le thème) ou une couleur
 * écrite {@code #rrggbb}. La couleur retenue est ensuite {@linkplain #adapter(int, int) adaptée} au fond
 * du thème pour rester lisible, en clair comme en sombre.
 */
public final class Accent {

    /** Préférence : la couleur d'accentuation du système. */
    public static final String SYSTEME = "systeme";
    /** Préférence : la couleur prévue par le fichier de thème. */
    public static final String THEME = "theme";

    /** Couleurs proposées dans les préférences : nom (clé de traduction {@code accent name ...}) et valeur. */
    public static final String[][] PROPOSEES = {
        {"blue", "#0f6cbd"}, {"teal", "#038387"}, {"green", "#107c10"}, {"purple", "#744da9"},
        {"pink", "#c239b3"}, {"red", "#c42b1c"}, {"orange", "#ca5010"}, {"grey", "#69797e"},
    };

    /** Contraste minimal de la couleur d'accentuation sur le fond d'un thème clair, et d'un thème sombre. */
    static final double CONTRASTE_CLAIR = 4.5, CONTRASTE_SOMBRE = 6.0;

    private Accent() {}

    /** Lit une couleur écrite {@code #rrggbb}. @return la couleur sans transparence, ou null si l'écriture est autre */
    public static Integer lire(String valeur) {
        if(valeur == null) {return null;}
        String s = valeur.trim();
        if(!s.matches("#[0-9a-fA-F]{6}")) {return null;}
        return Integer.parseInt(s.substring(1), 16);
    }

    /** Écrit une couleur sous la forme {@code #rrggbb}. */
    public static String ecrire(int rgb) {
        return String.format(Locale.ROOT, "#%06x", rgb & 0xFFFFFF);
    }

    /** Ramène une préférence quelconque à une écriture reconnue ; une valeur inconnue devient {@link #SYSTEME}. */
    public static String normaliser(String preference) {
        if(preference == null) {return SYSTEME;}
        String s = preference.trim().toLowerCase(Locale.ROOT);
        if(THEME.equals(s)) {return THEME;}
        return lire(s) != null ? s : SYSTEME;
    }

    /**
     * Couleur demandée par l'utilisateur.
     * @param preference valeur de la préférence
     * @param systeme couleur d'accentuation du système, ou null s'il n'en indique pas
     * @return la couleur demandée, ou null s'il faut garder celle du thème
     */
    public static Integer demandee(String preference, Integer systeme) {
        String p = normaliser(preference);
        if(THEME.equals(p)) {return null;}
        if(SYSTEME.equals(p)) {return systeme == null ? null : Integer.valueOf(systeme & 0xFFFFFF);}
        return lire(p);
    }

    /** Luminance relative d'une couleur, de 0 (noir) à 1 (blanc). */
    static double luminance(int rgb) {
        return 0.2126 * lineaire((rgb >> 16) & 0xFF) + 0.7152 * lineaire((rgb >> 8) & 0xFF) + 0.0722 * lineaire(rgb & 0xFF);
    }

    private static double lineaire(int composante) {
        double c = composante / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** Rapport de contraste entre deux couleurs, de 1 (identiques) à 21 (noir sur blanc). */
    public static double contraste(int a, int b) {
        double la = luminance(a), lb = luminance(b);
        return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
    }

    /** Vrai si le fond est celui d'un thème sombre. */
    public static boolean estSombre(int fond) {
        return luminance(fond) < 0.2;
    }

    /**
     * Rend une couleur lisible sur le fond du thème : elle est éclaircie sur un fond sombre, foncée sur
     * un fond clair, sans changer de teinte, jusqu'à atteindre le contraste voulu. Une couleur déjà
     * assez contrastée est rendue telle quelle.
     */
    public static int adapter(int rgb, int fond) {
        rgb &= 0xFFFFFF;
        boolean sombre = estSombre(fond);
        double seuil = sombre ? CONTRASTE_SOMBRE : CONTRASTE_CLAIR;
        if(contraste(rgb, fond) >= seuil) {return rgb;}
        float[] tsl = versTSL(rgb);
        int resultat = rgb;
        for(int pas = 0; pas < 100 && contraste(resultat, fond) < seuil; pas++) {
            tsl[2] = Math.max(0f, Math.min(1f, tsl[2] + (sombre ? 0.01f : -0.01f)));
            resultat = depuisTSL(tsl[0], tsl[1], tsl[2]);
        }
        return resultat;
    }

    /** Fond d'un élément sélectionné : la couleur d'accentuation, très pâle en clair et très sombre en sombre. */
    public static int teinte(int accent, boolean sombre) {
        return sombre ? melanger(accent, 0x000000, 0.33) : melanger(accent, 0xFFFFFF, 0.18);
    }

    /** Mélange deux couleurs. @param part part de la première, de 0 à 1 */
    static int melanger(int a, int b, double part) {
        int r = (int) Math.round(((a >> 16) & 0xFF) * part + ((b >> 16) & 0xFF) * (1 - part));
        int v = (int) Math.round(((a >> 8) & 0xFF) * part + ((b >> 8) & 0xFF) * (1 - part));
        int bl = (int) Math.round((a & 0xFF) * part + (b & 0xFF) * (1 - part));
        return (r << 16) | (v << 8) | bl;
    }

    /** Teinte, saturation et luminosité (chacune de 0 à 1) d'une couleur. */
    static float[] versTSL(int rgb) {
        float r = ((rgb >> 16) & 0xFF) / 255f, v = ((rgb >> 8) & 0xFF) / 255f, b = (rgb & 0xFF) / 255f;
        float max = Math.max(r, Math.max(v, b)), min = Math.min(r, Math.min(v, b));
        float l = (max + min) / 2f, t = 0f, s = 0f;
        if(max != min) {
            float d = max - min;
            s = l > 0.5f ? d / (2f - max - min) : d / (max + min);
            if(max == r) {t = (v - b) / d + (v < b ? 6f : 0f);}
            else if(max == v) {t = (b - r) / d + 2f;}
            else {t = (r - v) / d + 4f;}
            t /= 6f;
        }
        return new float[] {t, s, l};
    }

    static int depuisTSL(float t, float s, float l) {
        if(s == 0f) {
            int gris = Math.round(l * 255f);
            return (gris << 16) | (gris << 8) | gris;
        }
        float q = l < 0.5f ? l * (1f + s) : l + s - l * s;
        float p = 2f * l - q;
        int r = Math.round(composante(p, q, t + 1f / 3f) * 255f);
        int v = Math.round(composante(p, q, t) * 255f);
        int b = Math.round(composante(p, q, t - 1f / 3f) * 255f);
        return (r << 16) | (v << 8) | b;
    }

    private static float composante(float p, float q, float t) {
        if(t < 0f) {t += 1f;}
        if(t > 1f) {t -= 1f;}
        if(t < 1f / 6f) {return p + (q - p) * 6f * t;}
        if(t < 0.5f) {return q;}
        if(t < 2f / 3f) {return p + (q - p) * (2f / 3f - t) * 6f;}
        return p;
    }

    // ------------------------------------------------------------------ couleur en vigueur

    private static volatile Recoloration enVigueur;
    private static volatile Integer appliquee;

    /**
     * Annonce la couleur d'accentuation en vigueur, après le chargement d'un thème.
     * @param duTheme couleur d'accentuation écrite dans le thème (celle des icônes livrées), ou null
     * @param retenue couleur qui la remplace, ou null si le thème garde la sienne
     */
    public static void definir(Integer duTheme, Integer retenue) {
        appliquee = retenue != null ? retenue : duTheme;
        enVigueur = duTheme == null || retenue == null || (duTheme & 0xFFFFFF) == (retenue & 0xFFFFFF)
                ? null : new Recoloration(duTheme, retenue);
    }

    /**
     * Remplace, dans un thème qui vient d'être lu, sa couleur d'accentuation par celle que demande
     * l'utilisateur. Le thème désigne lui-même ce qui suit cette couleur : sa clé {@code accent}, les
     * couleurs listées dans les blocs {@code accent colors} et {@code accent tints}, et les variables
     * {@code @accentColor} et {@code @accentTint} de son bloc {@code laf}. Un thème sans clé
     * {@code accent} n'est pas modifié.
     * @param theme le thème en mémoire (le fichier n'est pas touché)
     * @param preference la préférence de l'utilisateur
     * @param systeme la couleur d'accentuation du système, ou null
     * @return la couleur mise en place, ou null si le thème garde la sienne
     */
    public static Integer appliquer(FichierML theme, String preference, Integer systeme) {
        Integer duTheme = lire(theme.getContenu("accent"));
        Integer voulue = duTheme == null ? null : demandee(preference, systeme);
        Integer fond = null;
        try {
            String s = theme.getContenu("color window background");
            if(s != null) {fond = Long.decode(s.trim()).intValue() & 0xFFFFFF;}
        } catch(NumberFormatException ex) {
            fond = null;
        }
        if(voulue == null || fond == null) {definir(duTheme, null); return null;}
        int accent = adapter(voulue, fond);
        if(accent == duTheme) {definir(duTheme, null); return null;}
        String couleur = String.format(Locale.ROOT, "0xff%06x", accent);
        String teinte = String.format(Locale.ROOT, "0xff%06x", teinte(accent, estSombre(fond)));
        String[] cles = theme.getContenuBloc("accent colors");
        if(cles != null) {for(String cle : cles) {if(!cle.trim().isEmpty()) {theme.remplacer(cle.trim(), couleur);}}}
        cles = theme.getContenuBloc("accent tints");
        if(cles != null) {for(String cle : cles) {if(!cle.trim().isEmpty()) {theme.remplacer(cle.trim(), teinte);}}}
        String[] laf = theme.getContenuBloc("laf");
        if(laf != null) {
            String[] copie = laf.clone();
            for(int i = 0; i < copie.length; i++) {
                if(copie[i].startsWith("@accentColor::")) {copie[i] = "@accentColor::#" + couleur.substring(4);}
                else if(copie[i].startsWith("@accentTint::")) {copie[i] = "@accentTint::#" + teinte.substring(4);}
            }
            theme.remplacerBloc("laf", copie);
        }
        definir(duTheme, accent);
        return accent;
    }

    /** Couleur d'accentuation affichée en ce moment, ou null si le thème chargé n'en déclare pas. */
    public static Integer appliquee() {return appliquee;}

    /** Transformation à appliquer aux icônes du thème, ou null si elles gardent leurs couleurs. */
    public static Recoloration recoloration() {return enVigueur;}

    /**
     * Remplace dans une image la couleur d'accentuation d'origine par une autre. Les points de l'image
     * dont la teinte est celle de la couleur d'origine prennent la nouvelle teinte ; leur vivacité et
     * leur clarté sont transposées, ce qui conserve les dégradés des bords et les fonds pâles.
     */
    public static final class Recoloration {

        /** Écart de teinte toléré autour de la couleur d'origine (un tour complet vaut 1). */
        private static final float TOLERANCE = 0.065f;
        /** En dessous de cette saturation un point est gris : il n'est pas touché. */
        private static final float SATURATION_MIN = 0.08f;

        private final float t0, s0, c0, t1, s1, c1;

        Recoloration(int origine, int nouvelle) {
            float[] a = Color.RGBtoHSB((origine >> 16) & 0xFF, (origine >> 8) & 0xFF, origine & 0xFF, null);
            float[] b = Color.RGBtoHSB((nouvelle >> 16) & 0xFF, (nouvelle >> 8) & 0xFF, nouvelle & 0xFF, null);
            t0 = a[0]; s0 = Math.max(a[1], 0.01f); c0 = Math.max(a[2], 0.01f);
            t1 = b[0]; s1 = b[1]; c1 = b[2];
        }

        /** Transforme un point (transparence comprise, qui est conservée). */
        public int appliquer(int argb) {
            if((argb >>> 24) == 0) {return argb;}
            float[] tsc = Color.RGBtoHSB((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, null);
            if(tsc[1] < SATURATION_MIN) {return argb;}
            float ecart = Math.abs(tsc[0] - t0);
            if(ecart > 0.5f) {ecart = 1f - ecart;}
            if(ecart > TOLERANCE) {return argb;}
            float t = t1 + (tsc[0] - t0);
            t -= (float) Math.floor(t);
            float s = Math.min(1f, tsc[1] * s1 / s0);
            float c = Math.min(1f, tsc[2] * c1 / c0);
            return (argb & 0xFF000000) | (Color.HSBtoRGB(t, s, c) & 0xFFFFFF);
        }

        /** @return une copie recolorée de l'image */
        public BufferedImage appliquer(BufferedImage image) {
            int largeur = image.getWidth(), hauteur = image.getHeight();
            BufferedImage copie = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_ARGB);
            int[] points = image.getRGB(0, 0, largeur, hauteur, null, 0, largeur);
            int dernier = 0, resultat = 0;
            for(int i = 0; i < points.length; i++) {
                // Les icônes ont de grands aplats : le dernier calcul sert souvent au point suivant.
                if(points[i] != dernier || i == 0) {dernier = points[i]; resultat = appliquer(dernier);}
                points[i] = resultat;
            }
            copie.setRGB(0, 0, largeur, hauteur, points, 0, largeur);
            return copie;
        }
    }
}
