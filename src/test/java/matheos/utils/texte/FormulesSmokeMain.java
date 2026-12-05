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

import java.awt.Component;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.ZipFile;
import javax.swing.SwingUtilities;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.SAXParserFactory;
import matheos.sauvegarde.DataTexte;
import matheos.texte.Editeur;
import matheos.texte.composants.JLabelText;
import matheos.utils.managers.ChargeurMaths11;
import matheos.utils.managers.ParseursXml;
import net.sourceforge.jeuclid.MathMLParserSupport;
import net.sourceforge.jeuclid.context.LayoutContextImpl;
import net.sourceforge.jeuclid.converter.Converter;
import net.sourceforge.jeuclid.swing.JMathComponent;

/**
 * Essai des formules avec le vrai Maths11.jar et le Java livré aux utilisateurs (Java 17), lancé par
 * l'intégration continue. Les essais JUnit tournent sous Java 8, où ces pannes n'existent pas.
 * <p>Il démarre comme Maths11 (relance par ChargeurMaths11, analyseurs XML de Java), puis : lit une formule, la
 * dessine, charge une page qui mêle titres et formule, et l'exporte en .docx. Code de sortie 0 si tout a réussi.</p>
 */
public final class FormulesSmokeMain {

    private FormulesSmokeMain() { }

    public static void main(String[] args) throws Exception {
        if(ChargeurMaths11.relancer(FormulesSmokeMain.class, args)) {return;}
        int code = 1;
        try {
            essayer();
            code = 0;
        } catch(Throwable ex) {
            System.out.println("formulas smoke FAILED: " + ex);
            ex.printStackTrace(System.out);
        }
        System.exit(code);
    }

    private static void essayer() throws Exception {
        ParseursXml.installer();
        String dom = DocumentBuilderFactory.newInstance().getClass().getName();
        String sax = SAXParserFactory.newInstance().getClass().getName();
        String version = System.getProperty("java.version");
        boolean java8 = version.startsWith("1.");
        boolean relance = ChargeurMaths11.actif(FormulesSmokeMain.class);
        verifier(java8 || relance, "Maths11 n'a pas ete relance a travers son chargeur de classes");
        verifier(dom.startsWith("com.sun.org.apache.xerces.internal."), "analyseur DOM inattendu : " + dom);
        verifier(sax.startsWith("com.sun.org.apache.xerces.internal."), "analyseur SAX inattendu : " + sax);

        // 1. une formule est lue puis dessinée
        final String mathml = "<math><mrow><msqrt><mrow><mn>9945</mn></mrow></msqrt><mo>+</mo><mfrac><mn>3</mn><mn>4</mn></mfrac></mrow></math>";
        BufferedImage dessin = Converter.getInstance().render(MathMLParserSupport.parseString(mathml), LayoutContextImpl.getDefaultLayoutContext());
        verifier(dessin != null && dessin.getWidth() > 20 && dessin.getHeight() > 8, "formule non dessinee");
        int encre = 0;
        for(int x = 0; x < dessin.getWidth(); x++) {
            for(int y = 0; y < dessin.getHeight(); y++) {
                if((dessin.getRGB(x, y) >>> 24) > 128) {encre++;}
            }
        }
        verifier(encre > 50, "formule dessinee sans encre : " + encre + " pixels");

        // 2. une page avec des titres après une formule : tout doit être chargé
        final int[] bilan = new int[3];
        ProblemesChargement.setAfficheur(new ProblemesChargement.Afficheur() {
            @Override
            public void afficher(int conserves, int vides, int perdus) {
                bilan[0] += conserves; bilan[1] += vides; bilan[2] += perdus;
            }
        });
        final StringBuilder page = new StringBuilder("<html><head></head><body>");
        page.append(titre(1790237198835L, "Avant la formule"));
        page.append("<p> Calcul : <span id=\"1790237200000s\" class=\"special-math-component jMathComponent\"><span class=\"jMathComponent\" id=\"1790237200000\""
                + " y-align=\"1.0\" style=\"color:#000000;font-size:14.0;\">").append(mathml).append("</span></span> </p>");
        for(int i = 0; i < 20; i++) {
            page.append(titre(1790237300000L + i * 977, "Titre " + i)).append("<p>Texte ").append(i).append("</p>");
        }
        page.append("<p>&nbsp;</p></body></html>");
        final File docx = File.createTempFile("maths11-formules", ".docx");
        final AtomicReference<Throwable> echec = new AtomicReference<>();
        final int[] comptes = new int[2];
        final AtomicReference<String> html = new AtomicReference<>();
        final Map<String, Component> elements = new HashMap<>();
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                try {
                    Editeur editeur = new Editeur();
                    editeur.setSize(800, 600);
                    editeur.charger(new DataTexte(page.toString()));
                    for(Component c : editeur.getComponentMap().values()) {
                        if(c instanceof JLabelText) {comptes[0]++;}
                        if(c instanceof JMathComponent) {comptes[1]++;}
                    }
                    html.set(EditeurIO.getHTMLContent(editeur.getHTMLdoc()));
                    elements.putAll(editeur.getComponentMap());
                } catch(Throwable ex) {
                    echec.set(ex);
                }
            }
        });
        SwingUtilities.invokeAndWait(new Runnable() {@Override public void run() { }});   // laisse passer le bilan
        if(echec.get() != null) {throw new IllegalStateException("chargement de la page", echec.get());}
        verifier(comptes[0] == 21, "titres charges : " + comptes[0] + " sur 21");
        verifier(comptes[1] == 1, "formules chargees : " + comptes[1] + " sur 1");
        verifier(bilan[0] + bilan[1] + bilan[2] == 0, "elements non charges : " + bilan[0] + "/" + bilan[1] + "/" + bilan[2]);

        // 3. export .docx de cette page (la formule y devient une image)
        docx.delete();
        EditeurIO.export2Docx(html.get(), elements, docx);
        verifier(docx.isFile() && docx.length() > 2000, "fichier .docx absent ou vide");
        try (ZipFile zip = new ZipFile(docx)) {
            verifier(zip.getEntry("word/document.xml") != null, "le .docx ne contient pas word/document.xml");
        }
        long taille = docx.length();
        docx.delete();

        System.out.println("formulas smoke ok: java=" + version + " loader=" + FormulesSmokeMain.class.getClassLoader().getClass().getSimpleName()
                + " dom=" + dom.substring(dom.lastIndexOf('.') + 1) + " formula=" + dessin.getWidth() + "x" + dessin.getHeight()
                + " page=" + comptes[0] + " headings+" + comptes[1] + " formula docx=" + taille + " bytes");
    }

    private static String titre(long id, String texte) {
        return "<p> <span class=\"special-math-component labelText\" id=\"" + id + "s\"><span id=\"" + id
                + "\" style=\"color:#000000;font-weight:bold;text-decoration:underline;font-size:24pt;\">" + texte + "</span></span> </p>";
    }

    private static void verifier(boolean condition, String message) {
        if(!condition) {throw new IllegalStateException(message);}
    }
}
