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

import java.lang.reflect.Method;

/**
 * Impose les analyseurs XML fournis avec Java.
 * <p>Le fichier Maths11.jar contient, par ses dépendances, un ancien Xerces (2003) qui se déclare comme
 * analyseur XML par défaut. Depuis Java 9, cet analyseur ne peut plus être chargé : il lui manque
 * l'interface {@code org.w3c.dom.ls.DocumentLS}, que Java refuse de lire ailleurs que dans son propre module
 * {@code java.xml}. Toute lecture XML qui passait par lui échouait donc avec {@code NoClassDefFoundError} :
 * formules (MathML), figures enregistrées en SVG... et la page ouverte restait à moitié chargée.</p>
 * <p>Les propriétés système de JAXP sont prioritaires sur les déclarations trouvées dans les jars : on y inscrit
 * les analyseurs de Java lui-même. Un réglage déjà donné sur la ligne de commande est respecté.</p>
 */
public final class ParseursXml {

    /** Fabrique : nom de sa classe (API javax.xml), puis nom de l'implémentation interne de Java 8. */
    private static final String[][] FABRIQUES = {
        {"javax.xml.parsers.DocumentBuilderFactory", "com.sun.org.apache.xerces.internal.jaxp.DocumentBuilderFactoryImpl"},
        {"javax.xml.parsers.SAXParserFactory", "com.sun.org.apache.xerces.internal.jaxp.SAXParserFactoryImpl"},
    };

    private static boolean installes = false;

    private ParseursXml() { }

    /** À appeler avant toute lecture XML. Sans effet au second appel ; ne lève jamais d'exception. */
    public static synchronized void installer() {
        if(installes) {return;}
        installes = true;
        for(String[] fabrique : FABRIQUES) {
            try {
                if(System.getProperty(fabrique[0]) != null) {continue;}
                String implementation = implementationDeJava(fabrique[0], fabrique[1]);
                if(implementation != null) {System.setProperty(fabrique[0], implementation);}
            } catch(RuntimeException | LinkageError ex) {
                System.err.println("analyseur XML de Java indisponible pour " + fabrique[0] + " : " + ex);
            }
        }
    }

    /**
     * Nom de l'implémentation livrée avec Java pour cette fabrique, ou null si elle est introuvable.
     * @param fabrique nom de la classe abstraite de JAXP
     * @param interne nom de l'implémentation interne, utilisé quand Java ne sait pas la désigner lui-même (Java 8)
     */
    static String implementationDeJava(String fabrique, String interne) {
        try {
            // Java 9 et suivants : newDefaultInstance() rend l'implémentation du système, sans regarder les jars.
            Method parDefaut = Class.forName(fabrique).getMethod("newDefaultInstance");
            return parDefaut.invoke(null).getClass().getName();
        } catch(ReflectiveOperationException | RuntimeException ex) {
            // Java 8 : la méthode n'existe pas.
        }
        try {
            Class.forName(interne, false, ClassLoader.getSystemClassLoader());
            return interne;
        } catch(ClassNotFoundException | LinkageError ex) {
            return null;
        }
    }
}
