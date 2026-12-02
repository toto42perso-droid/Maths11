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
package matheos;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import matheos.utils.fichiers.Adresse;
import matheos.utils.managers.Accent;
import matheos.utils.managers.FontManager;
import matheos.utils.managers.ThemeSysteme;
import matheos.utils.managers.Traducteur;

/**
 * Dialogue « Affichage » du menu Options : choix du thème, de la couleur d'accentuation,
 * du cadre des boutons, de la taille des textes de l'interface et des animations.
 */
final class PreferencesAffichage {

    private PreferencesAffichage() {}

    /** Un choix de liste : la valeur enregistrée et le texte montré à l'utilisateur. */
    private static final class Choix {
        final String valeur;
        final String libelle;
        Choix(String valeur, String libelle) {this.valeur = valeur; this.libelle = libelle;}
        @Override
        public String toString() {return libelle;}
    }

    /**
     * Thèmes proposés : automatique, clair et sombre d'abord, puis les thèmes d'origine de MathEOS
     * et ceux que l'utilisateur a ajoutés dans le dossier des thèmes.
     */
    static List<String> themesProposes(String[] fichiers) {
        List<String> themes = new ArrayList<>(Arrays.asList(ThemeSysteme.AUTO, ThemeSysteme.CLAIR, ThemeSysteme.SOMBRE));
        if(fichiers != null) {
            String[] tries = fichiers.clone();
            Arrays.sort(tries);
            for(String fichier : tries) {
                if(!themes.contains(fichier)) {themes.add(fichier);}
            }
        }
        return themes;
    }

    private static String libelleTheme(String theme) {
        String libelle = Traducteur.traduire("theme name " + theme);
        return libelle == null || libelle.isEmpty() ? theme : libelle;
    }

    private static void selectionner(JComboBox<Choix> liste, String valeur) {
        for(int i = 0; i < liste.getItemCount(); i++) {
            if(liste.getItemAt(i).valeur.equals(valeur)) {liste.setSelectedIndex(i); return;}
        }
    }

