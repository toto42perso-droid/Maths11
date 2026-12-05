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
package matheos.utils.texte;

import matheos.Main;
import matheos.texte.composants.JLabelTP;
import matheos.texte.composants.JLabelText;
import matheos.texte.composants.JLabelImage;
import matheos.texte.Editeur;
import matheos.sauvegarde.DataTexte;
import matheos.texte.composants.ComposantTexte;
import matheos.utils.librairies.JsoupTools;
import matheos.utils.managers.ColorManager;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;
import matheos.sauvegarde.Data;
import matheos.texte.composants.ComposantReserve;
import matheos.utils.managers.Identifiants;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.text.BadLocationException;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.Position;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import javax.xml.bind.JAXBException;
import matheos.texte.composants.JHeader;
import matheos.texte.composants.JLabelNote;
import matheos.utils.dialogue.DialogueBloquant;
import net.sourceforge.jeuclid.swing.JMathComponent;
import org.docx4j.convert.in.xhtml.XHTMLImporterImpl;
import org.docx4j.openpackaging.exceptions.Docx4JException;
import org.docx4j.openpackaging.exceptions.InvalidFormatException;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.docx4j.openpackaging.parts.WordprocessingML.NumberingDefinitionsPart;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

/**
 *
 * @author François Billioud
 */
public abstract class EditeurIO {

    private static final String CLASS_MATHEOS = JMathTextPane.SPECIAL_COMPONENT;
    /** Attribut provisoire : id d'origine d'un élément renuméroté pendant le chargement (copie ou doublon). */
    private static final String ANCIEN_ID = "oldId";

    /** Signale au générateur d'identifiants celui d'un élément lu dans un fichier (de la forme "1790237198835s"). */
    private static void noterIdentifiant(String spanID) {
        if(spanID.length()<2 || !spanID.endsWith("s")) {return;}
        try {
            Identifiants.connu(Long.parseLong(spanID.substring(0, spanID.length()-1)));
        } catch(NumberFormatException ex) {/* id non numérique : rien à réserver */}
    }

    /** Transforme le contenu en un objet DataTexte permettant de reconstruire les données créées avec MathEOS.
     * Les composants sont convertis en html pur ou en mix html/donnée. Les données sont enregistrées dans une
     * map et identifiées par l'id du composant.
     */
    private static DataTexte genererDonneesMathEOS(String htmlBrut, Map<String, Component> componentMap, ComposantTexte.SVG_RENDERING svgAllowed, boolean mathMLAllowed) {
        DataTexte donnees = new DataTexte(htmlBrut);
        Document doc = Jsoup.parse(htmlBrut);doc.outputSettings(new Document.OutputSettings().prettyPrint(false));
        Elements elements = doc.select("."+CLASS_MATHEOS);
        for(Element e : elements) {
            String spanID = e.attr("id");
            Component c = componentMap.get(spanID);
            String htmlElement;
            if(c instanceof JMathComponent) {htmlElement = MathTools.getHTMLRepresentation((JMathComponent)c, svgAllowed, mathMLAllowed); }
            else if(c instanceof ComposantReserve) {
                //élément que le chargement n'a pas su reconstruire : on le réécrit tel qu'il était dans le fichier
                ComposantReserve reserve = (ComposantReserve) c;
                if(reserve.getImage()!=null) {donnees.putImage(spanID, reserve.getImage());}
                if(reserve.getTP()!=null) {donnees.putTP(spanID, reserve.getTP());}
                htmlElement = reserve.getHTML();
            }
            else {
                if(c instanceof ComposantTexte) {
                    if(c instanceof JLabelImage) {donnees.putImage(spanID, ((JLabelImage)c).getImageInitiale());}//information impossible à insérer dans le html
                    else if(c instanceof JLabelTP) {
                        donnees.putTP(spanID, ((JLabelTP)c).getDataTP());//XXX a supprimer si on choisit d'insérer les données dans le html
                    }
                    htmlElement = ((ComposantTexte)c).getHTMLRepresentation(svgAllowed, mathMLAllowed);
                }
                else {
                    //Ne devrait plus arriver : le chargement garde un ComposantReserve pour chaque élément illisible.
                    htmlElement = " ";
                    System.out.println("element absent a l'enregistrement : " + spanID);
                }
            }
            e.html(htmlElement);
        }

        elements = doc.select("."+JHeader.JHEADER);
        for(Element e : elements) {
            e.tagName("div");
        }

        //On supprime tous les id temporaires
        elements = doc.getAllElements();
        for(Element e : elements) {
            if(e.id().startsWith("temp")) {e.removeAttr("id");}
        }

        donnees.setContenuHTML(JsoupTools.corriger(isFullDocument(donnees.getContenuHTML()) ? doc.html() : doc.body().html()));//corrigerAttributs(corrigerFont(doc.body().html()));
        //correction des styles :
//        donnees.contenuHTML = HTML3toHTML5Attributs(donnees.contenuHTML);
        return donnees;
    }

