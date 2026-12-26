# The Erebus

Don't read me. I'm shy.

## Publishing to CurseForge

Create a local `.env` file in the project root with `CURSEFORGE=your_api_token`.
Git ignores this file. Regular builds work without it.

Update `CHANGELOG.md`, `mod_version` and `release_type` (`alpha`, `beta` or `release`) before publishing.
Run `./gradlew releaseCurseForge --dry-run` to check the task list or `./gradlew releaseCurseForge` to build and upload the jar.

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
