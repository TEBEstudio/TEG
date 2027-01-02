import assert from 'node:assert/strict';
import { identity, create, read, commit, fixture, remove, nonce } from './emulator.mjs';

const parent = await fixture(), stranger = await fixture(), child = await identity();
const path = 'family/current', id = nonce();
function draft(revision, events, extra = {}) {
  const write = create(path,{uid:parent.uid,id,schema:24,revision,digest:nonce()+nonce(),...extra});
  const list = values => ({arrayValue:{values:values.map(value=>({mapValue:{fields:{value:{stringValue:value}}}}))}});
  write.update.fields.links = list([]);
  write.update.fields.tables = {mapValue:{fields:{family:list(['Example']),children:list([]),events:list(events)}}};
  write.updateTransforms = [{fieldPath:'updated',setToServerValue:'REQUEST_TIME'}];
  return write;
}
assert.equal((await read(parent,path)).status,404);
const first = draft(1,[]);
for (const user of [null,child,stranger]) assert.equal(await commit(user,[first]),403);
assert.equal(await commit(parent,[first]),200);
assert.equal(await commit(parent,[draft(1,[])]),403);
for (const user of [null,child,stranger]) assert.equal((await read(user,path)).status,403);
assert.equal((await read(parent,'family')).status,403);
assert.equal((await read(parent,path)).status,200);
assert.equal(await commit(parent,[draft(2,['a'])]),200);
assert.equal(await commit(parent,[draft(3,['a','b'])]),200);
for (const op of [draft(4,[]),draft(4,['b','a']),draft(4,['a','c']),draft(4,['a','b'],{id:nonce()}),
    draft(5,['a','b']),draft(4,['a','b'],{uid:stranger.uid}),remove(path)]) {
  assert.equal(await commit(parent,[op]),403);
}
console.log('PASS single owner family, competing creation, revision checks and immutable ledger prefix');
