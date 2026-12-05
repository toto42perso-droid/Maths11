/**
 * «Copyright 2012,2013 François Billioud»
 *
 * This file is part of MathEOS.
 *
 * MathEOS is free software: you can redistribute it and/or modify under the
 * terms of the GNU General Public License as published by the Free Software
 * Foundation.
 *
 * MathEOS is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY.
 *
 * You should have received a copy of the GNU General Public License along with
 * MathEOS. If not, see <http://www.gnu.org/licenses/>.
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
package matheos.texte;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfTemplate;
import com.itextpdf.text.pdf.PdfWriter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.print.Book;
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.Action;
import javax.swing.JFileChooser;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.StyleConstants;
import javax.swing.text.html.CSS;
import javax.swing.text.html.HTMLEditorKit;
import matheos.IHM;
import matheos.elements.Onglet.OngletCours;
import matheos.sauvegarde.Data;
import matheos.sauvegarde.DataTP;
import matheos.sauvegarde.DataTexte;
import matheos.texte.composants.JLabelNote;
import matheos.texte.composants.JLabelTP;
import matheos.utils.boutons.ActionComplete;
import matheos.utils.boutons.Bouton;
import matheos.utils.dialogue.DialogueComplet;
import matheos.utils.dialogue.DialogueEvent;
import matheos.utils.dialogue.DialogueListener;
import matheos.utils.fichiers.Adresse;
import matheos.utils.interfaces.ComponentInsertionListener;
import matheos.utils.managers.ColorManager;
import matheos.utils.managers.PermissionManager;
import matheos.utils.objets.Blinking;
import matheos.utils.texte.EditeurIO;
import matheos.utils.texte.EditeurKit;
import matheos.utils.texte.MarkdownIO;
import matheos.utils.texte.JMathTextPane;

/**
 *
 * @author François Billioud
 */
@SuppressWarnings("serial")
public abstract class OngletTexte extends OngletCours {

    private static final float[] ZOOM = {1f, 1.7f, 3f};
    private int indexZoom = 0;
    Editeur editeur;
    JScrollPane scrollPane;
    protected Bouton creation;
    private Blinking blinking;
    private final ActionComplete actionInsererImage = new ActionInsererImage();
    private final ActionCorrection actionCorriger = new ActionCorrection();

    public OngletTexte() {
        editeur = new Editeur();
        scrollPane = new JScrollPane(editeur, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        // Thèmes modernes : la page n'est pas entourée d'un cadre de sélection, le curseur de saisie suffit.
        if(matheos.utils.boutons.Bouton.stylePlat()) {scrollPane.setBorder(javax.swing.BorderFactory.createEmptyBorder());}
        scrollPane.getVerticalScrollBar().setUnitIncrement(100);
        scrollPane.setWheelScrollingEnabled(true);
        scrollPane.getViewport().addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {//On s'assure du bon affichage des composants enfants en cas de scroll
                for(Component c : editeur.getComponents()) {c.repaint();}
            }
        });
        add(scrollPane, BorderLayout.CENTER);

        EditeurKit editeurKit = editeur.getEditeurKit();
        barreOutils.addBoutonOnLeft(editeurKit.getBoutonBold());
        barreOutils.addBoutonOnLeft(editeurKit.getBoutonItalic());
        barreOutils.addBoutonOnLeft(editeurKit.getBoutonUnderline());
        barreOutils.addBoutonOnLeft(editeurKit.getBoutonStrike());
        barreOutils.addSeparateurOnLeft();

        barreOutils.addBoutonOnLeft(editeurKit.getBoutonLeftAlined());
        barreOutils.addBoutonOnLeft(editeurKit.getBoutonCenterAlined());
        barreOutils.addBoutonOnLeft(editeurKit.getBoutonRightAlined());
        barreOutils.addSeparateurOnLeft();

//        barreOutils.addComponentOnLeft(editeurKit.getMenuTaille());
        barreOutils.addComponentOnLeft(editeurKit.getMenuCouleur());
        barreOutils.addBoutonOnLeft(editeurKit.getBoutonTitle());
        barreOutils.addBoutonOnLeft(editeurKit.getBoutonSubTitle());

