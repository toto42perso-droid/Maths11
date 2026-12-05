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

import java.util.concurrent.atomic.AtomicLong;

/**
 * Fournit les identifiants des éléments insérés dans les pages : titres, formules, images, figures...
 * <p>Ces identifiants étaient pris directement sur l'horloge ({@code System.currentTimeMillis()}). Deux éléments
 * créés dans la même milliseconde (collage d'un long passage, chargement) recevaient alors le même numéro, et
 * l'éditeur, qui range ses éléments par numéro, n'en gardait qu'un : l'autre laissait une ligne vide.</p>
 * <p>Les numéros restent proches de l'heure courante, pour rester comparables à ceux des fichiers existants,
 * mais ils sont strictement croissants : jamais deux fois le même pendant une session.</p>
 */
public final class Identifiants {

    private static final AtomicLong DERNIER = new AtomicLong();

    private Identifiants() { }

    /** @return un identifiant jamais encore distribué pendant cette session */
    public static long nouveau() {
        while(true) {
            long dernier = DERNIER.get();
            long suivant = Math.max(dernier + 1, System.currentTimeMillis());
            if(DERNIER.compareAndSet(dernier, suivant)) {return suivant;}
        }
    }

    /**
     * Signale un identifiant lu dans un fichier, pour que les suivants ne puissent pas le reprendre
     * (horloge de l'ordinateur reculée, fichier venu d'une autre machine).
     */
    public static void connu(long id) {
        // Les identifiants fixes des modèles de page (1, 9, 10...) et les valeurs aberrantes sont sans intérêt.
        if(id <= 0 || id > System.currentTimeMillis() + UN_JOUR) {return;}
        while(true) {
            long dernier = DERNIER.get();
            if(id <= dernier || DERNIER.compareAndSet(dernier, id)) {return;}
        }
    }

    private static final long UN_JOUR = 24L * 3600L * 1000L;
}
