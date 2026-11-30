package com.recipehub.util;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/**
 * Utilities for safely rendering user-controlled values in JSP views.
 * HTML encoding prevents markup injection; URL validation is handled separately.
 */
public final class HtmlUtil {

    private HtmlUtil() {
    }

    /** Encodes a value for use in HTML text or a quoted HTML attribute. */
    public static String escapeHtml(Object value) {
        if (value == null) {
            return "";
        }

        String text = String.valueOf(value);
        StringBuilder escaped = new StringBuilder(text.length() + 16);

        for (int i = 0; i < text.length(); i++) {
            switch (text.charAt(i)) {
                case '&' -> escaped.append("&amp;");
                case '<' -> escaped.append("&lt;");
                case '>' -> escaped.append("&gt;");
                case '\"' -> escaped.append("&quot;");
                case '\'' -> escaped.append("&#x27;");
                default -> escaped.append(text.charAt(i));
            }
        }

        return escaped.toString();
    }

    /**
     * Allows same-application absolute paths and HTTPS image URLs only.
     * Unsafe, malformed, protocol-relative, or unsupported URLs fall back to a
     * local image supplied by the application.
     */
    public static String safeImageUrl(String value, String contextPath) {
        String safeContextPath = (contextPath == null || contextPath.isBlank())
                ? ""
                : contextPath;
        String fallback = safeContextPath + "/images/pasta.svg";

        if (value == null || value.isBlank()) {
            return fallback;
        }

        String candidate = value.trim();
        if (containsControlCharacter(candidate) || candidate.indexOf('\\') >= 0) {
            return fallback;
        }

        try {
            URI uri = new URI(candidate);
            if (uri.isAbsolute()) {
                String scheme = uri.getScheme() == null
                        ? ""
                        : uri.getScheme().toLowerCase(Locale.ROOT);
                if ("https".equals(scheme)
                        && uri.getHost() != null
                        && uri.getUserInfo() == null) {
                    return candidate;
                }
                return fallback;
            }

            // Relative URLs must be rooted inside this application, never //host.
            if (!candidate.startsWith("/") || candidate.startsWith("//")) {
                return fallback;
            }

            String path = uri.getPath();
            if (path == null || path.isBlank()) {
                return fallback;
            }

            String normalizedContext = safeContextPath.endsWith("/")
                    ? safeContextPath.substring(0, safeContextPath.length() - 1)
                    : safeContextPath;
            boolean insideApplicationImages = path.startsWith(normalizedContext + "/images/")
                    || path.startsWith("/images/");

            if (!insideApplicationImages || hasTraversalSegment(path)
                    || containsEncodedTraversal(candidate)) {
                return fallback;
            }

            return candidate;
        } catch (URISyntaxException e) {
            return fallback;
        }
    }

    private static boolean containsControlCharacter(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isISOControl(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTraversalSegment(String path) {
        for (String segment : path.split("/")) {
            if (".".equals(segment) || "..".equals(segment)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsEncodedTraversal(String value) {
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.contains("%2e") || lower.contains("%2f") || lower.contains("%5c");
    }
}
