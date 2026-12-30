# Instructions for coding agents

## Keep the contributor in charge

Help the contributor explain what broke, why the change works, and how they tested it.
Call out tradeoffs, especially changes that affect callers of the public API.
Disclose meaningful AI assistance. Only attribute reviews and tests to people who performed them.

Before you publish a change or reply to a reviewer, give the contributor the full diff and the proposed text.
Wait for them to review the change, verify the result, and approve the wording and action.
Do not promise changes to maintainers on the contributor’s behalf.

## Verify protocol changes

Read `minecraftVersion` in [MinecraftCodec.java](protocol/src/main/java/org/geysermc/mcprotocollib/protocol/codec/MinecraftCodec.java) on the target branch.
Compare the packet with the Java Edition codec for that version.
Follow the codec into its helpers and the packet into its handler when a value has special meaning.

Check reads and writes independently. A round trip can pass when both sides swap the same two fields.
Give a concrete input that exposes the difference and explain what the receiver sees.
Use Java 21 and run `./gradlew :protocol:test` for protocol changes.
Report what you ran and what remains unverified.

## Use the repository skills

- Use [mcpl-protocol-audit](.agents/skills/mcpl-protocol-audit/SKILL.md) to investigate differences from vanilla across releases.
- Use [mcpl-contribution](.agents/skills/mcpl-contribution/SKILL.md) to choose a target branch, scope the fix, and select regression tests.
- Use [mcsrc-links](.agents/skills/mcsrc-links/SKILL.md) to link a claim to the relevant Java Edition source.
- Use [mcpl-pr-description](.agents/skills/mcpl-pr-description/SKILL.md) to draft a pull request description for the contributor to review.