        barreOutils.addSeparateurOnRight();
        barreOutils.addBoutonOnLeft(actionCorriger);
        barreOutils.addBoutonOnLeft(actionInsererImage);
        barreOutils.addComponentOnRight(getBoutonInsertionNote());

        //boutons à afficher uniquement en mode correction
        editeur.getEditeurKit().getBoutonStrike().setVisible(false);
        getBoutonInsertionNote().setVisible(false);
        editeur.getEditeurKit().getBoutonRightAlined().setVisible(false);

        //on écoute les modifs de l'éditeur
        editeur.setFontSize(EditeurKit.TAILLES_PT[0]);
        editeur.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                firePropertyChange(evt.getPropertyName(), evt.getOldValue(), evt.getNewValue());
                switch (evt.getPropertyName()) {
                    case Editeur.TITLE_PROPERTY:
                        //gère le changement de titre de chapitre
                        String newTitle = (String) evt.getNewValue();
                        String[] parts = newTitle.split(":");//HACK pour supprimer un éventuel préfix (chapitre i : xxx)
                        cahier.setTitre(cahier.getIndexCourant(), parts[parts.length-1].trim());
                        break;
                    case Editeur.FONT_SIZE_PROPERTY:
                        break;
                }
            }
        });
        editeur.addMouseListener(getChangeModeListener());
        //ajoute un changeModeListener sur les composants de l'editeur
        editeur.addComponentInsertionListener(new ComponentInsertionListener() {
            @Override
            public void componentInserted(Component c) {
                c.addMouseListener(OngletTexte.this.getChangeModeListener());
                fireComponentInsertion(c);
            }
            @Override
            public void componentRemoved(Component c) {
                c.removeMouseListener(OngletTexte.this.getChangeModeListener());
                fireComponentRemoval(c);
            }
        });
        installMaths11Actions();
    }

    /** Recherche dans le chapitre actuellement ouvert. */
    private void installMaths11Actions() {
        // Le nom, l'infobulle et l'icône viennent des fichiers de langue et de thème, comme pour les autres boutons.
        // Un thème sans icône pour ces balises affiche le nom du bouton.
        barreOutils.addBoutonOnLeft(new matheos.utils.boutons.ActionComplete("text search") {
            @Override public void actionPerformed(ActionEvent e) { rechercherDansPage(); }
        });
        // L'import et l'export Markdown sont dans le menu Fichier > Importer / Exporter (voir IHM).
        editeur.getInputMap(javax.swing.JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F, java.awt.event.InputEvent.CTRL_DOWN_MASK), "maths11.findInPage");
        editeur.getActionMap().put("maths11.findInPage", new javax.swing.AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { rechercherDansPage(); }
        });
    }

    private void rechercherDansPage() {
        String query = JOptionPane.showInputDialog(this, "Rechercher dans la page actuelle :", "Rechercher", JOptionPane.PLAIN_MESSAGE);
        if (query == null || query.length() == 0) return;
        try {
            String text = editeur.getDocument().getText(0, editeur.getDocument().getLength());
            int start = Math.min(editeur.getSelectionEnd(), text.length());
            int found = indexOfIgnoreCase(text, query, start);
            if (found < 0 && start > 0) found = indexOfIgnoreCase(text, query, 0);
            if (found < 0) {
                JOptionPane.showMessageDialog(this, "Aucun résultat dans cette page.", "Recherche", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            editeur.requestFocusInWindow();
            editeur.select(found, found + query.length());
            java.awt.Rectangle bounds = editeur.modelToView(found);
            if (bounds != null) editeur.scrollRectToVisible(bounds);
        } catch (BadLocationException ex) {
            Logger.getLogger(OngletTexte.class.getName()).log(Level.WARNING, "Recherche de page impossible", ex);
        }
    }

    private int indexOfIgnoreCase(String text, String query, int from) {
        for (int i = Math.max(0, from); i + query.length() <= text.length(); i++) {
            if (text.regionMatches(true, i, query, 0, query.length())) return i;
        }
        return -1;
    }

    // ------------------------------------------------------------------ import / export

    private final java.util.List<Bouton> fonctionsImport = new java.util.ArrayList<>();
    private final java.util.List<Bouton> fonctionsExport = new java.util.ArrayList<>();

    /**
     * Déclare une fonction d'import propre à ce cahier. Elle est proposée dans le menu Fichier &gt; Importer,
     * et non dans la barre d'outils.
     * @return un bouton qui n'est jamais affiché : comme auparavant, {@code setVisible} et {@code setEnabled}
     * disent si la fonction est proposée et si elle est utilisable.
     */
    protected Bouton addFonctionImport(Action action) {
        Bouton etat = new Bouton(action);
        fonctionsImport.add(etat);
        return etat;
    }

    /** Déclare une fonction d'export propre à ce cahier, proposée dans le menu Fichier &gt; Exporter. */
    protected Bouton addFonctionExport(Action action) {
        Bouton etat = new Bouton(action);
        fonctionsExport.add(etat);
        return etat;
    }

    /** Retire une fonction déclarée par addFonctionImport ou addFonctionExport. */
    protected void removeFonctionEchange(Bouton etat) {
        fonctionsImport.remove(etat);
        fonctionsExport.remove(etat);
    }

    /** @return les fonctions d'import propres à ce cahier, proposées en ce moment */
    public java.util.List<Action> getFonctionsImport() {return proposees(fonctionsImport);}

    /** @return les fonctions d'export propres à ce cahier, proposées en ce moment */
    public java.util.List<Action> getFonctionsExport() {return proposees(fonctionsExport);}

    private static java.util.List<Action> proposees(java.util.List<Bouton> etats) {
        java.util.List<Action> actions = new java.util.ArrayList<>();
        for(Bouton etat : etats) {
            if(!etat.isVisible() || etat.getAction()==null) {continue;}
            etat.getAction().setEnabled(etat.isEnabled());
            actions.add(etat.getAction());
        }
        return actions;
    }

    /** Remplace le contenu de la page ouverte par celui d'un fichier Markdown choisi par l'utilisateur. */
    public void importerMarkdown() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Markdown (*.md)", "md", "markdown"));
        if (chooser.showOpenDialog(IHM.getMainWindow()) != JFileChooser.APPROVE_OPTION) return;
        if (JOptionPane.showConfirmDialog(this, "Le contenu actuel de cette page sera remplacé. Continuer ?", "Importer Markdown", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String markdown = new String(Files.readAllBytes(chooser.getSelectedFile().toPath()), StandardCharsets.UTF_8);
            DataTexte texte = new DataTexte(MarkdownIO.toHtml(markdown));
            chargerEditeur(texte);
            cahier.setContenu(getDonneesEditeur());
            setModified(true);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Impossible de lire ce fichier : " + ex.getMessage(), "Erreur d'import", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Enregistre la page ouverte dans un fichier Markdown choisi par l'utilisateur. */
    public void exporterMarkdown() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Markdown (*.md)", "md"));
        if (chooser.showSaveDialog(IHM.getMainWindow()) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".md")) file = new File(file.getParentFile(), file.getName() + ".md");
        try {
            Files.write(file.toPath(), MarkdownIO.toMarkdown(getDonneesEditeur().getContenuHTML()).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Impossible d'écrire ce fichier : " + ex.getMessage(), "Erreur d'export", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void setActionEnabled(PermissionManager.ACTION actionID, boolean b) {
    }

    @Override
    public JLabelTP getTP(long id) {
        return editeur.getTP(id);
    }

    @Override
    public void imprimer() {
        editeur.imprime();
    }

    @Override
    public void miseEnPage() {
        editeur.miseEnPage();
    }

    @Override
    public void apercu() {
        editeur.apercu();
    }

    /**
     * Méthode gérant la remise en couleur des Composants lorsque l'éditeur
     * redevient actif.
     */
    @Override
    public void activeContenu(boolean b) {
        if(b || !isModePresentationEnabled()) {
            this.setEnabled(b);
            editeur.setEnabled(b);
            if(b && editeur.isShowing()) {editeur.requestFocusInWindow();}
        }
    }

    @Override
    protected void setCahierViergeState(boolean b) {
        if(isNouveauCahier()==b) {return;}
        super.setCahierViergeState(b);
        editeur.getEditeurKit().getBoutonBold().setEnabled(!b);
        editeur.getEditeurKit().getBoutonItalic().setEnabled(!b);
        editeur.getEditeurKit().getBoutonUnderline().setEnabled(!b);
        editeur.getEditeurKit().getBoutonStrike().setEnabled(!b);
        editeur.getEditeurKit().getBoutonCenterAlined().setEnabled(!b);
        editeur.getEditeurKit().getBoutonLeftAlined().setEnabled(!b);
        editeur.getEditeurKit().getBoutonRightAlined().setEnabled(!b);
        editeur.getEditeurKit().getMenuCouleur().setEnabled(!b);
        editeur.getEditeurKit().getBoutonTitle().setEnabled(!b);
        editeur.getEditeurKit().getBoutonSubTitle().setEnabled(!b);
        getBoutonInsertionNote().setEnabled(!b);
        actionCorriger.setEnabled(!b);
        actionInsererImage.setEnabled(!b);

        //on gère l'état du bouton de création
//        creation.setEnabled(true);//On active le bouton de création uniquement
        if(blinking != null) {blinking.arreter();}
        if(b) {
            blinking = new Blinking(creation);blinking.start();
        } else {
            creation.setBorder(null);
        }
    }

    /**
     * charge les donnés dans l'éditeur
     * @param dataTexte DataTexte contenant les données
     */
    @Override
    protected void chargerEditeur(Data dataTexte) {
        editeur.charger(dataTexte);
        setModeCorrectionEnabled(false);
    }

    @Override
    protected void chargerCahierVierge() {
        chargerEditeur(new DataTexte(""));
    }

    @Override
    public void zoomP() {
        if (indexZoom < ZOOM.length - 1) {
            indexZoom++;
            updateFontSize();
        }
    }

    @Override
    public void zoomM() {
        if (indexZoom > 0) {
            indexZoom--;
            updateFontSize();
        }
    }

    private void updateFontSize() {
        float size = EditeurKit.TAILLES_PT[0] * ZOOM[indexZoom];
        editeur.setFontSize((int)size);
    }

    public void export2Docx(final File f) {
        final String htmlBrut = EditeurIO.getHTMLContent(editeur.getHTMLdoc());
        final Map<String, Component> map = new HashMap<>(editeur.getComponentMap());
        new Thread(new Runnable() {
            @Override
            public void run() {
                EditeurIO.export2Docx(htmlBrut, map, f);
            }
        }).start();
    }

    public void export2Pdf(final File f) {
        final Formatter formatter = editeur.getFormatter();
        new Thread(new Runnable() {
            @Override
            public void run() {
                FileOutputStream fos = null;
                try {
                    fos = new FileOutputStream(f);
                    Document document = new Document();
                    Book book = formatter.createBook();

                    try {
                        PdfWriter writer = PdfWriter.getInstance(document, fos);
                        document.open();
                        PdfContentByte canvas = writer.getDirectContent();
                        for(int i=0; i<book.getNumberOfPages(); i++) {
                            document.newPage();
                            PageFormat page = book.getPageFormat(i);
                            PdfTemplate templ = canvas.createTemplate((float)page.getWidth(), (float)page.getHeight());
                            Graphics2D g2 = templ.createGraphics((float)page.getWidth(), (float)page.getHeight());
                            try {
                                book.getPrintable(i).print(g2, book.getPageFormat(i), i);
                            } catch (PrinterException ex) {
                                Logger.getLogger(OngletTexte.class.getName()).log(Level.SEVERE, null, ex);
                            }
                            canvas.addTemplate( templ, 0, 0 );
                            g2.dispose();
                        }
                    } catch (DocumentException ex) {
                        Logger.getLogger(OngletTexte.class.getName()).log(Level.SEVERE, null, ex);
                    } finally {
                        document.close();
                    }
                } catch (FileNotFoundException ex) {
                    Logger.getLogger(OngletTexte.class.getName()).log(Level.SEVERE, null, ex);
                } finally {
                    if(fos!=null) {
                        try {
                            fos.flush();
                            fos.close();
                        } catch (IOException ex) {
                            Logger.getLogger(OngletTexte.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                }
            }
        }).start();
    }

    public boolean hasBeenModified() {return editeur.hasBeenModified();}
    public void setModified(boolean b) {editeur.setModified(b);}

    public void annuler() {
        editeur.annuler();
    }

    public void refaire() {
        editeur.refaire();
    }

    public boolean peutAnnuler() {
        return editeur.peutAnnuler();
    }

    public boolean peutRefaire() {
        return editeur.peutRefaire();
    }

    @Override
    public long insertion(long id, String nomTP, DataTP donnees, String image, int largeur, int hauteur) {
        return id == 0 ? insererTP(image, donnees, nomTP, largeur, hauteur) : updateTP(id, nomTP, donnees, image, largeur, hauteur);
    }

    /**
     * Méthode gérant l'insertion d'un TP dans la partie cours.
     *
     * @param image l'image du TP à insérer.
     * @param data les données du TP à insérer.
     * @param nomTP le nom du type de TP à insérer.
     * @param hauteur la taille initiale du TP
     * @return un long représentant le JLabelTP correspondant à l'onglet TP
     * inséré dans l'Editeur
     */
    private long insererTP(String im, DataTP data, String nomTP, int largeur, int hauteur) {
        if (im != null) {
            JLabelTP tp = new JLabelTP(im, data, nomTP, largeur, hauteur);
            editeur.insererTP(tp);
            return tp.getId();
        }
        return 0;
    }

    /**
     * Méthode gérant l'insertion d'une note ou d'un barème dans la partie cours.
     *
     * @param note le JLabelNote à insérer
     * @return un long représentant le JLabelNote
     */
    private long insererNote(JLabelNote note) {
        editeur.insererNote(note);
        return note.getId();
    }

    /**
     * Méthode permettant de mettre à jour un tp à partir des nouvelles données
     * de l'onglet tp correspondant. Si le TP n'existe plus, on en crée un
     * nouveau.
     *
     * @param id l'id {@linkplain JLabelTP} à mettre à jour
     * @param nomTP le nouveau nom du TP
     * @param data la donnée Serializable caractérisant l'état du TP
     * @param imageTP l'image de la partie TP correspondant à la sauvegarde des
     * données
     * @return un long représentant l'id du JLabelTP mis à jour, ou un nouvel id
     * si l'ancien JLabelTP a été supprimé de l'Editeur par l'utilisateur
     */
    public long updateTP(long id, String nomTP, DataTP data, String imageTP, int largeur, int hauteur) {
        JLabelTP oldTP = editeur.getTP(id);
        if (oldTP == null) {
            return insererTP(imageTP, data, nomTP, largeur, hauteur);
        }
        editeur.updateTP(oldTP, data, imageTP);
        return id;
    }

    @Override
    public DataTexte getDonneesEditeur() {
        return editeur.getDonnees();
    }

    private class ActionInsererImage extends ActionComplete {
        public ActionInsererImage() {super("text insert image");}
        @Override
        public void actionPerformed(ActionEvent ae) {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogType(JFileChooser.OPEN_DIALOG);
            chooser.setFileFilter(new Adresse.ImageFileFilter());
            int choix = chooser.showSaveDialog(IHM.getMainWindow());
            if(choix == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                if(f.exists()) {
                    try {
                        Image im = ImageIO.read(f);
                        editeur.insererImage(im);
                    } catch(IOException ex) {
                    }
                }
            }
        }
    }

    private class ActionCorrection extends ActionComplete.Toggle {
        private ActionCorrection() {super("text correct", false);}
        @Override
        public void actionPerformed(ActionEvent e) {
            setModeCorrectionEnabled(isSelected());
        }
    }

    private boolean correctionEnabled = false;
    private final CaretListener strikeStyleListener = new StrikeStyleUpdater();
    private Bouton boutonInsertionNote;
    private Bouton getBoutonInsertionNote() {return boutonInsertionNote==null ? boutonInsertionNote = new Bouton(new ActionInsertionNote()) : boutonInsertionNote;}
    protected void setModeCorrectionEnabled(boolean b) {//Active le mode où l'élève ou l'enseignant peut corriger une copie
        if(b==correctionEnabled) {return;}
        correctionEnabled = b;
        actionCorriger.setSelected(b);//Assure la cohérence entre correctionEnabled et actionCorriger

        //boutons à afficher en mode correction
        editeur.getEditeurKit().getBoutonStrike().setVisible(b);
        getBoutonInsertionNote().setVisible(b);
        editeur.getEditeurKit().getBoutonRightAlined().setVisible(b);

        //boutons à afficher en mode normal
        creation.setVisible(!b);
        editeur.getEditeurKit().getBoutonSubTitle().setVisible(!b);
        editeur.getEditeurKit().getBoutonTitle().setVisible(!b);

        //dispositions spéciales
        editeur.setStyleUpdatingEnabled(!b);//le caret doit garder sa couleur en toutes circonstances en mode correction
        editeur.setCaretPosition(editeur.getSelectionStart());//Changer de mode avec une sélection en cours peut amener des confusions
        if(correctionEnabled) {
            editeur.getEditeurKit().getMenuCouleur().setSelectedCouleur(EditeurKit.COULEURS[3]);
            editeur.addCaretListener(strikeStyleListener);
        } else {
            editeur.removeCaretListener(strikeStyleListener);
            editeur.getEditeurKit().getMenuCouleur().setSelectedCouleur(EditeurKit.COULEURS[0]);
        }

        getBarreOutils().revalidate();
        getBarreOutils().repaint();
    }


    /** CaretListener qui met à jour le style pour qu'il corresponde au texte où se situe le caret **/
    private class StrikeStyleUpdater implements CaretListener {
        @Override
        public void caretUpdate(CaretEvent e) {
            int referentCharacter = e.getDot();
            try {
                if(referentCharacter>0 && !editeur.getText(referentCharacter-1, 1).equals("\n")) {referentCharacter--;}
            } catch (BadLocationException ex) {
                Logger.getLogger(JMathTextPane.class.getName()).log(Level.SEVERE, null, ex);
            }
            AttributeSet ast = editeur.getHTMLdoc().getCharacterElement(referentCharacter).getAttributes();
            Object textDecorationValue = ast.getAttribute(CSS.Attribute.TEXT_DECORATION);
            editeur.getEditeurKit().getBoutonStrike().setSelected(textDecorationValue!=null && textDecorationValue.toString().equals("line-through"));
        }
    }

    private class ActionInsertionNote extends ActionComplete {
        private ActionInsertionNote() { super("text insert mark"); }
        @Override
        public void actionPerformed(ActionEvent e) {
            DialogueComplet d = new DialogueComplet("dialog mark scale");
            d.addDialogueListener(new DialogueListener() {
                @Override
                public void dialoguePerformed(DialogueEvent event) {
                    if(!event.isConfirmButtonPressed()) {return;}
                    JLabelNote note = new JLabelNote(event.getInputString("numerator"), event.getInputString("denominator"), 50, 50);
                    try {
                        editeur.getHTMLdoc().insertString(editeur.getCaretPosition(), "\n", null);
                        new HTMLEditorKit.AlignmentAction("align right", StyleConstants.ALIGN_RIGHT).actionPerformed(new ActionEvent(editeur, ActionEvent.ACTION_PERFORMED, "align right"));
                        insererNote(note);
                        editeur.getHTMLdoc().insertString(editeur.getCaretPosition(), "\n", null);
                        new HTMLEditorKit.AlignmentAction("align left", StyleConstants.ALIGN_LEFT).actionPerformed(new ActionEvent(editeur, ActionEvent.ACTION_PERFORMED, "align left"));
                    } catch (BadLocationException ex) {
                        Logger.getLogger(OngletTexte.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            });
        }
    }

}
