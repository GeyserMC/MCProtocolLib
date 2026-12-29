---
name: mcpl-pr-description
description: Draft or revise an MCProtocolLib pull request description. Use for PR bodies that explain a protocol change, its impact on callers, and the supporting Java Edition source.
---

# Draft an MCProtocolLib pull request description

Save the draft outside the tracked files and give the contributor its full path.
Leave publication and edits on GitHub to the contributor.

Read the diff against the target branch. Use [PR #948](https://github.com/GeyserMC/MCProtocolLib/pull/948) as an example.
Write short paragraphs without headings, a list of changed files, or a testing checklist.

1. Start with the affected version, packet, and field. For an encoding change, give the old and new formats.
2. Link each Java Edition claim to the code that supports it. Use [mcsrc-links](../mcsrc-links/SKILL.md) for the target version.
   When you describe a change between releases, link both versions. Use Mojang names such as `Class#method` or `Class.FIELD` as link text.
   Use bullets if one codec handles several related fields.
3. Give an input that triggered the bug, the value MCProtocolLib read or wrote, and the effect on the receiver.
   Link a downstream issue when available. Only name affected servers or proxies if you reproduced the problem or traced their code.
4. Explain the fix. For a public API change, name the affected methods and tell callers how to migrate.
5. Mention another affected branch only if you inspected it. End with a short, accurate disclosure of any AI assistance.

Omit steps that do not apply. If the evidence leaves a question open, state the limit or omit the claim.
Avoid tests tied to a single release's packet IDs. Describe a reproducible failure or a real server test when it helps explain the fix.
