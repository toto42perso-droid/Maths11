/**
 * Maths11 — accès direct au réglage clair/sombre de Windows.
 *
 * Ce fichier fait partie de Maths11, dérivé de MathEOS. Il est distribué
 * sous les termes de la licence publique générale GNU (GPL) version 3, avec
 * les conditions additionnelles de MathEOS (voir LICENSE.TXT et
 * LICENSE_FR.TXT), comme le reste du logiciel.
 */
package matheos.utils.managers;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

/**
 * Seule classe qui dépend de JNA. Elle lit la valeur {@code AppsUseLightTheme} du registre et attend
 * ses changements sans consommer de processeur : Windows réveille le fil d'attente quand la clé est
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

    private final Advapi32 advapi;
    private Pointer cleSurveillee;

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
