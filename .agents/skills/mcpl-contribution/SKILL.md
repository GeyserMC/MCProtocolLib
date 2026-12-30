---
name: mcpl-contribution
description: Plan, implement, or review an MCProtocolLib change. Use for branch selection, PR scope, public API migrations, codec conventions, and regression tests.
---

# Prepare an MCProtocolLib change

## Choose the base and scope

Search open and merged PRs by packet, field, and symptom. Inspect the code on `master` and the relevant feature branch.
If a fix already exists, identify the commit and the branches that still need it. Avoid a duplicate PR.
If the bug affects the release on `master`, consider that branch first. Keep newer protocol changes on their feature branch.

Group changes that need each other to work. Split fixes that a maintainer can review and merge independently.
Read inline comments and review summaries even after approval. An approval can still ask for a change.
For related PRs, compare the files they touch. Simulate merging overlapping pairs against the current base with `git merge-tree`.
Check the combined build too. Two changes can merge cleanly and still disagree about a method signature.
Keep each fix in one PR and keep unrelated branches independently mergeable.
After updating the branch, inspect the diff against the current target. Adapt callers and fixtures to upstream changes and rerun affected tests.

## Implement the fix

- Use [mcpl-protocol-audit](../mcpl-protocol-audit/SKILL.md) to establish the behavior before editing a codec.
- Reuse named constants for sentinel values. Pair read and write helpers. Search for other packets that encode the same value.
  For example, a player name limit can apply to login, profiles, and player list updates.
- Put exact-match and fallback rules in the lookup that owns them. Pass the original value before any lossy conversion.
- Follow nearby NBT listener conventions. If an absent key and a null result mean the same thing, read the value once.
- When a decoder already has a collection, let the constructor take one defensive copy. Preserve the required order and equality semantics.
- Check [mappings-generator](https://github.com/GeyserMC/mappings-generator) for generated constants, even inside handwritten packet classes.
  If a generator owns the data, prepare a companion change for the same Minecraft version.
  Run `./gradlew runMCPL` in the generator checkout and compare its output with the packet constants.
- Check whether constructors, setters, and Lombok methods can create invalid states. For example, changing a section coordinate alone can invalidate absolute block positions.
- Remove obsolete API paths that preserve incorrect semantics. Identify downstream callers and explain how to migrate them.
  If a caller needs a separate fix, link the companion change when available.

## Decide what to test

Ask what failure the test would catch and where the expected result comes from.

- For a library bug, extend the closest packet or serializer suite. Choose an input that fails before the fix.
  Test behavior directly. For example, test set membership for value equality without depending on an event that can gain its own decoder.
- For a claim about vanilla, compare with the matching codec or use a GameTest for server behavior.
  A round trip through two MCProtocolLib methods can pass when both use the same wrong encoding.
- Skip tests that only exercise Lombok accessors, repeat an enum table, or pin a release's packet IDs.
  If you lack an independent reference, describe the verification gap. Keep exploratory probes local.

Explain unusual fixtures, such as a loop that forces a palette resize.
Run `./gradlew :protocol:test` with Java 21 for protocol changes and `./gradlew :text-serializer-nbt:test` for text serialization.
Use `./gradlew :protocol:build` for the full protocol build.
Use [mcpl-pr-description](../mcpl-pr-description/SKILL.md) to prepare the review draft.
