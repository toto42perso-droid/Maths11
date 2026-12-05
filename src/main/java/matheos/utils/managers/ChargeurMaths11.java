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

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

/**
 * Chargeur de classes de Maths11 pour Java 9 et suivants.
 * <p>Les formules sont dessinées par JEuclid et Batik, écrits pour Java 8. Ils ont besoin de classes comme
 * {@code org.w3c.dom.events.CustomEvent}, livrées dans Maths11.jar. Depuis Java 9, le paquet
 * {@code org.w3c.dom.events} appartient au module {@code java.xml} de Java, et le chargeur de classes ordinaire
 * refuse d'y lire quoi que ce soit ailleurs que dans ce module : la classe, pourtant présente dans le jar, est
 * déclarée introuvable ({@code NoClassDefFoundError}) et aucune formule ne peut être affichée.</p>
 * <p>Ce chargeur-ci n'a pas cette règle : il demande d'abord la classe à Java, puis, si Java ne l'a pas, la lit
 * dans Maths11.jar. Au démarrage, Maths11 se relance donc lui-même, dans le même processus, à travers ce chargeur.
 * Sous Java 8, où le problème n'existe pas, rien n'est changé.</p>
 * <p>Désactivable par {@code -Dmaths11.chargeur=non}.</p>
 */
public final class ChargeurMaths11 extends URLClassLoader {

    static {
        ClassLoader.registerAsParallelCapable();
    }

    /** Classe absente de Java mais dont le paquet lui appartient : sert à savoir si le relancement est utile. */
    private static final String CLASSE_TEMOIN = "org.w3c.dom.events.CustomEvent";

    private ChargeurMaths11(URL[] sources, ClassLoader parent) {
        super(sources, parent);
    }

    /**
     * Relance le programme à travers ce chargeur si c'est utile.
     * @param principale la classe dont la méthode {@code main} est en cours d'exécution
     * @param args les arguments reçus
     * @return true si le programme a été relancé : l'appelant n'a alors plus rien à faire ; false s'il doit
     * continuer normalement (Java 8, relancement déjà fait, désactivé ou impossible)
     */
    public static boolean relancer(Class<?> principale, String[] args) {
        Method main;
        ClassLoader chargeur;
        try {
            if(!utile(principale)) {return false;}
            chargeur = creer();
            if(chargeur == null) {return false;}
            main = chargeur.loadClass(principale.getName()).getMethod("main", String[].class);
        } catch(Exception | LinkageError ex) {
            // Maths11 démarre quand même : seules les formules seront indisponibles, et le journal dira pourquoi.
            System.err.println("chargeur de classes de Maths11 indisponible : " + ex);
            return false;
        }
        Thread.currentThread().setContextClassLoader(chargeur);
        try {
            main.invoke(null, (Object) args);
        } catch(InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if(cause instanceof RuntimeException) {throw (RuntimeException) cause;}
            if(cause instanceof Error) {throw (Error) cause;}
            throw new IllegalStateException(cause);
        } catch(IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
        return true;
    }

    /** @return true si le programme tourne déjà à travers ce chargeur */
    public static boolean actif(Class<?> classe) {
        ClassLoader actuel = classe.getClassLoader();
        // Comparaison par nom : après le relancement, cette classe-ci existe en deux exemplaires.
        return actuel != null && actuel.getClass().getName().equals(ChargeurMaths11.class.getName());
    }

    private static boolean utile(Class<?> principale) {
        if("non".equalsIgnoreCase(System.getProperty("maths11.chargeur", ""))) {return false;}
        if(actif(principale)) {return false;}
        ClassLoader actuel = principale.getClassLoader();
        if(actuel == null) {return false;}
        // La classe témoin n'est pas livrée avec le programme : le relancement n'apporterait rien.
        if(actuel.getResource(CLASSE_TEMOIN.replace('.', '/') + ".class") == null) {return false;}
        try {
            Class.forName(CLASSE_TEMOIN, false, actuel);
            return false;   // Java 8 : le chargeur ordinaire la trouve
        } catch(ClassNotFoundException | LinkageError ex) {
            return true;
        }
    }

    /** Construit le chargeur sur les mêmes fichiers que le chargeur ordinaire, ou rend null si c'est impossible. */
    private static ClassLoader creer() throws Exception {
        ClassLoader java;
        try {
            // Chargeur des classes de Java lui-même (méthode apparue avec Java 9, d'où l'appel indirect).
            java = (ClassLoader) ClassLoader.class.getMethod("getPlatformClassLoader").invoke(null);
        } catch(NoSuchMethodException ex) {
            return null;
        }
        List<URL> sources = new ArrayList<>();
        for(String element : System.getProperty("java.class.path", "").split(File.pathSeparator)) {
            if(!element.isEmpty()) {sources.add(new File(element).toURI().toURL());}
        }
        if(sources.isEmpty()) {return null;}
        return new ChargeurMaths11(sources.toArray(new URL[0]), java);
    }
}
