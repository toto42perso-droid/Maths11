/** «Copyright 2012 François Billioud»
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
package matheos.sauvegarde;

import java.util.Arrays;

/**
 *
 * @author François Billioud
 */
public class DataCahier extends DataObject {

    //nom des données
    private static final String INDEX_COURANT = "indexCourant";
    private static final String SIZE = "size";

    public DataCahier() {
        putElement(INDEX_COURANT, -1+"");
        putElement(SIZE, 0+"");
    }

    /**
     * Permet de récupérer un élément du cahier au format DataTexte
     * @param i l'index de l'élément à récupérer
     * @return le contenu au format DataTexte
     */
    public DataTexte getContenuChapitre(int i) {
        return getDataChapitre(i).getContenu();
    }

    /**
     * Permet de récupérer un élément du cahier au format DataTexte
     * @param i l'index de l'élément à récupérer
     * @return le contenu au format DataTexte
     */
    public DataTexte getContenuCourant() {
        return getDataChapitre(getIndexCourant()).getContenu();
    }

    public String getTitre(int i) {return getDataChapitre(i).getTitre();}

    public String getTitreCourant() {return getDataChapitre(getIndexCourant()).getTitre();}

    public DataChapitre getDataChapitre(int i) {
        Data contenu = getData(i+"");
        if(contenu instanceof DataChapitre) {return (DataChapitre)contenu;}
        else {DataChapitre dataChapitre = new DataChapitre("",null);dataChapitre.putAll(contenu);return dataChapitre;}
    }

    /**
     * Renvoie un tablau contenant les titres des éléments du cahier
     * @return Le tableau des titres, ou un tableau vide si aucun élément
     */
    public String[] getTitres() {
        int n = nbChapitres();
        String[] T = new String[n];
        for(int i = 0; i<n; i++) {
            T[i] = getDataChapitre(i).getTitre();
        }
        return T;
    }

    /** Modifie le titre d'un élément **/
    public void setTitre(int index, String titre) throws IndexOutOfBoundsException {
        if(index<0 || index>=nbChapitres()) {throw new IndexOutOfBoundsException("index ! "+index+" , size : "+nbChapitres());}
        getDataChapitre(index).setTitre(titre);
    }

    /** Déplace un chapitre sans perdre son contenu ni les données enrichies. */
    public void moveChapitre(int from, int to) {
        int size = nbChapitres();
        if(from < 0 || from >= size || to < 0 || to >= size) throw new IndexOutOfBoundsException("chapitre hors limites");
        if(from == to) return;
        Data moved = getData(from + "");
        if(from < to) {
            for(int i = from; i < to; i++) putData(i + "", getData((i + 1) + ""));
        } else {
            for(int i = from; i > to; i--) putData(i + "", getData((i - 1) + ""));
        }
        putData(to + "", moved);
        int current = getIndexCourant();
        if(current == from) current = to;
        else if(from < current && current <= to) current--;
        else if(to <= current && current < from) current++;
        putElement(INDEX_COURANT, current + "");
    }

    /** Supprime un chapitre et garde un index courant valide. */
    public void removeChapitre(int index) {
        int size = nbChapitres();
        if(index < 0 || index >= size) throw new IndexOutOfBoundsException("chapitre hors limites");
        for(int i = index; i < size - 1; i++) putData(i + "", getData((i + 1) + ""));
        removeDataByKey((size - 1) + "");
        putElement(SIZE, (size - 1) + "");
        int current = getIndexCourant();
        if(size == 1) current = -1;
        else if(current == index) current = Math.min(index, size - 2);
        else if(current > index) current--;
        putElement(INDEX_COURANT, current + "");
    }

    public int nbChapitres() {return Integer.parseInt(getElement(SIZE));}

    /**
     * Modifie le contenu de l'élément courant
     * @param donnees les données à enregistrer dans l'emplacement courant
     */
    public void setContenu(DataTexte donnees) {
        if(getIndexCourant()<0) {return;}//cahier non initialisé
        getDataChapitre(getIndexCourant()).setContenu(donnees);
    }

    /**
     * Ajoute un nouvel élément dans ce cahier, comme un nouveau chapitre par exemple.
     * le chapitre est ajouté automatiquement à la suite des autres quelque soit le chapitre actuellement ouvert.
     * @param titre le titre permettant à l'utilisateur d'identifier l'élément
     * @param donnees le contenu de l'élément
     */
    public void addChapitre(String titre, DataTexte donnees) {
        int n = nbChapitres();
        putData(n+"", new DataChapitre(titre, donnees));
        putElement(SIZE, (n+1)+"");
    }

    public void setIndexCourant(int index) throws IndexOutOfBoundsException {
        if(index<0 || index>=nbChapitres()) {throw new IndexOutOfBoundsException("try to access index : "+index+" of "+nbChapitres());}
        putElement(INDEX_COURANT, index+"");
    }

    public int getIndexCourant() {return Integer.parseInt(getElement(INDEX_COURANT));}

    /**
     * Returns the index of the last occurrence of the specified element
     * in this list, or -1 if this list does not contain the element.
     * More formally, returns the highest index <tt>i</tt> such that
     * <tt>titre.equals(get(i))</tt>, or -1 if there is no such index.
     *
     * @param titre element to search for
     * @return the index of the last occurrence of the specified element in
     *         this list, or -1 if this list does not contain the element
     */
    public int getIndex(String titre) {
        String[] T = getTitres();
        for(int i=T.length-1; i>=0; i--) {
            if(T[i].equals(titre)) {return i;}
        }
        return -1;
    }

    public static class DataChapitre extends DataObject {
        private static final String TITRE = "title";
        private static final String CONTENU = "content";
        public DataChapitre(String titre, DataTexte contenu) {
            putElement(TITRE, titre);
            putData(CONTENU, contenu);
        }
        public String getTitre() {return getElement(TITRE);}
        public DataTexte getContenu() {
            Data content = getData(CONTENU);
            if(content instanceof DataTexte) {return (DataTexte) content;}
            DataTexte dataTexte = new DataTexte("");
            dataTexte.putAll(content);
            return dataTexte;
        }
        public String setTitre(String titre) {return putElement(TITRE, titre);}
        public void setContenu(DataTexte contenu) {putData(CONTENU, contenu);}
    }

}
