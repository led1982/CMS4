package com.company.cms4.unit;

import com.company.cms4.service.MarkdownRenderingService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MarkdownRenderingServiceTest {
    private final MarkdownRenderingService service = new MarkdownRenderingService();

    @Test
    void rendersHeadingsTablesCodeBlocksAndTableOfContents() {
        var rendered = service.render("""
            # Title

            | A | B |
            | - | - |
            | 1 | 2 |

            ```text
            example
            ```
            """);

        assertThat(rendered.html()).contains("<h1 id=\"title\">Title</h1>", "<table>", "<pre><code>");
        assertThat(rendered.toc()).hasSize(1);
        assertThat(rendered.toc().get(0).title()).isEqualTo("Title");
    }
}
