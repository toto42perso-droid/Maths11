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
/*
 * Markdown import/export support for Maths11.
 * Based on the MathEOS editor data model; see LICENSE.TXT and LICENSE_FR.TXT.
 */
package matheos.utils.texte;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;

/** Small, dependency-light Markdown bridge for the editor's HTML documents. */
public final class MarkdownIO {
    private MarkdownIO() { }

    public static String toHtml(String markdown) {
        if (markdown == null || markdown.length() == 0) return "<html><body><p></p></body></html>";
        StringBuilder html = new StringBuilder("<html><body>");
        String[] lines = markdown.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        boolean inList = false;
        boolean inCode = false;
        StringBuilder code = new StringBuilder();
        for (String line : lines) {
            if (line.startsWith("```")) {
                if (inCode) {
                    html.append("<pre><code>").append(escape(code.toString())).append("</code></pre>");
                    code.setLength(0);
                    inCode = false;
                } else {
                    if (inList) { html.append("</ul>"); inList = false; }
                    inCode = true;
                }
                continue;
            }
            if (inCode) { code.append(line).append('\n'); continue; }
            Matcher item = Pattern.compile("^\\s*[-*+]\\s+(.+)$").matcher(line);
            if (item.matches()) {
                if (!inList) { html.append("<ul>"); inList = true; }
                html.append("<li>").append(inline(item.group(1))).append("</li>");
                continue;
            }
            if (inList) { html.append("</ul>"); inList = false; }
            if (line.trim().length() == 0) continue;
            Matcher heading = Pattern.compile("^(#{1,6})\\s+(.+)$").matcher(line);
            if (heading.matches()) {
                int level = heading.group(1).length();
                html.append("<h").append(level).append('>').append(inline(heading.group(2)))
                    .append("</h").append(level).append('>');
            } else if (line.startsWith("> ")) {
                html.append("<blockquote>").append(inline(line.substring(2))).append("</blockquote>");
            } else {
                html.append("<p>").append(inline(line)).append("</p>");
            }
        }
        if (inCode) html.append("<pre><code>").append(escape(code.toString())).append("</code></pre>");
        if (inList) html.append("</ul>");
        return html.append("</body></html>").toString();
    }

    public static String toMarkdown(String html) {
        Document document = Jsoup.parse(html == null ? "" : html);
        StringBuilder result = new StringBuilder();
        for (Node node : document.body().childNodes()) append(node, result, 0);
        return result.toString().replaceAll("\\n{3,}", "\n\n").trim() + "\n";
    }

    private static void append(Node node, StringBuilder out, int listDepth) {
        if (node instanceof TextNode) {
            out.append(((TextNode) node).text());
            return;
        }
        if (!(node instanceof Element)) return;
        Element e = (Element) node;
        String tag = e.tagName().toLowerCase();
        if (tag.matches("h[1-6]")) {
            out.append("\n").append(repeat("#", Integer.parseInt(tag.substring(1)))).append(' ');
            appendChildren(e, out, listDepth);
            out.append("\n\n");
        } else if (tag.equals("p") || tag.equals("div") || tag.equals("section")) {
            appendChildren(e, out, listDepth);
            out.append("\n\n");
        } else if (tag.equals("br")) out.append("\n");
        else if (tag.equals("strong") || tag.equals("b")) {
            out.append("**"); appendChildren(e, out, listDepth); out.append("**");
        } else if (tag.equals("em") || tag.equals("i")) {
            out.append('*'); appendChildren(e, out, listDepth); out.append('*');
        } else if (tag.equals("code")) {
            out.append('`'); appendChildren(e, out, listDepth); out.append('`');
        } else if (tag.equals("pre")) {
            out.append("\n```\n"); appendChildren(e, out, listDepth); out.append("\n```\n\n");
        } else if (tag.equals("ul") || tag.equals("ol")) {
            appendChildren(e, out, listDepth + 1); out.append('\n');
        } else if (tag.equals("li")) {
            out.append(repeat("  ", Math.max(0, listDepth - 1))).append(tag.equals("ol") ? "1. " : "- ");
            appendChildren(e, out, listDepth); out.append('\n');
        } else if (tag.equals("a")) {
            StringBuilder label = new StringBuilder();
            appendChildren(e, label, listDepth);
            String href = e.attr("href");
            if (href.length() > 0) out.append('[').append(label).append("](").append(href).append(')');
            else out.append(label);
        } else appendChildren(e, out, listDepth);
    }

    private static void appendChildren(Element element, StringBuilder out, int listDepth) {
        for (Node child : element.childNodes()) append(child, out, listDepth);
    }

    private static String inline(String input) {
        String value = escape(input);
        Matcher links = Pattern.compile("\\[([^\\]]+)\\]\\((https?://[^\\s)]+|mailto:[^\\s)]+|#[^\\s)]+)\\)").matcher(value);
        StringBuffer linked = new StringBuffer();
        while (links.find()) {
            String anchor = "<a href=\"" + links.group(2) + "\">" + links.group(1) + "</a>";
            links.appendReplacement(linked, Matcher.quoteReplacement(anchor));
        }
        links.appendTail(linked);
        value = linked.toString();
        value = replace(value, "\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");
        value = replace(value, "\\*(.+?)\\*", "<em>$1</em>");
        value = replace(value, "`([^`]+)`", "<code>$1</code>");
        return value;
    }

    private static String replace(String text, String pattern, String replacement) {
        return Pattern.compile(pattern).matcher(text).replaceAll(replacement);
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String repeat(String text, int count) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < count; i++) b.append(text);
        return b.toString();
    }
}
