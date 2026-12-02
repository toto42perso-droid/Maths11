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
package matheos.aide;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import matheos.Configuration;
import matheos.utils.managers.Accent;
import matheos.utils.managers.FontManager;
import matheos.utils.managers.ImageManager;
import matheos.utils.managers.ThemeVivant;
import matheos.utils.managers.Traducteur;

/**
 * Fenêtre d'aide de Maths11 : le sommaire à gauche, la page à droite. Elle reste ouverte à côté du
 * travail en cours, prend les couleurs et la taille de texte de l'interface, et montre les captures
 * d'écran du thème affiché. Tout est lu dans le dossier du logiciel : aucun réseau n'est nécessaire.
 */
@SuppressWarnings("serial")
public final class FenetreAide extends JDialog implements ThemeVivant.Sensible {

    /** Lien d'une page vers le fichier de licence de la langue courante. */
    public static final String LIEN_LICENCE = "licence:";

    private static FenetreAide ouverte;

    private final Aide aide;
    private final DefaultListModel<Aide.Page> modele = new DefaultListModel<>();
    private final JList<Aide.Page> sommaire = new JList<>(modele);
    private final JTextField recherche = new JTextField();
    private final JLabel aucunResultat = new JLabel(" ");
    private final JEditorPane page = new JEditorPane();
    private final JScrollPane defilement = new JScrollPane(page);
    private Aide.Page affichee;
    private boolean remplissage;

