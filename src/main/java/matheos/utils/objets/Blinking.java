/** «Copyright 2013 François Billioud»
 *
 * This file is part of MathEOS.
 *
 * MathEOS is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * MathEOS is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with MathEOS. If not, see <http://www.gnu.org/licenses/>.
 *
 *
 * Additional Terms according section 7 of GNU/GPL V3 :
 *
 * These additional terms refer to the source code of matheos.
 *
 * According to GNU GPL v3, section 7 b) :
 * You should mention any contributor of the work as long as his/her contribution
 * is meaningful in a covered work. If you convey a source code using a part of the
 * source code of MathEOS, you should keep the original author in the resulting
 * source code. If you propagate a covered work with the same objectives as the
 * Program (help student to attend maths classes with an adapted software), you
 * should mention «Ludovic Faubourg», «Frédéric Marinoni» as author of the idea of
 * this software. In any case, if you propagate a covered work you have to mention
 * François Billioud and Guillaume Varoquaux as author of the realisation of MathEOS
 * software. The paternity of the authors have to appear in a legible, unobscured
 * manner, showing clearly their link to the covered work in any document,
 * web pages,... which describe the project or participate to the distribution of
 * the covered work.
 */

/*
 * Modified for Maths11 - Copyright (C) 2026 Les contributeurs de Maths11
 * https://github.com/toto42perso-droid/Maths11
 * The changes are distributed under the same license and additional terms
 * as MathEOS (see above, LICENSE.TXT and LICENSE_FR.TXT). The history of the
 * repository lists them.
 */
package matheos.utils.objets;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EtchedBorder;
import matheos.Configuration;
import matheos.utils.managers.ColorManager;

/**
 * Signale un composant Swing par un cadre rouge. Le cadre clignote si les animations sont autorisées
 * dans les préférences d'affichage ; sinon il reste affiché sans clignoter.
 * Toutes les modifications du composant sont faites sur le fil d'exécution de Swing.
 * @author François Billioud
 */
public class Blinking {
    private static final int PERIODE_MS = 500;
    private final JComponent composant;
    private final Timer minuteur;
    private boolean visible = false;
    private volatile boolean arrete = false;

    public Blinking(JComponent composant) {
        this.composant = composant;
        this.minuteur = new Timer(PERIODE_MS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {basculer();}
        });
    }

    private void basculer() {
        visible = !visible;
        Color c1 = visible ? Color.red : ColorManager.transparent();
        Color c2 = visible ? Color.red.brighter() : ColorManager.transparent();
        composant.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.RAISED, c1, c2));
    }

    /** Affiche le cadre ; peut être appelé depuis n'importe quel fil d'exécution. */
    public void start() {
        arrete = false;
        Runnable demarrage = new Runnable() {
            @Override
            public void run() {
                if(arrete) {return;}
                visible = false;
                basculer();//le cadre rouge apparaît tout de suite
                if(Configuration.animationsActives()) {minuteur.start();}
            }
        };
        if(SwingUtilities.isEventDispatchThread()) {demarrage.run();} else {SwingUtilities.invokeLater(demarrage);}
    }

    /** Arrête le clignotement. Le cadre est laissé tel quel : l'appelant le retire s'il le souhaite. */
    public void arreter() {
        arrete = true;
        minuteur.stop();
    }
}
