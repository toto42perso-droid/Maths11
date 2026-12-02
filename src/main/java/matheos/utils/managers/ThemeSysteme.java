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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Le thème « systeme » n'a pas de fichier propre : il désigne le thème clair ou
 * le thème sombre selon le réglage du système. Le réglage est lu au lancement, puis
 * {@link SuiviThemeSysteme} le surveille pendant que le logiciel est ouvert.
 * <p>
 * Cette classe lit aussi la couleur d'accentuation du système, suivie de la même façon.
 */
public final class ThemeSysteme {

    /** Nom du thème automatique, enregistré tel quel dans les préférences et le profil. */
    public static final String AUTO = "systeme";
    public static final String CLAIR = "clair";
    public static final String SOMBRE = "sombre";

    /** Propriété système permettant d'imposer la réponse (« sombre » ou « clair »), pour les tests et le dépannage. */
    public static final String PROPRIETE_FORCEE = "maths11.theme.systeme";

    private static final long DELAI_MS = 2000;
    private static Boolean sombre;

    private ThemeSysteme() {}

    /** Renvoie le nom du fichier de thème à charger pour le thème demandé. */
    public static String resoudre(String theme) {
        if(!AUTO.equals(theme)) {return theme;}
        return estSombre() ? SOMBRE : CLAIR;
    }

    /** Vrai si le système demande aux applications un affichage sombre. La réponse est mémorisée. */
    public static synchronized boolean estSombre() {
        if(sombre == null) {sombre = detecter();}
        return sombre;
    }

    /** Oublie la réponse mémorisée : la prochaine demande interrogera de nouveau le système. */
    public static synchronized void oublier() {sombre = null;}

    /** Mémorise la réponse du système, apprise par la surveillance du réglage. */
    static synchronized void definir(boolean estSombre) {sombre = estSombre;}

    private static boolean detecter() {
        String force = System.getProperty(PROPRIETE_FORCEE);
        if(force != null) {return SOMBRE.equalsIgnoreCase(force.trim()) || "dark".equalsIgnoreCase(force.trim());}
        Boolean reponse = interroger();
        // Sans réponse exploitable, on reste sur l'affichage clair.
        return reponse != null && reponse;
    }

    /** Vrai si le choix clair/sombre est imposé par la propriété {@link #PROPRIETE_FORCEE}. */
    static boolean estForce() {return System.getProperty(PROPRIETE_FORCEE) != null;}

    static boolean sousWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    // ------------------------------------------------------------------ couleur d'accentuation

    /** Propriété système permettant d'imposer la couleur d'accentuation du système ({@code #rrggbb}), pour les tests et le dépannage. */
    public static final String PROPRIETE_ACCENT = "maths11.accent.systeme";

    private static Integer accent;
    private static boolean accentLu;

    /** Couleur d'accentuation du système (0xRRGGBB), ou null s'il n'en indique pas. La réponse est mémorisée. */
    public static synchronized Integer accent() {
        if(!accentLu) {
            String force = System.getProperty(PROPRIETE_ACCENT);
            accent = force != null ? Accent.lire(force) : interrogerAccent();
            accentLu = true;
        }
        return accent;
    }

    /** Oublie la couleur mémorisée : la prochaine demande interrogera de nouveau le système. */
    public static synchronized void oublierAccent() {accentLu = false; accent = null;}

    /** Mémorise la couleur d'accentuation du système, apprise par la surveillance du réglage. */
    static synchronized void definirAccent(Integer couleur) {accent = couleur; accentLu = true;}

    /** Vrai si la couleur d'accentuation est imposée par la propriété {@link #PROPRIETE_ACCENT}. */
    static boolean accentEstForce() {return System.getProperty(PROPRIETE_ACCENT) != null;}

    /** Windows écrit ses couleurs dans l'ordre transparence, bleu, vert, rouge. */
    static int depuisABGR(int abgr) {
        return ((abgr & 0xFF) << 16) | (abgr & 0xFF00) | ((abgr >> 16) & 0xFF);
    }

    /**
     * Interroge le système, sans rien mémoriser.
     * @return la couleur d'accentuation (0xRRGGBB), ou null si le système n'en indique pas
     */
    static Integer interrogerAccent() {
        if(!sousWindows()) {return null;}
        try {
            RegistreWindows direct = registre();
            if(direct != null) {
                try {
                    return direct.lireAccent();
                } catch(LinkageError | RuntimeException ex) {
                    Logger.getLogger(ThemeSysteme.class.getName()).log(Level.FINE, "Lecture directe du registre impossible", ex);
                }
            }
            return lireAccentWindows(executer("reg", "query", "HKCU\\Software\\Microsoft\\Windows\\DWM", "/v", "AccentColor"));
        } catch(RuntimeException ex) {
            Logger.getLogger(ThemeSysteme.class.getName()).log(Level.FINE, "Lecture de la couleur d'accentuation impossible", ex);
            return null;
        }
    }

