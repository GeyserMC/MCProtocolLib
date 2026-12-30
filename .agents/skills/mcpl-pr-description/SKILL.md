---
name: mcpl-pr-description
description: Draft or revise an MCProtocolLib pull request description. Use for PR bodies that explain a protocol change, its impact on callers, and the supporting Java Edition source.
---

# Draft an MCProtocolLib pull request description

Save the draft outside the tracked files and give the contributor its full path.
Leave publication and edits on GitHub to the contributor.

Read the full diff against the target branch. Follow [mcpl-contribution](../mcpl-contribution/SKILL.md) to check for existing fixes on other branches or PRs.
If the diff mixes independently reviewable fixes, flag them before drafting.
Use [PR #948](https://github.com/GeyserMC/MCProtocolLib/pull/948) as an example.
Write short paragraphs without headings, a list of changed files, or a testing checklist.

1. Lead with the crash or visible symptom when you know it. Otherwise start with the affected version, packet, and field.
   Give a triggering input, what MCProtocolLib read or wrote, and the effect on the receiver.
   If only the API changes, say that the wire format stays the same. Explain what callers gain and what migration costs them.
   If the benefit is a preference such as checking for null versus an empty string, present it as a design choice.
2. Distinguish what vanilla sends, what it accepts, and what its handler does.
   For unexpected input, explain whether forwarding preserves the original value or writes a fallback.
   Link each Java Edition claim with [mcsrc-links](../mcsrc-links/SKILL.md). Use Mojang names such as `Class#method` or `Class.FIELD`.
   For an encoding change, give the old and new formats and cite both versions. Use bullets for several related fields.
3. Link a relevant downstream issue. For Geyser impact, trace the affected caller and link the exact lines at a commit SHA.
   Distinguish a possible failure from one you reproduced. Omit speculation about servers or proxies.
4. Explain the fix. Name removed or renamed APIs, changes to null handling, and any migration callers need.
   Link any generator or downstream PRs. Mention other affected branches only after inspecting them.
5. End with an accurate disclosure of AI assistance. A PR marked ready does not establish human review.

Omit steps that do not apply. Describe a reproducer or a server test when it helps explain the fix.
Run the link helper's `--check` command on the finished draft. Read each target to make sure it supports the claim.
After a revision, remove stale draft or testing claims and repeat the link check.
Distinguish tests on this revision from earlier combined builds. Pin GitHub file links to a full commit SHA.
