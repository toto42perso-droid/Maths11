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
import java.io.File;
import java.util.Arrays;
import javax.imageio.ImageIO;
import matheos.utils.fichiers.FichierML;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class AccentTest {

    private static final int FOND_CLAIR = 0xf3f3f3, FOND_SOMBRE = 0x202020;

    @After
    public void remettre() {
        Accent.definir(null, null);
        System.clearProperty(ThemeSysteme.PROPRIETE_ACCENT);
        ThemeSysteme.oublierAccent();
    }

    private static float teinteDe(int rgb) {
        return Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null)[0];
    }

    private static float ecartDeTeinte(int a, int b) {
        float e = Math.abs(teinteDe(a) - teinteDe(b));
        return e > 0.5f ? 1f - e : e;
    }

    @Test
    public void laPreferenceEstLueSansSurprise() {
        assertEquals(Integer.valueOf(0x0f6cbd), Accent.lire("#0F6cbd"));
        assertNull(Accent.lire("0f6cbd"));
        assertNull(Accent.lire("#12345"));
        assertNull(Accent.lire(null));
        assertEquals("#00ff7f", Accent.ecrire(0xff00ff7f));
        assertEquals(Accent.SYSTEME, Accent.normaliser(null));
        assertEquals(Accent.SYSTEME, Accent.normaliser("n'importe quoi"));
        assertEquals(Accent.THEME, Accent.normaliser(" Theme "));
        assertEquals("#c42b1c", Accent.normaliser("#C42B1C"));
    }

    @Test
    public void laCouleurDemandeeVientDuSystemeDuThemeOuDeLUtilisateur() {
        assertEquals(Integer.valueOf(0x107c10), Accent.demandee(Accent.SYSTEME, 0xff107c10));
        assertNull("sans couleur du système, le thème garde la sienne", Accent.demandee(Accent.SYSTEME, null));
        assertNull(Accent.demandee(Accent.THEME, 0x107c10));
        assertEquals(Integer.valueOf(0xc42b1c), Accent.demandee("#c42b1c", 0x107c10));
        assertEquals("une préférence inconnue suit le système", Integer.valueOf(0x107c10), Accent.demandee("???", 0x107c10));
    }

    @Test
    public void laCouleurEstAdapteeAuFondSansChangerDeTeinte() {
        int[] couleurs = {0x0078d4, 0x107c10, 0xc42b1c, 0xffcc33, 0x744da9, 0x000000, 0xffffff, 0x00ffff, 0x202020};
        for(int couleur : couleurs) {
            int surClair = Accent.adapter(couleur, FOND_CLAIR), surSombre = Accent.adapter(couleur, FOND_SOMBRE);
            assertTrue(Accent.ecrire(couleur) + " sur fond clair : " + Accent.ecrire(surClair),
                    Accent.contraste(surClair, FOND_CLAIR) >= Accent.CONTRASTE_CLAIR);
            assertTrue(Accent.ecrire(couleur) + " sur fond sombre : " + Accent.ecrire(surSombre),
                    Accent.contraste(surSombre, FOND_SOMBRE) >= Accent.CONTRASTE_SOMBRE);
            boolean grise = Color.RGBtoHSB((couleur >> 16) & 0xFF, (couleur >> 8) & 0xFF, couleur & 0xFF, null)[1] < 0.05f;
            if(!grise) {
                assertTrue("teinte conservée sur fond clair pour " + Accent.ecrire(couleur), ecartDeTeinte(couleur, surClair) < 0.02f);
                assertTrue("teinte conservée sur fond sombre pour " + Accent.ecrire(couleur), ecartDeTeinte(couleur, surSombre) < 0.02f);
            }
        }
        assertEquals("une couleur déjà lisible n'est pas touchée", 0x0f6cbd, Accent.adapter(0x0f6cbd, FOND_CLAIR));
        assertEquals("une couleur déjà lisible n'est pas touchée", 0x4cc2ff, Accent.adapter(0x4cc2ff, FOND_SOMBRE));
        assertEquals(21.0, Accent.contraste(0x000000, 0xffffff), 0.001);
    }

    @Test
    public void leFondDeSelectionEstPaleEnClairEtProfondEnSombre() {
        int clair = Accent.teinte(0x0f6cbd, false), sombre = Accent.teinte(0x4cc2ff, true);
        assertTrue(Accent.luminance(clair) > 0.7);
        assertTrue(Accent.luminance(sombre) < 0.1);
        assertTrue(ecartDeTeinte(clair, 0x0f6cbd) < 0.02f);
        assertTrue(ecartDeTeinte(sombre, 0x4cc2ff) < 0.02f);
        assertTrue("un texte clair reste lisible sur le fond de sélection sombre", Accent.contraste(sombre, 0xf0f0f0) > 7);
        assertTrue("un texte foncé reste lisible sur le fond de sélection clair", Accent.contraste(clair, 0x1f1f1f) > 7);
    }

    @Test
    public void lesIconesChangentDeCouleurSansPerdreLeursAutresCouleurs() {
        Accent.Recoloration r = new Accent.Recoloration(0x0f6cbd, 0xc42b1c);
        assertEquals("la couleur d'origine devient exactement la nouvelle", 0xffc42b1c, r.appliquer(0xff0f6cbd));
        assertEquals("la transparence d'un bord est conservée", 0x80c42b1c, r.appliquer(0x800f6cbd));
        for(int autre : new int[] {0xff242424, 0xffffffff, 0xff7a7a7a, 0xff0e7a0d, 0xffc25e00, 0xffe8a600, 0xff8a3fc7, 0x00000000}) {
            assertEquals("couleur étrangère à l'accentuation : " + Integer.toHexString(autre), autre, r.appliquer(autre));
        }
        // Le fond pâle d'une icône garde sa pâleur et prend la nouvelle teinte.
        int pale = r.appliquer(0xffd3e6f8);
        assertTrue(ecartDeTeinte(pale, 0xc42b1c) < 0.03f);
        assertTrue(Accent.luminance(pale) > 0.7);
        // Un point de bord, mélange de la couleur et de l'encre, reste entre les deux.
        int bord = r.appliquer(0xff1a4871);
        assertTrue(ecartDeTeinte(bord, 0xc42b1c) < 0.03f);
        assertTrue(Accent.luminance(bord) < Accent.luminance(0xc42b1c));
    }

    @Test
    public void uneIconeLivreeEstRecoloreeSurTouteSaSurface() throws Exception {
        for(String[] cas : new String[][] {{"clair", "#0f6cbd"}, {"sombre", "#4cc2ff"}}) {
            BufferedImage image = ImageIO.read(new File("images/moderne/" + cas[0] + "/save-all.png"));
            assertNotNull(image);
            int origine = Accent.lire(cas[1]), nouvelle = 0xd0661f;
            BufferedImage teinte = new Accent.Recoloration(origine, nouvelle).appliquer(image);
            assertEquals(image.getWidth(), teinte.getWidth());
            int avant = 0, restes = 0, apres = 0;
            for(int y = 0; y < image.getHeight(); y++) {
                for(int x = 0; x < image.getWidth(); x++) {
                    int p = image.getRGB(x, y), q = teinte.getRGB(x, y);
                    assertEquals("transparence conservée", p >>> 24, q >>> 24);
                    if((p >>> 24) < 200) {continue;}
                    if(ecartDeTeinte(p, origine) < 0.03f && Color.RGBtoHSB((p >> 16) & 0xFF, (p >> 8) & 0xFF, p & 0xFF, null)[1] > 0.3f) {avant++;}
                    float sat = Color.RGBtoHSB((q >> 16) & 0xFF, (q >> 8) & 0xFF, q & 0xFF, null)[1];
                    if(sat > 0.3f && ecartDeTeinte(q, origine) < 0.03f) {restes++;}
                    if(sat > 0.3f && ecartDeTeinte(q, nouvelle) < 0.03f) {apres++;}
                }
            }
            assertTrue(cas[0] + " : l'icône de l'enregistrement porte la couleur d'accentuation (" + avant + ")", avant > 300);
            assertEquals(cas[0] + " : plus aucun point de l'ancienne couleur", 0, restes);
            assertTrue(cas[0] + " : la nouvelle couleur a pris la place de l'ancienne (" + apres + " pour " + avant + ")", apres >= avant * 0.95);
        }
    }

    @Test
    public void lesThemesModernesDeclarentCeQuiSuitLaCouleur() {
        for(String nom : new String[] {"clair", "sombre"}) {
            FichierML theme = new FichierML("Themes/" + nom + ".th");
            String accent = theme.getContenu("accent");
            assertNotNull(nom, Accent.lire(accent));
            String[] laf = theme.getContenuBloc("laf");
            assertTrue(nom + " : @accentColor vaut la couleur déclarée", Arrays.asList(laf).contains("@accentColor::" + accent));
            String teinte = null;
            for(String ligne : laf) {
                if(ligne.startsWith("@accentTint::")) {teinte = ligne.substring("@accentTint::".length());}
                assertFalse(nom + " : la couleur est écrite en dur dans « " + ligne + " »", !ligne.startsWith("@accentColor::") && ligne.endsWith("::" + accent));
            }
            assertNotNull(nom + " : @accentTint", Accent.lire(teinte));
            String[] couleurs = theme.getContenuBloc("accent colors"), teintes = theme.getContenuBloc("accent tints");
            assertTrue(nom, couleurs.length >= 2 && teintes.length >= 1);
            for(String cle : couleurs) {assertEquals(nom + " : " + cle, "0xff" + accent.substring(1), theme.getContenu(cle));}
            for(String cle : teintes) {assertEquals(nom + " : " + cle, "0xff" + teinte.substring(1), theme.getContenu(cle));}
        }
    }

    @Test
    public void laCouleurChoisieRemplaceCelleDuThemeEnMemoire() {
        FichierML theme = new FichierML("Themes/sombre.th");
        String avant = theme.getContenu("color window background");
        Integer mise = Accent.appliquer(theme, "#107c10", null);
        assertNotNull(mise);
        assertTrue("éclaircie pour le fond sombre", Accent.contraste(mise, FOND_SOMBRE) >= Accent.CONTRASTE_SOMBRE);
        String ecrite = "0xff" + Accent.ecrire(mise).substring(1);
        assertEquals(ecrite, theme.getContenu("color button selected border"));
        assertEquals(ecrite, theme.getContenu("color button foreground rollover"));
        assertTrue(Arrays.asList(theme.getContenuBloc("laf")).contains("@accentColor::" + Accent.ecrire(mise)));
        assertNotEquals("0xff153e59", theme.getContenu("color button selected"));
        assertEquals("le reste du thème n'est pas touché", avant, theme.getContenu("color window background"));
        assertEquals(mise, Accent.appliquee());
        assertNotNull("les icônes seront recolorées", Accent.recoloration());

        // La couleur du thème, ou l'absence de couleur du système, laisse le thème tel qu'il est écrit.
        for(String[] cas : new String[][] {{Accent.THEME, "#107c10"}, {Accent.SYSTEME, null}, {"#4cc2ff", null}}) {
            FichierML intact = new FichierML("Themes/sombre.th");
            assertNull(Accent.appliquer(intact, cas[0], Accent.lire(cas[1])));
            assertEquals("0xff4cc2ff", intact.getContenu("color button selected border"));
            assertNull(Accent.recoloration());
            assertEquals(Integer.valueOf(0x4cc2ff), Accent.appliquee());
        }

        // Un thème d'origine ne déclare pas de couleur d'accentuation : rien ne lui est appliqué.
        FichierML classique = new FichierML("Themes/default.th");
        assertNull(Accent.appliquer(classique, "#107c10", 0xc42b1c));
        assertNull(Accent.appliquee());
    }

    @Test
    public void laCouleurDeWindowsEstLueDansLeBonOrdre() {
        // Windows écrit transparence, bleu, vert, rouge : 0xffd47800 est le bleu #0078d4.
        assertEquals(0x0078d4, ThemeSysteme.depuisABGR(0xffd47800));
        String sortie = "\r\nHKEY_CURRENT_USER\\Software\\Microsoft\\Windows\\DWM\r\n    AccentColor    REG_DWORD    0xffd47800\r\n\r\n";
        assertEquals(Integer.valueOf(0x0078d4), ThemeSysteme.lireAccentWindows(sortie));
        assertNull(ThemeSysteme.lireAccentWindows("ERROR: The system was unable to find the specified registry key or value."));
        assertNull(ThemeSysteme.lireAccentWindows(null));
        assertNull(ThemeSysteme.lireAccentWindows("    AccentColor    REG_SZ    bleu"));
    }

    @Test
    public void laCouleurDuSystemePeutEtreImposeePourLesEssais() {
        System.setProperty(ThemeSysteme.PROPRIETE_ACCENT, "#c239b3");
        ThemeSysteme.oublierAccent();
        assertEquals(Integer.valueOf(0xc239b3), ThemeSysteme.accent());
        SuiviThemeSysteme.signalerAccent(0x107c10);
        assertEquals("un changement signalé est connu tout de suite", Integer.valueOf(0x107c10), ThemeSysteme.accent());
        SuiviThemeSysteme.signalerAccent(null);
        assertNull(ThemeSysteme.accent());
    }
}
