/**
 * Maths11 — préférences d'affichage (thème, taille des textes, animations).
 *
 * Ce fichier fait partie de Maths11, dérivé de MathEOS. Il est distribué
 * sous les termes de la licence publique générale GNU (GPL) version 3, avec
 * les conditions additionnelles de MathEOS (voir LICENSE.TXT et
 * LICENSE_FR.TXT), comme le reste du logiciel.
 */
package matheos;

import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import matheos.utils.fichiers.Adresse;
import matheos.utils.managers.FontManager;
import matheos.utils.managers.ThemeSysteme;
import matheos.utils.managers.Traducteur;

/**
 * Dialogue « Affichage » du menu Options : choix du thème, de la taille des textes
 * de l'interface et des animations.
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

    /** Affiche le dialogue et applique les choix validés. */
    static void afficher(Component parent) {
        Font police = FontManager.get("font dialog");

        JComboBox<Choix> themes = new JComboBox<>();
        String[] fichiers = new Adresse(Configuration.getDossierThemes()).listeNomFichiers(Adresse.EXTENSION_THEME);
        for(String theme : themesProposes(fichiers)) {themes.addItem(new Choix(theme, libelleTheme(theme)));}
        selectionner(themes, Configuration.getTheme());

        JComboBox<Choix> echelles = new JComboBox<>();
        for(int echelle : Configuration.ECHELLES_INTERFACE) {
            echelles.addItem(new Choix(String.valueOf(echelle), Traducteur.traduire("display scale " + echelle)));
        }
        selectionner(echelles, String.valueOf(Configuration.getEchelleInterface()));

        JCheckBox animations = new JCheckBox(Traducteur.traduire("display animations"), Configuration.animationsActives());

        JLabel libelleTheme = new JLabel(Traducteur.traduire("display theme"));
        JLabel libelleEchelle = new JLabel(Traducteur.traduire("display scale"));
        JLabel aideTheme = new JLabel(Traducteur.traduire("display theme help"));
        JLabel aideAnimations = new JLabel(Traducteur.traduire("display animations help"));
        Font policeAide = police.deriveFont(police.getSize2D() * 0.8f);
        for(Component c : new Component[] {themes, echelles, animations, libelleTheme, libelleEchelle}) {c.setFont(police);}
        aideTheme.setFont(policeAide);
        aideAnimations.setFont(policeAide);
        libelleTheme.setLabelFor(themes);
        libelleEchelle.setLabelFor(echelles);

        JPanel panneau = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 6, 2, 6);
        c.gridx = 0; c.gridy = 0; panneau.add(libelleTheme, c);
        c.gridx = 1; c.weightx = 1; panneau.add(themes, c);
        c.gridx = 1; c.gridy = 1; c.insets = new Insets(0, 6, 10, 6); panneau.add(aideTheme, c);
        c.insets = new Insets(6, 6, 10, 6);
        c.gridx = 0; c.gridy = 2; c.weightx = 0; panneau.add(libelleEchelle, c);
        c.gridx = 1; c.weightx = 1; panneau.add(echelles, c);
        c.insets = new Insets(6, 6, 2, 6);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; panneau.add(animations, c);
        c.gridy = 4; c.insets = new Insets(0, 6, 6, 6); panneau.add(aideAnimations, c);

        Object[] options = {Traducteur.traduire("ok"), Traducteur.traduire("cancel")};
        int reponse = JOptionPane.showOptionDialog(parent, panneau, Traducteur.traduire("display preferences title"),
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if(reponse != 0) {return;}

        String theme = ((Choix) themes.getSelectedItem()).valeur;
        int echelle = Integer.parseInt(((Choix) echelles.getSelectedItem()).valeur);
        IHM.appliquerAffichage(theme, echelle, animations.isSelected());
    }
}
