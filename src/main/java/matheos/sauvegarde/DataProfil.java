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
package matheos.sauvegarde;

import matheos.utils.fichiers.Adresse;
import matheos.utils.managers.Traducteur;
import java.io.Serializable;

/**
 *
 * @author François Billioud
 */
public class DataProfil extends DataObject implements Serializable {
    private static final long serialVersionUID = 7L;

    //nom des données
    static final String VERSION = "version";
    private static final String THEME = "theme";
    private static final String LANGUE = "langue";
    /** Thème choisi sous Maths11 ; le champ historique {@link #THEME} reste lisible par MathEOS. */
    private static final String THEME_MATHS11 = "_maths11_theme";
    private static final String THEME_ORIGINE = "default";
    private static final java.util.Set<String> THEMES_HISTORIQUES = new java.util.HashSet<>(java.util.Arrays.asList("default", "blue", "orange", "matheos"));
    static final String NOM = "nom";
    static final String PRENOM = "prenom";
    static final String NIVEAU = "niveau";
    static final String CLASSE_ID = "classeID";
    private static final String ADRESSE = "adresse";
    private static final String LAST_NOTIFICATION_ID = "lastNotification";
    /** Index des cahiers multiples. Absent des profils qui n'ont jamais eu qu'un seul cahier. */
    static final String CAHIERS = "_maths11_cahiers";
    private static final String CAHIERS_ACTIF = "actif";
    private static final String CAHIERS_PROCHAIN_ID = "prochainId";
    private static final String CAHIERS_NOM = "nom:";
    private static final String CAHIERS_MATIERE = "matiere:";
    private static final String CAHIERS_CONTENU = "contenu:";
    private static final String ID_CAHIER_INITIAL = "0";
    public static final String DEFAULT_NOTEBOOK_NAME = "Cahier principal";
    public static final String DEFAULT_SUBJECT_NAME = "Mathématiques";
    /** Messages portés par les IllegalArgumentException de la gestion des cahiers. */
    public static final String NOM_VIDE = "notebook name empty";
    public static final String NOM_DEJA_UTILISE = "notebook name used";

    public long getVersion() {return Long.parseLong(getElement(VERSION));}
    public static long getCurrentVersionID() {return serialVersionUID;}
    /**
     * Thème choisi pour ce profil. Un profil qui n'a jamais reçu de choix sous Maths11 et qui porte le thème
     * d'origine de MathEOS est affiché avec le thème automatique (clair ou sombre selon le système).
     */
    public String getTheme() {
        String choix = getElement(THEME_MATHS11);
        if(choix != null && !choix.isEmpty()) {return choix;}
        String ancien = getElement(THEME);
        return ancien == null || ancien.isEmpty() || THEME_ORIGINE.equals(ancien) ? matheos.utils.managers.ThemeSysteme.AUTO : ancien;
    }
    public String getLangue() {return getElement(LANGUE);}
    public String getNom() {return getElement(NOM);}
    public String getPrenom() {return getElement(PRENOM);}
    /** Renvoie le numéro qui correspond au niveau de l'élève dans la hierarchie du logiciel (ex: 0 pour 6ème) **/
    public int getNiveau() {return Integer.parseInt(getElement(NIVEAU));}
    /** Renvoie l'identifiant de la classe (ex: A pour 5èmeA) **/
    public String getClasseID() {return getElement(CLASSE_ID);}
    public int getLastNotificationID() {return getElement(LAST_NOTIFICATION_ID)==null ? 0 : Integer.parseInt(getElement(LAST_NOTIFICATION_ID));}

