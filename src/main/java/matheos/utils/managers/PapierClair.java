/**
 * Maths11 — palette claire pour le contenu des cahiers sous un thème sombre.
 *
 * Ce fichier fait partie de Maths11, dérivé de MathEOS. Il est distribué
 * sous les termes de la licence publique générale GNU (GPL) version 3, avec
 * les conditions additionnelles de MathEOS (voir LICENSE.TXT et
 * LICENSE_FR.TXT), comme le reste du logiciel.
 */
package matheos.utils.managers;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.awt.event.ContainerListener;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.plaf.UIResource;
import javax.swing.text.JTextComponent;
import matheos.IHM;

/**
 * Le contenu des cahiers (page de texte, opérations, tableaux, figures) est du papier : il garde
 * des couleurs claires quel que soit le thème, parce que les encres choisies par l'élève sont
 * enregistrées dans ses documents et que les travaux pratiques y sont insérés sous forme d'images.
 * <p>
 * Un thème sombre le demande avec la clé {@code content palette::light}. Les composants placés dans
 * une zone de contenu reçoivent alors des couleurs claires, sauf ceux dont le logiciel a déjà choisi
 * la couleur lui-même.
 */
public final class PapierClair {

    private static final Color PAPIER = Color.WHITE;
    private static final Color ENCRE = Color.BLACK;
    private static final Color FOND = new Color(0xf3f3f3);
    private static final Color BOUTON = new Color(0xe6e6e6);
    private static final Color TEXTE = new Color(0x1a1a1a);
    private static final Color TRAIT = new Color(0x8a8a8a);

    private static final ContainerListener SUIVI = new ContainerAdapter() {
        @Override
        public void componentAdded(ContainerEvent e) {appliquer(e.getChild());}
    };

    private PapierClair() {}

    /** Vrai si le thème chargé demande une palette claire pour le contenu. */
    public static boolean demande() {
        return "light".equals(IHM.getThemeElement("content palette"));
    }

    /** Déclare une zone de contenu. Sans effet si le thème ne le demande pas. */
    public static void installer(Container zone) {
        if(demande()) {appliquer(zone);}
    }

    private static boolean parDefaut(Color couleur) {
        return couleur == null || couleur instanceof UIResource;
    }

    private static void appliquer(Component composant) {
        if(composant instanceof JTextComponent) {
            JTextComponent texte = (JTextComponent) composant;
            if(parDefaut(texte.getBackground())) {texte.setBackground(PAPIER);}
            if(parDefaut(texte.getForeground())) {texte.setForeground(ENCRE);}
            if(parDefaut(texte.getCaretColor())) {texte.setCaretColor(ENCRE);}
        } else if(composant instanceof AbstractButton) {
            if(parDefaut(composant.getBackground())) {composant.setBackground(BOUTON);}
            if(parDefaut(composant.getForeground())) {composant.setForeground(TEXTE);}
        } else if(composant instanceof JList || composant instanceof JTable) {
            if(parDefaut(composant.getBackground())) {composant.setBackground(PAPIER);}
            if(parDefaut(composant.getForeground())) {composant.setForeground(ENCRE);}
        } else if(composant instanceof JSeparator) {
            if(parDefaut(composant.getForeground())) {composant.setForeground(TRAIT);}
        } else if(composant instanceof JLabel) {
            if(parDefaut(composant.getForeground())) {composant.setForeground(ENCRE);}
        } else if(composant instanceof JComponent) {
            if(parDefaut(composant.getBackground())) {composant.setBackground(FOND);}
            if(parDefaut(composant.getForeground())) {composant.setForeground(ENCRE);}
        }
        if(composant instanceof Container) {
            Container conteneur = (Container) composant;
            // Les composants ajoutés plus tard (cases d'une opération, cellules d'un tableau) sont traités à leur arrivée.
            boolean suivi = false;
            for(ContainerListener ecouteur : conteneur.getContainerListeners()) {
                if(ecouteur == SUIVI) {suivi = true; break;}
            }
            if(!suivi) {conteneur.addContainerListener(SUIVI);}
            for(Component enfant : conteneur.getComponents()) {appliquer(enfant);}
        }
    }
}
