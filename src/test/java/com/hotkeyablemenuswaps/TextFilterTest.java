package com.hotkeyablemenuswaps;

import java.util.Arrays;
import java.util.Collections;
import java.util.regex.PatternSyntaxException;
import org.junit.Assert;
import org.junit.Test;

public class TextFilterTest
{
	@Test
	public void splitsPlainFieldsLikeStringSplit()
	{
		Assert.assertEquals(Arrays.asList("use", "cannonball -> dwarf*"), TextFilter.splitFields("use, cannonball -> dwarf*"));
		Assert.assertEquals(Collections.singletonList("walk here"), TextFilter.splitFields("walk here,"));
		Assert.assertEquals(Arrays.asList("take", "", "attack"), TextFilter.splitFields("take,,attack"));
		Assert.assertEquals(Collections.emptyList(), TextFilter.splitFields(","));
	}

	@Test
	public void keepsCommasInsideRegexParts()
	{
		Assert.assertEquals(Arrays.asList("use", "/a{1,3}/", "x"), TextFilter.splitFields("use,/a{1,3}/,x"));
		Assert.assertEquals(Arrays.asList("/(a|b),c/", "*"), TextFilter.splitFields("/(a|b),c/ , *"));
		// A slash inside the regex that is not followed by a comma does not end it.
		Assert.assertEquals(Arrays.asList("/1/2, 3/", "x"), TextFilter.splitFields("/1/2, 3/,x"));
		// An escaped slash never ends the regex.
		Assert.assertEquals(Arrays.asList("/a\\/,b/"), TextFilter.splitFields("/a\\/,b/"));
	}

	@Test
	public void unterminatedRegexFallsBackToPlainSplitting()
	{
		Assert.assertEquals(Arrays.asList("/abc", "def"), TextFilter.splitFields("/abc,def"));
	}

	@Test
	public void regexMatchesWholeTextCaseInsensitively()
	{
		TextFilter f = TextFilter.parse("/grimy .* -> (?!tool leprechaun).*/");
		Assert.assertEquals(MatchType.REGEX, f.getType());
		Assert.assertTrue(f.matches("grimy ranarr weed -> bank booth"));
		Assert.assertTrue(f.matches("GRIMY RANARR WEED -> BANK BOOTH"));
		Assert.assertFalse(f.matches("grimy ranarr weed -> tool leprechaun"));
		Assert.assertFalse(f.matches("clean grimy ranarr weed -> bank booth"));
	}

	@Test
	public void regexIsNotLowercased()
	{
		// Lowercasing would turn \D (non-digit) into \d (digit).
		TextFilter f = TextFilter.parse("/prayer potion\\(\\D\\)/");
		Assert.assertFalse(f.matches("prayer potion(4)"));
		Assert.assertTrue(f.matches("prayer potion(x)"));
	}

	@Test(expected = PatternSyntaxException.class)
	public void invalidRegexThrows()
	{
		TextFilter.parse("/grimy (/");
	}

	@Test
	public void plainPartsKeepWildcardBehaviour()
	{
		Assert.assertEquals(MatchType.EQUALS, TextFilter.parse("Bank").getType());
		Assert.assertTrue(TextFilter.parse("Bank").matches("bank"));
		Assert.assertEquals(MatchType.STARTS_WITH, TextFilter.parse("cow*").getType());
		Assert.assertEquals(MatchType.WILDCARD, TextFilter.parse("prayer*(4)").getType());
		Assert.assertTrue(TextFilter.parse("prayer*(4)").matches("prayer potion(4)"));
		// Regex metacharacters in plain parts are literal.
		Assert.assertFalse(TextFilter.parse("a.c*x").matches("abcx"));
		Assert.assertSame(TextFilter.ANY, TextFilter.parse("*"));
		Assert.assertSame(TextFilter.ANY, TextFilter.parse(null));
		// A lone slash is not a regex.
		Assert.assertEquals(MatchType.EQUALS, TextFilter.parse("/").getType());
	}
}
