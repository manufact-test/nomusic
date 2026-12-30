import { readFile, readdir, stat } from "node:fs/promises";
import { createHash } from "node:crypto";
import path from "node:path";
import { fileURLToPath } from "node:url";

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const ignoredDirectories = new Set([".git", ".gradle", "build", "dist", "node_modules", "vendor"]);
const textExtensions = new Set([".cjs", ".css", ".html", ".js", ".json", ".md", ".mjs", ".php", ".ts", ".yaml", ".yml", ".kt", ".kts", ".xml", ".properties", ".py", ".crt"]);
// Two immutable owner-approved v10 HTML artifacts intentionally have no trailing LF.
// Exception is permitted ONLY for the exact Git blob bytes verified here.
// Any edit to either source (including whitespace) is rejected instead of
// silently normalizing the accepted page or weakening the global lint rules.
const immutableNoFinalNewline = new Map([
  ["website/app/Templates/site-v10.html", "ece0795ff0a007fd41f361af1838837b7efd2d71"],
  ["website/reference/v10/CELIKOM_SITE_CLEAN_v10_sanitized.html", "609a03b919454d93da1a2c23a302648b55184845"],
  // Imported immutable Android A1-495 source files: keep exact owner-accepted bytes.
  ["android/native-companion/decoded/AndroidManifest.xml", "25694429c1d50b57a4ea7decb10b1880e1f72a98"],
  ["android/yandex-web-oneclock/app/src/main/AndroidManifest.xml", "ec56e3becb7200cab24bf8676ee85a27f4f49d57"],
  ["android/yandex-web-oneclock/app/src/main/res/values/strings.xml", "fbeabab591f2204230a0e7797bde21228dadcf54"],
  ["android/yandex-web-oneclock/app/src/main/res/xml/network_security.xml", "97aaf1dca76fc8e11a8ce8172e16178bd53d3a90"],
  ["android/yandex-web-oneclock/gradle.properties", "ca684b2b315b6184b34b877edb4d92dc23318c8c"]
]);
// Exact reviewed Git blobs contain only OpenSSH format delimiters and
// synthetic parser test data, never a credential. Exempt ONLY the PEM
// delimiter detector for these immutable bytes; all other secret checks
// still apply, and any source edit requires a new explicit review.
const publicPemFormatFixtures = new Map([
  [".github/scripts/floki-windows-intake-parse-connection.py", "125bbbd36ec3b635b23a2182549c9fe12f0c6471"],
  [".github/scripts/tests/floki-windows-intake-parse-connection.test.py", "30c1b3511d0cf191b7e3913f0bf6491493ed9ee4"]
]);
const secretPatterns = [
  /-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----/,
  /\bghp_[A-Za-z0-9]{30,}\b/,
  /\bgithub_pat_[A-Za-z0-9_]{40,}\b/,
  /\bAKIA[0-9A-Z]{16}\b/,
  /\bsk-[A-Za-z0-9]{32,}\b/
];

async function walk(directory) {
  const files = [];
  for (const entry of await readdir(directory, { withFileTypes: true })) {
    if (entry.isDirectory() && ignoredDirectories.has(entry.name)) continue;
    const absolute = path.join(directory, entry.name);
    if (entry.isDirectory()) files.push(...await walk(absolute));
    else files.push(absolute);
  }
  return files;
}

const failures = [];
const files = await walk(root);
for (const file of files) {
  const info = await stat(file);
  if (info.size > 5 * 1024 * 1024) failures.push(`${path.relative(root, file)} exceeds 5 MiB`);
  const relative = path.relative(root, file);
  if ([".env", "id_rsa", "id_ed25519"].includes(path.basename(file)) || /\.(?:p12|pfx|jks|keystore)$/.test(file)) {
    failures.push(`${relative} must not contain private configuration or signing material`);
  }
  if (!textExtensions.has(path.extname(file))) continue;

  const source = await readFile(file, "utf8");
  if (source.includes("\r\n")) failures.push(`${relative} uses CRLF`);
  if (source.length > 0 && !source.endsWith("\n")) {
    const exactGitBlob = createHash("sha1")
      .update(`blob ${Buffer.byteLength(source, "utf8")}\0`)
      .update(source, "utf8")
      .digest("hex");
    if (immutableNoFinalNewline.get(relative.split(path.sep).join("/")) !== exactGitBlob) {
      failures.push(`${relative} has no final newline`);
    }
  }
  if (source.includes("\0")) failures.push(`${relative} contains a NUL byte`);
  for (const pattern of secretPatterns) {
    if (!pattern.test(source)) continue;
    if (pattern === secretPatterns[0]) {
      const exactGitBlob = createHash("sha1")
        .update(`blob ${Buffer.byteLength(source, "utf8")}\0`)
        .update(source, "utf8")
        .digest("hex");
      if (publicPemFormatFixtures.get(relative.split(path.sep).join("/")) === exactGitBlob) continue;
    }
    failures.push(`${relative} matches a forbidden credential pattern`);
  }
  if (file.endsWith(".json")) {
    try {
      JSON.parse(source);
    } catch (error) {
      failures.push(`${relative} is invalid JSON: ${error.message}`);
    }
  }
}

const forbiddenFiles = [".env", "id_rsa", "id_ed25519"];
for (const name of forbiddenFiles) {
  const info = await stat(path.join(root, name)).catch(() => null);
  if (info) failures.push(`${name} must not be committed`);
}

if (failures.length) {
  throw new Error(`Repository lint failed:\n- ${failures.join("\n- ")}`);
}

console.log(`Repository lint passed for ${files.length} files.`);