    private static boolean isFullDocument(String html) {return html.contains("<body");}

    /** lis les données MathEOS contenues dans le DataTexte et restitue le contenu de l'éditeur **/
    private static void insererDonneesMathEOS(JMathTextPane jtp, DataTexte donnees, int offset, boolean copie) {
        int tailleInitiale = jtp.getLength();
        boolean isFullDocument = isFullDocument(donnees.getContenuHTML());//définit le type d'import à effectuer : total ou partiel

        //analyse des styles afin de forcer leur assimilation correcte par le jtp
//        donnees.contenuHTML = HTML5toHTML3Attributs(donnees.contenuHTML);

        //parsing du html
        Document doc = Jsoup.parse(donnees.getContenuHTML());doc.outputSettings(new Document.OutputSettings().prettyPrint(false));

        //capture des composants matheos en vue de leur insertion
        Elements elements = doc.select("."+CLASS_MATHEOS);

        //HACK : on enregistre le innerHTML des spans matheos car le HTMLDocument a tendance à
        //transformer <span id='X'><span id='Y'>content</span></span> en <span id='Y'>content</span>
        HashMap<String, String> componentHTML = new HashMap<>();//map : spanId -> innerSpanHTML
        Set<String> dejaVides = new HashSet<>();//éléments qui n'ont plus de contenu dans le fichier
        for(Element e : elements) {
            //En cas de copie, on doit donner un nouvel id à ces éléments et enregistrer l'ancien pour retrouver les données.
            //De même si le fichier contient deux éléments de même id : l'éditeur range ses éléments par id et n'en
            //garderait qu'un, l'autre laissant une ligne vide.
            if(copie || componentHTML.containsKey(e.attr("id"))) {
                long newId = Identifiants.nouveau();
                e.attr(ANCIEN_ID,e.attr("id"));
                e.attr("id",JMathTextPane.getSpanId(newId));
                Element innerSpan = e.children().first();
                if(innerSpan==null) {System.out.println("element vide : "+e.outerHtml());}
                else {innerSpan.attr("id", newId+"");}
            } else {
                noterIdentifiant(e.attr("id"));
            }
            if(e.children().isEmpty() && e.text().replace('\u00a0', ' ').trim().isEmpty()) {dejaVides.add(e.attr("id"));}
            componentHTML.put(e.attr("id"),e.html());
            e.html("&nbsp;");//le noeud ne doit pas être vide sous peine d'être supprimé par le HTMLDocument
        }

        //HACK : on supprime les titres des paragraphes sinon ils sont dupliqués
        doc.select("p").removeAttr("id");

        //HACK : on enregistre les styles dans une map car sinon ils ne sont pas modifiables
        HashMap<String, String> stylesMap = new HashMap<>();
        for(Element e : doc.getAllElements()) {

            //Les objets MathEOS ont un traitement séparé qui est fait par ailleurs
            if(e.hasClass(CLASS_MATHEOS)) {continue;}
            //On enlève les éventuels fonds sur des textes venant d'ailleurs
            if(!JsoupTools.getStyle(e, "background-color").isEmpty()) {JsoupTools.setStyleAttribute(e, "background-color", null);}

            if(copie) {e.removeAttr("id");}//Pour ne pas dupliquer les ids
            String size = JsoupTools.getStyle(e, "size");
            String color = JsoupTools.getStyle(e, "color");
            String align = JsoupTools.getStyle(e, "text-align");
            String decorated = JsoupTools.getStyle(e, "text-decoration");
            String strikeColor = JsoupTools.getStyle(e, "text-decoration-color");

            //si aucun style posant problème, on laisse tomber
            String stylesToCorrect = "";
            if(!size.isEmpty()) {stylesToCorrect+="size:"+size+";";}
            if(!color.isEmpty()) {stylesToCorrect+="color:"+color+";";}
            if(!align.isEmpty()) {stylesToCorrect+="text-align:"+align+";";}
            if(!decorated.isEmpty()) {stylesToCorrect+="text-decoration:"+decorated+";";}
            if(!strikeColor.isEmpty()) {stylesToCorrect+="text-decoration-color:"+strikeColor+";";}
            if(stylesToCorrect.isEmpty()) {continue;}
            //sinon, on enregistre l'élément
            String eltID = e.attr("id");
            if(eltID.isEmpty()) {
                eltID="temp"+Identifiants.nouveau();
                e.attr("id",eltID);
            }
            stylesMap.put(eltID,stylesToCorrect);
            //on efface les styles
            JsoupTools.setStyleAttribute(e, "size", null);
            JsoupTools.setStyleAttribute(e, "color", null);
            JsoupTools.setStyleAttribute(e, "text-align", null);
            JsoupTools.setStyleAttribute(e, "text-decoration", null);
            JsoupTools.setStyleAttribute(e, "text-decoration-color", null);
        }

        //insert le html
        jtp.removeHead();//HACK permettant d'assurer que le body commence à la position 0

        if(copie) {copyHTMLContent(jtp, isFullDocument ? doc.html() : doc.body().html(), offset);}
        else {insertHTMLContent(jtp, isFullDocument ? doc.html() : doc.body().html(), offset);}

        //fait le lien entre le html, le htmlDoc, et les composants
        boolean accepteLabels = Editeur.class.isInstance(jtp);
        int charges = 0;
        for(Element e : elements) {
            String spanID = e.attr("id");//l'id de l'élément considéré
            String sourceId = spanID;//si l'id a été changé (copie, doublon), l'id de l'élément source
            if(e.hasAttr(ANCIEN_ID)) {sourceId = e.attr(ANCIEN_ID);e.removeAttr(ANCIEN_ID);}
            javax.swing.text.Element element = jtp.getHTMLdoc().getElement(spanID);

            if(element==null) {
                System.out.println("le chargement du component : "+spanID+" a échoué");
                ProblemesChargement.signaler(ProblemesChargement.Nature.PERDU, spanID, null);
                continue;
            }

            //L'élément n'a plus de contenu dans le fichier : rien à charger. On retire sa balise, la ligne reste.
            if(dejaVides.contains(spanID)) {
                jtp.getHTMLdoc().setCharacterAttributes(element.getStartOffset(), element.getEndOffset()-element.getStartOffset(), new SimpleAttributeSet(), true);
                ProblemesChargement.signaler(ProblemesChargement.Nature.VIDE, spanID, null);
                continue;
            }

            String html = componentHTML.get(spanID);
            boolean isImage = e.hasClass(JLabelImage.JLABEL_IMAGE), isTP = e.hasClass(JLabelTP.JLABEL_TP);
            boolean isText = e.hasClass(JLabelText.JLABEL_TEXTE), isNote = e.hasClass(JLabelNote.JLABEL_NOTE);
            boolean isHeader = e.hasClass(JHeader.JHEADER), isMath = e.hasClass(MathTools.MATH_COMPONENT);

            //On construit le composant AVANT de toucher au document. S'il est illisible, sa balise reste en place
            //et son contenu d'origine est mis en réserve : il sera réécrit tel quel à l'enregistrement.
            //On intercepte aussi les Error : une bibliothèque manquante ne doit pas arrêter le chargement de la page.
            Component composant = null;
            try {
                if(accepteLabels) {
                    //XXX Envisager de charger le tp en tant qu'image en cas de pb de chargement
                    if(isImage) {composant = JLabelImage.creerJLabelImageFromHTML(html, donnees.getImage(sourceId));}
                    else if(isTP) {composant = JLabelTP.creerJLabelTPFromHTML(html, donnees.getTP(sourceId));}
                    else if(isText) {composant = JLabelText.creerJLabelTextFromHTML(html);}
                    else if(isNote) {composant = JLabelNote.creerJLabelNoteFromHTML(html);}
                    else if(isHeader) {composant = JHeader.creerJHeaderFromHTML(html);}
                }
                if(composant==null && isMath) {composant = MathTools.creerJMathComponentFromHTML(html);}
                //Une formule lisible mais impossible à dessiner échouerait plus bas, une fois sa balise retirée du
                //document : elle serait alors perdue à l'enregistrement. On la fait donc dessiner ici, à blanc.
                if(composant instanceof JMathComponent) {MathTools.essayerMiseEnPage((JMathComponent) composant);}
            } catch(Exception | LinkageError | StackOverflowError ex) {
                BufferedImage image = null;
                Data tp = null;
                try {
                    if(isImage) {image = donnees.getImage(sourceId);}
                    if(isTP) {tp = donnees.getTP(sourceId);}
                } catch(RuntimeException ex2) {/* la réserve gardera au moins le html */}
                jtp.getComponentMap().put(spanID, new ComposantReserve(html, image, tp));
                ProblemesChargement.signaler(ProblemesChargement.Nature.CONSERVE, spanID, ex);
                continue;
            }

            //On simule un insert classique. Les anciennes balises sont supprimées
            int position = element.getStartOffset();
            jtp.getHTMLdoc().removeElement(element);
            jtp.setCaretPosition(position);

            //Etiquette dans une zone de texte qui n'en accepte pas, ou type inconnu : la balise est simplement retirée
            //XXX pas idéal comme façon de déterminer si le noeud est de type Label
            //TODO ajouter un label global pour les JLabel
            if(composant==null) {
                if(isImage || isTP || isText || isHeader) {e.remove();}
                continue;
            }

            try {
                if(composant instanceof JMathComponent) {
                    jtp.insererJMathComponent((JMathComponent) composant);
                } else {
                    Editeur editeur = (Editeur) jtp;
                    if(isImage) {editeur.insererImage((JLabelImage) composant);}
                    else if(isTP) {editeur.insererTP((JLabelTP) composant);}
                    else if(isText) {
                        if(copie) {((JLabelText) composant).setRemovable(true);}//HACK pour éviter de copier des éléments non suppressibles
                        editeur.insererLabel((JLabelText) composant);
                    }
                    else if(isNote) {editeur.insererNote((JLabelNote) composant);}
                    else if(isHeader) {editeur.insererHeader((JHeader) composant);}
                }
                charges++;
            } catch(RuntimeException | LinkageError ex) {
                ProblemesChargement.signaler(ProblemesChargement.Nature.PERDU, spanID, ex);
            }
        }
        //Ligne relue par les essais automatiques : tous les éléments de la page doivent être chargés
        if(!elements.isEmpty()) {System.out.println("elements charges : "+charges+" sur "+elements.size());}
        jtp.removeHead();//HACK permettant d'assurer que le body commence à la position 0

        //HACK suite : applique les styles manuellement
        HTMLDocument htmlDoc = jtp.getHTMLdoc();
        for(Entry<String, String> styleCorrectionEntry : stylesMap.entrySet()) {
            //prépare les styles à ajouter
            String id = styleCorrectionEntry.getKey();
            String styleCorrection = styleCorrectionEntry.getValue();//la chaine du type 'size:5;color:#000000;'
            javax.swing.text.Element elt = htmlDoc.getElement(id);
            if(elt==null) {
                Element e = doc.getElementById(id);
                //le JTextPane rajoute parfois des balises vides inutiles. On ne fait pas remonter ce problème.
//                if(!e.tagName().equals("font")) {
                    System.out.println("empty element : "+e.outerHtml());
//                }
                continue;
            }

            //Prépare l'attributeSet à appliquer
            Map<String, String> stylesElt = JsoupTools.getStyleMap(styleCorrection);
            MutableAttributeSet attributeSet = new SimpleAttributeSet();
            if(stylesElt.containsKey("size")) {StyleConstants.setFontSize(attributeSet, JsoupTools.convertFontSize2PT(stylesElt.get("size")));}
            if(stylesElt.containsKey("text-align")) {StyleConstants.setAlignment(attributeSet, (int)JsoupTools.CSSToJavaValue.get(stylesElt.get("text-align")));}
            if(stylesElt.containsKey("color")) {StyleConstants.setForeground(attributeSet, ColorManager.getColorFromHexa(stylesElt.get("color")));}
            if(stylesElt.containsKey("text-decoration")) {
                boolean isUnderlined = stylesElt.get("text-decoration").equals("underlined");
                boolean isStoken = stylesElt.get("text-decoration").equals("line-through");
                if(isUnderlined) {StyleConstants.setUnderline(attributeSet, true);}
                if(isStoken) {StyleConstants.setStrikeThrough(attributeSet, true);}
            }
            if(stylesElt.containsKey("text-decoration-color")) {attributeSet.addAttribute("text-decoration-color", stylesElt.get("text-decoration-color"));}

            //applique les styles
            if(elt.getName().equals("p")) {
                htmlDoc.setParagraphAttributes(elt.getStartOffset(), elt.getEndOffset()-elt.getStartOffset()-1, attributeSet, false);
            } else {
                htmlDoc.setCharacterAttributes(elt.getStartOffset(), elt.getEndOffset()-elt.getStartOffset(), attributeSet, false);
                for(int j = elt.getStartOffset(); j<elt.getEndOffset(); j++) {
                    Component c = StyleConstants.getComponent(jtp.getHTMLdoc().getCharacterElement(j).getAttributes());
                    if(c!=null) {
                        c.setForeground(StyleConstants.getForeground(attributeSet));
                        if(c instanceof ComposantTexte) {((ComposantTexte)c).setStroken(StyleConstants.isStrikeThrough(attributeSet));}
                    }
                }
            }
        }

        //spécifie les font-size des éléments du jtp
//        applyFontSizeCorrection(jtp.getHTMLdoc().getDefaultRootElement(), jtp.getHTMLdoc(), 12);//EditeurKit.TAILLES_PT[0]);

        //place le caret à la fin de l'insertion
        int tailleModifiee = jtp.getLength();
        jtp.setCaretPosition(offset+tailleModifiee-tailleInitiale);
    }

