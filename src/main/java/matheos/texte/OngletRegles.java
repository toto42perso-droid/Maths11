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
package matheos.texte;

import javax.swing.JList;
import javax.swing.JOptionPane;
import matheos.sauvegarde.DataTexte;

/** Cahier autonome pour les règles personnelles, sans synchronisation avec cours/exercices. */
@SuppressWarnings("serial")
public class OngletRegles extends OngletCahierDeCours {
    private static final String[] ACTIONS = {"Ouvrir", "Renommer", "Supprimer", "Monter", "Descendre", "Annuler"};

    @Override
    public boolean nouveauChapitre() {
        String title = JOptionPane.showInputDialog(this, "Nom de la nouvelle règle ou du nouveau chapitre :", "Nouvelle règle", JOptionPane.PLAIN_MESSAGE);
        if (title == null) return false;
        title = title.trim();
        if (title.length() == 0) return nouveauChapitre();
        int number = cahier.nbChapitres() + 1;
        addChapitre(title, genererNouveauContenu(title, number));
        editeur.requestFocusInWindow();
        return true;
    }

    /** Le sommaire des règles propose aussi le renommage, le déplacement et la suppression. */
    @Override
    public int sommaire() {
        if (cahier.nbChapitres() == 0) {
            JOptionPane.showMessageDialog(this, "Aucune règle. Utilisez le bouton + pour en créer une.", "Règles personnelles", JOptionPane.INFORMATION_MESSAGE);
            return -1;
        }
        while (true) {
            String[] titles = getTitres();
            JList<String> list = new JList<String>(titles);
            list.setSelectedIndex(Math.max(0, Math.min(getId(), titles.length - 1)));
            int action = JOptionPane.showOptionDialog(this, list, "Gérer les règles personnelles",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, ACTIONS, ACTIONS[0]);
            int index = list.getSelectedIndex();
            if (index < 0 || action < 0 || action == 5) return -1;
            if (action == 0) return index;
            if (action == 1) {
                String renamed = JOptionPane.showInputDialog(this, "Nouveau nom :", cahier.getTitre(index));
                if (renamed != null && renamed.trim().length() > 0) {
                    cahier.setTitre(index, renamed.trim());
                    setModified(true);
                }
            } else if (action == 2) {
                if (JOptionPane.showConfirmDialog(this, "Supprimer « " + cahier.getTitre(index) + " » ?", "Supprimer une règle", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    cahier.setContenu(getDonneesEditeur());
                    cahier.removeChapitre(index);
                    setModified(true);
                    if (cahier.nbChapitres() == 0) {
                        setCahierViergeState(true);
                        chargerCahierVierge();
                    } else {
                        setCahierViergeState(false);
                        setElementCourant(cahier.getIndexCourant());
                    }
                }
            } else if (action == 3 || action == 4) {
                int destination = action == 3 ? index - 1 : index + 1;
                if (destination >= 0 && destination < cahier.nbChapitres()) {
                    cahier.setContenu(getDonneesEditeur());
                    cahier.moveChapitre(index, destination);
                    setModified(true);
                    setElementCourant(cahier.getIndexCourant());
                }
            }
        }
    }
}
