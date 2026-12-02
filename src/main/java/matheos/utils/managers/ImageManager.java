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
package matheos.utils.managers;

import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.image.ImageObserver;
import static java.awt.image.ImageObserver.ALLBITS;
import matheos.IHM;
import matheos.utils.objets.Icone;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.List;
import javax.swing.ImageIcon;
import matheos.Configuration;
import matheos.utils.librairies.ImageTools;

/**
 *
 * @author François Billioud
 */
public abstract class ImageManager {

    private static final HashMap<String, Icone> iconesMap = new HashMap<>();//relie la source à l'image correspondante
    private static final HashMap<String, String> sourceMap = new HashMap<>();//relie la balise à la source

    /** Images multi-résolution : le dessin simplifié reste lisible dans la barre des tâches. */
    public static List<Image> getApplicationIconImages() {
        ArrayList<Image> images = new ArrayList<>();
        int[] sizes = {16, 24, 32, 48, 64, 128, 256};
        for(int size : sizes) {
            String path = "images/icons/maths11-"+size+".png";
            String absolutePath = Configuration.getAdresseAbsolueFichier(path);
            ImageIcon icon = new ImageIcon(absolutePath);
            if(icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {images.add(icon.getImage());}
        }
        Icone detailed = getIcone("applicationIcon");
        if(detailed != null) {images.add(detailed.getImage());}
        return images;
    }

    /**
     * Retourne une icone dont la source est précisée dans le fichier de thème à la balise spécifiée.
     * L'ImageManager tente à tout prix de réutiliser les images pour réduire le temps de chargement
     * @param balise balise de l'icone dans le fichier de thème
     * @return Une Icone
     */
    public static Icone getIcone(String balise) {
        return suivre(creerIcone(balise), balise, 0, 0);
    }

    private static Icone creerIcone(String balise) {
        //Récupération de la source
        String source = IHM.getThemeElement(balise);
        if(source==null) {return null;}


        //Gestion des images références d'une autre
        if(source.contains("@")) {
            String[] T = source.split("@");
            String transformation = T[0];
            String referenceBalise = T[1];
            if(referenceBalise.equals("application")) {
                source = Configuration.APPLICATION_ICON;
            } else {
                Icone reference = creerIcone(referenceBalise);
                if(reference==null) {return null;}
                return new Icone(reference, Icone.getTransformation(transformation));
            }
        }

        //Met à jour la liaison entre balises et sources (les sources peuvent changer lors d'un changement de thème)
        String oldSource = sourceMap.get(balise);
        if(!source.equals(oldSource)) {//la source a changée ou n'a jamais été chargée
            if(oldSource!=null && !sourceMap.containsValue(oldSource)) {
                iconesMap.remove(oldSource);//On supprime la source qui n'est plus utilisée
            }
            sourceMap.put(balise, source);//On remplace l'ancienne source par la nouvelle
        }

        //Récupération d'une icone déjà chargée ou chargement d'une nouvelle icone
        Icone icone = iconesMap.get(source);
        if(icone==null) {//on ne charge l'icone depuis la source que si cela n'a encore jamais été fait ou que la source a changée
            String sourceAbsolue = Configuration.getAdresseAbsolueFichier(source);
            if(!new File(sourceAbsolue).exists()) {System.out.println(source+" introuvable");return null;}
//            Image img = Toolkit.getDefaultToolkit().getImage(source);
            icone = teinter(source, sourceAbsolue);
            if(icone == null) {icone = new Icone(sourceAbsolue);}
            iconesMap.put(balise, icone);
            return icone;
        }
        return icone;
    }

    /** Dossier des icônes dessinées pour les thèmes modernes : elles portent la couleur d'accentuation du thème. */
    private static final String ICONES_MODERNES = "images/moderne/";

    /**
     * Charge une icône d'un thème moderne en remplaçant sa couleur d'accentuation par celle que
     * l'utilisateur a choisie.
     * @return l'icône recolorée, ou null s'il n'y a rien à changer (l'icône est alors chargée telle quelle)
     */
    private static Icone teinter(String source, String sourceAbsolue) {
        Accent.Recoloration recoloration = Accent.recoloration();
        if(recoloration == null || !source.replace('\\', '/').startsWith(ICONES_MODERNES)) {return null;}
        try {
            java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(new File(sourceAbsolue));
            return image == null ? null : new Icone(recoloration.appliquer(image));
        } catch(java.io.IOException | RuntimeException ex) {
            return null;
        }
    }

    /** Recette d'une icône distribuée : de quoi la redessiner quand le thème change. */
    private static final class Recette {
        private final String balise;
        private final int largeur, hauteur;
        private Recette(String balise, int largeur, int hauteur) {this.balise = balise; this.largeur = largeur; this.hauteur = hauteur;}
    }

    /** Icônes distribuées et encore utilisées. Icone ne redéfinit pas equals : les clés sont comparées par identité, et libérées avec leur icône. */
    private static final Map<Icone, Recette> ICONES_SUIVIES = Collections.synchronizedMap(new WeakHashMap<Icone, Recette>());

    private static Icone suivre(Icone icone, String balise, int largeur, int hauteur) {
        if(icone != null) {ICONES_SUIVIES.put(icone, new Recette(balise, largeur, hauteur));}
        return icone;
    }

    /**
     * Redessine sur place toutes les icônes distribuées, à partir des sources du thème chargé.
     * Les composants gardent leurs icônes : il suffit ensuite de les repeindre.
     * @return le nombre d'icônes redessinées
     */
    public static int rafraichirIcones() {
        Map<Icone, Recette> copie;
        synchronized(ICONES_SUIVIES) {copie = new java.util.IdentityHashMap<>(ICONES_SUIVIES);}
        iconesMap.clear();
        sourceMap.clear();
        int nombre = 0;
        for(Map.Entry<Icone, Recette> entree : copie.entrySet()) {
            Recette r = entree.getValue();
            Icone neuve = r.largeur > 0 && r.hauteur > 0 ? creerIcone(r.balise, r.largeur, r.hauteur) : creerIcone(r.balise);
            if(neuve == null || neuve.getImage() == null) {continue;}//le nouveau thème n'a pas cette icône : on garde l'ancienne
            Icone ancienne = entree.getKey();
            if(r.largeur == 0 && ancienne.getIconWidth() > 0 && ancienne.getIconHeight() > 0
                    && (ancienne.getIconWidth() != neuve.getIconWidth() || ancienne.getIconHeight() != neuve.getIconHeight())) {
                // L'icône a été redimensionnée après sa distribution : on respecte la taille qu'elle a aujourd'hui.
                neuve.setSize(ancienne.getIconWidth(), ancienne.getIconHeight());
            }
            ancienne.setImage(neuve.getImage());
            nombre++;
        }
        return nombre;
    }

    /**
     * Retourne une icone dont la source est précisée dans le fichier de thème à la balise spécifiée et aux dimensions spécifiées.
     * L'ImageManager tente à tout prix de réutiliser les images pour réduire le temps de chargement
     * @param balise balise de l'icone dans le fichier de thème
     * @param largeur largeur requise
     * @param hauteur hauteur requise
     * @return Une Icone à la bonne dimension
     */
    public static Icone getIcone(String balise,final int largeur, final int hauteur) {
        return suivre(creerIcone(balise, largeur, hauteur), balise, largeur, hauteur);
    }

    private static Icone creerIcone(String balise,final int largeur, final int hauteur) {
        //Récupération de la source
        String source = IHM.getThemeElement(balise);
        if(source==null) {return null;}

        //Gestion des images références d'une autre
        if(source.contains("@")) {
            String[] T = source.split("@");
            String transformation = T[0];
            String referenceBalise = T[1];
            if(referenceBalise.equals("application")) {
                source = Configuration.APPLICATION_ICON;
            } else {
                Icone reference = creerIcone(referenceBalise,largeur,hauteur);
                if(reference==null) {return null;}
                return new Icone(reference, Icone.getTransformation(transformation));
            }
        }

        //Met à jour la liaison entre balises et sources (les sources peuvent changer lors d'un changement de thème)
        String oldSource = sourceMap.get(balise);
        if(!source.equals(oldSource)) {//la source a changée ou n'a jamais été chargée
            if(oldSource!=null && !sourceMap.containsValue(oldSource)) {
                iconesMap.remove(oldSource);//On supprime la source qui n'est plus utilisée
                iconesMap.remove(oldSource+largeur+":"+hauteur);//On supprime la source qui n'est plus utilisée
            }
            sourceMap.put(balise, source);//On remplace l'ancienne source par la nouvelle
        }

        //Récupération d'une icone déjà chargée ou chargement d'une nouvelle icone
//        Icone icone = iconesMap.get(source+largeur+":"+hauteur);//prenait trop de ressources
//        if(icone==null || !source.equals(sourceMap.get(balise))) {//aucune image de cette taille ou source modifiée
            Icone unsizedIcone = creerIcone(balise);
            if(unsizedIcone==null) {return null;}
            //On crée une image de la bonne dimension à partir de l'icone précédemment chargée
//            icone = new Icone(ImageTools.getScaledInstance(ImageTools.imageToBufferedImage(unsizedIcone.getImage()), largeur, hauteur, ImageTools.Quality.AUTO, ImageTools.FIT_EXACT));
            if(unsizedIcone.getImageLoadStatus()==MediaTracker.COMPLETE) {
                return new Icone(ImageTools.getScaledInstance(ImageTools.imageToBufferedImage(unsizedIcone.getImage()), largeur, hauteur, ImageTools.Quality.AUTO, ImageTools.FIT_EXACT));
            }
            Image im = unsizedIcone.getImage();
            final Icone icone = new Icone(im);
            im.getWidth(new ImageObserver() {
                @Override
                public boolean imageUpdate(Image img, int infoflags, int x, int y, int width, int height) {
                    if((infoflags & ALLBITS)!=0) {
                        icone.setSize(largeur, hauteur);
                        return false;
                    }
                    return true;
                }
            });

            /*iconesMap.put(source+largeur+":"+hauteur, icone);*///consomme trop de ressources
//        }
        return icone;
    }

}
