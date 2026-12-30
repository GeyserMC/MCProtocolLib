---
name: mcpl-protocol-audit
description: Compare MCProtocolLib packets with vanilla Java Edition. Use to investigate codec mismatches, handler behavior, release regressions, or suspected differences from generated schemas.
---

# Audit a packet against Java Edition

1. Record the branch, commit, and `minecraftVersion` from `MinecraftCodec`. Identify the connection state, packet direction, and registration.
2. Trace the sender, encoder, decoder, and handler for that version. Record separately what vanilla sends, accepts, and acts on.
   A receiver can support a value that the normal client never sends. A sender can decide whether to send an event before the handler sees it.
3. Compare field order, types, conversions, and conditional branches with MCProtocolLib. Follow shared helpers and defaults.
   Before indexing an enum, try values outside its range. Trace whether the handler rejects, ignores, or maps them to a fallback.
   Check for gaps between valid IDs. An unused parameter can still matter to a proxy that forwards the packet.
   Pick distinct values from the [regression patterns](references/regression-patterns.md) that expose the suspected difference.
4. Test each direction independently when possible. Decode vanilla output with MCProtocolLib and feed MCProtocolLib output to the vanilla reader.
   Compare the resulting values and remaining bytes. For a handler bug, also inspect the resulting state.
   Record whether forwarding preserves the original bytes or writes a canonical value. Check the effect on downstream consumers.
   Follow unknown inputs through decoding and forwarding. A null result can serialize as a valid action.
   For optional fields, compare absence with a present sentinel through construction, equality, hashing, builder copies, and encoding.
   Check whether Lombok uses a getter that collapses distinct values.
   An MCProtocolLib round trip alone can hide a symmetric mistake.
5. For a suspected regression, compare the same code in the last working and first affected releases.
   Narrow the interval with intermediate releases. If the boundary is unknown, name only the releases you inspected.
   Use [mcsrc-links](../mcsrc-links/SKILL.md) to cite each version.

Treat generated schemas, other libraries, and automated findings as leads. Resolve disagreements against the matching vanilla implementation or a reproducible run.
Distinguish a wire mismatch from a misleading API name or a downstream translation error.
Trace the actual consumer before claiming a Geyser impact.

Report the smallest triggering input, expected and actual results, source links, and verification limits.
Separate reproduced failures from source-only findings and unresolved hypotheses. Check existing fixes before recommending a new PR.
