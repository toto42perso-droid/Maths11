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

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

/**
 * Seule classe qui dépend de JNA. Elle lit dans le registre le réglage clair/sombre
 * ({@code AppsUseLightTheme}) et la couleur d'accentuation ({@code AccentColor}), et attend
 * leurs changements sans consommer de processeur : Windows réveille le fil d'attente quand la clé est
 * modifiée. Si JNA est absent ou inutilisable, son chargement échoue et l'appelant se rabat sur
 * la commande {@code reg query}.
 */
final class RegistreWindows {

    private interface Advapi32 extends StdCallLibrary {
        int RegOpenKeyEx(Pointer cle, String sousCle, int options, int droits, PointerByReference resultat);
        int RegQueryValueEx(Pointer cle, String nom, Pointer reserve, IntByReference type, IntByReference donnee, IntByReference taille);
        int RegNotifyChangeKeyValue(Pointer cle, boolean sousArbre, int filtre, Pointer evenement, boolean asynchrone);
        int RegCloseKey(Pointer cle);
    }

    /** Comme dans les en-têtes de Windows, la constante est étendue avec son signe sur 64 bits. */
    private static final Pointer HKEY_CURRENT_USER = new Pointer((long) 0x80000001);
    private static final int KEY_READ = 0x20019;
    private static final int REG_DWORD = 4;
    private static final int REG_NOTIFY_CHANGE_NAME = 0x1;
    private static final int REG_NOTIFY_CHANGE_LAST_SET = 0x4;
    private static final String THEMES = "Software\\Microsoft\\Windows\\CurrentVersion\\Themes";
    private static final String PERSONNALISATION = THEMES + "\\Personalize";
    private static final String VALEUR = "AppsUseLightTheme";

    private static final String DWM = "Software\\Microsoft\\Windows\\DWM";
    private static final String ACCENT_EXPLORATEUR = "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Accent";

    private final Advapi32 advapi;
    private Pointer cleSurveillee;
    private Pointer cleAccentSurveillee;

    RegistreWindows() {
        advapi = Native.load("Advapi32", Advapi32.class, W32APIOptions.UNICODE_OPTIONS);
    }

    /** @return vrai si Windows demande un affichage sombre, faux pour un affichage clair, null si le réglage est absent */
    Boolean lireSombre() {
        PointerByReference cle = new PointerByReference();
        if(advapi.RegOpenKeyEx(HKEY_CURRENT_USER, PERSONNALISATION, 0, KEY_READ, cle) != 0) {return null;}
        try {
            IntByReference type = new IntByReference(), donnee = new IntByReference(), taille = new IntByReference(4);
            if(advapi.RegQueryValueEx(cle.getValue(), VALEUR, null, type, donnee, taille) != 0) {return null;}
            if(type.getValue() != REG_DWORD) {return null;}
            return donnee.getValue() == 0;
        } finally {
            advapi.RegCloseKey(cle.getValue());
        }
    }

    /** Lit une valeur entière du registre de l'utilisateur. @return la valeur, ou null si elle est absente ou d'un autre type */
    private Integer lireEntier(String sousCle, String nom) {
        PointerByReference cle = new PointerByReference();
        if(advapi.RegOpenKeyEx(HKEY_CURRENT_USER, sousCle, 0, KEY_READ, cle) != 0) {return null;}
        try {
            IntByReference type = new IntByReference(), donnee = new IntByReference(), taille = new IntByReference(4);
            if(advapi.RegQueryValueEx(cle.getValue(), nom, null, type, donnee, taille) != 0) {return null;}
            return type.getValue() == REG_DWORD ? Integer.valueOf(donnee.getValue()) : null;
        } finally {
            advapi.RegCloseKey(cle.getValue());
        }
    }

    /**
     * Couleur d'accentuation choisie dans les paramètres de Windows.
     * @return la couleur sans transparence (0xRRGGBB), ou null si Windows n'en indique pas
     */
    Integer lireAccent() {
        Integer abgr = lireEntier(DWM, "AccentColor");
        if(abgr == null) {abgr = lireEntier(ACCENT_EXPLORATEUR, "AccentColorMenu");}
        return abgr == null ? null : Integer.valueOf(ThemeSysteme.depuisABGR(abgr));
    }

    /**
     * Bloque jusqu'à la prochaine modification des couleurs de Windows (clé du gestionnaire de fenêtres).
     * @return faux si la surveillance est impossible
     */
    boolean attendreChangementAccent() {
        if(cleAccentSurveillee == null) {
            PointerByReference cle = new PointerByReference();
            if(advapi.RegOpenKeyEx(HKEY_CURRENT_USER, DWM, 0, KEY_READ, cle) != 0) {return false;}
            cleAccentSurveillee = cle.getValue();
        }
        return advapi.RegNotifyChangeKeyValue(cleAccentSurveillee, false, REG_NOTIFY_CHANGE_NAME | REG_NOTIFY_CHANGE_LAST_SET, null, false) == 0;
    }

    /**
     * Bloque jusqu'à la prochaine modification des réglages de thème de l'utilisateur.
     * @return faux si la surveillance est impossible
     */
    boolean attendreChangement() {
        if(cleSurveillee == null) {
            // La clé « Personalize » peut ne pas exister encore : on surveille sa clé parente et tout ce qu'elle contient.
            PointerByReference cle = new PointerByReference();
            if(advapi.RegOpenKeyEx(HKEY_CURRENT_USER, THEMES, 0, KEY_READ, cle) != 0) {return false;}
            cleSurveillee = cle.getValue();
        }
        return advapi.RegNotifyChangeKeyValue(cleSurveillee, true, REG_NOTIFY_CHANGE_NAME | REG_NOTIFY_CHANGE_LAST_SET, null, false) == 0;
    }
}
