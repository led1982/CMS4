package com.company.cms4.service;

import com.company.cms4.dto.DocumentDtos.TocItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class MarkdownRenderingService {
    public RenderedMarkdown render(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return new RenderedMarkdown("", List.of());
        }
        var toc = extractToc(markdown);
        var html = new StringBuilder();
        boolean inCode = false;
        boolean inTable = false;
        for (String rawLine : markdown.split("\\R", -1)) {
            String line = rawLine.stripTrailing();
            if (line.startsWith("```")) {
                if (inCode) {
                    html.append("</code></pre>");
                    inCode = false;
                } else {
                    html.append("<pre><code>");
                    inCode = true;
                }
                continue;
            }
            if (inCode) {
                html.append(escape(line)).append('\n');
                continue;
            }
            if (line.startsWith("|") && line.endsWith("|")) {
                if (!inTable) {
                    html.append("<table><tbody>");
                    inTable = true;
                }
                if (line.replace("|", "").replace("-", "").replace(":", "").isBlank()) {
                    continue;
                }
                html.append("<tr>");
                for (String cell : line.substring(1, line.length() - 1).split("\\|")) {
                    html.append("<td>").append(escape(cell.trim())).append("</td>");
                }
                html.append("</tr>");
                continue;
            }
            if (inTable) {
                html.append("</tbody></table>");
                inTable = false;
            }
            if (line.isBlank()) {
                continue;
            }
            int headingLevel = headingLevel(line);
            if (headingLevel > 0) {
                String title = line.substring(headingLevel).trim();
                html.append("<h").append(headingLevel).append(" id=\"").append(slugify(title)).append("\">")
                    .append(escape(title))
                    .append("</h").append(headingLevel).append(">");
            } else if (line.matches("^\\d+\\.\\s+.*")) {
                html.append("<p>").append(escape(line)).append("</p>");
            } else {
                html.append("<p>").append(escape(line)).append("</p>");
            }
        }
        if (inTable) {
            html.append("</tbody></table>");
        }
        if (inCode) {
            html.append("</code></pre>");
        }
        return new RenderedMarkdown(html.toString(), toc);
    }

    public List<TocItem> extractToc(String markdown) {
        var toc = new ArrayList<TocItem>();
        for (String line : markdown.split("\\R")) {
            int level = headingLevel(line);
            if (level > 0) {
                String title = line.substring(level).trim();
                toc.add(new TocItem(slugify(title), title, level));
            }
        }
        return toc;
    }

    private int headingLevel(String line) {
        int level = 0;
        while (level < line.length() && line.charAt(level) == '#') {
            level++;
        }
        return level > 0 && level <= 6 && line.length() > level && line.charAt(level) == ' ' ? level : 0;
    }

    private String slugify(String value) {
        String slug = value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9가-힣]+", "-").replaceAll("^-|-$", "");
        return slug.isBlank() ? "section" : slug;
    }

    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public record RenderedMarkdown(String html, List<TocItem> toc) {
    }
}
