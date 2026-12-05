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
package matheos;

import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;

/**
 * Le dossier images ne contient que des fichiers utilisés : chacun est cité par un thème ou par le code, et
 * chaque image citée par un thème existe. Une icône devenue inutile se supprime avec la ligne qui la citait.
 */
public class IconesTest {

    private static final Pattern IMAGE_DE_THEME = Pattern.compile("(?m)^(?:.*::)?(images/\\S+)\\s*$");

    /** Images que le code désigne par un nom calculé : les tailles de l'icône de l'application. */
    private static boolean nomCalcule(String chemin) {
        return chemin.matches("images/icons/maths11-\\d+\\.png");
    }

    private static List<Path> fichiers(String dossier, final String extension) throws IOException {
        try (Stream<Path> parcours = Files.walk(Paths.get(dossier))) {
            return parcours.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(extension)).sorted().collect(Collectors.toList());
        }
    }

    private static String lire(Path fichier) throws IOException {
        return new String(Files.readAllBytes(fichier), StandardCharsets.UTF_8);
    }

    @Test
    public void chaqueImageCiteeParUnThemeExiste() throws IOException {
        List<String> absentes = new ArrayList<>();
        int citations = 0;
        for(Path theme : fichiers("Themes", ".th")) {
            Matcher m = IMAGE_DE_THEME.matcher(lire(theme));
            while(m.find()) {
                citations++;
                if(!Files.isRegularFile(Paths.get(m.group(1)))) {absentes.add(theme.getFileName() + " : " + m.group(1));}
            }
        }
        assertTrue("les thèmes citent des images : " + citations, citations > 300);
        assertTrue("images citées par un thème mais absentes : " + absentes, absentes.isEmpty());
    }

    @Test
    public void chaqueImageEstUtilisee() throws IOException {
        StringBuilder textes = new StringBuilder();
        for(Path theme : fichiers("Themes", ".th")) {textes.append(lire(theme)).append('\n');}
        for(Path source : fichiers("src/main/java", ".java")) {textes.append(lire(source)).append('\n');}
        textes.append(lire(Paths.get(".github/workflows/build.yml")));   // l'icône de Maths11.exe
        String tout = textes.toString();

        TreeSet<String> inutiles = new TreeSet<>();
        int images = 0;
        for(Path image : fichiers("images", "")) {
            String chemin = image.toString().replace(File.separatorChar, '/');
            images++;
            if(!nomCalcule(chemin) && !tout.contains(chemin)) {inutiles.add(chemin);}
        }
        assertTrue("le dossier images est là : " + images, images > 300);
        assertTrue("images qui ne servent plus (à supprimer, ou à citer dans un thème) : " + inutiles, inutiles.isEmpty());
    }
}
