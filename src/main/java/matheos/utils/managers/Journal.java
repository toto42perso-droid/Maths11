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

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;

/**
 * Journal de la séance. Maths11 est lancé sans fenêtre de terminal : ce que le programme écrivait sur la
 * console (messages de démarrage, avertissements, erreurs) est aussi enregistré dans un fichier texte,
 * {@code Maths11/maths11.log} dans le dossier de l'utilisateur. Le journal de la séance précédente est gardé
 * sous le nom {@code maths11-precedent.log}.
 * <p>L'emplacement se change avec la propriété {@code maths11.journal} ou la variable d'environnement
 * {@code MATHS11_JOURNAL} ; la valeur {@code non} désactive le journal.</p>
 */
public final class Journal {

    /** Propriété système : chemin du fichier journal, ou {@code non} pour ne pas en écrire. */
    public static final String PROPRIETE = "maths11.journal";
    /** Variable d'environnement de même effet, pour le lanceur Maths11.exe qui ne reçoit pas d'options Java. */
    public static final String VARIABLE = "MATHS11_JOURNAL";
    /** Au-delà de cette taille, le journal n'est plus alimenté (une erreur répétée ne doit pas remplir le disque). */
    static final long TAILLE_MAXIMALE = 5L * 1024 * 1024;

    private static final Charset UTF8 = Charset.forName("UTF-8");

    private static File fichier;
    private static PrintStream sortieInitiale;
    private static PrintStream erreurInitiale;
    private static Fichier ecriture;

    private Journal() { }

    /** Fichier journal de cette séance, ou null s'il n'y en a pas. */
    public static synchronized File fichier() {return fichier;}

    /** Emplacement demandé pour le journal, ou null s'il est désactivé. */
    static File emplacement() {
        String demande = System.getProperty(PROPRIETE);
        if(demande == null || demande.trim().isEmpty()) {
            try {
                demande = System.getenv(VARIABLE);
            } catch(SecurityException ex) {
                demande = null;
            }
        }
        if(demande != null && !demande.trim().isEmpty()) {
            String valeur = demande.trim();
            String v = valeur.toLowerCase(java.util.Locale.ROOT);
            if(v.equals("non") || v.equals("no") || v.equals("false") || v.equals("0")) {return null;}
            return new File(valeur);
        }
        return new File(new File(System.getProperty("user.home", "."), "Maths11"), "maths11.log");
    }