    private static void applyFontSizeCorrection(javax.swing.text.Element e, HTMLDocument doc, int size) {
        int definitiveSize = (e.getAttributes().getAttribute(StyleConstants.FontSize)!=null) ? (int)e.getAttributes().getAttribute(StyleConstants.FontSize) : size;

        if(e.isLeaf()) {
            MutableAttributeSet set = new SimpleAttributeSet();
            StyleConstants.setFontSize(set, definitiveSize);
            doc.setCharacterAttributes(e.getStartOffset(), e.getEndOffset()-e.getStartOffset(), set, false);
        } else {
            for(int i = 0; i<e.getElementCount(); i++) {
                applyFontSizeCorrection(e.getElement(i),doc,definitiveSize);
            }
        }
    }


    /** Permet de lire les données depuis un logiciel quelconque, ou depuis le web. Charge les images et les objets MathML **/
    public static void importHtmlMathML(JMathTextPane jtp, String html, int offset) {
        //lecture du html et capture des composants
        Document doc = Jsoup.parse(html);
        DataTexte donnees = new DataTexte("");

        //on supprime les balises matheos qui pourraient gêner si elles étaient présentes
        for(Element e : doc.select("span."+CLASS_MATHEOS)) { e.unwrap(); }

        //repère les images si le jtp est de type Editeur
        if(Editeur.class.isInstance(jtp)) {
            for(Element e : doc.select("img")) {
                JLabelImage image = JLabelImage.creerJLabelImageFromHTML(e.outerHtml());
                String spanID = JMathTextPane.getSpanId(image.getId());
                donnees.putImage(spanID, image.getImageInitiale());
//                e.attr("id", image.getId()+"");
                e.html("<span id='"+spanID+"' class='"+JLabelImage.JLABEL_IMAGE+" "+CLASS_MATHEOS+"'>"+image.getHTMLRepresentation(ComposantTexte.SVG_RENDERING.PNG, false)+"</span>");
                e.unwrap();
            }
        } else {
            for(Element e : doc.select("img")) {e.unwrap();}//on enlève les images
        }

        //repère le mathML
        for(Element elt : doc.select("math")) {
            Element e = elt;//Evite de modifier l'objet de boucle
            if(e.parent().hasClass(MathTools.MATH_COMPONENT)) {e = e.parent();}
            JMathComponent math = MathTools.creerJMathComponentFromHTML(e.outerHtml());
            String spanID = JMathTextPane.getSpanId(MathTools.getId(math));
//            e.attr("id", MathTools.getId(math)+"");
            e.html("<span id='"+spanID+"' class='"+MathTools.MATH_COMPONENT+" "+CLASS_MATHEOS+"'>"+MathTools.getHTMLRepresentation(math)+"</span>");
            e.unwrap();
        }

        //insert le html mis en forme
        donnees.setContenuHTML(isFullDocument(html) ? doc.html() : doc.body().html());

        //on traite à présent le problème comme un import matheos
        charger(jtp, donnees, offset);
    }

