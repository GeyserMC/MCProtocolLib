import assert from "node:assert/strict";
import test from "node:test";
import { declarationLines, methodLink } from "./mcsrc.mjs";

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
