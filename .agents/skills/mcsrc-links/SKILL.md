---
name: mcsrc-links
description: Generate versioned mcsrc.dev links to Java Edition classes, methods, and line ranges for Minecraft 26.1 and later. Use when citing vanilla behavior in a review, PR description, or code comment.
---

# Link to Java Edition source

Read `minecraftVersion` in `MinecraftCodec` on the target branch.
For a release comparison, repeat the lookup for the previous version.
The helper uses unobfuscated client classes from 26.1 onward.

Use Node.js 22 or later and npm. From the repository root, install the helper dependencies once.

```sh
npm ci --ignore-scripts --prefix .agents/skills/mcsrc-links/scripts
```

Run the helper from the same directory. Replace the version, class, and method with the ones you need.

```sh
node .agents/skills/mcsrc-links/scripts/mcsrc.mjs 26.4.1 net.minecraft.network.protocol.game.ClientboundLevelEventPacket write --lines
```

- Omit the method for a class link. Use this for a field declaration.
- Quote nested class names such as `'net.minecraft.core.dispenser.DispenseItemBehavior$5'`. Use `'<init>'` for constructors.
- For overloads, select the link with the matching parameter types.
- Prefer the method link. Add `--lines` for a second link that covers the declaration and body.

Read the linked code before you cite it. Use only line ranges that the helper prints.
If the range differs from mcsrc.dev, use the method link. Other decompilers can give different line numbers.

The first method lookup downloads the client JAR from Mojang.
The helper caches the JAR and local Vineflower output under `~/.cache/mcsrc-links/<version>/`.
Keep these files local. To test the helper without a download, run `npm test --prefix .agents/skills/mcsrc-links/scripts`.
