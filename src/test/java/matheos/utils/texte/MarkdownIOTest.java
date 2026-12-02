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
package matheos.utils.texte;

import org.junit.Test;
import static org.junit.Assert.assertTrue;

public class MarkdownIOTest {
    @Test
    public void importsHeadingsEmphasisAndLists() {
        String html = MarkdownIO.toHtml("# Fonctions\n\nTexte **important** et *utile*.\n\n- première\n- deuxième");
        assertTrue(html.contains("<h1>Fonctions</h1>"));
        assertTrue(html.contains("<strong>important</strong>"));
        assertTrue(html.contains("<em>utile</em>"));
        assertTrue(html.contains("<li>première</li>"));
        assertTrue(MarkdownIO.toHtml("[Maths11](https://example.org)").contains("href=\"https://example.org\""));
    }

    @Test
    public void escapesRawHtmlDuringImport() {
        String html = MarkdownIO.toHtml("<script>alert(1)</script>");
        assertTrue(html.contains("&lt;script&gt;"));
        assertTrue(!html.contains("<script>"));
    }

    @Test
    public void exportsHeadingsAndEmphasis() {
        String markdown = MarkdownIO.toMarkdown("<html><body><h2>Fractions</h2><p>Une <strong>règle</strong>.</p></body></html>");
        assertTrue(markdown.contains("## Fractions"));
        assertTrue(markdown.contains("**règle**"));
    }
}