    private void setVersion(long version) {putElement(VERSION, version+"");}
    /**
     * Enregistre le thème choisi. Le champ historique ne reçoit que des thèmes connus de MathEOS,
     * afin qu'une ancienne version puisse toujours ouvrir le profil.
     */
    public void setTheme(String theme) {
        putElement(THEME_MATHS11, theme);
        putElement(THEME, THEMES_HISTORIQUES.contains(theme) ? theme : THEME_ORIGINE);
    }
    public void setLangue(String langue) {putElement(LANGUE, langue);}
    public void setLastNotificationID(int id) {putElement(LAST_NOTIFICATION_ID, id+"");sauvegarder();}
    //paramètres

    public DataProfil(String nom, String prenom, int classe, String langue, String theme, String classeID) {
        putElement(NOM,nom);
        putElement(PRENOM,prenom);
        putElement(NIVEAU,classe+"");
        putElement(CLASSE_ID,classeID);

        putElement(LANGUE,langue);
        setTheme(theme);

        putElement(VERSION, serialVersionUID+"");
    }

    /** Renvoie l'adresse du fichier ou null si non encore définit **/
    public String getAdresseFichier() {
        return getElement(ADRESSE);
    }

    public void setAdresseProfil(String adresseProfil) {
        putElement(ADRESSE, adresseProfil);
    }

    public boolean sauvegarder() {
        if(getAdresseFichier()!=null) { return new Adresse(getAdresseFichier()).sauvegarde(this); }
        return false;
    }

    public DataCahier getCahier(String nomCahier) {
        DataCahier cahier = enCahier(getData(nomCahier));
        return cahier == null ? new DataCahier() : cahier;
    }

    public void setCahier(String nomCahier, DataCahier cahier) {
        putData(nomCahier, cahier);
    }

    // ------------------------------------------------------------------
    // Cahiers multiples
    //
    // Un « cahier » regroupe les quatre onglets de texte (cours, exercices,
    // évaluations, règles) d'une matière. Le cahier ouvert reste rangé sous
    // les clés historiques du profil ("notebook", "workbook"...) : un profil
    // qui n'a qu'un cahier garde donc exactement l'ancien format, et une
    // ancienne version de MathEOS ouvre simplement le cahier actif. Les cahiers
    // fermés sont rangés dans l'index CAHIERS, sans duplication.
    // ------------------------------------------------------------------

    /** Identifiants des cahiers, dans l'ordre de création. Un ancien profil possède le seul cahier "0". */
    public String[] getCahierIds() {
        DataObject index = getIndexCahiers();
        if(index == null) {return new String[] {ID_CAHIER_INITIAL};}
        int prochain = entier(index.getElement(CAHIERS_PROCHAIN_ID), 1);
        java.util.List<String> ids = new java.util.ArrayList<>();
        for(int i = 0; i < prochain; i++) {
            if(index.getElement(CAHIERS_NOM + i) != null) {ids.add(i + "");}
        }
        return ids.toArray(new String[ids.size()]);
    }

    /** Identifiant du cahier actuellement ouvert. */
    public String getCahierActifId() {
        DataObject index = getIndexCahiers();
        String actif = index == null ? null : index.getElement(CAHIERS_ACTIF);
        return actif == null ? ID_CAHIER_INITIAL : actif;
    }

    /** Nom du cahier, ou null si l'identifiant est inconnu. */
    public String getCahierNom(String id) {
        DataObject index = getIndexCahiers();
        if(index == null) {return ID_CAHIER_INITIAL.equals(id) ? DEFAULT_NOTEBOOK_NAME : null;}
        return index.getElement(CAHIERS_NOM + id);
    }

    /** Matière du cahier, ou null si l'identifiant est inconnu. */
    public String getCahierMatiere(String id) {
        DataObject index = getIndexCahiers();
        if(index == null) {return ID_CAHIER_INITIAL.equals(id) ? DEFAULT_SUBJECT_NAME : null;}
        if(index.getElement(CAHIERS_NOM + id) == null) {return null;}
        String matiere = index.getElement(CAHIERS_MATIERE + id);
        return matiere == null ? DEFAULT_SUBJECT_NAME : matiere;
    }

