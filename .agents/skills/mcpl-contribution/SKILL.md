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
After a rebase or a change of base, inspect the full diff against the new target. Repeat the affected tests.

## Implement the fix

- Use [mcpl-protocol-audit](../mcpl-protocol-audit/SKILL.md) to establish the behavior before editing a codec.
- Reuse named constants for sentinel values. Keep matching read and write helpers together and inspect all callers.
- For frequently changing IDs, look for an existing generator in [mappings-generator](https://github.com/GeyserMC/mappings-generator).
  Update the source of generated data. Account for gaps in IDs before relying on enum order.
- Check whether constructors, setters, and Lombok methods can create invalid states. For example, changing a section coordinate alone can invalidate absolute block positions.
- Remove obsolete API paths that preserve incorrect semantics. Identify downstream callers and explain how to migrate them.
  If a caller needs a separate fix, link the companion change when available.

## Select a regression test

Start with the existing packet test. Choose an input that fails before the fix and demonstrates a difference a caller can observe.
Explain unusual setup, such as a loop that forces a palette resize. Skip assertions that only repeat a getter or constant.

Prefer a GameTest against the matching server for changing limits, registry IDs, and other release-specific behavior.
If that environment is unavailable, state what remains untested. Avoid copying a release's entire packet into a byte fixture.

Run `./gradlew :protocol:test` with Java 21 for protocol changes. Run `./gradlew :protocol:build` for the full protocol build.
Use [mcpl-pr-description](../mcpl-pr-description/SKILL.md) to prepare the review draft.
