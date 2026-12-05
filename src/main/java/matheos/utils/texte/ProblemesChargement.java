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
package matheos.utils.texte;

import java.awt.GraphicsEnvironment;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;
import matheos.utils.dialogue.DialogueBloquant;
import matheos.utils.managers.Traducteur;

/**
 * Rassemble les éléments de page qui n'ont pas pu être chargés, pour n'en parler qu'une fois.
 * <p>Auparavant, chaque élément en échec ouvrait sa propre fenêtre d'erreur : une page abîmée en ouvrait des
 * dizaines à la suite avant de s'afficher. Les échecs sont maintenant comptés pendant le chargement, détaillés dans
 * le journal, et résumés dans une seule fenêtre une fois le chargement terminé.</p>
 */
public final class ProblemesChargement {

    /** Ce qu'il est advenu d'un élément qui n'a pas pu être affiché. */
    public enum Nature {
        /** Illisible, mais gardé tel quel : il sera réécrit à l'identique à l'enregistrement. */
        CONSERVE,
        /** Déjà vide dans le fichier : il n'y avait plus rien à charger. */
        VIDE,
        /** Introuvable ou impossible à replacer dans la page. */
        PERDU
    }

    /** Reçoit le bilan d'un chargement. Remplaçable pour les essais automatiques. */
    public interface Afficheur {
        void afficher(int conserves, int vides, int perdus);
    }

    private static final Afficheur FENETRE = new Afficheur() {
        @Override
        public void afficher(int conserves, int vides, int perdus) {
            if(GraphicsEnvironment.isHeadless()) {return;}
            DialogueBloquant.warning(Traducteur.traduire("load problems title"), message(conserves, vides, perdus));
        }
    };

    private static Afficheur afficheur = FENETRE;
    private static final int[] COMPTES = new int[Nature.values().length];
    private static boolean bilanPrevu = false;

    private ProblemesChargement() { }

    /**
     * Note un élément qui n'a pas pu être chargé. Le bilan est présenté plus tard, une seule fois, quand le
     * chargement en cours a rendu la main.
     * @param nature ce qu'il est advenu de l'élément
     * @param id identifiant de l'élément dans la page
     * @param cause l'erreur rencontrée, ou null
     */
    public static synchronized void signaler(Nature nature, String id, Throwable cause) {
        COMPTES[nature.ordinal()]++;
        System.out.println("element non charge (" + nature + ") : " + id + (cause == null ? "" : " : " + cause));
        if(cause != null) {
            Logger.getLogger(ProblemesChargement.class.getName()).log(Level.WARNING, "élément non chargé : " + id, cause);
        }
        if(!bilanPrevu) {
            bilanPrevu = true;
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {presenterBilan();}
            });
        }
    }

    /** Présente le bilan des problèmes notés depuis le précédent, s'il y en a. */
    static void presenterBilan() {
        int[] comptes = relever();
        if(comptes[0] + comptes[1] + comptes[2] == 0) {return;}
        Afficheur a;
        synchronized(ProblemesChargement.class) {a = afficheur;}
        a.afficher(comptes[0], comptes[1], comptes[2]);
    }

    /**
     * Rend les comptes en cours et les remet à zéro.
     * @return nombre d'éléments conservés, déjà vides, perdus
     */
    public static synchronized int[] relever() {
        int[] comptes = COMPTES.clone();
        java.util.Arrays.fill(COMPTES, 0);
        bilanPrevu = false;
        return comptes;
    }

    /** Remplace la fenêtre de bilan (essais automatiques) ; null rétablit la fenêtre. */
    public static synchronized void setAfficheur(Afficheur a) {
        afficheur = a == null ? FENETRE : a;
    }

    /** Texte de la fenêtre de bilan : une phrase par situation rencontrée. */
    public static String message(int conserves, int vides, int perdus) {
        // Largeur fixée : sans elle, chaque phrase s'étalerait sur une seule ligne, plus large que l'écran.
        StringBuilder texte = new StringBuilder("<html><body style='width:380px'>");
        texte.append(String.format(Traducteur.traduire("load problems intro"), conserves + vides + perdus));
        if(conserves > 0) {texte.append("<br /><br />").append(String.format(Traducteur.traduire("load problems kept"), conserves));}
        if(vides > 0) {texte.append("<br /><br />").append(String.format(Traducteur.traduire("load problems empty"), vides));}
        if(perdus > 0) {texte.append("<br /><br />").append(String.format(Traducteur.traduire("load problems lost"), perdus));}
        texte.append("<br /><br />").append(Traducteur.traduire("load problems log"));
        return texte.append("</body></html>").toString();
    }
}
