import { spawnSync } from "node:child_process";
import { mkdirSync, mkdtempSync, rmSync, writeFileSync } from "node:fs";
import os from "node:os";
import path from "node:path";
import { fileURLToPath } from "node:url";
import assert from "node:assert/strict";
import test from "node:test";
import { checkLinks, declarationLines, links, methodLink } from "./mcsrc.mjs";

test("method links distinguish overloads and preserve nested array types", () => {
    const link = descriptor => methodLink("26.3", "net/minecraft/Example", "<init>", descriptor);
    const base = "https://mcsrc.dev/2/26.3/net/minecraft/Example#%3Cinit%3E";
    assert.equal(link("()V"), base + "()");
    assert.equal(link("(I[[Lsome/Outer$Inner;[Z)V"), base + "(int,some.Outer$Inner[][],boolean[])");
});

test("line links include annotations and stop at the method boundary", () => {
    const lines = [
        "    @Override",
        "    void write() {",
        "        if (empty) {",
        "            return;",
        "        }",
        "    }",
        "    void reset() {}",
        "    abstract void read();",
    ];
    assert.deepEqual(declarationLines(lines, 2), [1, 6]);
    assert.deepEqual(declarationLines(lines, 7), [7, 7]);
    assert.deepEqual(declarationLines(lines, 8), [8, 8]);
});

const owner = "net/minecraft/Example";
const base = "https://mcsrc.dev/2/26.3/" + owner;
const data = {
    source: [
        "class Example {",
        "    static final Codec STREAM_CODEC = makeCodec();",
        "    enum State {",
        "        FIRST,",
        "        LAST;",
        "    }",
        "    Runnable task = new Runnable() {",
        "        public void run() {}",
        "    };",
        "    void read(int value) {",
        "        consume(value);",
        "    }",
        "}",
    ].join("\n"),
    declarations: [
        { kind: "field", owner, name: "STREAM_CODEC", token: "STREAM_CODEC", line: 2 },
        { kind: "class", owner: owner + "$State", token: "State", line: 3 },
        { kind: "field", owner: owner + "$State", name: "LAST", token: "LAST", line: 5 },
        { kind: "method", owner: owner + "$1", name: "run", token: "run", descriptor: "()V", line: 8 },
        { kind: "method", owner, name: "read", token: "read", descriptor: "(I)V", line: 10 },
    ],
};

test("nested types, enum constants and anonymous methods link into the outer source", () => {
    assert.equal(links(data, "26.3", owner + "$State")[0].url, base + "#L3");
    assert.equal(links(data, "26.3", owner + "$State", "LAST")[0].url, base + "#L5");
    assert.equal(links(data, "26.3", owner + "$1", "run")[0].url, base + "#L8");
    assert.equal(links(data, "26.3", owner, "STREAM_CODEC")[0].url, base + "#L2");
    assert.throws(() => links(data, "26.3", owner, "LAST"), /No declaration/);
    assert.throws(() => links({ ...data, source: "wrong" }, "26.3", owner, "read"), /Cannot verify/);
});

test("check every link including signatures, labeled subranges and bare URLs", async () => {
    const draft = [
        "[`Example#read`](" + base + "#read(int))",
        "[Example#read](" + base + "#L11)",
        "[State.LAST](" + base + "#L5)",
        base + "#L14",
        base + "$State",
        "[Example#read](" + base + "#L8-12)",
        "[Example#other](" + base + "#read(int))",
        base + "#read(boolean)",
    ].join("\n");
    const errors = await checkLinks(draft, async () => data);
    assert.deepEqual(errors.map(e => e.split(" - ")[0]), [
        base + "#L14", base + "$State", base + "#L8-12", base + "#read(int)", base + "#read(boolean)",
    ]);
});

test("compare prints both revisions and reports a missing member without hiding the other release", t => {
    const home = mkdtempSync(path.join(os.tmpdir(), "mcsrc-test-"));
    t.after(() => rmSync(home, { recursive: true, force: true }));
    for (const version of ["26.2", "26.3"]) {
        const dir = path.join(home, ".cache", "mcsrc-links", version, "declarations-vf1.12.0", "net", "minecraft");
        mkdirSync(dir, { recursive: true });
        const old = { ...data, source: data.source.replace("consume(value)", "consumeOld(value)"),
            declarations: data.declarations.filter(d => d.name !== "STREAM_CODEC") };
        writeFileSync(path.join(dir, "Example.json"), JSON.stringify(version === "26.2" ? old : data));
    }
    const compare = member => spawnSync(process.execPath, [
        fileURLToPath(new URL("mcsrc.mjs", import.meta.url)), "--compare", "26.2", "26.3", "net.minecraft.Example", member,
    ], { env: { ...process.env, HOME: home, USERPROFILE: home }, encoding: "utf8" });
    const both = compare("read");
    assert.equal(both.status, 0, both.stderr);
    assert.match(both.stdout, /26\.2.*consumeOld.*26\.3.*consume\(value\)/s);
    const missing = compare("STREAM_CODEC");
    assert.equal(missing.status, 1);
    assert.match(missing.stderr, /26\.2.*No declaration/);
    assert.match(missing.stdout, /26\.3.*#L2/);
});

test("GitHub source links require a pinned revision and an in-bounds range", async () => {
    const base = "https://github.com/GeyserMC/Geyser/blob/";
    const path = "a".repeat(40) + "/Example.java";
    const draft = [base + path + "#L1-L2", base + path + "#L3", base + "master/Example.java"].join("\n");
    const errors = await checkLinks(draft, undefined, async url => {
        assert.equal(url, "https://raw.githubusercontent.com/GeyserMC/Geyser/" + path);
        return new Response("one\ntwo\n");
    });
    assert.equal(errors.length, 2);
    assert.match(errors[0], /Invalid GitHub line range/);
    assert.match(errors[1], /commit SHA/);
});
