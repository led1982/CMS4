import { marked } from "marked";

export function renderSafeMarkdown(markdown?: string) {
  const html = marked.parse(markdown ?? "") as string;
  return sanitizeHtml(html);
}

function sanitizeHtml(html: string) {
  return html
    .replace(/<script[\s\S]*?>[\s\S]*?<\/script>/gi, "")
    .replace(/\s+on[a-z]+\s*=\s*"[^"]*"/gi, "")
    .replace(/\s+on[a-z]+\s*=\s*'[^']*'/gi, "")
    .replace(/\s+(href|src)\s*=\s*"javascript:[^"]*"/gi, ' $1="#" data-blocked-url="true"')
    .replace(/\s+(href|src)\s*=\s*'javascript:[^']*'/gi, " $1=\"#\" data-blocked-url=\"true\"");
}
