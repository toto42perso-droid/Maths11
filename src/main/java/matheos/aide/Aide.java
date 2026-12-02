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
package matheos.aide;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * L'aide de Maths11 : un dossier de pages HTML par langue ({@code Langues/<langue>/aide}), livré avec le
 * logiciel et lu sans réseau. Le fichier {@code sommaire.txt} donne l'ordre des pages et leurs titres, une
 * page par ligne : {@code fichier.html::Titre}.
 * <p>Dans les pages, {@code {theme}} désigne le dossier des captures d'écran qui correspond au thème
 * affiché ({@code clair} ou {@code sombre}) et {@code {version}} la version du logiciel.</p>
 */
public final class Aide {

    /** Nom du dossier d'aide, dans le dossier de chaque langue. */
    public static final String DOSSIER = "aide";
    /** Fichier qui liste les pages. */
    public static final String SOMMAIRE = "sommaire.txt";
    /** Dossier de langue utilisé quand celui de la langue courante n'a pas d'aide. */
    public static final String LANGUE_DE_REPLI = "fr";

    /** Une page de l'aide. */
    public static final class Page {
        public final String fichier;
        public final String titre;
        Page(String fichier, String titre) {this.fichier = fichier; this.titre = titre;}
        @Override public String toString() {return titre;}
    }

    private static final Pattern LIEN = Pattern.compile("<a\\s[^>]*href=\"([^\"]*)\"", Pattern.CASE_INSENSITIVE);
    private static final Pattern IMAGE = Pattern.compile("<img\\s[^>]*src=\"([^\"]*)\"", Pattern.CASE_INSENSITIVE);
    private static final Pattern CORPS = Pattern.compile("<body[^>]*>(.*)</body>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private final File dossier;
    private final List<Page> pages;

    private Aide(File dossier, List<Page> pages) {
        this.dossier = dossier;
        this.pages = Collections.unmodifiableList(pages);
    }

    /**
     * Cherche le dossier d'aide d'une langue.
     * @param dossierLangues le dossier {@code Langues} du logiciel
     * @param dossierLangue le sous-dossier de la langue courante (« fr/ », « en/ »)
     * @return le dossier d'aide de cette langue, à défaut celui du français, ou null s'il n'y a pas d'aide
     */
    public static File trouver(String dossierLangues, String dossierLangue) {
        String[] essais = {dossierLangue == null ? LANGUE_DE_REPLI : dossierLangue.replace("/", "").replace("\\", ""), LANGUE_DE_REPLI};
        for(String langue : essais) {
            File d = new File(new File(dossierLangues, langue), DOSSIER);
            if(new File(d, SOMMAIRE).isFile()) {return d;}
        }
        return null;
    }

    /** Lit le sommaire d'un dossier d'aide. */
    public static Aide charger(File dossier) throws IOException {
        List<Page> pages = new ArrayList<>();
        for(String ligne : lireTexte(new File(dossier, SOMMAIRE)).split("\\r?\\n")) {
            int i = ligne.indexOf("::");
            if(ligne.startsWith("#") || i <= 0) {continue;}
            pages.add(new Page(ligne.substring(0, i).trim(), ligne.substring(i + 2).trim()));
        }
        if(pages.isEmpty()) {throw new IOException("Sommaire vide : " + new File(dossier, SOMMAIRE));}
        return new Aide(dossier, pages);
    }

    public File dossier() {return dossier;}

    public List<Page> pages() {return pages;}

    /** @return le rang de la page portée par ce fichier, ou -1 */
    public int rang(String fichier) {
        for(int i = 0; i < pages.size(); i++) {
            if(pages.get(i).fichier.equalsIgnoreCase(fichier)) {return i;}
        }
        return -1;
    }

    /** Lit une page telle qu'elle est écrite. */
    public String lire(Page page) throws IOException {
        return lireTexte(new File(dossier, page.fichier));
    }

    /**
     * Prépare une page pour l'affichage : captures d'écran du thème affiché, numéro de version.
     * @param html la page telle qu'elle est écrite
     * @param sombre vrai si l'interface est sombre
     * @param version la version du logiciel
     */
    public static String preparer(String html, boolean sombre, String version) {
        return html.replace("{theme}", sombre ? "sombre" : "clair").replace("{version}", version == null ? "" : version);
    }

    /** @return les pages dont le titre ou le texte contient tous les mots de la requête, dans l'ordre du sommaire */
    public List<Page> chercher(String requete) {
        String[] mots = simplifier(requete == null ? "" : requete).trim().split("\\s+");
        List<Page> trouvees = new ArrayList<>();
        for(Page page : pages) {
            String texte;
            try {
                texte = simplifier(page.titre + " " + texte(lire(page)));
            } catch(IOException ex) {
                continue;
            }
            boolean tous = true;
            for(String mot : mots) {
                if(!mot.isEmpty() && !texte.contains(mot)) {tous = false; break;}
            }
            if(tous) {trouvees.add(page);}
        }
        return trouvees;
    }

    /** @return le texte lisible d'une page : sans en-tête, sans balises, entités courantes décodées */
    public static String texte(String html) {
        Matcher m = CORPS.matcher(html);
        String s = m.find() ? m.group(1) : html;
        s = s.replaceAll("<[^>]*>", " ");
        s = s.replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">").replace("&laquo;", "«")
                .replace("&raquo;", "»").replace("&rarr;", "→").replace("&amp;", "&");
        return s.replaceAll("\\s+", " ").trim();
    }

    /**
     * Met un texte en minuscules sans accents, caractère par caractère : le résultat a la même longueur que
     * l'original, ce qui permet de retrouver dans le texte affiché la place d'un mot cherché.
     */
    public static String simplifier(String s) {
        StringBuilder r = new StringBuilder(s.length());
        for(int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if(c > 127) {
                String d = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD);
                if(d.length() > 1 && d.charAt(0) < 128) {c = d.charAt(0);}
                else if(c == '\u00a0' || c == '\u202f') {c = ' ';}
                else if(c == '\u2019') {c = '\'';}
            }
            r.append(Character.toLowerCase(c));
        }
        return r.toString();
    }

    /** @return les adresses des liens d'une page */
    public static List<String> liens(String html) {return extraire(LIEN, html);}

    /** @return les adresses des images d'une page */
    public static List<String> images(String html) {return extraire(IMAGE, html);}

    private static List<String> extraire(Pattern p, String html) {
        List<String> l = new ArrayList<>();
        Matcher m = p.matcher(html);
        while(m.find()) {l.add(m.group(1));}
        return l;
    }

    /** @return vrai si ce lien sort de l'aide et s'ouvre dans le navigateur */
    public static boolean estExterne(String lien) {
        String s = lien.toLowerCase(Locale.ROOT);
        return s.startsWith("http://") || s.startsWith("https://") || s.startsWith("mailto:");
    }

    private static String lireTexte(File f) throws IOException {
        try (InputStream in = new FileInputStream(f)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] tampon = new byte[8192];
            int n;
            while((n = in.read(tampon)) > 0) {out.write(tampon, 0, n);}
            String s = new String(out.toByteArray(), StandardCharsets.UTF_8);
            return s.startsWith("\ufeff") ? s.substring(1) : s;
        }
    }
}
