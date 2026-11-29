import test from "node:test";
import assert from "node:assert/strict";
import {readFileSync} from "node:fs";

// The customer feed is promoted by Floki mirror + customer timer, not synchronously by Actions.
test("Windows customer HTTPS verification tolerates delayed signed promotion", () => {
  const workflow = readFileSync(".github/workflows/windows-stable-signed-release.yml", "utf8");
  const section = workflow.split("  verify_customer_stable:\n", 2)[1];
  assert.ok(section, "customer verification job missing");
  const timeout = Number(section.match(/    timeout-minutes: (\\d+)/)?.[1]);
  const attempts = Number(section.match(/for attempt in \\$\\(seq 1 (\\d+)\\); do/)?.[1]);
  assert.ok(timeout >= 30 && timeout <= 45, "verification job must outlive eventual mirror promotion");
  assert.ok(attempts >= 80 && attempts <= 120, "wait must span mirror/publisher timer lag");
  assert.match(section, /cmp -s "\\$p\\/latest\\.json" "\\$p\\/public-latest\\.json"/);
  assert.match(section, /cmp -s "\\$p\\/latest\\.json\\.sig" "\\$p\\/public-latest\\.json\\.sig"/);
  assert.match(section, /sha256sum -c/);
  assert.match(section, /PUBLIC_CUSTOMER_STABLE_LATEST_NOT_PROMOTED/);
});
