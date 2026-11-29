import test from "node:test";
import assert from "node:assert/strict";
import {resolveSource} from "../windows-stable-owner-artifact-source.mjs";
const old="a".repeat(40), now="b".repeat(40);
const env={GITHUB_REPOSITORY:"manufact-test/nomusic",GITHUB_REF:"refs/heads/main",
  GITHUB_SHA:now,RELEASE_VERSION:"0.24.66",RELEASE_SEQUENCE:"13",OWNER_RUN_ID:"123",
  GITHUB_EVENT_NAME:"workflow_dispatch",PRODUCTION_REQUESTED:"true"};
const run={id:123,status:"completed",conclusion:"success",event:"push",
  head_branch:"main",path:".github/workflows/windows-stable-signed-release.yml",
  repository:{full_name:env.GITHUB_REPOSITORY},head_repository:{full_name:env.GITHUB_REPOSITORY},
  head_sha:old};
const api=(r=run, ancestry={status:"ahead",merge_base_commit:{sha:old}},
  identity={version:"0.24.66",sequence:13})=>async path=>{
    if(path.startsWith("/actions/"))return r;
    if(path.startsWith("/compare/"))return ancestry;
    return {encoding:"base64",content:Buffer.from(JSON.stringify(identity)).toString("base64")};
  };
test("owner-only build can be reused only with exact source and explicit production request",async()=>{
  assert.equal(await resolveSource(env,api()),old);
  assert.equal(await resolveSource({...env,OWNER_RUN_ID:""},async()=>assert.fail()),now);
  await assert.rejects(resolveSource({...env,PRODUCTION_REQUESTED:"false"},api()));
  await assert.rejects(resolveSource(env,api({...run,event:"workflow_dispatch"})));
  await assert.rejects(resolveSource(env,api({...run,conclusion:"failure"})));
  await assert.rejects(resolveSource(env,api(run,{status:"diverged",merge_base_commit:{sha:old}})));
  await assert.rejects(resolveSource(env,api(run,undefined,{version:"0.24.66",sequence:12})));
});
