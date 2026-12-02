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
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Writer;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import javax.swing.SwingUtilities;

/**
 * Mode diagnostic, inactif par défaut. Il se demande au lancement par la propriété
 * {@code -Dmaths11.diagnostic=true} ou la variable d'environnement {@code MATHS11_DIAGNOSTIC=1}.
 * <p>
 * À intervalle régulier, une ligne est ajoutée à un fichier CSV : mémoire Java, nombre de fils d'exécution,
 * temps processeur consommé, activité du ramasse-miettes, délai de réponse de l'interface et nombre d'erreurs
 * non rattrapées. Les erreurs elles-mêmes sont copiées dans un fichier voisin. Un résumé est écrit à la fermeture.
 */
public final class Diagnostic {

    public static final String PROPRIETE = "maths11.diagnostic";
    public static final String VARIABLE = "MATHS11_DIAGNOSTIC";
    /** Période entre deux mesures, en secondes (10 par défaut). */
    public static final String PROPRIETE_PERIODE = "maths11.diagnostic.periode";
    /** Dossier des fichiers de mesure (par défaut : dossier « Maths11/diagnostic » de l'utilisateur). */
    public static final String PROPRIETE_DOSSIER = "maths11.diagnostic.dossier";

    static final String EN_TETE = "horodatage,duree_s,tas_utilise_mo,tas_reserve_mo,hors_tas_mo,fils,coeurs,"
            + "cpu_pct_un_coeur,gc_nombre,gc_ms,interface_delai_ms,interface_attente_ms,erreurs";

    /** Une mesure instantanée du processus Java. */
    static final class Mesure {
        long dureeS;
        double tasUtiliseMo, tasReserveMo, horsTasMo;
        int fils, coeurs;
        /** Part d'un cœur consommée depuis la mesure précédente, en pourcentage ; -1 si inconnue. */
        double cpuPct;
        long gcNombre, gcMs;
        /** Délai de réponse de l'interface au dernier sondage, en millisecondes ; -1 si aucun sondage n'a abouti. */
        long interfaceDelaiMs;
        /** Âge du sondage resté sans réponse, en millisecondes ; 0 si l'interface a répondu. */
        long interfaceAttenteMs;
        int erreurs;
    }

    private final File dossier;
    private final String prefixe;
    private final long debutNs = System.nanoTime();
    private final AtomicInteger erreurs = new AtomicInteger();
    private final AtomicLong dernierDelaiNs = new AtomicLong(-1);
    private final AtomicLong sondageEnCoursNs = new AtomicLong(0);
    private long cpuPrecedentNs = -1;
    private long instantPrecedentNs = -1;
    private Timer minuteur;

    // Cumuls pour le résumé final
    private int nbMesures;
    private double tasMaxMo, cpuSomme;
    private int cpuNombre;
    private long delaiMaxMs, attenteMaxMs;

    Diagnostic(File dossier) {
        this.dossier = dossier;
        this.prefixe = "maths11-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(new Date());
    }

    /** Vrai si le mode diagnostic est demandé pour ce lancement. */
    public static boolean demande() {
        String propriete = System.getProperty(PROPRIETE);
        if(propriete != null) {return estOui(propriete);}
        String variable = null;
        try {
            variable = System.getenv(VARIABLE);
        } catch(SecurityException ex) {
            // pas d'accès à l'environnement : mode inactif
        }
        return variable != null && estOui(variable);
    }

    static boolean estOui(String valeur) {
        String v = valeur.trim().toLowerCase(Locale.ROOT);
        return v.equals("true") || v.equals("1") || v.equals("oui") || v.equals("yes");
    }

    /** Démarre les mesures si elles sont demandées. Ne lève jamais d'exception : un échec est seulement signalé sur la console. */
    public static void demarrerSiDemande() {
        if(!demande()) {return;}
        try {
            String chemin = System.getProperty(PROPRIETE_DOSSIER);
            File dossier = chemin != null && !chemin.trim().isEmpty() ? new File(chemin.trim())
                    : new File(new File(System.getProperty("user.home"), "Maths11"), "diagnostic");
            int periode = 10;
            try {
                periode = Math.max(1, Integer.parseInt(System.getProperty(PROPRIETE_PERIODE, "10").trim()));
            } catch(NumberFormatException ex) {
                // période illisible : valeur par défaut
            }
            Diagnostic diagnostic = new Diagnostic(dossier);
            diagnostic.demarrer(periode);
            System.out.println("Diagnostic Maths11 : mesures toutes les " + periode + " s dans " + diagnostic.fichierMesures());
        } catch(RuntimeException | IOException ex) {
            System.out.println("Diagnostic Maths11 indisponible : " + ex);
        }
    }

