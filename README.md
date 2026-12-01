# Custom Menu Swaps (Regex)

A fork of [geheur/More-menu-entry-swaps](https://github.com/geheur/More-menu-entry-swaps) that adds regular expressions to every text rule: custom swaps, shift swaps, hotkey swaps, custom hides and ground item sort. It is meant to be sideloaded, not installed from the Plugin Hub.

## Regex syntax

Wrap any part of a rule in slashes to make it a regex. Parts without slashes keep the original `*` wildcard behaviour, so existing rules work unchanged.

```
use,/grimy .* -> (?!tool leprechaun).*/
/withdraw-(1|5|10)/,/[a-z ]{1,30}/
noted:/.*(ranarr|snapdragon) seed/,500
```

- Matching is case-insensitive and must cover the whole text (like `Matcher.matches()`), so use `.*` for "contains".
- Commas inside `/…/` do not split the line. A regex ends at the first `/` followed by a comma or the end of the line, and `\/` never ends it.
- A line with an invalid regex is skipped and a warning is written to `~/.runelite/logs/client.log`; the other lines still load.
- The ground item sort `noted:` / `unnoted:` prefix goes before the regex.

## Building

```
./gradlew jar                                            # uses repo.runelite.net
./gradlew jar -PruneliteLibs=$HOME/.runelite/repository2  # offline, against the launcher's jars
```

The jar lands in `build/libs/`. `-PruneliteLibs` needs a full `runelite-api` jar in that folder: the launcher only ships `runelite-api-*-runtime.jar`, which leaves out constant classes such as `ItemID`, so the build fails without it.

## Sideloading

Copy the jar to `~/.runelite/sideloaded-plugins/`. RuneLite only loads that folder in developer mode, and only when the client is not started by the official launcher, so run it from a development build (or a client that supports sideloading) with the JVM flag `-ea` and the client flag `--developer-mode`. Turn off the Plugin Hub "Custom Menu Swaps" first: both use the same config group, so your existing rules carry over, but both define the same plugin class, so running them together will conflict.

## Upstream instructions
[Click here](https://github.com/geheur/More-menu-entry-swaps/wiki/Custom-swaps) for some examples of swaps and [here](https://github.com/geheur/More-menu-entry-swaps/wiki/Ground-Item-Sort) for some examples of ground item sorting.

## Plugin description
This plugin can:
- Swap menu entries based on the text they contain. This means you can swap menu entries that runelite's menu entry swapper won't, or in ways that it can't such as prioritizing one menu entry over another.
- Hide menu entries entirely.
- Re-order ground items.
- Has customizable hotkeys for certain swaps such withdraw/deposit in the bank, fairy ring, and occult altar.
