#!/usr/bin/env node
// Match the Vineflower build and client-only class path used by mcsrc.dev /2/ links.
import { decompile } from "@run-slicer/vf/vf.runtime.js";
import AdmZip from "adm-zip";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import { fileURLToPath } from "node:url";

const CACHE = path.join(os.homedir(), ".cache", "mcsrc-links");
const MANIFEST = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
const PRIMITIVES = { Z: "boolean", B: "byte", C: "char", S: "short", I: "int", J: "long", F: "float", D: "double", V: "void" };

// Parameter types as mcsrc writes them (src/utils/JavaDescriptors.ts): dotted, `$` kept for inner classes, `[]` per dimension.
export function paramTypes(descriptor) {
    const types = [];
    for (let i = 1; descriptor[i] !== ")";) {
        let dims = 0;
        while (descriptor[i] === "[") { dims++; i++; }
        let type;
        if (descriptor[i] === "L") {
            const end = descriptor.indexOf(";", i);
            type = descriptor.slice(i + 1, end).replaceAll("/", ".");
            i = end + 1;
        } else {
            type = PRIMITIVES[descriptor[i++]];
        }
        types.push(type + "[]".repeat(dims));
    }
    return types;
}

export function methodLink(version, owner, name, descriptor) {
    return `https://mcsrc.dev/2/${encodeURIComponent(version)}/${owner}#${encodeURIComponent(name)}(${paramTypes(descriptor).join(",")})`;
}

// Lines of a declaration in Vineflower output: back over annotations at the same indent,
// forward to the closing brace at the same indent (or the `;` of an abstract method).
export function declarationLines(lines, line) {
    const indent = lines[line - 1].match(/^ */)[0];
    let start = line;
    while (start > 1 && lines[start - 2].startsWith(indent + "@")) start--;
    let end = line;
    if (!/[;}]$/.test(lines[line - 1].trimEnd())) {
        while (end <= lines.length && !lines[end - 1].startsWith(indent + "}")) end++;
        if (end > lines.length) throw new Error(`No closing brace for declaration on line ${line}`);
    }
    return [start, end];
}

async function download(url) {
    const response = await fetch(url);
    if (!response.ok) throw new Error(`HTTP ${response.status} for ${url}`);
    return response;
}

async function clientJar(version) {
    const file = path.join(CACHE, version, "client.jar");
    if (fs.existsSync(file)) return file;
    const entry = (await (await download(MANIFEST)).json()).versions.find(v => v.id === version);
    if (!entry) throw new Error(`unknown Minecraft version ${version}`);
    // Older clients require a separate remapping step.
    if (new Date(entry.releaseTime) < new Date("2025-12-16")) throw new Error(`${version} is obfuscated; only 26.1+ is supported`);
    const { downloads } = await (await download(entry.url)).json();
    fs.mkdirSync(path.dirname(file), { recursive: true });
    const jar = Buffer.from(await (await download(downloads.client.url)).arrayBuffer());
    if (jar.length !== downloads.client.size) throw new Error("Incomplete client download");
    fs.writeFileSync(file, jar);
    return file;
}

// Cache only declarations. References to the same symbol can occur anywhere in the file.
async function decompiled(version, outer) {
    const file = path.join(CACHE, version, "declarations-vf1.12.0", outer + ".json");
    if (fs.existsSync(file)) return JSON.parse(fs.readFileSync(file, "utf8"));
    const zip = new AdmZip(await clientJar(version));
    const classes = zip.getEntries().map(e => e.entryName).filter(n => n.endsWith(".class")).map(n => n.slice(0, -6)).sort();
    if (!classes.includes(outer)) throw new Error(`${outer} is not in the ${version} client jar`);
    let content, declarations, kept;
    const collect = kind => (offset, length, declaration, owner, name, descriptor) => {
        if (declaration) declarations.push({ kind, owner, name, descriptor, offset, length });
    };
    const result = await decompile([outer], {
        source: async name => zip.getEntry(name + ".class")?.getData() ?? null,
        resources: classes,
        options: {},
        logger: { writeMessage: (level, msg) => level === "error" && console.error(msg) },
        tokenCollector: {
            start: c => { content = c; declarations = []; },
            visitMethod: collect("method"),
            visitField: collect("field"),
            visitClass: collect("class"),
            visitParameter() {}, visitLocal() {},
            end: () => { if (content !== undefined) kept = { content, declarations }; },
        },
    });
    const source = result[outer];
    if (!source || kept?.content !== source) throw new Error(`no token data for ${outer}`);
    const lineOf = offset => source.slice(0, offset).split("\n").length;
    const out = { source, declarations: kept.declarations.map(({ offset, length, ...d }) => ({
        ...d, line: lineOf(offset), token: source.slice(offset, offset + length),
    })) };
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, JSON.stringify(out));
    return out;
}

