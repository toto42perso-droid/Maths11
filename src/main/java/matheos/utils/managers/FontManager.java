/** «Copyright 2013 François Billioud»
 *
 * This file is part of MathEOS.
 *
 * MathEOS is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * MathEOS is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with MathEOS. If not, see <http://www.gnu.org/licenses/>.
 *
 *
 * Additional Terms according section 7 of GNU/GPL V3 :
 *
 * These additional terms refer to the source code of matheos.
 *
 * According to GNU GPL v3, section 7 b) :
 * You should mention any contributor of the work as long as his/her contribution
 * is meaningful in a covered work. If you convey a source code using a part of the
 * source code of MathEOS, you should keep the original author in the resulting
 * source code. If you propagate a covered work with the same objectives as the
 * Program (help student to attend maths classes with an adapted software), you
 * should mention «Ludovic Faubourg», «Frédéric Marinoni» as author of the idea of
 * this software. In any case, if you propagate a covered work you have to mention
 * François Billioud and Guillaume Varoquaux as author of the realisation of MathEOS
 * software. The paternity of the authors have to appear in a legible, unobscured
 * manner, showing clearly their link to the covered work in any document,
 * web pages,... which describe the project or participate to the distribution of
 * the covered work.
 */

/*
 * Modified for Maths11 - Copyright (C) 2026 Les contributeurs de Maths11
 * https://github.com/toto42perso-droid/Maths11
 * The changes are distributed under the same license and additional terms
 * as MathEOS (see above, LICENSE.TXT and LICENSE_FR.TXT). The history of the
 * repository lists them.
 */
package matheos.utils.managers;

import matheos.IHM;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import matheos.Configuration;

/**
 *
 * @author François Billioud
 */
public abstract class FontManager {

    public static Font get(String balise) {
        return get(balise,Font.PLAIN);
    }

    /**
     * Polices du contenu des documents : leur taille fait partie du travail de l'élève et se règle avec le zoom,
     * elles ne suivent donc pas la préférence « taille des textes de l'interface ».
     */
    private static final String[] POLICES_DE_CONTENU = {
        "font text editor", "font math component", "font dialog math", "font graphic", "font repere", "font table"
    };

    static boolean estPoliceDeContenu(String balise) {
        for(String prefixe : POLICES_DE_CONTENU) {
            if(balise.startsWith(prefixe)) {return true;}
        }
        return false;
    }

    /**
     * Échelle retenue pour une police d'interface. Les éléments des menus déroulants, déjà très grands,
     * ne sont pas agrandis : un menu plus haut que l'écran ne serait plus utilisable.
     */
    static int echellePour(String balise, int echelle) {
        return "font item menubar".equals(balise) ? Math.min(echelle, 100) : echelle;
    }

    /** Applique l'échelle (en pourcentage) à une taille de police d'interface, sans descendre sous 8 points. */
    static int appliquerEchelle(int taille, int echelle) {
        return Math.max(8, Math.round(taille * echelle / 100f));
    }

    public static Font get(String balise, int type) {
        String[] T = IHM.getThemeElement(balise,true).split("/");
        String nom = T[0];
        int taille = Integer.parseInt(T[1].trim());
        if(!estPoliceDeContenu(balise)) {taille = appliquerEchelle(taille, echellePour(balise, Configuration.getEchelleInterface()));}
        return new Font(nom, type, taille);
    }

    public static void loadFont(String source) {
        try {
            Font font = Font.createFont(Font.TRUETYPE_FONT, new File(Configuration.getAdresseAbsolueFichier(source)));
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(font);
        } catch (FontFormatException | IOException ex) {
            Logger.getLogger(FontManager.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
