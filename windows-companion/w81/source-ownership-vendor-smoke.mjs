import fs from 'node:fs';
import {asarSources} from './automatic-compatibility.mjs';
import {inspectVendorHookContract,smokeVendorSourceOwnership} from './vendor-hook-contract.mjs';
if(process.argv.length!==3)throw Error('W216_VENDOR_ASAR_REQUIRED');
const result=await smokeVendorSourceOwnership(inspectVendorHookContract(asarSources(fs.readFileSync(process.argv[2]))));
console.log('W216_REAL_SIGNED_VENDOR_SOURCE_OWNERSHIP_PASS',JSON.stringify(result));
