package com.hotkeyablemenuswaps;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * One part of a text rule (an option, a target, an item name...).
 * <p>
 * A part wrapped in slashes, e.g. {@code /grimy .+ -> (?!tool leprechaun).+/}, is a case-insensitive
 * regular expression that must match the whole text. Anything else keeps the original {@code *} wildcard
 * behaviour, so existing rules are unaffected.
 */
@Getter
@ToString(exclude = "pattern")
@EqualsAndHashCode(exclude = "pattern")
final class TextFilter
{
	static final TextFilter ANY = new TextFilter(MatchType.IGNORE, "", null);

	private final MatchType type;
	/** Lowercased literal text for the plain types; the original pattern source for WILDCARD and REGEX. */
	private final String text;
	private final Pattern pattern;

	private TextFilter(MatchType type, String text, Pattern pattern)
	{
		this.type = type;
		this.text = text;
		this.pattern = pattern;
	}

	/**
	 * @param raw one trimmed part of a rule, or null for "match anything".
	 * @throws PatternSyntaxException if the part is a regex that does not compile.
	 */
	static TextFilter parse(String raw)
	{
		if (raw == null) return ANY;
		if (isRegex(raw))
		{
			String source = raw.substring(1, raw.length() - 1);
			// Not lowercased: that would turn \S, \W, \D into \s, \w, \d.
			return new TextFilter(MatchType.REGEX, source, Pattern.compile(source, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE));
		}

		String lower = raw.toLowerCase();
		MatchType type = MatchType.getType(lower);
		if (type == MatchType.IGNORE) return ANY;
		if (type == MatchType.WILDCARD)
		{
			return new TextFilter(type, lower, Pattern.compile(MatchType.generateWildcardMatcher(lower)));
		}
		return new TextFilter(type, MatchType.removeStars(lower), null);
	}

	static boolean isRegex(String s)
	{
		return s.length() >= 2 && s.charAt(0) == '/' && s.charAt(s.length() - 1) == '/';
	}

	/** @param s text that has already been lowercased, as all menu text in this plugin is. */
	boolean matches(String s)
	{
		switch (type)
		{
			case IGNORE:
				return true;
			case EQUALS:
				return s.equals(text);
			case STARTS_WITH:
				return s.startsWith(text);
			case ENDS_WITH:
				return s.endsWith(text);
			case CONTAINS:
				return s.contains(text);
			case WILDCARD:
			case REGEX:
				return pattern.matcher(s).matches();
			default:
				throw new IllegalStateException("Unhandled match type " + type);
		}
	}

	/**
	 * Splits a rule line on commas, except commas inside a {@code /.../} regex part, so that
	 * quantifiers like {@code {1,3}} survive. Parts are trimmed, and trailing empty parts are dropped
	 * like {@link String#split(String)} does.
	 * <p>
	 * A part is a regex when its first non-space character is {@code /}. It ends at the first unescaped
	 * {@code /} that is followed only by spaces and then a comma or the end of the line, so a regex may
	 * itself contain {@code /}.
	 */
	static List<String> splitFields(String line)
	{
		List<String> fields = new ArrayList<>();
		int fieldStart = 0;
		int i = 0;
		while (i <= line.length())
		{
			int first = skipSpaces(line, i);
			if (first < line.length() && line.charAt(first) == '/')
			{
				int end = findRegexEnd(line, first + 1);
				if (end != -1)
				{
					i = skipSpaces(line, end + 1);
					// i is now at a comma or the end of the line.
				}
			}

			int comma = line.indexOf(',', i);
			if (comma == -1) comma = line.length();
			fields.add(line.substring(fieldStart, comma).trim());
			fieldStart = comma + 1;
			i = comma + 1;
		}
		while (!fields.isEmpty() && fields.get(fields.size() - 1).isEmpty())
		{
			fields.remove(fields.size() - 1);
		}
		return fields;
	}

	/** @return index of the closing slash, or -1 if the part is not a well-formed regex. */
	private static int findRegexEnd(String line, int from)
	{
		for (int i = from; i < line.length(); i++)
		{
			char c = line.charAt(i);
			if (c == '\\')
			{
				i++;
				continue;
			}
			if (c != '/') continue;

			int next = skipSpaces(line, i + 1);
			if (next == line.length() || line.charAt(next) == ',') return i;
		}
		return -1;
	}

	private static int skipSpaces(String s, int i)
	{
		while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
		return i;
	}
}
