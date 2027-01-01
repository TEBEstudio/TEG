// Reuse the Android debug implementation on the JVM. No Firebase credentials in process arguments.
import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import { existsSync } from 'node:fs';
import { delimiter, resolve } from 'node:path';
import { fixture, identity, create, issue, commit, read, project } from './emulator.mjs';
import { pair, resolvePending } from './connection.mjs';

const libs = ['debug','debugUnitTest'].map(dir => resolve('../../android/app/build/tmp/kotlin-classes',dir));
libs.push(process.env.TEG_KOTLIN_STDLIB);
assert.ok(libs.every(path => path && existsSync(path)), 'Run scripts/test-pairing.ps1 first');
function bridge(input) {
  const result = spawnSync('java',['-cp',libs.join(delimiter),'pl.tebestudio.teg.InvitationBridge'], {
    input, encoding:'utf8', timeout:15000, windowsHide:true
  });
  assert.equal(result.status,0,'JVM invitation bridge failed');
  return result.stdout;
}

const owner = await fixture(), child = await identity(), other = await identity();
const payload = bridge('ISSUE');
assert.ok(/^TEG1\.demo-teg-stage-c\.bridge\.1\.[a-f0-9]{32}$/.test(payload));
const [,,id,slot,code] = payload.split('.');
assert.equal(await commit(owner,[create('children/'+id,{name:'Alfa',active:true})]),200);
assert.equal(await commit(owner,[issue({child:id,slot,code})]),200);
assert.ok(!bridge(payload.replace(project,'demo-other-family')));
assert.ok(!bridge(payload+'.extra'));
const [target,place,secret] = bridge(payload).split('.');
const parsed = {child:target,slot:place,code:secret};
assert.equal(await pair(child,parsed,'Alfa'),'CONNECTED');
assert.equal(await resolvePending(child,parsed,'Alfa'),'CONNECTED');
assert.equal(await pair(other,parsed,'Alfa'),'DENIED');
assert.equal((await read(other,'children/'+id)).status,403);
console.log('PASS 12 Kotlin payload through Auth and Firestore, wrong project and replay rejected');