    /** Matières utilisées par au moins un cahier, sans doublon, dans l'ordre de création. */
    public String[] getMatieres() {
        java.util.Set<String> matieres = new java.util.LinkedHashSet<>();
        for(String id : getCahierIds()) {matieres.add(getCahierMatiere(id));}
        return matieres.toArray(new String[matieres.size()]);
    }

    public boolean aPlusieursCahiers() {return getCahierIds().length > 1;}

    /**
     * Crée un cahier vide, sans l'ouvrir.
     * @param matiere la matière du cahier (ex : Mathématiques)
     * @param nom le nom du cahier, unique dans sa matière
     * @param onglets les clés des onglets de texte qui composent un cahier
     * @return l'identifiant du nouveau cahier
     * @throws IllegalArgumentException si un nom est vide ou déjà utilisé dans cette matière
     */
    public String creerCahier(String matiere, String nom, String... onglets) {
        String m = nettoyer(matiere), n = nettoyer(nom);
        if(m.isEmpty() || n.isEmpty()) {throw new IllegalArgumentException(NOM_VIDE);}
        DataObject index = getOuCreerIndexCahiers();
        if(chercherCahier(m, n) != null) {throw new IllegalArgumentException(NOM_DEJA_UTILISE);}
        int id = entier(index.getElement(CAHIERS_PROCHAIN_ID), 1);
        DataObject contenu = new DataObject();
        for(String onglet : onglets) {contenu.putData(onglet, new DataCahier());}
        index.putElement(CAHIERS_PROCHAIN_ID, (id + 1) + "");
        index.putElement(CAHIERS_NOM + id, n);
        index.putElement(CAHIERS_MATIERE + id, m);
        index.putData(CAHIERS_CONTENU + id, contenu);
        return id + "";
    }

    /**
     * Ouvre un autre cahier : le cahier courant est rangé dans l'index et le cahier demandé prend sa place
     * sous les clés historiques. L'appelant doit avoir enregistré les onglets dans le profil avant l'appel,
     * puis recharger les onglets après.
     * @return false si le cahier n'existe pas ; true s'il est ouvert (y compris s'il l'était déjà)
     */
    public boolean activerCahier(String id, String... onglets) {
        if(getCahierNom(id) == null) {return false;}
        String actif = getCahierActifId();
        if(actif.equals(id)) {return true;}
        DataObject index = getOuCreerIndexCahiers();
        Data cible = index.getData(CAHIERS_CONTENU + id);

        DataObject rangement = new DataObject();
        for(String onglet : onglets) {
            Data courant = getData(onglet);
            if(courant != null) {rangement.putData(onglet, courant);}
        }
        index.putData(CAHIERS_CONTENU + actif, rangement);

        for(String onglet : onglets) {
            DataCahier cahier = cible == null ? null : enCahier(cible.getData(onglet));
            putData(onglet, cahier == null ? new DataCahier() : cahier);
        }
        index.removeDataByKey(CAHIERS_CONTENU + id);
        index.putElement(CAHIERS_ACTIF, id);
        return true;
    }

    /**
     * Change le nom et la matière d'un cahier.
     * @return false si le cahier n'existe pas
     * @throws IllegalArgumentException si un nom est vide ou déjà utilisé par un autre cahier de cette matière
     */
    public boolean renommerCahier(String id, String matiere, String nom) {
        if(getCahierNom(id) == null) {return false;}
        String m = nettoyer(matiere), n = nettoyer(nom);
        if(m.isEmpty() || n.isEmpty()) {throw new IllegalArgumentException(NOM_VIDE);}
        String existant = chercherCahier(m, n);
        if(existant != null && !existant.equals(id)) {throw new IllegalArgumentException(NOM_DEJA_UTILISE);}
        DataObject index = getOuCreerIndexCahiers();
        index.putElement(CAHIERS_NOM + id, n);
        index.putElement(CAHIERS_MATIERE + id, m);
        return true;
    }

