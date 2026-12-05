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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import javax.swing.text.StyleConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.SAXParserFactory;
import matheos.sauvegarde.DataTexte;
import matheos.texte.Editeur;
import matheos.texte.composants.ComposantReserve;
import matheos.texte.composants.JLabelText;
import matheos.utils.managers.Identifiants;
import matheos.utils.managers.ParseursXml;
import net.sourceforge.jeuclid.MathMLParserSupport;
import net.sourceforge.jeuclid.swing.JMathComponent;
import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/**
 * Chargement d'une page : formules lisibles avec les analyseurs XML de Java, pages longues, identifiants en double,
 * éléments abîmés. Chaque essai rejoue une panne réellement rencontrée :
 * <ul>
 * <li>un ancien Xerces des dépendances, choisi comme analyseur XML, ne se charge plus depuis Java 9 : la première
 * formule d'une page arrêtait le chargement, et tous les titres qui la suivaient étaient remplacés par une ligne
 * vide ;</li>
 * <li>la page ainsi tronquée, une fois enregistrée, ouvrait ensuite une fenêtre d'erreur par élément vide.</li>
 * </ul>
 */
public class ChargementPageTest {

    private static final String DEBUT = "<html><head></head><body>";
    private static final String FIN = "<p>&nbsp;</p></body></html>";

    private final List<int[]> bilans = new ArrayList<>();

    @Before
    public void installer() {
        ProblemesChargement.relever();
        ProblemesChargement.setAfficheur(new ProblemesChargement.Afficheur() {
            @Override
            public void afficher(int conserves, int vides, int perdus) {
                bilans.add(new int[] {conserves, vides, perdus});
            }
        });
    }

    @After
    public void retablir() {
        ProblemesChargement.setAfficheur(null);
        ProblemesChargement.relever();
    }

    // ------------------------------------------------------------------ analyseurs XML

    @Test
    public void lesAnalyseursXmlSontCeuxDeJava() {
        ParseursXml.installer();
        String documents = DocumentBuilderFactory.newInstance().getClass().getName();
        String sax = SAXParserFactory.newInstance().getClass().getName();
        assertTrue("analyseur DOM inattendu : " + documents, documents.startsWith("com.sun.org.apache.xerces.internal."));
        assertTrue("analyseur SAX inattendu : " + sax, sax.startsWith("com.sun.org.apache.xerces.internal."));
    }

    @Test
    public void uneFormuleMathMLEstLue() throws Exception {
        ParseursXml.installer();
        org.w3c.dom.Document formule = MathMLParserSupport.parseString("<math><msqrt><mrow><mn>9945</mn></mrow></msqrt></math>");
        assertEquals("math", formule.getDocumentElement().getNodeName());
    }

    @Test
    public void unReglageDeLaLigneDeCommandeEstRespecte() {
        // installer() ne fait rien au second appel : il ne peut pas écraser un choix fait ensuite par l'utilisateur.
        ParseursXml.installer();
        String cle = "javax.xml.parsers.SAXParserFactory";
        String avant = System.getProperty(cle);
        try {
            System.setProperty(cle, "exemple.Fabrique");
            ParseursXml.installer();
            assertEquals("exemple.Fabrique", System.getProperty(cle));
        } finally {
            if(avant == null) {System.clearProperty(cle);} else {System.setProperty(cle, avant);}
        }
    }

    // ------------------------------------------------------------------ identifiants

    @Test
    public void lesIdentifiantsSontTousDifferents() {
        Set<Long> vus = new HashSet<>();
        long precedent = 0;
        for(int i = 0; i < 20000; i++) {
            long id = Identifiants.nouveau();
            assertTrue("identifiant distribué deux fois : " + id, vus.add(id));
            assertTrue("les identifiants doivent croître", id > precedent);
            precedent = id;
        }
    }

    @Test
    public void unIdentifiantLuDansUnFichierNEstPasRedistribue() {
        long lu = Identifiants.nouveau() + 5000;
        Identifiants.connu(lu);
        assertTrue(Identifiants.nouveau() > lu);
    }

    @Test
    public void unIdentifiantAberrantNeDecalePasLesSuivants() {
        Identifiants.connu(Long.MAX_VALUE - 10);
        assertTrue(Identifiants.nouveau() < System.currentTimeMillis() + 3600L * 1000L * 48L);
    }

    @Test
    public void deuxTitresCreesCoupSurCoupOntDesIdentifiantsDifferents() {
        Set<Long> vus = new HashSet<>();
        for(int i = 0; i < 300; i++) {
            assertTrue(vus.add(new JLabelText("Titre " + i, 24, java.awt.Color.BLACK, true, true).getId()));
        }
    }

    // ------------------------------------------------------------------ pages

