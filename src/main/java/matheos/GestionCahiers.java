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

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import matheos.sauvegarde.DataProfil;
import matheos.utils.dialogue.DialogueBloquant;
import matheos.utils.managers.FontManager;
import matheos.utils.managers.Traducteur;

/**
 * Fenêtre « Mes cahiers » : liste les cahiers du profil, classés par matière, et permet
 * d'en ouvrir, créer, renommer ou supprimer un. Chaque cahier possède ses propres chapitres
 * de cours, d'exercices, d'évaluations et de règles.
 */
final class GestionCahiers {

    private final JDialog dialogue;
    private final DataProfil profil;
    private final Modele modele = new Modele();
    private final JTable table = new JTable(modele);
    private final JButton ouvrir = bouton("open notebook");
    private final JButton nouveau = bouton("new notebook");
    private final JButton renommer = bouton("rename notebook");
    private final JButton supprimer = bouton("delete notebook");
    private final JButton fermer = bouton("close notebooks");

    static void afficher(Window parent, DataProfil profil) {
        new GestionCahiers(parent, profil).dialogue.setVisible(true);
    }

    private GestionCahiers(Window parent, DataProfil profil) {
        this.profil = profil;
        dialogue = new JDialog(parent, Traducteur.traduire("manage notebooks title"), JDialog.ModalityType.APPLICATION_MODAL);
        Font police = FontManager.get("font dialog");

        JLabel aide = new JLabel(Traducteur.traduireEnHTML("manage notebooks help"));
        aide.setFont(police);
        aide.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        table.setFont(police);
        table.getTableHeader().setFont(police.deriveFont(Font.BOLD));
        table.setRowHeight(police.getSize() + 16);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(280);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        DefaultTableCellRenderer centre = new DefaultTableCellRenderer();
        centre.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(centre);
        table.getColumnModel().getColumn(3).setCellRenderer(centre);
        table.getSelectionModel().addListSelectionListener(e -> majBoutons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(e.getClickCount() == 2 && table.rowAtPoint(e.getPoint()) >= 0) {ouvrirSelection();}
            }
        });
        // Entrée ouvre le cahier sélectionné au lieu de descendre d'une ligne.
        table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "ouvrir");
        table.getActionMap().put("ouvrir", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {ouvrirSelection();}
        });
        JScrollPane defilement = new JScrollPane(table);
        defilement.setPreferredSize(new Dimension(720, 300));

        ouvrir.addActionListener(e -> ouvrirSelection());
        nouveau.addActionListener(e -> creer());
        renommer.addActionListener(e -> renommerSelection());
        supprimer.addActionListener(e -> supprimerSelection());
        fermer.addActionListener(e -> dialogue.dispose());

        JPanel actions = new JPanel(new GridLayout(0, 1, 0, 8));
        for(JButton b : new JButton[] {ouvrir, nouveau, renommer, supprimer}) {b.setFont(police); actions.add(b);}
        JPanel colonne = new JPanel(new BorderLayout());
        colonne.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        colonne.add(actions, BorderLayout.NORTH);
        fermer.setFont(police);
        colonne.add(fermer, BorderLayout.SOUTH);

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        contenu.add(aide, BorderLayout.NORTH);
        contenu.add(defilement, BorderLayout.CENTER);
        contenu.add(colonne, BorderLayout.EAST);
        dialogue.setContentPane(contenu);

        dialogue.getRootPane().setDefaultButton(ouvrir);
        dialogue.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fermer");
        dialogue.getRootPane().getActionMap().put("fermer", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {dialogue.dispose();}
        });
        dialogue.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        rafraichir(profil.getCahierActifId());
        dialogue.pack();
        dialogue.setLocationRelativeTo(parent);
    }

    private static JButton bouton(String cle) {
        return new JButton(Traducteur.traduire(cle));
    }

    private String selection() {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : modele.ids.get(ligne);
    }

    private void rafraichir(String idASelectionner) {
        modele.charger();
        int ligne = modele.ids.indexOf(idASelectionner);
        if(ligne < 0 && !modele.ids.isEmpty()) {ligne = 0;}
        if(ligne >= 0) {
            table.setRowSelectionInterval(ligne, ligne);
            table.scrollRectToVisible(table.getCellRect(ligne, 0, true));
        }
        majBoutons();
    }

    private void majBoutons() {
        String id = selection();
        boolean choisi = id != null;
        ouvrir.setEnabled(choisi && !profil.getCahierActifId().equals(id));
        renommer.setEnabled(choisi);
        supprimer.setEnabled(choisi && modele.ids.size() > 1);
    }

    private void ouvrirSelection() {
        String id = selection();
        if(id == null) {return;}
        if(IHM.ouvrirCahier(id)) {dialogue.dispose();}
        else {rafraichir(id);}
    }

    private void creer() {
        String matiereProposee = selection() == null ? profil.getCahierMatiere(profil.getCahierActifId()) : profil.getCahierMatiere(selection());
        String[] saisie = saisir(Traducteur.traduire("new notebook"), matiereProposee, "");
        while(saisie != null) {
            try {
                String id = profil.creerCahier(saisie[0], saisie[1], IHM.nomsOngletsTexte());
                // Un nouveau cahier est créé pour y travailler : on l'ouvre directement.
                if(IHM.ouvrirCahier(id)) {dialogue.dispose();}
                else {
                    // L'enregistrement a échoué ou a été annulé : on ne laisse pas un cahier fantôme en mémoire.
                    profil.supprimerCahier(id);
                    rafraichir(profil.getCahierActifId());
                }
                return;
            } catch(IllegalArgumentException ex) {
                DialogueBloquant.error(Traducteur.traduire("error"), Traducteur.traduire(ex.getMessage()));
                saisie = saisir(Traducteur.traduire("new notebook"), saisie[0], saisie[1]);
            }
        }
    }

    private void renommerSelection() {
        String id = selection();
        if(id == null) {return;}
        String[] saisie = saisir(Traducteur.traduire("rename notebook"), profil.getCahierMatiere(id), profil.getCahierNom(id));
        while(saisie != null) {
            try {
                profil.renommerCahier(id, saisie[0], saisie[1]);
                enregistrerProfil();
                IHM.mettreAJourTitreFenetre();
                rafraichir(id);
                return;
            } catch(IllegalArgumentException ex) {
                DialogueBloquant.error(Traducteur.traduire("error"), Traducteur.traduire(ex.getMessage()));
                saisie = saisir(Traducteur.traduire("rename notebook"), saisie[0], saisie[1]);
            }
        }
    }

    private void supprimerSelection() {
        String id = selection();
        if(id == null || modele.ids.size() <= 1) {return;}
        int chapitres = 0;
        for(String onglet : IHM.nomsOngletsTexte()) {chapitres += IHM.nbChapitresCahier(id, onglet);}
        String message = String.format(Traducteur.traduire("delete notebook prompt"), profil.getCahierMatiere(id), profil.getCahierNom(id), chapitres);
        Object[] options = {Traducteur.traduire("delete notebook confirm"), Traducteur.traduire("cancel")};
        int choix = JOptionPane.showOptionDialog(dialogue, message, Traducteur.traduire("delete notebook"),
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);
        if(choix != 0) {return;}

        if(profil.getCahierActifId().equals(id)) {
            // Le cahier ouvert ne peut pas être supprimé : on ouvre d'abord son voisin dans la liste.
            int ligne = modele.ids.indexOf(id);
            String voisin = modele.ids.get(ligne + 1 < modele.ids.size() ? ligne + 1 : ligne - 1);
            if(!IHM.ouvrirCahier(voisin)) {return;}
        }
        if(profil.supprimerCahier(id)) {
            enregistrerProfil();
            IHM.mettreAJourTitreFenetre();
        }
        rafraichir(profil.getCahierActifId());
    }

    private void enregistrerProfil() {
        if(profil.getAdresseFichier() != null && !profil.sauvegarder()) {DialogueBloquant.error("dialog file not saved");}
    }

    /** Demande la matière et le nom d'un cahier. Renvoie {matière, nom} ou null si l'utilisateur annule. */
    private String[] saisir(String titre, String matiere, String nom) {
        Font police = FontManager.get("font dialog");
        JComboBox<String> matieres = new JComboBox<>(profil.getMatieres());
        matieres.setEditable(true);
        matieres.setSelectedItem(matiere);
        matieres.setFont(police);
        JTextField champNom = new JTextField(nom, 18);
        champNom.setFont(police);
        JLabel libelleMatiere = new JLabel(Traducteur.traduire("notebook subject"));
        JLabel libelleNom = new JLabel(Traducteur.traduire("notebook name"));
        libelleMatiere.setFont(police);
        libelleNom.setFont(police);
        libelleMatiere.setLabelFor(matieres);
        libelleNom.setLabelFor(champNom);

        JPanel formulaire = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 8);
        c.anchor = GridBagConstraints.LINE_START;
        c.gridx = 0; c.gridy = 0; formulaire.add(libelleMatiere, c);
        c.gridy = 1; formulaire.add(libelleNom, c);
        c.gridx = 1; c.gridy = 0; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; formulaire.add(matieres, c);
        c.gridy = 1; formulaire.add(champNom, c);

        // Le nom reçoit le focus : la matière est le plus souvent déjà la bonne.
        champNom.addAncestorListener(new javax.swing.event.AncestorListener() {
            @Override public void ancestorAdded(javax.swing.event.AncestorEvent e) {champNom.requestFocusInWindow(); champNom.selectAll();}
            @Override public void ancestorRemoved(javax.swing.event.AncestorEvent e) {}
            @Override public void ancestorMoved(javax.swing.event.AncestorEvent e) {}
        });

        Object[] options = {Traducteur.traduire("ok"), Traducteur.traduire("cancel")};
        int choix = JOptionPane.showOptionDialog(dialogue, formulaire, titre, JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if(choix != 0) {return null;}
        Object saisieMatiere = matieres.getEditor().getItem();
        return new String[] {saisieMatiere == null ? "" : saisieMatiere.toString(), champNom.getText()};
    }

    /** Cahiers triés par matière puis par nom, sans tenir compte de la casse ni des accents. */
    private final class Modele extends AbstractTableModel {
        private final List<String> ids = new ArrayList<>();
        private final String[] colonnes = {
            Traducteur.traduire("notebook subject column"), Traducteur.traduire("notebook name column"),
            Traducteur.traduire("notebook chapters column"), Traducteur.traduire("notebook open column")
        };

        void charger() {
            ids.clear();
            Collections.addAll(ids, profil.getCahierIds());
            final Collator ordre = Collator.getInstance();
            ordre.setStrength(Collator.PRIMARY);
            Collections.sort(ids, new Comparator<String>() {
                @Override
                public int compare(String a, String b) {
                    int parMatiere = ordre.compare(profil.getCahierMatiere(a), profil.getCahierMatiere(b));
                    return parMatiere != 0 ? parMatiere : ordre.compare(profil.getCahierNom(a), profil.getCahierNom(b));
                }
            });
            fireTableDataChanged();
        }

        @Override public int getRowCount() {return ids.size();}
        @Override public int getColumnCount() {return colonnes.length;}
        @Override public String getColumnName(int colonne) {return colonnes[colonne];}
        @Override public boolean isCellEditable(int ligne, int colonne) {return false;}

        @Override
        public Object getValueAt(int ligne, int colonne) {
            String id = ids.get(ligne);
            switch(colonne) {
                case 0 : return profil.getCahierMatiere(id);
                case 1 : return profil.getCahierNom(id);
                case 2 : return IHM.nbChapitresCahier(id, IHM.ONGLET_TEXTE.COURS.getNom());
                default : return profil.getCahierActifId().equals(id) ? Traducteur.traduire("notebook open mark") : "";
            }
        }
    }
}