    /**
     * Supprime définitivement un cahier fermé et tous ses chapitres.
     * Le cahier ouvert ne peut pas être supprimé : il faut d'abord en ouvrir un autre.
     * @return true si le cahier a été supprimé
     */
    public boolean supprimerCahier(String id) {
        DataObject index = getIndexCahiers();
        if(index == null || index.getElement(CAHIERS_NOM + id) == null) {return false;}
        if(getCahierActifId().equals(id)) {return false;}
        index.removeElementByKey(CAHIERS_NOM + id);
        index.removeElementByKey(CAHIERS_MATIERE + id);
        index.removeDataByKey(CAHIERS_CONTENU + id);
        return true;
    }

    /** Nombre de chapitres d'un onglet dans un cahier, ouvert ou non. */
    public int nbChapitres(String id, String onglet) {
        if(getCahierNom(id) == null) {return 0;}
        if(getCahierActifId().equals(id)) {return getCahier(onglet).nbChapitres();}
        DataObject index = getIndexCahiers();
        Data contenu = index == null ? null : index.getData(CAHIERS_CONTENU + id);
        DataCahier cahier = contenu == null ? null : enCahier(contenu.getData(onglet));
        return cahier == null ? 0 : cahier.nbChapitres();
    }

    /** Renvoie l'identifiant du cahier portant ce nom dans cette matière (sans tenir compte de la casse), ou null. */
    public String chercherCahier(String matiere, String nom) {
        String m = nettoyer(matiere), n = nettoyer(nom);
        for(String id : getCahierIds()) {
            if(m.equalsIgnoreCase(getCahierMatiere(id)) && n.equalsIgnoreCase(getCahierNom(id))) {return id;}
        }
        return null;
    }

    private DataObject getIndexCahiers() {
        Data index = getData(CAHIERS);
        if(index == null) {return null;}
        if(index instanceof DataObject) {return (DataObject) index;}
        DataObject copie = new DataObject();
        copie.putAll(index);
        putData(CAHIERS, copie);
        return copie;
    }

    private DataObject getOuCreerIndexCahiers() {
        DataObject index = getIndexCahiers();
        if(index != null) {return index;}
        index = new DataObject();
        index.putElement(CAHIERS_ACTIF, ID_CAHIER_INITIAL);
        index.putElement(CAHIERS_PROCHAIN_ID, "1");
        index.putElement(CAHIERS_NOM + ID_CAHIER_INITIAL, DEFAULT_NOTEBOOK_NAME);
        index.putElement(CAHIERS_MATIERE + ID_CAHIER_INITIAL, DEFAULT_SUBJECT_NAME);
        putData(CAHIERS, index);
        return index;
    }

    private static DataCahier enCahier(Data donnees) {
        if(donnees == null) {return null;}
        if(donnees instanceof DataCahier) {return (DataCahier) donnees;}
        DataCahier cahier = new DataCahier();
        cahier.putAll(donnees);
        return cahier;
    }

    private static String nettoyer(String texte) {
        return texte == null ? "" : texte.trim().replaceAll("\\s+", " ");
    }

    private static int entier(String valeur, int defaut) {
        try {return Integer.parseInt(valeur);} catch(NumberFormatException ex) {return defaut;}
    }

    public String[] getTitres(String cahier) {
        return getCahier(cahier).getTitres();
    }

    public void setTitreElement(String cahier, int i, String titre) {
        getCahier(cahier).setTitre(i, titre);
    }

    /** Renvoie le nom de la classe suivie (6ème, 5ème, etc) **/
    public String getClasse() {
        return Traducteur.getListeClasses()[getNiveau()];
    }

    public void updateVersion(int i) {
        if(getVersion()<i) {setVersion(i);}
    }

    public int nbChapitres(String cahier) {
        return getCahier(cahier).nbChapitres();
    }
}