    @Test
    public void unePageLongueAfficheTousSesTitresEtSesFormules() throws Exception {
        final StringBuilder html = new StringBuilder(DEBUT);
        long id = 1790237198835L;
        int titres = 0, formules = 0;
        for(int i = 0; i < 150; i++) {
            id += 1234;
            html.append(i % 3 == 0 ? titre(id, id, "Titre " + i) : sousTitre(id, "Sous-titre " + i));
            titres++;
            html.append("<p>Texte du paragraphe ").append(i).append(".</p>");
            // La première formule arrive tôt : c'est elle qui arrêtait le chargement de tout ce qui suit.
            if(i % 10 == 1) {
                id += 1234;
                html.append(formule(id, "<msqrt><mrow><mn>" + (9945 + i) + "</mn></mrow></msqrt>"));
                formules++;
            }
        }
        html.append(FIN);
        final int nbTitres = titres, nbFormules = formules;
        surLeFilSwing(new Callable<Void>() {
            @Override
            public Void call() {
                Editeur editeur = charger(html.toString());
                assertEquals("titres et sous-titres affichés", nbTitres, compter(editeur, JLabelText.class));
                assertEquals("formules affichées", nbFormules, compter(editeur, JMathComponent.class));
                assertEquals("éléments placés dans la page", nbTitres + nbFormules, places(editeur));

                // Enregistrer puis rouvrir ne doit rien perdre, plusieurs fois de suite.
                DataTexte premier = editeur.getDonnees();
                Editeur relu = charger(premier.getContenuHTML());
                assertEquals(nbTitres, compter(relu, JLabelText.class));
                assertEquals(nbFormules, compter(relu, JMathComponent.class));
                DataTexte second = relu.getDonnees();
                assertEquals("le fichier ne change plus d'un enregistrement à l'autre", premier.getContenuHTML(), second.getContenuHTML());
                for(int i = 0; i < 150; i++) {
                    String texte = (i % 3 == 0 ? "Titre " : "Sous-titre ") + i + "<";
                    assertTrue("titre perdu à l'enregistrement : " + texte, second.getContenuHTML().contains(texte));
                }
                return null;
            }
        });
        assertTrue("aucune fenêtre d'erreur attendue", bilans.isEmpty());
    }

    @Test
    public void deuxElementsDeMemeIdentifiantSontTousLesDeuxAffiches() throws Exception {
        final StringBuilder html = new StringBuilder(DEBUT);
        for(int i = 0; i < 40; i++) {
            long id = 1790237198835L + (i / 4);   // quatre titres par identifiant
            html.append(titre(id, id, "Titre " + i)).append("<p>Texte ").append(i).append("</p>");
        }
        html.append(FIN);
        surLeFilSwing(new Callable<Void>() {
            @Override
            public Void call() {
                Editeur editeur = charger(html.toString());
                assertEquals(40, compter(editeur, JLabelText.class));
                assertEquals(40, places(editeur));
                String enregistre = editeur.getDonnees().getContenuHTML();
                for(int i = 0; i < 40; i++) {
                    assertTrue("titre perdu : " + i, enregistre.contains("Titre " + i + "<"));
                }
                // Une fois enregistrée, la page n'a plus de doublon.
                Editeur relu = charger(enregistre);
                Set<Long> ids = new HashSet<>();
                for(Component c : relu.getComponentMap().values()) {
                    assertTrue(ids.add(((JLabelText) c).getId()));
                }
                assertEquals(40, ids.size());
                return null;
            }
        });
        assertTrue(bilans.isEmpty());
    }

    @Test
    public void lesElementsDejaVidesNOuvrentQuUneSeuleFenetre() throws Exception {
        // État d'un fichier enregistré pendant la panne : les titres qui suivaient la formule n'ont plus de contenu.
        final StringBuilder html = new StringBuilder(DEBUT);
        long id = 1790237198835L;
        html.append(titre(1, 1, "Chapitre")).append(titre(id, id, "Premier titre"));
        for(int i = 0; i < 50; i++) {
            id += 977;
            html.append("<p> <span id=\"").append(id).append("s\" class=\"special-math-component labelText\">&nbsp;</span> </p>");
            html.append("<p>Texte ").append(i).append("</p>");
        }
        html.append(FIN);
        surLeFilSwing(new Callable<Void>() {
            @Override
            public Void call() {
                Editeur editeur = charger(html.toString());
                assertEquals("les titres intacts restent affichés", 2, compter(editeur, JLabelText.class));
                String enregistre = editeur.getDonnees().getContenuHTML();
                assertEquals("les balises vides ne sont pas réécrites", 2, occurrences(enregistre, "special-math-component"));
                assertTrue(enregistre.contains("Texte 49"));
                return null;
            }
        });
        surLeFilSwing(new Callable<Void>() {@Override public Void call() {return null;}});   // laisse passer le bilan
        assertEquals("une seule fenêtre pour toute la page", 1, bilans.size());
        assertEquals(0, bilans.get(0)[0]);
        assertEquals(50, bilans.get(0)[1]);
        assertEquals(0, bilans.get(0)[2]);
    }

