import assert from 'node:assert/strict';
import {spawnSync} from 'node:child_process';
import {nonce} from './emulator.mjs';
import {provision} from './provision.mjs';

const pkg = 'pl.tebestudio.teg.familydev';
function adb(args, input) {
  const cmd = spawnSync('adb',['-s','emulator-5564',...args],{encoding:'utf8',input,timeout:120000});
  assert.equal(cmd.status,0,'ADB failed');
  return cmd.stdout.trim();
}
assert.equal(adb(['emu','avd','name']).split(/\r?\n/)[0].trim(),'TEGDB16');
const password = nonce();
await provision(password);
try {
  for (const port of ['18080','19099']) adb(['reverse','tcp:'+port,'tcp:'+port]);
  adb(['shell','run-as',pkg,'mkdir','-p','files']);
  adb(['shell','-T','run-as',pkg,'sh','-c',"'cat > files/emulator-owner'"],password);
  const output = adb(['shell','am','instrument','-w','-e','class',process.argv[2] === 'wizard' ? 'pl.tebestudio.teg.CloudWizardTest' : 'pl.tebestudio.teg.CloudFamilyTest',
    pkg+'.test/androidx.test.runner.AndroidJUnitRunner']);
  console.log(output);
  assert.match(output,/OK \(1 test\)/);
} finally {
  for (const port of ['18080','19099']) adb(['reverse','--remove','tcp:'+port]);
}
