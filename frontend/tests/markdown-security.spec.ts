import { describe, expect, it } from "vitest";
import { renderSafeMarkdown } from "../src/utils/safeMarkdown";

describe("safe markdown rendering", () => {
  it("removes scripts and blocks javascript urls", () => {
    const html = renderSafeMarkdown("[bad](javascript:alert(1))<script>alert('x')</script><img src=x onerror=\"alert(1)\">");

    expect(html).not.toContain("<script");
    expect(html).not.toContain("javascript:");
    expect(html).not.toContain("onerror");
  });
});
