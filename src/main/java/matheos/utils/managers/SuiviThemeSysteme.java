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

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

/**
 * Prévient le logiciel quand l'utilisateur fait passer son système du clair au sombre, ou l'inverse,
 * et quand il change la couleur d'accentuation du système.
 * <p>
 * Sous Windows, un fil d'attente dort jusqu'à ce que le registre signale une modification : rien
 * n'est exécuté tant que le réglage ne change pas. Si cet accès direct est indisponible, le réglage
 * est relu toutes les {@value #PERIODE_MS} millisecondes.
 */
public final class SuiviThemeSysteme {

    /** Reçoit les changements, dans le fil d'affichage. */
    public interface Ecouteur {
        void themeSystemeChange(boolean sombre);
        /** @param couleur nouvelle couleur d'accentuation du système (0xRRGGBB), ou null s'il n'en indique plus */
        void accentSystemeChange(Integer couleur);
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
                    surveillerAccent(registre);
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
                if(ThemeSysteme.sousWindows()) {verifierAccent(ThemeSysteme.interrogerAccent());}
            }
        } catch(InterruptedException ex) {
            Thread.currentThread().interrupt();
            mode = MODE_ARRETE;
        }
    }

    /** La couleur d'accentuation est écrite dans une autre clé du registre : un second fil d'attente la surveille. */
    private static void surveillerAccent(final RegistreWindows registre) {
        if(ThemeSysteme.accentEstForce()) {return;}
        Thread fil = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    verifierAccent(registre.lireAccent());
                    while(registre.attendreChangementAccent()) {
                        Thread.sleep(STABILISATION_MS);
                        verifierAccent(registre.lireAccent());
                    }
                } catch(InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch(LinkageError | RuntimeException ex) {
                    Logger.getLogger(SuiviThemeSysteme.class.getName()).log(Level.INFO, "Surveillance de la couleur d'accentuation interrompue", ex);
                }
            }
        }, "Maths11-accent-systeme");
        fil.setDaemon(true);
        fil.setPriority(Thread.MIN_PRIORITY);
        fil.start();
    }

    private static void verifierAccent(Integer lu) {
        Integer connu = ThemeSysteme.accent();
        if(lu == null ? connu != null : !lu.equals(connu)) {signalerAccent(lu);}
    }

    /**
     * Annonce que la couleur d'accentuation du système a changé. Appelée par la surveillance ;
     * publique pour permettre de simuler un changement dans les essais.
     */
    public static void signalerAccent(final Integer couleur) {
        ThemeSysteme.definirAccent(couleur);
        final Ecouteur e = ecouteur;
        if(e == null) {return;}
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {e.accentSystemeChange(couleur);}
        });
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