    /** Pastille de couleur montrée devant un choix de couleur d'accentuation. */
    private static final class Pastille implements Icon {
        private final Color couleur;
        private final int taille;
        Pastille(Color couleur, int taille) {this.couleur = couleur; this.taille = taille;}
        @Override
        public int getIconWidth() {return taille;}
        @Override
        public int getIconHeight() {return taille;}
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            if(couleur == null) {return;}
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(couleur);
            g2.fillRoundRect(x, y, taille, taille, taille / 3, taille / 3);
            // Un liseré garde la pastille visible quand la ligne sélectionnée a la même couleur qu'elle.
            g2.setColor(new Color(128, 128, 128, 170));
            g2.drawRoundRect(x, y, taille - 1, taille - 1, taille / 3, taille / 3);
            g2.dispose();
        }
    }

    /** Valeur du choix « Autre couleur... », qui ouvre le nuancier. */
    private static final String AUTRE = "autre";

    private static Color couleur(Integer rgb) {return rgb == null ? null : new Color(rgb);}

    /**
     * Choix de couleur d'accentuation : celle du système, celle du thème, les couleurs proposées,
     * la couleur personnelle de l'utilisateur s'il en a une, puis l'accès au nuancier.
     * @param personnelle couleur {@code #rrggbb} choisie dans le nuancier, ou null
     */
    static List<String> accentsProposes(String personnelle) {
        List<String> valeurs = new ArrayList<>(Arrays.asList(Accent.SYSTEME, Accent.THEME));
        for(String[] proposee : Accent.PROPOSEES) {valeurs.add(proposee[1]);}
        if(personnelle != null && Accent.lire(personnelle) != null && !valeurs.contains(personnelle)) {valeurs.add(personnelle);}
        valeurs.add(AUTRE);
        return valeurs;
    }

    private static String libelleAccent(String valeur) {
        if(Accent.SYSTEME.equals(valeur) || Accent.THEME.equals(valeur)) {return Traducteur.traduire("accent name " + valeur);}
        if(AUTRE.equals(valeur)) {return Traducteur.traduire("accent name other");}
        for(String[] proposee : Accent.PROPOSEES) {
            if(proposee[1].equals(valeur)) {return Traducteur.traduire("accent name " + proposee[0]);}
        }
        return String.format(Traducteur.traduire("accent name custom"), valeur);
    }

    private static void remplirAccents(JComboBox<Choix> liste, String selection) {
        liste.removeAllItems();
        String personnelle = Accent.lire(selection) != null ? selection : null;
        for(String valeur : accentsProposes(personnelle)) {liste.addItem(new Choix(valeur, libelleAccent(valeur)));}
        selectionner(liste, selection);
    }

    /** Affiche le dialogue et applique les choix validés. */
    static void afficher(final Component parent) {
        Font police = FontManager.get("font dialog");

        JComboBox<Choix> themes = new JComboBox<>();
        String[] fichiers = new Adresse(Configuration.getDossierThemes()).listeNomFichiers(Adresse.EXTENSION_THEME);
        for(String theme : themesProposes(fichiers)) {themes.addItem(new Choix(theme, libelleTheme(theme)));}
        selectionner(themes, Configuration.getTheme());

        // Couleur d'accentuation : chaque choix est précédé d'une pastille de sa couleur.
        final Integer accentSysteme = ThemeSysteme.accent();
        final Integer accentTheme = Accent.lire(IHM.getThemeElement("accent"));
        final int taillePastille = Math.max(12, Math.round(police.getSize2D()));
        final JComboBox<Choix> accents = new JComboBox<>();
        remplirAccents(accents, Configuration.getAccent());
        accents.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String valeur = value instanceof Choix ? ((Choix) value).valeur : null;
                Integer rgb = Accent.SYSTEME.equals(valeur) ? (accentSysteme != null ? accentSysteme : accentTheme)
                        : Accent.THEME.equals(valeur) ? accentTheme : Accent.lire(valeur);
                setIcon(new Pastille(couleur(rgb), taillePastille));
                setIconTextGap(8);
                return this;
            }
        });
        // « Autre couleur... » ouvre le nuancier ; le choix précédent revient si l'utilisateur renonce.
        final String[] accentRetenu = {Configuration.getAccent()};
        accents.addActionListener(new ActionListener() {
            private boolean enCours = false;
            @Override
            public void actionPerformed(ActionEvent e) {
                if(enCours || accents.getSelectedItem() == null) {return;}
                String valeur = ((Choix) accents.getSelectedItem()).valeur;
                if(!AUTRE.equals(valeur)) {accentRetenu[0] = valeur; return;}
                enCours = true;
                // Le nuancier s'ouvre une fois la liste refermée.
                accents.hidePopup();
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Integer depart = Accent.lire(accentRetenu[0]);
                            if(depart == null) {depart = Accent.appliquee();}
                            Color choisie = JColorChooser.showDialog(accents, Traducteur.traduire("display accent chooser"), couleur(depart));
                            if(choisie != null) {accentRetenu[0] = Accent.ecrire(choisie.getRGB());}
                            remplirAccents(accents, accentRetenu[0]);
                        } finally {
                            enCours = false;
                        }
                    }
                });
            }
        });

        JCheckBox bordures = new JCheckBox(Traducteur.traduire("display borders"), Configuration.boutonsEncadres());

        JComboBox<Choix> echelles = new JComboBox<>();
        for(int echelle : Configuration.ECHELLES_INTERFACE) {
            echelles.addItem(new Choix(String.valueOf(echelle), Traducteur.traduire("display scale " + echelle)));
        }
        selectionner(echelles, String.valueOf(Configuration.getEchelleInterface()));

        JCheckBox animations = new JCheckBox(Traducteur.traduire("display animations"), Configuration.animationsActives());

        JLabel libelleTheme = new JLabel(Traducteur.traduire("display theme"));
        JLabel libelleAccent = new JLabel(Traducteur.traduire("display accent"));
        JLabel libelleEchelle = new JLabel(Traducteur.traduire("display scale"));
        JLabel aideTheme = new JLabel(Traducteur.traduire("display theme help"));
        JLabel aideAccent = new JLabel(Traducteur.traduire("display accent help"));
        JLabel aideAnimations = new JLabel(Traducteur.traduire("display animations help"));
        Font policeAide = police.deriveFont(police.getSize2D() * 0.8f);
        for(Component c : new Component[] {themes, accents, bordures, echelles, animations, libelleTheme, libelleAccent, libelleEchelle}) {c.setFont(police);}
        for(Component c : new Component[] {aideTheme, aideAccent, aideAnimations}) {c.setFont(policeAide);}
        libelleTheme.setLabelFor(themes);
        libelleAccent.setLabelFor(accents);
        libelleEchelle.setLabelFor(echelles);

        JPanel panneau = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        Insets champ = new Insets(6, 6, 2, 6), aide = new Insets(0, 6, 10, 6), seul = new Insets(6, 6, 10, 6);
        int ligne = 0;
        c.insets = champ;
        c.gridx = 0; c.gridy = ligne; c.weightx = 0; panneau.add(libelleTheme, c);
        c.gridx = 1; c.weightx = 1; panneau.add(themes, c);
        c.gridx = 1; c.gridy = ++ligne; c.insets = aide; panneau.add(aideTheme, c);
        c.insets = champ;
        c.gridx = 0; c.gridy = ++ligne; c.weightx = 0; panneau.add(libelleAccent, c);
        c.gridx = 1; c.weightx = 1; panneau.add(accents, c);
        c.gridx = 1; c.gridy = ++ligne; c.insets = aide; panneau.add(aideAccent, c);
        c.insets = seul;
        c.gridx = 1; c.gridy = ++ligne; panneau.add(bordures, c);
        c.gridx = 0; c.gridy = ++ligne; c.weightx = 0; panneau.add(libelleEchelle, c);
        c.gridx = 1; c.weightx = 1; panneau.add(echelles, c);
        c.insets = champ;
        c.gridx = 1; c.gridy = ++ligne; panneau.add(animations, c);
        c.gridy = ++ligne; c.insets = new Insets(0, 6, 6, 6); panneau.add(aideAnimations, c);

        Object[] options = {Traducteur.traduire("ok"), Traducteur.traduire("cancel")};
        int reponse = JOptionPane.showOptionDialog(parent, panneau, Traducteur.traduire("display preferences title"),
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if(reponse != 0) {return;}

        String theme = ((Choix) themes.getSelectedItem()).valeur;
        int echelle = Integer.parseInt(((Choix) echelles.getSelectedItem()).valeur);
        IHM.appliquerAffichage(theme, echelle, animations.isSelected(), accentRetenu[0], bordures.isSelected());
    }
}