function validateTarget(version, owner) {
    if (!/^[\w][\w.-]*$/.test(version) || !/^net(?:\/[\w$]+)+$/.test(owner)) {
        throw new Error("Expected a version ID and a fully qualified Minecraft class name");
    }
}

function range(lines, d) {
    const name = d.kind === "class" || d.name === "<init>" ? d.owner.split(/[/$]/).pop() : d.name;
    if (d.token !== name || !lines[d.line - 1]?.includes(name)) {
        throw new Error(`Cannot verify ${name} at line ${d.line}`);
    }
    return d.kind === "method" ? declarationLines(lines, d.line) : [d.line, d.line];
}

export function links(data, version, owner, member) {
    const outer = owner.split("$")[0];
    const base = `https://mcsrc.dev/2/${version}/${outer}`;
    const lines = data.source.split("\n");
    const matches = data.declarations.filter(d => d.owner === owner && d.name === member);
    if (!matches.length && !member && /\$\d+$/.test(owner)) {
        throw new Error("Specify a method declared by the anonymous class");
    }
    if (!matches.length) throw new Error(`No declaration for ${owner}${member ? "#" + member : ""}`);
    return matches.map(d => {
        const [start, end] = range(lines, d);
        const line = base + "#L" + start + (end === start ? "" : "-" + end);
        const method = d.kind === "method" && outer === owner;
        return {
            url: method ? methodLink(version, owner, d.name, d.descriptor) : line,
            line,
            source: lines.slice(start - 1, end).join("\n"),
        };
    });
}

// Vineflower indents initializer continuations and aligns the closing delimiter
// with the field. Stop before a sibling even when the initializer is incomplete.
function fieldEnd(lines, first) {
    const indent = lines[first - 1].match(/^ */)[0];
    if (/[;,]$/.test(lines[first - 1].trimEnd())) return first;
    let last = first;
    while (last < lines.length) {
        const next = lines[last];
        if (!next.startsWith(indent)) break;
        const rest = next.slice(indent.length);
        if (!/^[ )}]/.test(rest)) break;
        last++;
        if (!rest.startsWith(" ") && /[;,]$/.test(rest.trimEnd())) break;
    }
    return last;
}

function validateAnchor(data, version, owner, anchor, symbol) {
    const matches = data.declarations.filter(d => {
        if (!symbol) return true;
        const type = d.owner.split("/").pop().replaceAll("$", ".");
        const name = d.kind === "class" ? type : type + "." + d.name;
        const expected = symbol[1].replaceAll("$", ".") + "." + symbol[2];
        return name === expected || name.endsWith("." + expected);
    });
    if (!anchor) {
        if (symbol && !matches.length) throw new Error("Class does not declare the labeled member");
        return;
    }
    const span = /^L(\d+)(?:-(\d+))?$/.exec(anchor);
    if (!span) {
        const url = `https://mcsrc.dev/2/${version}/${owner}#${anchor}`;
        if (!matches.some(d => d.kind === "method" && d.owner === owner &&
            methodLink(version, owner, d.name, d.descriptor) === url)) {
            throw new Error("Unknown method signature or incorrect label");
        }
        return;
    }
    const lines = data.source.split("\n");
    const start = Number(span[1]);
    const end = Number(span[2] ?? start);
    if (start < 1 || end < start || end > lines.length) throw new Error("Invalid line range");
    if (symbol && !matches.some(d => {
        const [first, last] = range(lines, d);
        if (d.kind === "field") return first <= start && end <= fieldEnd(lines, first);
        if (d.kind === "class") return first <= start && end <= declarationLines(lines, first)[1];
        return first <= start && end <= last;
    })) throw new Error("Range does not match the label");
}

