/**
 * Maths11 — suivi du réglage clair/sombre du système pendant que le logiciel est ouvert.
 *
 * Ce fichier fait partie de Maths11, dérivé de MathEOS. Il est distribué
 * sous les termes de la licence publique générale GNU (GPL) version 3, avec
 * les conditions additionnelles de MathEOS (voir LICENSE.TXT et
 * LICENSE_FR.TXT), comme le reste du logiciel.
 */
package matheos.utils.managers;

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

/**
 * Prévient le logiciel quand l'utilisateur fait passer son système du clair au sombre, ou l'inverse.
 * <p>
 * Sous Windows, un fil d'attente dort jusqu'à ce que le registre signale une modification : rien
 * n'est exécuté tant que le réglage ne change pas. Si cet accès direct est indisponible, le réglage
 * est relu toutes les {@value #PERIODE_MS} millisecondes.
 */
public final class SuiviThemeSysteme {

    /** Reçoit les changements, dans le fil d'affichage. */
    public interface Ecouteur {
        void themeSystemeChange(boolean sombre);
    }

    /** Période de relecture quand le système ne sait pas prévenir. */
    static final long PERIODE_MS = 4000;
    /** Windows écrit plusieurs valeurs à la suite : on attend un instant avant de relire. */
    private static final long STABILISATION_MS = 250;

    public static final String MODE_ARRETE = "arrete";
    public static final String MODE_FORCE = "force";
    public static final String MODE_REGISTRE = "notifications du registre";
    public static final String MODE_PERIODIQUE = "relecture periodique";
    public static final String MODE_INDISPONIBLE = "indisponible";

    private static volatile Ecouteur ecouteur;
    private static volatile String mode = MODE_ARRETE;
    private static boolean demarre = false;

    private SuiviThemeSysteme() {}

    /** Lance la surveillance (une seule fois) et désigne celui qui sera prévenu. */
    public static synchronized void demarrer(Ecouteur e) {
        ecouteur = e;
        if(demarre) {return;}
        demarre = true;
        if(ThemeSysteme.estForce()) {
            mode = MODE_FORCE;
            annoncer();
            return;
        }
        Thread fil = new Thread(new Runnable() {
            @Override
            public void run() {surveiller();}
        }, "Maths11-theme-systeme");
        fil.setDaemon(true);
        fil.setPriority(Thread.MIN_PRIORITY);
        fil.start();
    }

    /** Façon dont le réglage est suivi : une des constantes {@code MODE_...}. */
    public static String getMode() {return mode;}

    private static void annoncer() {
        // Message sans accent : il est relu dans la console de Windows et par les contrôles automatiques.
        System.out.println("theme systeme : suivi = " + mode);
    }

    private static void surveiller() {
        try {
            RegistreWindows registre = ThemeSysteme.registre();
            if(registre != null) {
                try {
                    // Le réglage a pu changer entre la lecture du lancement et le début de la surveillance.
                    verifier(registre.lireSombre());
                    mode = MODE_REGISTRE;
                    annoncer();
                    while(registre.attendreChangement()) {
                        Thread.sleep(STABILISATION_MS);
                        verifier(registre.lireSombre());
                    }
                } catch(LinkageError | RuntimeException ex) {
                    Logger.getLogger(SuiviThemeSysteme.class.getName()).log(Level.INFO, "Surveillance du registre interrompue", ex);
                }
            }
            if(ThemeSysteme.interroger() == null && !ThemeSysteme.sousWindows()) {
                // Ce système ne sait pas répondre : inutile de l'interroger en boucle.
                mode = MODE_INDISPONIBLE;
                annoncer();
                return;
            }
            mode = MODE_PERIODIQUE;
            annoncer();
            while(true) {
                Thread.sleep(PERIODE_MS);
                verifier(ThemeSysteme.interroger());
            }
        } catch(InterruptedException ex) {
            Thread.currentThread().interrupt();
            mode = MODE_ARRETE;
        }
    }

    private static void verifier(Boolean lu) {
        if(lu != null && lu != ThemeSysteme.estSombre()) {signaler(lu);}
    }

    /**
     * Annonce que le système est passé en affichage sombre (ou clair). Appelée par la surveillance ;
     * publique pour permettre de simuler un changement dans les essais.
     */
    public static void signaler(final boolean sombre) {
        ThemeSysteme.definir(sombre);
        final Ecouteur e = ecouteur;
        if(e == null) {return;}
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {e.themeSystemeChange(sombre);}
        });
    }
}
