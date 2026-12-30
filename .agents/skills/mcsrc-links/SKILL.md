---
name: mcsrc-links
description: Generate and check mcsrc.dev links in PR drafts and compare Java Edition declarations across Minecraft releases from 26.1 onward. Use for classes, methods, fields, and enum constants.
---

# Cite Java Edition source

Read `minecraftVersion` in `MinecraftCodec` on the target branch. The helper uses unobfuscated client classes from 26.1 onward.
Use Node.js 22 or later and npm. From the repository root, install the dependencies once.

```sh
cd .agents/skills/mcsrc-links/scripts
npm ci --ignore-scripts
```

## Locate a declaration

Run these examples from the scripts directory. Substitute the version, class, and member you need.

```sh
node mcsrc.mjs 26.4.1 net.minecraft.network.protocol.game.ClientboundLevelEventPacket write --lines
node mcsrc.mjs 26.4.1 net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket STREAM_CODEC
node mcsrc.mjs 26.4.1 'net.minecraft.world.level.block.WeatheringCopper$WeatherState' OXIDIZED
```

- Omit the member for a class link. For anonymous classes, supply a declared method.
- Quote names containing `$`. For nested types and their members, use the generated line link in the outer file.
- Use `'<init>'` for constructors. For overloads, select the matching parameter types.
- Prefer a method link when available. Add `--lines` for the method body. A field or enum link points to its declaration line.

## Compare releases

```sh
node mcsrc.mjs --compare 26.2 26.3 net.minecraft.network.protocol.game.CommonPlayerSpawnInfo write
```

The helper prints links and source excerpts in version order. It reports a missing declaration and still tries the other release.
If a codec moved or changed names, look up each replacement separately. Read both implementations before describing the change.

## Check a draft

```sh
node mcsrc.mjs --check /path/to/description.md
```

Use `--check -` to read standard input. The command checks mcsrc.dev targets against local source.
It also fetches public GitHub `blob` links from `raw.githubusercontent.com` to check commit pins and line bounds.
It exits with an error for invalid or inaccessible source links.
Use inline Markdown labels such as `Class#method` or `Class.FIELD` so it can also match line ranges to members.
For nested types, use `Outer.Inner` or `Outer.Inner#method` with an outer-file link.
A range can cover part of a field initializer or method body. Keep it within one declaration.
For unlabeled ranges the helper checks only line bounds. Read each destination to confirm the claim and inspect other sites separately.

The first source lookup downloads the client JAR from Mojang. The helper caches it and local Vineflower output under `~/.cache/mcsrc-links/<version>/`.
Keep these files local. If mcsrc.dev shows different lines, use a verified method link or omit the citation until you can resolve the difference.
Run `npm test` for offline tests.
