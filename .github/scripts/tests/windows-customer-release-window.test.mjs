import test from "node:test";
import assert from "node:assert/strict";
import {readFileSync} from "node:fs";

// Customer feed is promoted by the Floki mirror and a separate publisher timer.
test("Windows customer HTTPS verification tolerates delayed signed promotion", () => {
  const workflow = readFileSync(".github/workflows/windows-stable-signed-release.yml", "utf8");
  const section = workflow.split("  verify_customer_stable:\n", 2)[1];
  assert.ok(section, "customer verification job missing");
  assert.ok(section.includes("    timeout-minutes: 35"), "job must outlive mirror lag");
  assert.ok(section.includes("for attempt in $(seq 1 96); do"), "bounded wait must span timer lag");
  assert.ok(section.includes('cmp -s "$p/latest.json" "$p/public-latest.json"'));
  assert.ok(section.includes('cmp -s "$p/latest.json.sig" "$p/public-latest.json.sig"'));
  assert.ok(section.includes("sha256sum -c"));
  assert.ok(section.includes("PUBLIC_CUSTOMER_STABLE_LATEST_NOT_PROMOTED"));
});
