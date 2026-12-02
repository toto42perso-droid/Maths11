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