    /**
     * Ouvre l'aide, ou la ramène devant si elle est déjà ouverte.
     * @param proprietaire la fenêtre principale
     * @param fichier la page à montrer (« affichage.html »), ou null pour la première ou celle déjà affichée
     */
    public static void ouvrir(Window proprietaire, String fichier) {
        if(ouverte != null && ouverte.isDisplayable()) {
            if(fichier != null) {ouverte.aller(fichier, null);}
            ouverte.setVisible(true);
            ouverte.toFront();
            return;
        }
        File dossier = Aide.trouver(Configuration.getDossierLangues(), Traducteur.traduire("folder"));
        Aide aide = null;
        if(dossier != null) {
            try {
                aide = Aide.charger(dossier);
            } catch(IOException ex) {
                Logger.getLogger(FenetreAide.class.getName()).log(Level.WARNING, "Aide illisible : " + dossier, ex);
            }
        }
        if(aide == null) {
            JOptionPane.showMessageDialog(proprietaire, Traducteur.traduire("help missing"),
                    Traducteur.traduire("help window title"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        ouverte = new FenetreAide(proprietaire, aide);
        ouverte.aller(fichier == null ? aide.pages().get(0).fichier : fichier, null);
        ouverte.setVisible(true);
        // Message sans accent : il est relu par les contrôles automatiques.
        System.out.println("aide ouverte : " + dossier.getParentFile().getName() + ", " + aide.pages().size()
                + " pages, " + ouverte.texteAffiche().trim().length() + " caracteres affiches");
    }

    /** Ferme l'aide si elle est ouverte (changement de langue, reconstruction de l'interface). */
    public static void fermer() {
        if(ouverte != null) {ouverte.dispose();}
        ouverte = null;
    }

    private FenetreAide(Window proprietaire, Aide aide) {
        super(proprietaire, Traducteur.traduire("help window title"), ModalityType.MODELESS);
        this.aide = aide;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setIconImages(ImageManager.getApplicationIconImages());

        sommaire.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sommaire.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int rang, boolean choisi, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(liste, valeur, rang, choisi, focus);
                l.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
                return l;
            }
        });
        sommaire.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                Aide.Page choisie = sommaire.getSelectedValue();
                if(remplissage || e.getValueIsAdjusting() || choisie == null || choisie == affichee) {return;}
                montrer(choisie, null);
            }
        });
        recherche.putClientProperty("JTextField.placeholderText", Traducteur.traduire("help search"));
        recherche.putClientProperty("JTextField.showClearButton", Boolean.TRUE);
        recherche.setToolTipText(Traducteur.traduire("help search"));
        recherche.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) {filtrer();}
            @Override public void removeUpdate(DocumentEvent e) {filtrer();}
            @Override public void changedUpdate(DocumentEvent e) {filtrer();}
        });

        page.setEditable(false);
        page.setContentType("text/html");
        page.addHyperlinkListener(new HyperlinkListener() {
            @Override
            public void hyperlinkUpdate(HyperlinkEvent e) {
                if(e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {suivre(e.getDescription());}
            }
        });
        defilement.setBorder(BorderFactory.createEmptyBorder());
        defilement.getVerticalScrollBar().setUnitIncrement(24);

        JPanel haut = new JPanel(new BorderLayout());
        haut.setBorder(BorderFactory.createEmptyBorder(10, 10, 8, 10));
        haut.add(recherche, BorderLayout.CENTER);
        aucunResultat.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JScrollPane defilementSommaire = new JScrollPane(sommaire);
        defilementSommaire.setBorder(BorderFactory.createEmptyBorder());
        JPanel gauche = new JPanel(new BorderLayout());
        gauche.add(haut, BorderLayout.NORTH);
        gauche.add(defilementSommaire, BorderLayout.CENTER);
        gauche.add(aucunResultat, BorderLayout.SOUTH);
        gauche.setMinimumSize(new Dimension(160, 100));

        JSplitPane partage = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, gauche, defilement);
        partage.setBorder(BorderFactory.createEmptyBorder());
        partage.setContinuousLayout(true);
        getContentPane().add(partage, BorderLayout.CENTER);

        JComponent racine = getRootPane();
        racine.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fermer");
        racine.getActionMap().put("fermer", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {dispose();}
        });
        racine.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_F, Toolkit.getDefaultToolkit().getMenuShortcutKeyMask()), "chercher");
        racine.getActionMap().put("chercher", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {recherche.requestFocusInWindow(); recherche.selectAll();}
        });

        appliquerPolice();
        remplir(aide.pages());
        // La page garde sa largeur de lecture ; le sommaire prend le reste, selon la taille des textes.
        Rectangle ecran = getGraphicsConfiguration().getBounds();
        int largeurSommaire = Math.max(220, sommaire.getPreferredSize().width + 30);
        setSize(Math.min(largeurSommaire + LARGEUR_PAGE, ecran.width - 60), Math.min(740, ecran.height - 60));
        partage.setDividerLocation(largeurSommaire);
        setLocationRelativeTo(proprietaire);
    }

    /** Largeur donnée à la page : les captures d'écran font 700 points de large. */
    private static final int LARGEUR_PAGE = 800;

    private void remplir(List<Aide.Page> pages) {
        remplissage = true;
        modele.clear();
        for(Aide.Page p : pages) {modele.addElement(p);}
        if(affichee != null && modele.contains(affichee)) {sommaire.setSelectedValue(affichee, true);}
        remplissage = false;
    }

    private void filtrer() {
        String requete = recherche.getText().trim();
        List<Aide.Page> pages = requete.isEmpty() ? aide.pages() : aide.chercher(requete);
        remplir(pages);
        aucunResultat.setText(pages.isEmpty() ? Traducteur.traduire("help no result") : " ");
        if(pages.isEmpty()) {return;}
        if(affichee == null || !pages.contains(affichee)) {montrer(pages.get(0), null);}
        else {surligner();}
    }

    /** Montre une page désignée par son fichier, à l'ancre donnée s'il y en a une. */
    private void aller(String fichier, String ancre) {
        int rang = aide.rang(fichier);
        if(rang < 0) {
            Logger.getLogger(FenetreAide.class.getName()).log(Level.WARNING, "Page d''aide inconnue : {0}", fichier);
            return;
        }
        Aide.Page cible = aide.pages().get(rang);
        if(!modele.contains(cible)) {recherche.setText("");}
        montrer(cible, ancre);
    }

    private void montrer(Aide.Page cible, final String ancre) {
        String html;
        try {
            html = aide.lire(cible);
        } catch(IOException ex) {
            Logger.getLogger(FenetreAide.class.getName()).log(Level.WARNING, "Page d'aide illisible : " + cible.fichier, ex);
            return;
        }
        affichee = cible;
        remplissage = true;
        sommaire.setSelectedValue(cible, true);
        remplissage = false;
        Color fond = couleur("List.background", "Panel.background", Color.WHITE);
        html = Aide.preparer(html, Accent.estSombre(fond.getRGB() & 0xFFFFFF), Configuration.getVersion());
        html = html.replace("</body>", navigation(cible) + "</body>");

        page.setEditorKit(new Kit(styles()));
        Document doc = page.getDocument();
        try {
            ((HTMLDocument) doc).setBase(aide.dossier().toURI().toURL());
        } catch(IOException ex) {
            Logger.getLogger(FenetreAide.class.getName()).log(Level.WARNING, null, ex);
        }
        // La page est déjà décodée : la déclaration de codage qu'elle porte ne doit pas relancer sa lecture.
        doc.putProperty("IgnoreCharsetDirective", Boolean.TRUE);
        page.setText(html);
        page.setBackground(fond);
        page.setCaretPosition(0);
        surligner();
        if(ancre != null && !ancre.isEmpty()) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override public void run() {page.scrollToReference(ancre);}
            });
        }
    }

    /** Liens « page précédente » et « page suivante », ajoutés au bas de chaque page. */
    private String navigation(Aide.Page cible) {
        int rang = aide.pages().indexOf(cible);
        StringBuilder s = new StringBuilder("<hr><table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" class=\"nav\"><tr><td align=\"left\">");
        if(rang > 0) {
            Aide.Page p = aide.pages().get(rang - 1);
            s.append("<a href=\"").append(p.fichier).append("\">&larr; ").append(echapper(p.titre)).append("</a>");
        }
        s.append("</td><td align=\"right\">");
        if(rang < aide.pages().size() - 1) {
            Aide.Page p = aide.pages().get(rang + 1);
            s.append("<a href=\"").append(p.fichier).append("\">").append(echapper(p.titre)).append(" &rarr;</a>");
        }
        return s.append("</td></tr></table>").toString();
    }

    private static String echapper(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Surligne dans la page affichée les mots de la recherche en cours. */
    private void surligner() {
        page.getHighlighter().removeAllHighlights();
        String requete = Aide.simplifier(recherche.getText().trim());
        if(requete.isEmpty()) {return;}
        Document doc = page.getDocument();
        try {
            String texte = Aide.simplifier(doc.getText(0, doc.getLength()));
            Color accent = couleurAccent();
            DefaultHighlighter.DefaultHighlightPainter peintre = new DefaultHighlighter.DefaultHighlightPainter(
                    new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 70));
            int premier = -1;
            for(String mot : requete.split("\\s+")) {
                if(mot.length() < 2) {continue;}
                for(int i = texte.indexOf(mot); i >= 0; i = texte.indexOf(mot, i + mot.length())) {
                    page.getHighlighter().addHighlight(i, i + mot.length(), peintre);
                    if(premier < 0 || i < premier) {premier = i;}
                }
            }
            if(premier >= 0) {
                final int position = premier;
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Rectangle r = page.modelToView(position);
                            if(r != null) {r.y = Math.max(0, r.y - 60); r.height = 200; page.scrollRectToVisible(r);}
                        } catch(BadLocationException ex) {
                            // la page a changé entre-temps : rien à montrer
                        }
                    }
                });
            }
        } catch(BadLocationException ex) {
            Logger.getLogger(FenetreAide.class.getName()).log(Level.FINE, null, ex);
        }
    }

    /** Suit un lien d'une page : autre page de l'aide, ancre, licence, fichier livré ou adresse web. */
    private void suivre(String lien) {
        if(lien == null || lien.isEmpty()) {return;}
        try {
            if(lien.startsWith("#")) {
                page.scrollToReference(lien.substring(1));
            } else if(Aide.estExterne(lien)) {
                Desktop.getDesktop().browse(new URI(lien));
            } else if(lien.equals(LIEN_LICENCE)) {
                Desktop.getDesktop().open(new File(Traducteur.traduire("about license file")).getAbsoluteFile());
            } else {
                int i = lien.indexOf('#');
                String fichier = i < 0 ? lien : lien.substring(0, i);
                if(fichier.toLowerCase(Locale.ROOT).endsWith(".html")) {
                    aller(fichier, i < 0 ? null : lien.substring(i + 1));
                } else {
                    Desktop.getDesktop().open(new File(aide.dossier(), fichier).getCanonicalFile());
                }
            }
        } catch(Exception ex) {
            // Pas de navigateur, pas de lecteur PDF, bureau indisponible : l'aide reste utilisable.
            Logger.getLogger(FenetreAide.class.getName()).log(Level.WARNING, "Lien impossible à ouvrir : " + lien, ex);
            JOptionPane.showMessageDialog(this, String.format(Traducteur.traduire("help link failed"), lien),
                    getTitle(), JOptionPane.WARNING_MESSAGE);
        }
    }

    /** L'interface a changé de thème, de couleur d'accentuation ou de taille de texte : la page est recomposée. */
    @Override
    public void themeChange() {
        appliquerPolice();
        if(affichee == null) {return;}
        final Rectangle vue = defilement.getViewport().getViewRect();
        montrer(affichee, null);
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {page.scrollRectToVisible(vue);}
        });
    }

    /** Police des textes de l'aide : celle des dialogues, à la taille choisie pour l'interface. */
    private static Font police() {
        try {
            return FontManager.get("font dialog");
        } catch(RuntimeException ex) {
            Font f = UIManager.getFont("Label.font");
            return f == null ? new Font(Font.SANS_SERIF, Font.PLAIN, 16) : f;
        }
    }

    private void appliquerPolice() {
        Font police = police();
        sommaire.setFont(police);
        recherche.setFont(police);
        aucunResultat.setFont(police);
    }

    private static Color couleur(String cle, String repli, Color defaut) {
        Color c = UIManager.getColor(cle);
        if(c == null) {c = UIManager.getColor(repli);}
        return c == null ? defaut : new Color(c.getRGB());
    }

    private static Color couleurAccent() {
        Integer accent = Accent.appliquee();
        return accent != null ? new Color(accent) : couleur("Component.accentColor", "List.selectionBackground", new Color(0x0f6cbd));
    }

    private static String hex(Color c) {
        return String.format(Locale.ROOT, "#%06x", c.getRGB() & 0xFFFFFF);
    }

    private static Color melange(Color a, Color b, double part) {
        return new Color((int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * part),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * part),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * part));
    }

    /** Feuille de style des pages, calculée d'après le thème affiché. */
    private static String styles() {
        Color fond = couleur("List.background", "Panel.background", Color.WHITE);
        Color texte = couleur("List.foreground", "Label.foreground", Color.BLACK);
        // Dans les thèmes d'origine, le texte des champs peut ne pas contraster avec leur fond déclaré.
        if(Accent.contraste(texte.getRGB(), fond.getRGB()) < 4.5) {texte = Accent.estSombre(fond.getRGB() & 0xFFFFFF) ? Color.WHITE : Color.BLACK;}
        Color accent = new Color(Accent.adapter(couleurAccent().getRGB() & 0xFFFFFF, fond.getRGB() & 0xFFFFFF));
        Color discret = melange(texte, fond, 0.35);
        Color trait = melange(texte, fond, 0.82);
        Color encart = melange(fond, accent, 0.10);
        Color touche = melange(fond, texte, 0.09);
        Font police = police();
        String famille = police.getFamily();
        int taille = Math.max(11, Math.round(police.getSize2D() * 0.9f));
        StringBuilder s = new StringBuilder();
        s.append("body, p, li, td, th, h1, h2 { font-family: ").append(famille).append("; font-size: ").append(taille).append("pt; }\n");
        s.append("p, li { color: ").append(hex(texte)).append("; }\n");
        s.append("body { color: ").append(hex(texte)).append("; background-color: ").append(hex(fond)).append("; margin: 16px 24px 22px 24px; }\n");
        s.append("h1 { font-size: ").append(Math.round(taille * 1.7f)).append("pt; font-weight: bold; color: ").append(hex(texte)).append("; margin-top: 4px; margin-bottom: 10px; }\n");
        s.append("h2 { font-size: ").append(Math.round(taille * 1.25f)).append("pt; font-weight: bold; color: ").append(hex(accent)).append("; margin-top: 20px; margin-bottom: 6px; }\n");
        s.append("p { margin-top: 6px; margin-bottom: 6px; }\n");
        s.append("p.chapeau { color: ").append(hex(discret)).append("; font-size: ").append(Math.round(taille * 1.08f)).append("pt; margin-bottom: 12px; }\n");
        s.append("p.legende { color: ").append(hex(discret)).append("; font-size: ").append(Math.round(taille * 0.9f)).append("pt; margin-top: 2px; }\n");
        s.append("ul { margin-top: 4px; margin-bottom: 8px; margin-left: 24px; }\n");
        s.append("ol { margin-top: 4px; margin-bottom: 8px; margin-left: 28px; }\n");
        s.append("li { margin-bottom: 4px; }\n");
        s.append("a { color: ").append(hex(accent)).append("; text-decoration: underline; }\n");
        s.append("code { font-family: Monospaced; font-size: ").append(Math.round(taille * 0.92f)).append("pt; background-color: ").append(hex(touche)).append("; }\n");
        s.append("span.touche { font-weight: bold; background-color: ").append(hex(touche)).append("; }\n");
        s.append("td, th { font-size: ").append(taille).append("pt; color: ").append(hex(texte)).append("; }\n");
        s.append("table.liste td { border-top: 1px solid ").append(hex(trait)).append("; padding: 5px 10px 5px 0px; }\n");
        s.append("table.liste th { text-align: left; color: ").append(hex(discret)).append("; padding: 5px 10px 5px 0px; }\n");
        s.append("td.note { background-color: ").append(hex(encart)).append("; padding: 10px 14px 10px 14px; }\n");
        s.append("hr { color: ").append(hex(trait)).append("; }\n");
        s.append("table.nav td { font-size: ").append(Math.round(taille * 0.95f)).append("pt; }\n");
        return s.toString();
    }

    /** Un éditeur HTML qui porte sa propre feuille de style : celle de Swing est commune à tout le logiciel. */
    private static final class Kit extends HTMLEditorKit {
        private final StyleSheet feuille = new StyleSheet();

        Kit(String regles) {
            feuille.addStyleSheet(super.getStyleSheet());
            feuille.addRule(regles);
        }

        @Override public StyleSheet getStyleSheet() {return feuille;}
        @Override public void setStyleSheet(StyleSheet s) {/* la feuille commune n'est jamais remplacée d'ici */}
    }

    /** Pour les essais : le texte affiché de la page courante. */
    String texteAffiche() {
        Document doc = page.getDocument();
        try {
            return doc.getText(0, doc.getLength());
        } catch(BadLocationException ex) {
            return "";
        }
    }

    /** Pour les essais : les titres actuellement listés dans le sommaire. */
    List<String> titresListes() {
        List<String> l = new ArrayList<>();
        for(int i = 0; i < modele.size(); i++) {l.add(modele.get(i).titre);}
        return l;
    }
}
