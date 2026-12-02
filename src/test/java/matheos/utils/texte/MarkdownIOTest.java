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
