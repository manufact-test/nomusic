import {appendFileSync} from "node:fs";
import {pathToFileURL} from "node:url";
import {resolve} from "node:path";

function need(ok, code) { if (!ok) throw new Error("OWNER_ARTIFACT_" + code); }
const sha = /^[a-f0-9]{40}$/;
const version = /^(0|[1-9]\d{0,3})\.(0|[1-9]\d{0,3})\.(0|[1-9]\d{0,4})$/;
export async function resolveSource(env, api) {
  need(env.GITHUB_REPOSITORY === "manufact-test/nomusic" &&
    env.GITHUB_REF === "refs/heads/main" && sha.test(env.GITHUB_SHA), "MAIN_ONLY");
  need(version.test(env.RELEASE_VERSION ?? "") &&
    /^[1-9]\d{0,14}$/.test(env.RELEASE_SEQUENCE ?? ""), "IDENTITY_INVALID");
  const id = env.OWNER_RUN_ID ?? "";
  if (!id) return env.GITHUB_SHA;
  need(/^[1-9]\d{0,19}$/.test(id) && env.GITHUB_EVENT_NAME === "workflow_dispatch" &&
    env.PRODUCTION_REQUESTED === "true", "EXPLICIT_PROMOTION_REQUIRED");
  const run = await api("/actions/runs/" + id);
  need(String(run.id) === id && run.status === "completed" &&
    run.conclusion === "success" && run.event === "push" &&
    run.head_branch === "main" && run.path === ".github/workflows/windows-stable-signed-release.yml" &&
    run.repository?.full_name === env.GITHUB_REPOSITORY &&
    run.head_repository?.full_name === env.GITHUB_REPOSITORY &&
    sha.test(run.head_sha), "OWNER_RUN_NOT_TRUSTED");
  const source = run.head_sha;
  const ancestry = await api("/compare/" + source + "..." + env.GITHUB_SHA);
  need(["ahead","identical"].includes(ancestry.status) &&
    ancestry.merge_base_commit?.sha === source, "SOURCE_NOT_IN_MAIN");
  const config = await api("/contents/.github/release/windows-owner-build.json?ref=" + source);
  need(config.encoding === "base64" && typeof config.content === "string" &&
    config.content.length < 4096, "CONFIG_INVALID");
  const identity = JSON.parse(Buffer.from(config.content,"base64").toString("utf8"));
  need(identity.version === env.RELEASE_VERSION &&
    Number.isSafeInteger(identity.sequence) &&
    String(identity.sequence) === env.RELEASE_SEQUENCE, "SOURCE_IDENTITY_MISMATCH");
  return source;
}
if (process.argv[1] && import.meta.url === pathToFileURL(resolve(process.argv[1])).href) {
  const env = process.env;
  const api = async path => {
    const response = await fetch("https://api.github.com/repos/manufact-test/nomusic" + path, {
      headers: {Authorization: "Bearer " + env.GH_TOKEN,
        Accept: "application/vnd.github+json", "X-GitHub-Api-Version":"2022-11-28"},
      redirect: "error", signal: AbortSignal.timeout(20000)
    });
    need(response.ok, "GITHUB_API_" + response.status);
    return response.json();
  };
  const source = await resolveSource(env,api);
  appendFileSync(env.GITHUB_OUTPUT,"source_commit="+source+"\n");
  console.log("OWNER_ARTIFACT_SOURCE_VERIFIED",source);
}
