package com.dairy.util;

/**
 * Utility for escaping HTML special characters to prevent Cross-Site Scripting (XSS).
 */
public class HtmlUtil {

	/**
	 * Sanitizes a string for safe display in HTML content or attribute values.
	 */
	public static String escapeHtml(String input) {
		if (input == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder(input.length() + 16);
		for (int i = 0; i < input.length(); i++) {
			char c = input.charAt(i);
			switch (c) {
				case '&':
					sb.append("&amp;");
					break;
				case '<':
					sb.append("&lt;");
					break;
				case '>':
					sb.append("&gt;");
					break;
				case '"':
					sb.append("&quot;");
					break;
				case '\'':
					sb.append("&#x27;");
					break;
				default:
					sb.append(c);
			}
		}
		return sb.toString();
	}
}
