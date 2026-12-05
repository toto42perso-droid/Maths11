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
package matheos.texte.composants;

import java.awt.Component;
import java.awt.image.BufferedImage;
import matheos.sauvegarde.Data;

/**
 * Garde, tel qu'il était dans le fichier, un élément de page que Maths11 n'a pas réussi à reconstruire
 * (titre, formule, image, figure...).
 * <p>Il n'est pas affiché : il occupe seulement, dans la table des éléments de l'éditeur, la place de l'élément
 * manquant. À l'enregistrement, son contenu d'origine est réécrit à l'identique. Sans lui, un élément illisible
 * était remplacé par un blanc dans le fichier dès le premier enregistrement, y compris par la sauvegarde
 * automatique.</p>
 */
@SuppressWarnings("serial")
public class ComposantReserve extends Component {

    private final String html;
    private final transient BufferedImage image;
    private final transient Data tp;

    /**
     * @param html contenu d'origine de la balise de l'élément
     * @param image image d'origine si l'élément est une image, sinon null
     * @param tp données de la figure si l'élément vient d'un outil (géométrie, tableau...), sinon null
     */
    public ComposantReserve(String html, BufferedImage image, Data tp) {
        this.html = html == null ? "" : html;
        this.image = image;
        this.tp = tp;
    }

    public String getHTML() {return html;}
    public BufferedImage getImage() {return image;}
    public Data getTP() {return tp;}
}
