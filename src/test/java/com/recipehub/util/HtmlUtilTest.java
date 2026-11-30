package com.recipehub.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HtmlUtilTest {

    @Test
    void escapeHtmlEncodesMarkupSensitiveCharacters() {
        String input = "<script>alert(\"x\") & 'y'</script>";

        assertEquals(
                "&lt;script&gt;alert(&quot;x&quot;) &amp; &#x27;y&#x27;&lt;/script&gt;",
                HtmlUtil.escapeHtml(input)
        );
    }

    @Test
    void escapeHtmlHandlesNullAndOrdinaryText() {
        assertEquals("", HtmlUtil.escapeHtml(null));
        assertEquals("Creamy Garlic Pasta", HtmlUtil.escapeHtml("Creamy Garlic Pasta"));
    }

    @Test
    void safeImageUrlAllowsApplicationImageAndHttpsUrl() {
        assertEquals(
                "/recipehub/images/pasta.svg",
                HtmlUtil.safeImageUrl("/recipehub/images/pasta.svg", "/recipehub")
        );
        assertEquals(
                "https://images.example.test/recipe.png",
                HtmlUtil.safeImageUrl("https://images.example.test/recipe.png", "/recipehub")
        );
    }

    @Test
    void safeImageUrlFallsBackForUnsafeOrInvalidValues() {
        String fallback = "/recipehub/images/pasta.svg";

        assertEquals(fallback, HtmlUtil.safeImageUrl(null, "/recipehub"));
        assertEquals(fallback, HtmlUtil.safeImageUrl("javascript:alert(1)", "/recipehub"));
        assertEquals(fallback, HtmlUtil.safeImageUrl("//evil.example/image.png", "/recipehub"));
        assertEquals(fallback, HtmlUtil.safeImageUrl("/recipehub/images/../secret.txt", "/recipehub"));
        assertEquals(fallback, HtmlUtil.safeImageUrl("data:image/svg+xml,<svg/>", "/recipehub"));
    }
}