    /** Permet de lire les données depuis un logiciel quelconque, ou depuis le web. Charge les images et les objets MathML **/
    public static void importHtml(JMathTextPane jtp, String html, int offset) {
        //TODO envisager d'autre format pour les objets mathématiques et les convertir ici en MathML
        importHtmlMathML(jtp, html, offset);
    }

    /**
     * Permet de charger le contenu d'un élément DataTexte dans un JMathTextPane
     * @param jtp l'éditeur de texte cible
     * @param donnees les données à charger
     */
    public static void charger(JMathTextPane jtp, DataTexte donnees) {
        charger(jtp, donnees, 0);
    }

    /**
     * Permet d'insérer le contenu d'un élément DataTexte dans un JMathTextPane
     * @param jtp l'éditeur de texte cible
     * @param donnees les données à charger
     * @param offset la position où insérer le contenu
     */
    public static void charger(JMathTextPane jtp, DataTexte donnees, int offset) {
        Cursor previous = jtp.getCursor();
        if(previous==null && jtp.getHTMLEditorKit()!=null) {previous = jtp.getHTMLEditorKit().getDefaultCursor();}
        jtp.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        insererDonneesMathEOS(jtp, donnees, offset, false);
        jtp.setCursor(previous==null ? Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR) : previous);
        jtp.repaint();
    }

    /**
     * Permet de copier le contenu d'un élément DataTexte dans un JMathTextPane
     * @param jtp l'éditeur de texte cible
     * @param donnees les données à copier
     * @param offset la position où insérer le contenu
     */
    public static void copy(JMathTextPane jtp, DataTexte donnees, int offset) {
        insererDonneesMathEOS(jtp, donnees, offset, true);
    }

    /**
     * Insert le contenu html dans le htmlDoc à la position indiquée. Les Components insérés dans le document ne sont pas convertis.
     * @param htmlDoc le HTMLdocument où écrire
     */
    private static void insertHTMLContent(JMathTextPane jtp, String html, int offset) {
        HTMLEditorKit editorKit = new HTMLEditorKit();
        try {
            editorKit.read(new StringReader(html), jtp.getHTMLdoc(), offset);
        } catch (IOException | BadLocationException ex) {
            Logger.getLogger(EditeurIO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Renvoie le contenu du htmlDoc au format html. Les Components insérés dans le document ne sont pas convertis.
     * @param htmlDoc le HTMLdocument à lire
     * @return le html du document
     */
    public static String getHTMLContent(HTMLDocument htmlDoc) {
        return getHTMLContent(htmlDoc, 0, htmlDoc.getLength());
    }

    /**
     * Renvoie le contenu du htmlDoc entre les positions startOffset et startOffset+length au format html.
     * Les Components insérés dans le document ne sont pas convertis.
     * Les espaces consécutifs sont remplacés à ce moment là par des &nbsp; entre span.
     * @param htmlDoc le HTMLdocument à lire
     * @return le html du document
     */
    public static String getHTMLContent(HTMLDocument htmlDoc, int startOffset, int length) {
        StringWriter writer = new StringWriter();
        try {
            new HTMLPerfectWriter(writer, htmlDoc, startOffset, length).write();
//            new HTMLEditorKit().write(writer, htmlDoc, startOffset, length);
        } catch (IOException | BadLocationException ex) {
            Logger.getLogger(Editeur.class.getName()).log(Level.SEVERE, null, ex);
        }
        //retourne le document complet ou la partie copiée
        String html = writer.toString();
//        System.out.println(html);
        html = html.replaceAll("\t", "&#9;");
        Document doc = Jsoup.parse(html);
        return JsoupTools.corriger((startOffset==0 && htmlDoc.getLength()==length) ? doc.html() : doc.body().html());
    }

    public static void copyHTMLContent(JMathTextPane jtp, String html, int offset) {
        try {
            boolean start = offset>0 ? !jtp.getText(offset-1, 1).equals("\n") : false;
            Position p = jtp.getHTMLdoc().createPosition(offset);
            insertHTMLContent(jtp, html, offset);
            if(start) {jtp.getHTMLdoc().remove(offset, 1);}
            if(offset>0) {jtp.getHTMLdoc().remove(p.getOffset()-1, 1);}
        } catch (BadLocationException ex) {
            Logger.getLogger(EditeurIO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Transforme le contenu du HTMLDocument en données MathEOS
     * Transforme le contenu du JMathTextPane en données MathEOS
     * @param jtp le JMathTextPane à convertir
     * @return un objet DataTexte permettant de reconstituer le contenu du HTMLDocument
     */
    public static DataTexte getDonnees(String htmlBrut, Map<String, Component> componentMap) {
        return genererDonneesMathEOS(htmlBrut, componentMap, ComposantTexte.SVG_RENDERING.SVG, true);
    }

    /**
     * Transforme le contenu du HTMLDocument en données MathEOS
     * Transforme le contenu du JMathTextPane en données MathEOS
     * @param jtp le JMathTextPane à convertir
     * @return un objet DataTexte permettant de reconstituer le contenu du HTMLDocument
     */
    public static DataTexte getDonnees(JMathTextPane jtp) {
        return getDonnees(jtp, 0, jtp.getLength());
    }

    /**
     * Transforme le contenu du JMathTextPane en données MathEOS
     * @param jtp le JMathTextPane à convertir
     * @param startOffset le point de départ de la conversion
     * @param length la longueur de la chaîne à convertir
     * @return un objet DataTexte permettant de reconstituer le contenu du HTMLDocument
     */
    public static DataTexte getDonnees(JMathTextPane jtp, int startOffset, int length) {
        return getDonnees(jtp, startOffset, length, ComposantTexte.SVG_RENDERING.SVG, true);
    }

    public static DataTexte getDonnees(JMathTextPane jtp, int startOffset, int length, ComposantTexte.SVG_RENDERING svgRendering, boolean mathMLAllowed) {
        Cursor previous = jtp.getCursor();
        if(previous==null && jtp.getHTMLEditorKit()!=null) {previous = jtp.getHTMLEditorKit().getDefaultCursor();}
        jtp.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        String html = getHTMLContent(jtp.getHTMLdoc(), startOffset, length);
        DataTexte data = genererDonneesMathEOS(html, jtp.getComponentMap(), svgRendering, mathMLAllowed);
        jtp.setCursor(previous==null ? Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR) : previous);
        return data;
    }

    private static String HTML5toHTML3Attributs(String html) {
        Document doc = Jsoup.parse(html);
        Elements elements = doc.getAllElements();
        for(Element elt : elements) {
            if(elt.hasClass("font-correction")) {
                if(elt.tagName().equals("span")) {elt.tagName("font");}
                else {
                    Element font = Jsoup.parse("<font></font>").body().children().first();
                    font.attr("size", elt.attr("font-size"));
                    font.attr("color", elt.attr("color"));
                    elt.html(font.html(elt.html()).outerHtml());
                }
                elt.removeClass("font-correction");
            }
            JsoupTools.convertStylesToHTMLAttribute(elt);
        }
        return doc.html();
    }
    private static String HTML3toHTML5Attributs(String html) {
        Document doc = Jsoup.parse(html);
        Elements elements = doc.getAllElements();
        allElements:
        for(Element elt : elements) {
            Element toCorrect = elt;
            if(elt.tagName().equals("font")) {
                Element parent = elt.parent();
                if(elt.children().size()==1) {
                    toCorrect = elt.child(0);
                } else if(parent.tagName().equals("p") && parent.children().size()==1) {
                    toCorrect = parent;
                } else {elt.tagName("span");elt.addClass("font-correction");}//on transforme le font en span
                if(elt!=toCorrect) {
                    if(toCorrect.attr("size").isEmpty() && !elt.attr("size").isEmpty() && toCorrect!=parent) {toCorrect.attr("size",elt.attr("size"));}//le font-size sera corrigé plus tard
                    if(toCorrect.attr("color").isEmpty() && !elt.attr("color").isEmpty()) {toCorrect.attr("color",elt.attr("color"));}
                    elt.unwrap();
                }
            }
            JsoupTools.convertAttributesToCSS(toCorrect);
        }
        return JsoupTools.corriger(isFullDocument(html) ? doc.html() : doc.body().html());
    }

    private static List<Object> convertToWord(String html5, File fichierDeDestination) {
        List<Object> result = null;
        WordprocessingMLPackage docxOut;
        try {
            docxOut = WordprocessingMLPackage.createPackage();
            NumberingDefinitionsPart ndp = new NumberingDefinitionsPart();
            docxOut.getMainDocumentPart().addTargetPart(ndp);
            ndp.unmarshalDefaultNumbering();
            XHTMLImporterImpl XHTMLImporter = new XHTMLImporterImpl(docxOut);
            XHTMLImporter.setHyperlinkStyle("Hyperlink");
            org.jsoup.nodes.Document doc = Jsoup.parse(html5);
            doc.outputSettings().syntax(Document.OutputSettings.Syntax.xml);
//            result = XHTMLImporter.convert(doc.html().replace(Configuration.getURLDossierImagesTemp(), ""), Configuration.getURLDossierImagesTemp());
            result = XHTMLImporter.convert(doc.html().replace("100%", "67%"), null);
            docxOut.getMainDocumentPart().getContent().addAll( result );
            if(fichierDeDestination!=null) {docxOut.save(fichierDeDestination);}
        } catch (InvalidFormatException ex) {
            Logger.getLogger(EditeurIO.class.getName()).log(Level.SEVERE, null, ex);
            DialogueBloquant.error("error docx", fichierDeDestination);
        } catch (Docx4JException | JAXBException ex) {
            Logger.getLogger(EditeurIO.class.getName()).log(Level.SEVERE, null, ex);
            DialogueBloquant.error("error docx", fichierDeDestination);
        }
        return result;
    }

    /** enregistre le contenu du htmlDoc dans un fichier .docx
     * Les Composants sont convertis en images
     * @param htmlBrut le document à convertir
     * @param componentMap la map des composants par id contenus dans le document
     * @param fichierDeDestination le fichier .docx où enregistrer les données
     */
    public static void export2Docx(String htmlBrut, Map<String, Component> componentMap, File fichierDeDestination) {
        DataTexte data = genererDonneesMathEOS(htmlBrut, componentMap, ComposantTexte.SVG_RENDERING.PNG, false);
        String html5 = removeSpanTags(data.getContenuHTML());
        html5 = html5.replace("&nbsp;", " ");
        html5 = HTML3toHTML5Attributs(html5);
        convertToWord(html5, fichierDeDestination);
    }

    /** convertit la sélection au format html5 pour un éventuel copier/coller **/
    public static String export2html5(String htmlBrut, Map<String, Component> componentMap) {
        DataTexte data = genererDonneesMathEOS(htmlBrut, componentMap, ComposantTexte.SVG_RENDERING.EMBED_SVG, false);
        String html5 = removeSpanTags(data.getContenuHTML());
        //remplace les balises font par leur équivalent HTML 5
        return HTML3toHTML5Attributs(html5);
    }

    /** convertit la sélection au format html5 pour un éventuel copier/coller **/
    public static String export2html5(JMathTextPane jtp, int startOffset, int length) {
        DataTexte data = getDonnees(jtp, startOffset, length, ComposantTexte.SVG_RENDERING.EMBED_SVG, false);
        String html5 = removeSpanTags(data.getContenuHTML());
        //remplace les balises font par leur équivalent HTML 5
        return HTML3toHTML5Attributs(html5);
    }

    /** Remplace les attributs html3 contenus dans le DataTexte par des attributs html5 **/
    public static String toHTML5(String html) {
        return HTML3toHTML5Attributs(html);
    }

    /** convertit la sélection au format html + mathML pour un éventuel copier/coller **/
    public static String export2htmlMathML(String htmlBrut, Map<String, Component> componentMap) {
        DataTexte data = genererDonneesMathEOS(htmlBrut, componentMap, ComposantTexte.SVG_RENDERING.SVG, true);
        return removeSpanTags(data.getContenuHTML());
    }

    /** convertit la sélection au format html + mathML pour un éventuel copier/coller **/
    public static String export2htmlMathML(JMathTextPane jtp, int startOffset, int length) {
        DataTexte data = getDonnees(jtp, startOffset, length, ComposantTexte.SVG_RENDERING.SVG, true);
        return removeSpanTags(data.getContenuHTML());
    }

    private static String removeSpanTags(String html) {
        Document doc = Jsoup.parse(html);
        Elements elements = doc.select("span."+CLASS_MATHEOS);
        for(Element e : elements) {
            e.unwrap();
        }
        return isFullDocument(html) ? doc.html() : doc.body().html();
    }

    private EditeurIO() { throw new AssertionError("Instanciating utility class");}

}
