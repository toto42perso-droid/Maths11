/**
 * Maths11 — installation du look and feel moderne (FlatLaf).
 *
 * Ce fichier fait partie de Maths11, dérivé de MathEOS. Il est distribué
 * sous les termes de la licence publique générale GNU (GPL) version 3, avec
 * les conditions additionnelles de MathEOS (voir LICENSE.TXT et
 * LICENSE_FR.TXT), comme le reste du logiciel.
 */
package matheos.utils.managers;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.util.Map;

/**
 * Seule classe qui dépend de FlatLaf : si la bibliothèque est absente, son chargement échoue
 * et l'appelant se rabat sur un look and feel fourni par Java.
 */
public final class LaFModerne {

    public static final String CLAIR = "flatlaf-light";
    public static final String SOMBRE = "flatlaf-dark";

    private LaFModerne() {}

    public static boolean estModerne(String laf) {
        return CLAIR.equals(laf) || SOMBRE.equals(laf);
    }

    /**
     * Installe le look and feel clair ou sombre.
     * @param laf {@link #CLAIR} ou {@link #SOMBRE}
     * @param variables variables de couleur du thème (clés commençant par « @ », par exemple {@code @background})
     * @return vrai si le look and feel est installé
     */
    public static boolean installer(String laf, Map<String, String> variables) {
        FlatLaf.setGlobalExtraDefaults(variables == null || variables.isEmpty() ? null : variables);
        return SOMBRE.equals(laf) ? FlatDarkLaf.setup() : FlatLightLaf.setup();
    }
}