    @Test
    public void unElementIllisibleEstGardeTelQuelEtNArretePasLeChargement() throws Exception {
        final String illisible = "<b>contenu que cette version ne sait pas lire</b>";
        final StringBuilder html = new StringBuilder(DEBUT);
        html.append(titre(1790237198835L, 1790237198835L, "Avant"));
        html.append("<p> <span id=\"1790237200000s\" class=\"special-math-component labelText\">").append(illisible).append("</span> </p>");
        for(int i = 0; i < 30; i++) {
            html.append(sousTitre(1790237300000L + i, "Après " + i));
        }
        html.append(FIN);
        surLeFilSwing(new Callable<Void>() {
            @Override
            public Void call() {
                Editeur editeur = charger(html.toString());
                assertEquals("les titres qui suivent l'élément illisible sont affichés", 31, compter(editeur, JLabelText.class));
                assertEquals(1, compter(editeur, ComposantReserve.class));
                String enregistre = editeur.getDonnees().getContenuHTML();
                assertTrue("l'élément illisible doit être réécrit tel quel : " + enregistre, enregistre.contains(illisible));
                // et il le reste d'un enregistrement à l'autre
                assertTrue(charger(enregistre).getDonnees().getContenuHTML().contains(illisible));
                return null;
            }
        });
        surLeFilSwing(new Callable<Void>() {@Override public Void call() {return null;}});
        assertEquals("un bilan par chargement", 1, bilans.size());
        assertEquals(2, bilans.get(0)[0]);   // la page a été chargée deux fois
        assertEquals(0, bilans.get(0)[1] + bilans.get(0)[2]);
    }

    @Test
    public void leBilanNeDemandePlusDEnvoyerLeFichierParCourriel() {
        String message = ProblemesChargement.message(3, 50, 1);
        assertFalse(message, message.contains("@"));
        assertTrue(message, message.contains("50"));
        assertTrue(message, message.startsWith("<html>"));
    }

    // ------------------------------------------------------------------ outils

    private static String titre(long idBalise, long idContenu, String texte) {
        return "<p align=\"center\"> <span class=\"special-math-component labelText\" id=\"" + idBalise + "s\"><span id=\"" + idContenu
                + "\" style=\"color:#000000;font-weight:bold;text-decoration:underline;font-size:24pt;\">" + texte + "</span></span> </p>";
    }

    private static String sousTitre(long id, String texte) {
        return "<p> <span class=\"special-math-component labelText\" id=\"" + id + "s\"><span id=\"" + id
                + "\" style=\"color:#000000;text-decoration:underline;font-size:18pt;\">" + texte + "</span></span> </p>";
    }

    private static String formule(long id, String mathml) {
        return "<p> Calcul : <span id=\"" + id + "s\" class=\"special-math-component jMathComponent\"><span class=\"jMathComponent\" id=\"" + id
                + "\" y-align=\"1.0\" style=\"color:#000000;font-size:14.0;\"><math>" + mathml + "</math></span></span> </p>";
    }

    private static Editeur charger(String html) {
        Editeur editeur = new Editeur();
        editeur.setSize(800, 600);
        editeur.charger(new DataTexte(html));
        return editeur;
    }

    /** Éléments d'un type donné connus de l'éditeur. */
    private static int compter(Editeur editeur, Class<?> type) {
        int n = 0;
        for(Component c : editeur.getComponentMap().values()) {
            if(type.isInstance(c)) {n++;}
        }
        return n;
    }

    /** Éléments réellement placés dans le texte de la page. */
    private static int places(Editeur editeur) {
        int n = 0;
        for(int i = 0; i < editeur.getLength(); i++) {
            if(StyleConstants.getComponent(editeur.getHTMLdoc().getCharacterElement(i).getAttributes()) != null) {n++;}
        }
        return n;
    }

    private static int occurrences(String texte, String motif) {
        int n = 0;
        for(int i = texte.indexOf(motif); i >= 0; i = texte.indexOf(motif, i + motif.length())) {n++;}
        return n;
    }

    /** L'éditeur est un composant Swing : il se manipule sur le fil d'exécution de Swing. Sans écran, l'essai est sauté. */
    private static void surLeFilSwing(final Callable<Void> action) throws Exception {
        Assume.assumeFalse("essai sauté : pas d'écran", GraphicsEnvironment.isHeadless());
        final AtomicReference<Throwable> echec = new AtomicReference<>();
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                try {
                    action.call();
                } catch(Throwable t) {
                    echec.set(t);
                }
            }
        });
        Throwable t = echec.get();
        if(t instanceof Error) {throw (Error) t;}
        if(t instanceof Exception) {throw (Exception) t;}
    }
}