async function checkGitHub(url, fetchSource) {
    const match = /^https:\/\/github\.com\/([\w.-]+\/[\w.-]+)\/blob\/([a-f0-9]{40})\/([^?#]+)(?:#L(\d+)(?:-L(\d+))?)?$/.exec(url);
    if (!match) throw new Error("Use a full commit SHA and a valid GitHub source link");
    const [, repo, sha, file, first, last] = match;
    const source = await (await fetchSource(`https://raw.githubusercontent.com/${repo}/${sha}/${file}`)).text();
    const count = source.replace(/\n$/, "").split("\n").length;
    const start = Number(first);
    const end = Number(last ?? first);
    if (first && (start < 1 || end > count || end < start)) {
        throw new Error("Invalid GitHub line range");
    }
}

export async function checkLinks(markdown, load = decompiled, fetchSource = download) {
    const failures = [];
    // Preserve the signature parentheses in Markdown destinations such as [label](...#read()).
    const pattern = /(?:\[([^\]\n]*)\]\()?(https?:\/\/(?:mcsrc\.dev\/|github\.com\/[\w.-]+\/[\w.-]+\/blob\/)(?:[^\s<>()]+|\([^()\s]*\))+)/g;
    for (const [, label, raw] of markdown.matchAll(pattern)) {
        const url = raw.replace(/[.,;:]+$/, "");
        try {
            if (url.startsWith("https://github.com/")) {
                await checkGitHub(url, fetchSource);
                continue;
            }
            const match = /^https:\/\/mcsrc\.dev\/2\/([^/]+)\/([^#]+)(?:#(.+))?$/.exec(url);
            if (!match) throw new Error("Unsupported mcsrc URL");
            const [, version, owner, anchor] = match;
            validateTarget(version, owner);
            if (owner.includes("$")) throw new Error("Use a line link in the outer class");
            const data = await load(version, owner);
            const symbol = label?.replaceAll("`", "").match(/^([\w$]+(?:\.[\w$]+)*)[#.]([\w$]+|<init>)$/);
            validateAnchor(data, version, owner, anchor, symbol);
        } catch (error) {
            failures.push(`${url} - ${error.message}`);
        }
    }
    return failures;
}

async function main(argv) {
    if (argv[0] === "--check") {
        const failures = await checkLinks(fs.readFileSync(argv[1] === "-" ? 0 : argv[1], "utf8"));
        if (failures.length) throw new Error(failures.join("\n"));
        console.log("No invalid mcsrc.dev or GitHub source links found.");
        return;
    }
    const compare = argv[0] === "--compare";
    const versions = compare ? argv.slice(1, 3) : argv.slice(0, 1);
    const [cls, member] = argv.slice(compare ? 3 : 1).filter(a => a !== "--lines");
    if (!cls) throw new Error("usage: mcsrc.mjs [--compare old] version class [member] [--lines] | --check file");
    const owner = cls.replace(/\.class$/, "").replaceAll(".", "/");
    const outer = owner.split("$")[0];
    const failures = [];
    for (const version of versions) {
        validateTarget(version, owner);
        if (!member && owner === outer && !compare) {
            console.log(`https://mcsrc.dev/2/${version}/${owner}`);
            continue;
        }
        let results;
        try {
            results = links(await decompiled(version, outer), version, owner, member);
        } catch (error) {
            failures.push(`${version} - ${error.message}`);
            continue;
        }
        for (const result of results) {
            console.log(result.url);
            if (argv.includes("--lines") && result.line !== result.url) console.log(result.line);
            if (compare) console.log(result.source);
        }
    }
    if (failures.length) throw new Error(failures.join("\n"));
}

if (process.argv[1] && fileURLToPath(import.meta.url) === path.resolve(process.argv[1])) {
    main(process.argv.slice(2)).catch(e => { console.error(e.message); process.exit(1); });
}