    /**
     * Interprète la sortie de {@code reg query ... /v AccentColor}.
     * @return la couleur (0xRRGGBB), ou null si la valeur est absente ou illisible
     */
    static Integer lireAccentWindows(String sortie) {
        if(sortie == null) {return null;}
        for(String ligne : sortie.split("\\r?\\n")) {
            String[] mots = ligne.trim().split("\\s+");
            if(mots.length >= 3 && "AccentColor".equalsIgnoreCase(mots[0]) && "REG_DWORD".equalsIgnoreCase(mots[1])) {
                try {
                    return depuisABGR(Long.decode(mots[2]).intValue());
                } catch(NumberFormatException ex) {
                    return null;
                }
            }
        }
        return null;
    }

    private static RegistreWindows registre;
    private static boolean registreEssaye;

    /** Accès direct au registre de Windows, ou null s'il est indisponible (autre système, bibliothèque absente). */
    static synchronized RegistreWindows registre() {
        if(!registreEssaye) {
            registreEssaye = true;
            if(sousWindows()) {
                try {
                    registre = new RegistreWindows();
                } catch(LinkageError | RuntimeException ex) {
                    Logger.getLogger(ThemeSysteme.class.getName()).log(Level.INFO, "Accès direct au registre indisponible", ex);
                }
            }
        }
        return registre;
    }

    /**
     * Interroge le système, sans rien mémoriser.
     * @return vrai pour un affichage sombre, faux pour un affichage clair, null si le système ne répond pas
     */
    static Boolean interroger() {
        try {
            String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            if(sousWindows()) {
                RegistreWindows direct = registre();
                if(direct != null) {
                    try {
                        return direct.lireSombre();
                    } catch(LinkageError | RuntimeException ex) {
                        Logger.getLogger(ThemeSysteme.class.getName()).log(Level.FINE, "Lecture directe du registre impossible", ex);
                    }
                }
                return lireRegistreWindows(executer("reg", "query",
                        "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize", "/v", "AppsUseLightTheme"));
            } else if(os.contains("mac")) {
                return lireMacOS(executer("defaults", "read", "-g", "AppleInterfaceStyle"));
            } else {
                return lireGnome(executer("gsettings", "get", "org.gnome.desktop.interface", "color-scheme"));
            }
        } catch(RuntimeException ex) {
            Logger.getLogger(ThemeSysteme.class.getName()).log(Level.FINE, "Détection du thème système impossible", ex);
            return null;
        }
    }

    /**
     * Interprète la sortie de {@code reg query ... /v AppsUseLightTheme}.
     * @return vrai si Windows est en mode sombre, faux en mode clair, null si la valeur est absente ou illisible
     */
    static Boolean lireRegistreWindows(String sortie) {
        if(sortie == null) {return null;}
        for(String ligne : sortie.split("\\r?\\n")) {
            String[] mots = ligne.trim().split("\\s+");
            if(mots.length >= 3 && "AppsUseLightTheme".equalsIgnoreCase(mots[0]) && "REG_DWORD".equalsIgnoreCase(mots[1])) {
                try {
                    return Long.decode(mots[2]) == 0L;
                } catch(NumberFormatException ex) {
                    return null;
                }
            }
        }
        return null;
    }

    /** {@code defaults read -g AppleInterfaceStyle} répond « Dark » en mode sombre et échoue en mode clair. */
    static Boolean lireMacOS(String sortie) {
        if(sortie == null) {return null;}
        return sortie.trim().equalsIgnoreCase("Dark");
    }

    /** {@code gsettings get org.gnome.desktop.interface color-scheme} répond par exemple {@code 'prefer-dark'}. */
    static Boolean lireGnome(String sortie) {
        if(sortie == null || sortie.trim().isEmpty()) {return null;}
        String valeur = sortie.trim().toLowerCase(Locale.ROOT);
        if(valeur.contains("prefer-dark")) {return Boolean.TRUE;}
        if(valeur.contains("prefer-light") || valeur.contains("default")) {return Boolean.FALSE;}
        return null;
    }

    /** Lance une commande courte et renvoie sa sortie, ou null si elle est absente, trop lente ou en échec. */
    private static String executer(String... commande) {
        Process processus = null;
        try {
            processus = new ProcessBuilder(commande).redirectErrorStream(true).start();
            processus.getOutputStream().close();
            if(!processus.waitFor(DELAI_MS, TimeUnit.MILLISECONDS)) {return null;}
            ByteArrayOutputStream tampon = new ByteArrayOutputStream();
            try(InputStream in = processus.getInputStream()) {
                byte[] bloc = new byte[512];
                int lus;
                while((lus = in.read(bloc)) > 0 && tampon.size() < 8192) {tampon.write(bloc, 0, lus);}
            }
            String sortie = new String(tampon.toByteArray(), java.nio.charset.StandardCharsets.ISO_8859_1);
            // Sur macOS la commande échoue en mode clair : la sortie n'est alors pas « Dark », ce qui suffit.
            return processus.exitValue() == 0 ? sortie : "";
        } catch(IOException ex) {
            return null;
        } catch(InterruptedException ex) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            if(processus != null) {processus.destroy();}
        }
    }
}