    /**
     * Installe le journal : à appeler en tout premier, avant le moindre message. Ne lève jamais d'exception :
     * si le fichier ne peut pas être écrit, Maths11 démarre sans journal.
     * @return le fichier journal, ou null
     */
    public static synchronized File installer() {
        if(fichier != null) {return fichier;}
        try {
            File cible = emplacement();
            if(cible == null) {return null;}
            cible = cible.getAbsoluteFile();
            File dossier = cible.getParentFile();
            if(dossier != null && !dossier.isDirectory() && !dossier.mkdirs()) {return null;}
            boolean ajouter = false;
            if(cible.isFile() && cible.length() > 0) {
                // Garder le journal de la séance précédente : c'est lui qu'on lit après un arrêt inattendu.
                File precedent = precedent(cible);
                if(precedent.isFile() && !precedent.delete()) {ajouter = true;}
                // Le renommage échoue si un autre Maths11 écrit déjà dans ce journal : les deux le partagent alors.
                if(!ajouter && !cible.renameTo(precedent)) {ajouter = true;}
            }
            ecriture = new Fichier(new FileOutputStream(cible, ajouter), ajouter ? cible.length() : 0);
            sortieInitiale = System.out;
            erreurInitiale = System.err;
            System.setOut(new PrintStream(new Partage(sortieInitiale, ecriture), true, "UTF-8"));
            System.setErr(new PrintStream(new Partage(erreurInitiale, ecriture), true, "UTF-8"));
            fichier = cible;
            System.out.println("Maths11 - journal du " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())
                    + " - Java " + System.getProperty("java.version") + " - " + System.getProperty("os.name"));
        } catch(IOException | RuntimeException ex) {
            // Dossier protégé, disque plein... : pas de journal pour cette séance.
            fichier = null;
        }
        return fichier;
    }

    /** Nom sous lequel le journal de la séance précédente est gardé. */
    static File precedent(File journal) {
        String nom = journal.getName();
        int point = nom.lastIndexOf('.');
        String nouveau = point > 0 ? nom.substring(0, point) + "-precedent" + nom.substring(point) : nom + "-precedent";
        return new File(journal.getParentFile(), nouveau);
    }

    /** Rend la console à son état d'origine et ferme le fichier (essais automatiques). */
    static synchronized void desinstaller() {
        if(fichier == null) {return;}
        System.out.flush();
        System.err.flush();
        System.setOut(sortieInitiale);
        System.setErr(erreurInitiale);
        try {
            ecriture.close();
        } catch(IOException ex) {
            // rien à faire de plus
        }
        fichier = null;
        ecriture = null;
    }

    /** Texte affiché quand Maths11 ne peut pas démarrer. */
    static String messageEchec(Throwable erreur, File journal) {
        Throwable cause = erreur;
        while(cause.getCause() != null && cause.getCause() != cause) {cause = cause.getCause();}
        String detail = cause.getClass().getSimpleName() + (cause.getMessage() == null ? "" : " : " + cause.getMessage());
        if(detail.length() > 300) {detail = detail.substring(0, 300) + "...";}
        StringBuilder message = new StringBuilder("Maths11 n'a pas pu démarrer.\n\n").append(detail).append("\n\n");
        message.append("Vérifiez que le dossier de Maths11 est complet (Maths11.jar, Langues, Themes, images, runtime),\n");
        message.append("extrait en entier de l'archive téléchargée.\n\n");
        if(journal != null) {
            message.append("Le détail de l'erreur est enregistré dans :\n").append(journal.getAbsolutePath()).append("\n\n");
        }
        message.append("Maths11 could not start.");
        if(journal != null) {message.append(" The details are in the file above.");}
        return message.toString();
    }

    /**
     * Signale une erreur qui empêche le démarrage : elle est écrite dans le journal, puis montrée dans une
     * fenêtre (sans terminal, rien d'autre ne l'afficherait), et Maths11 s'arrête avec le code 1.
     */
    public static void echecDemarrage(Throwable erreur) {
        StringWriter pile = new StringWriter();
        erreur.printStackTrace(new PrintWriter(pile, true));
        System.err.println("Maths11 n'a pas pu demarrer :");
        System.err.println(pile);
        System.err.flush();
        try {
            if(!GraphicsEnvironment.isHeadless()) {
                JOptionPane.showMessageDialog(null, messageEchec(erreur, fichier()), "Maths11", JOptionPane.ERROR_MESSAGE);
            }
        } catch(Throwable ex) {
            // même la fenêtre d'erreur est impossible : le journal reste la seule trace
        }
        System.exit(1);
    }

    /** Fichier journal : écriture immédiate, arrêtée à la taille maximale. */
    private static final class Fichier extends OutputStream {
        private final OutputStream flux;
        private long taille;
        private boolean plein;

        Fichier(OutputStream flux, long taille) {
            this.flux = flux;
            this.taille = taille;
        }

        @Override
        public synchronized void write(int b) throws IOException {
            write(new byte[] {(byte) b}, 0, 1);
        }

        @Override
        public synchronized void write(byte[] b, int off, int len) throws IOException {
            if(plein) {return;}
            if(taille + len > TAILLE_MAXIMALE) {
                plein = true;
                flux.write("\n[journal interrompu : taille maximale atteinte]\n".getBytes(UTF8));
                flux.flush();
                return;
            }
            flux.write(b, off, len);
            taille += len;
        }

        @Override
        public synchronized void flush() throws IOException {flux.flush();}

        @Override
        public synchronized void close() throws IOException {flux.close();}
    }

    /**
     * Écrit à la fois sur la console d'origine et dans le fichier. Le texte arrive en UTF-8 : il est redonné
     * à la console sous forme de texte, pour qu'elle garde son propre codage ; une erreur d'écriture d'un
     * côté n'empêche jamais l'autre.
     */
    private static final class Partage extends OutputStream {
        private final PrintStream console;
        private final OutputStream journal;

        Partage(PrintStream console, OutputStream journal) {
            this.console = console;
            this.journal = journal;
        }

        @Override
        public void write(int b) {
            write(new byte[] {(byte) b}, 0, 1);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            try {
                journal.write(b, off, len);
            } catch(IOException ex) {
                // le journal n'est plus accessible : la console continue
            }
            if(console != null) {console.print(new String(b, off, len, UTF8));}
        }

        @Override
        public void flush() {
            try {
                journal.flush();
            } catch(IOException ex) {
                // idem
            }
            if(console != null) {console.flush();}
        }
    }
}