    File fichierMesures() {return new File(dossier, prefixe + "-mesures.csv");}
    File fichierErreurs() {return new File(dossier, prefixe + "-erreurs.log");}
    File fichierResume() {return new File(dossier, prefixe + "-resume.txt");}

    void demarrer(int periodeSecondes) throws IOException {
        preparer();
        installerSuiviDesErreurs();
        minuteur = new Timer("maths11-diagnostic", true);
        minuteur.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    echantillonner();
                } catch(IOException | RuntimeException ex) {
                    System.out.println("Diagnostic Maths11 : mesure impossible : " + ex);
                }
            }
        }, 0, periodeSecondes * 1000L);
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    ecrireResume();
                } catch(IOException | RuntimeException ex) {
                    // la fermeture ne doit pas être gênée par le diagnostic
                }
            }
        }, "maths11-diagnostic-resume"));
    }

    void preparer() throws IOException {
        if(!dossier.isDirectory() && !dossier.mkdirs()) {throw new IOException("dossier inaccessible : " + dossier);}
        ajouter(fichierMesures(), EN_TETE);
    }

    private void installerSuiviDesErreurs() {
        final Thread.UncaughtExceptionHandler precedent = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread fil, Throwable erreur) {
                noterErreur(fil.getName(), erreur);
                if(precedent != null) {precedent.uncaughtException(fil, erreur);}
                else {erreur.printStackTrace();}
            }
        });
    }

    void noterErreur(String fil, Throwable erreur) {
        erreurs.incrementAndGet();
        try(PrintWriter sortie = new PrintWriter(ouvrir(fichierErreurs()))) {
            sortie.println(horodatage() + " [" + fil + "]");
            erreur.printStackTrace(sortie);
            sortie.println();
        } catch(IOException | RuntimeException ex) {
            // le compteur suffit si le fichier n'est pas accessible
        }
    }

    /** Prend une mesure, l'ajoute au fichier et relance un sondage de l'interface. */
    synchronized void echantillonner() throws IOException {
        Mesure mesure = mesurer();
        nbMesures++;
        tasMaxMo = Math.max(tasMaxMo, mesure.tasUtiliseMo);
        if(mesure.cpuPct >= 0) {cpuSomme += mesure.cpuPct; cpuNombre++;}
        delaiMaxMs = Math.max(delaiMaxMs, mesure.interfaceDelaiMs);
        attenteMaxMs = Math.max(attenteMaxMs, mesure.interfaceAttenteMs);
        ajouter(fichierMesures(), ligne(horodatage(), mesure));
        sonderInterface();
    }

    Mesure mesurer() {
        Mesure m = new Mesure();
        long maintenant = System.nanoTime();
        m.dureeS = (maintenant - debutNs) / 1000000000L;
        MemoryMXBean memoire = ManagementFactory.getMemoryMXBean();
        m.tasUtiliseMo = memoire.getHeapMemoryUsage().getUsed() / 1048576.0;
        m.tasReserveMo = memoire.getHeapMemoryUsage().getCommitted() / 1048576.0;
        m.horsTasMo = memoire.getNonHeapMemoryUsage().getUsed() / 1048576.0;
        m.fils = ManagementFactory.getThreadMXBean().getThreadCount();
        m.coeurs = Runtime.getRuntime().availableProcessors();
        for(GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            if(gc.getCollectionCount() > 0) {m.gcNombre += gc.getCollectionCount();}
            if(gc.getCollectionTime() > 0) {m.gcMs += gc.getCollectionTime();}
        }
        long cpu = tempsProcesseurNs();
        m.cpuPct = -1;
        if(cpu >= 0 && cpuPrecedentNs >= 0 && maintenant > instantPrecedentNs) {
            m.cpuPct = 100.0 * (cpu - cpuPrecedentNs) / (maintenant - instantPrecedentNs);
        }
        cpuPrecedentNs = cpu;
        instantPrecedentNs = maintenant;
        long delai = dernierDelaiNs.get();
        m.interfaceDelaiMs = delai < 0 ? -1 : delai / 1000000L;
        long sondage = sondageEnCoursNs.get();
        m.interfaceAttenteMs = sondage == 0 ? 0 : Math.max(0, (maintenant - sondage) / 1000000L);
        m.erreurs = erreurs.get();
        return m;
    }

    /** Temps processeur consommé par le processus, en nanosecondes ; -1 si la machine virtuelle ne le fournit pas. */
    static long tempsProcesseurNs() {
        try {
            Object systeme = ManagementFactory.getOperatingSystemMXBean();
            Class<?> type = Class.forName("com.sun.management.OperatingSystemMXBean");
            if(!type.isInstance(systeme)) {return -1;}
            Method lecture = type.getMethod("getProcessCpuTime");
            Object valeur = lecture.invoke(systeme);
            return valeur instanceof Long ? (Long) valeur : -1;
        } catch(ReflectiveOperationException | RuntimeException | LinkageError ex) {
            return -1;
        }
    }

    /** Demande à l'interface d'exécuter une tâche vide et retient le temps qu'elle met à le faire. */
    private void sonderInterface() {
        final long envoi = System.nanoTime();
        // Un sondage encore sans réponse est laissé en place : son âge mesure la durée du blocage.
        if(!sondageEnCoursNs.compareAndSet(0, envoi)) {return;}
        try {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    dernierDelaiNs.set(System.nanoTime() - envoi);
                    sondageEnCoursNs.set(0);
                }
            });
        } catch(RuntimeException | LinkageError ex) {
            sondageEnCoursNs.set(0);
        }
    }

    static String ligne(String horodatage, Mesure m) {
        return String.format(Locale.ROOT, "%s,%d,%.1f,%.1f,%.1f,%d,%d,%s,%d,%d,%d,%d,%d",
                horodatage, m.dureeS, m.tasUtiliseMo, m.tasReserveMo, m.horsTasMo, m.fils, m.coeurs,
                m.cpuPct < 0 ? "" : String.format(Locale.ROOT, "%.1f", m.cpuPct),
                m.gcNombre, m.gcMs, m.interfaceDelaiMs, m.interfaceAttenteMs, m.erreurs);
    }

    synchronized void ecrireResume() throws IOException {
        Mesure fin = mesurer();
        StringBuilder texte = new StringBuilder();
        texte.append("Maths11 - resume du diagnostic\n");
        texte.append("duree_s=").append(fin.dureeS).append('\n');
        texte.append("mesures=").append(nbMesures).append('\n');
        texte.append(String.format(Locale.ROOT, "tas_utilise_max_mo=%.1f%n", Math.max(tasMaxMo, fin.tasUtiliseMo)));
        texte.append(String.format(Locale.ROOT, "tas_reserve_fin_mo=%.1f%n", fin.tasReserveMo));
        texte.append("cpu_moyen_pct_un_coeur=").append(cpuNombre == 0 ? "" : String.format(Locale.ROOT, "%.1f", cpuSomme / cpuNombre)).append('\n');
        texte.append("gc_nombre=").append(fin.gcNombre).append('\n');
        texte.append("gc_ms=").append(fin.gcMs).append('\n');
        texte.append("interface_delai_max_ms=").append(delaiMaxMs).append('\n');
        texte.append("interface_attente_max_ms=").append(Math.max(attenteMaxMs, fin.interfaceAttenteMs)).append('\n');
        texte.append("erreurs=").append(fin.erreurs).append('\n');
        try(Writer sortie = new OutputStreamWriter(new FileOutputStream(fichierResume(), false), StandardCharsets.UTF_8)) {
            sortie.write(texte.toString());
        }
    }

    private static String horodatage() {
        return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT).format(new Date());
    }

    private static Writer ouvrir(File fichier) throws IOException {
        return new OutputStreamWriter(new FileOutputStream(fichier, true), StandardCharsets.UTF_8);
    }

    private static void ajouter(File fichier, String ligne) throws IOException {
        try(Writer sortie = ouvrir(fichier)) {
            sortie.write(ligne);
            sortie.write("\r\n");
        }
    }
}
