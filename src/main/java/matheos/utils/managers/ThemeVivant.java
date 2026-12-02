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

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.AbstractButton;
import javax.swing.JMenu;
import javax.swing.SwingUtilities;
import javax.swing.plaf.UIResource;
import javax.swing.text.JTextComponent;

/**
 * Applique un nouveau thème aux fenêtres ouvertes : les composants restent en place avec leur
 * contenu, leur curseur et leur historique d'annulation ; seuls leur habillage et leurs icônes changent.
 * <p>
 * Les composants gardés en réserve hors de toute fenêtre (barre d'outils d'un onglet qui n'est pas
 * affiché, menu contextuel fermé) doivent se déclarer avec {@link #suivre(Component)} : sans cela ils
 * garderaient l'ancien habillage jusqu'à leur prochaine apparition.
 */
public final class ThemeVivant {

    /** Composant qui garde des éléments propres au thème et doit les recalculer lui-même. */
    public interface Sensible {
        /** Appelé dans le fil d'affichage, après l'installation du nouveau thème et le rafraîchissement des icônes. */
        void themeChange();
    }

    private static final Set<Component> RESERVE = Collections.newSetFromMap(new WeakHashMap<Component, Boolean>());

    private ThemeVivant() {}

    /** Déclare un composant qui peut se trouver hors de toute fenêtre au moment d'un changement de thème. */
    public static void suivre(Component racine) {
        if(racine == null) {return;}
        synchronized(RESERVE) {RESERVE.add(racine);}
    }

    /**
     * Rhabille tous les composants. Le look and feel et le fichier de thème doivent déjà être installés.
     * À appeler dans le fil d'affichage.
     * @return le nombre d'icônes redessinées
     */
    public static int appliquer() {
        List<Component> racines = new ArrayList<>();
        Collections.addAll(racines, Window.getWindows());
        synchronized(RESERVE) {
            for(Component c : RESERVE) {
                // Un composant déjà placé dans une fenêtre est traité avec elle.
                if(c != null && SwingUtilities.getWindowAncestor(c) == null && !(c instanceof Window)) {racines.add(c);}
            }
        }
        // Un champ de texte qui utilise le curseur de saisie du look and feel en reçoit un neuf, placé au début :
        // la position et la sélection sont relevées avant, et remises après.
        Map<JTextComponent, int[]> curseurs = new IdentityHashMap<>();
        for(Component racine : racines) {releverCurseurs(racine, curseurs);}
        // Une fenêtre qui refuse le nouvel habillage ne doit pas empêcher les autres de le recevoir.
        for(Component racine : racines) {
            try {
                SwingUtilities.updateComponentTreeUI(racine);
            } catch(RuntimeException ex) {
                Logger.getLogger(ThemeVivant.class.getName()).log(Level.WARNING, "Habillage non appliqué à " + racine.getClass().getName(), ex);
            }
        }
        for(Map.Entry<JTextComponent, int[]> entree : curseurs.entrySet()) {remettreCurseur(entree.getKey(), entree.getValue());}
        int icones = ImageManager.rafraichirIcones();
        for(Component racine : racines) {
            try {
                parcourir(racine);
            } catch(RuntimeException ex) {
                Logger.getLogger(ThemeVivant.class.getName()).log(Level.WARNING, "Habillage incomplet pour " + racine.getClass().getName(), ex);
            }
            racine.repaint();
        }
        return icones;
    }

    private static void releverCurseurs(Component c, Map<JTextComponent, int[]> curseurs) {
        if(c instanceof JTextComponent) {
            JTextComponent texte = (JTextComponent) c;
            if(texte.getCaret() != null) {curseurs.put(texte, new int[] {texte.getCaret().getMark(), texte.getCaret().getDot()});}
        }
        Component[] enfants = null;
        if(c instanceof JMenu) {enfants = ((JMenu) c).getMenuComponents();}
        else if(c instanceof Container) {enfants = ((Container) c).getComponents();}
        if(enfants != null) {
            for(Component enfant : enfants) {releverCurseurs(enfant, curseurs);}
        }
    }

    private static void remettreCurseur(JTextComponent texte, int[] position) {
        if(texte.getCaret() == null) {return;}
        if(texte.getCaret().getMark() == position[0] && texte.getCaret().getDot() == position[1]) {return;}
        int longueur = texte.getDocument().getLength();
        try {
            texte.getCaret().setDot(Math.min(position[0], longueur));
            if(position[1] != position[0]) {texte.getCaret().moveDot(Math.min(position[1], longueur));}
        } catch(RuntimeException ex) {
            // position refusée par le composant : le curseur reste où le look and feel l'a placé
        }
    }

    private static void parcourir(Component c) {
        if(c instanceof AbstractButton) {
            // L'icône grisée d'un bouton désactivé est calculée une fois à partir de l'icône normale : on la fait recalculer.
            AbstractButton bouton = (AbstractButton) c;
            if(bouton.getIcon() != null && bouton.getDisabledIcon() instanceof UIResource) {bouton.setDisabledIcon(null);}
            if(bouton.getSelectedIcon() != null && bouton.getDisabledSelectedIcon() instanceof UIResource) {bouton.setDisabledSelectedIcon(null);}
        }
        if(c instanceof Sensible) {((Sensible) c).themeChange();}
        Component[] enfants = null;
        if(c instanceof JMenu) {enfants = ((JMenu) c).getMenuComponents();}
        else if(c instanceof Container) {enfants = ((Container) c).getComponents();}
        if(enfants != null) {
            for(Component enfant : enfants) {parcourir(enfant);}
        }
    }
}
