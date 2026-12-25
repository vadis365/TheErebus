# The Erebus

Don't read me. I'm shy.

## Issue tracker - tags

Only use one tag from each of the following categories:

### Issue types

**New feature** - addition of a feature

**Enhancement** - medium or large improvement of existing feature

**Tweak** - small improvement of existing feature

**Task** - informative messages, ideas, requests (that may concern existing issues)

**Bug** - feature that does not work as intended

### Issue priorities

**Major** - important task to prioritize

### Issue statuses

**Invalid** - lack of information, invalid request




---

guide to "Destinations Update" by dSmith. Remove when we're done

Everything in classes is marked with "- dSmith" in comments, and, overall, i try to put a lot of comments right now



[ConfigHandler.java:](https://github.com/phD-Smth/Erebus-1.7-Destinations/blob/main/src/main/java/erebus/core/handler/configs/ConfigHandler.java)
- makes a new config category, and four new variables in it

[TeleporterErebus.java:](https://github.com/phD-Smth/Erebus-1.7-Destinations/blob/main/src/main/java/erebus/world/teleporter/TeleporterErebus.java)
- none? Should i replace L39 with anything?

[TeleporterHandler.java:](https://github.com/phD-Smth/Erebus-1.7-Destinations/blob/main/src/main/java/erebus/world/teleporter/TeleporterHandler.java)
- L32 - In "transferToOverworld", replaced "0" with "ConfigHandler.INSTANCE.backAgainID"
- L54 - ...not sure what it does, but also replaced 0 with backAgainID
- L80 - Removed a forced crash when some dimension from config is not one of the default
- L100-102, L119 - this fixes the portal not spawning in the correct exit dimension

[ErebusPortal.java:](https://github.com/phD-Smth/Erebus-1.7-Destinations/blob/main/src/main/java/erebus/block/ErebusPortal.java)
- L88 - replaced the "entity.dimID == (0||1)" with a check from the "ConfigHandler.INSTANCE.thereAndIDs" array

[GaeanKeystone.java:](https://github.com/phD-Smth/Erebus-1.7-Destinations/blob/main/src/main/java/erebus/block/GaeanKeystone.java)
- L83-L92 - an XOR check for if the dimension is in white/blacklist from config. Feels like i should've put it somewhere else, in the same place the portal checks when a portal is invalid? Im also not sure what are all the "return true/false" used for, i may have flipped something?

[mcmod.info:](https://github.com/phD-Smth/Erebus-1.7-Destinations/blob/main/src/main/resources/mcmod.info)
- Version number update



Hickups:
- Should L39 in TeleporterErebus.java be replaced with something? 



- Move ErebusDimensionID to Destinations?
- Rename Destinations to anything?
