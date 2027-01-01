import assert from 'node:assert/strict';
import {
  identity, create, commit, read, fixture, ticket, issue, claim, disconnect
} from './emulator.mjs';
import { pair, resolvePending } from './connection.mjs';

const owner = await fixture();
const child = 'concurrent', name = 'Test';
const profile = 'children/'+child;
const make = slot => ticket(child, String(slot));
const ok = async (actor,writes) => assert.equal(await commit(actor,writes),200);
const status = async (actor,path,n) => assert.equal((await read(actor,path)).status,n);
await ok(owner, [create(profile,{name,active:true})]);

async function race(left, right) {
  const users = await Promise.all([identity(), identity()]);
  const invitations = [left,right];
  const result = await Promise.all(users.map((u,i) => commit(u,claim(u,invitations[i],name))));
  assert.equal(result.filter(n => n===200).length, 1);
  const win=result.indexOf(200), lose=1-win;
  assert.ok([403,409].includes(result[lose]),'expected contention or refusal');
  await status(users[win],profile,200);
  await status(users[lose],profile,403);
  await status(owner,'devices/'+users[lose].uid,404);
  const slot = await read(owner, profile+'/slots/'+left.slot);
  assert.equal(slot.data.fields.uid.stringValue,users[win].uid);
  return users[win];
}

const shared=make(1);
await ok(owner,[issue(shared)]);
const first=await race(shared,shared);
console.log('PASS 7 concurrent claims for one invitation have a single winner');

const left=make(2), right=make(2);
await ok(owner,[issue(left), issue(right)]);
const second=await race(left,right);
await status(first,profile,200);
console.log('PASS 8 two valid invitations for the same slot cannot overwrite a session');

const third=await identity(), next=make(3);
await ok(owner,[issue(next)]);
const offline = async () => { throw new TypeError('offline'); };
assert.equal(await pair(third,next,name,offline),'PENDING');
assert.equal(await resolvePending(third,next,name,offline),'PENDING');
await status(owner,'devices/'+third.uid,404);
const lostReply = async (...args) => {
  await ok(...args);
  throw new TypeError('reply lost');
};
assert.equal(await pair(third,next,name,lostReply),'PENDING');
assert.equal(await resolvePending(third,next,name),'CONNECTED');
assert.equal(await resolvePending(third,make(3),name),'DENIED');
assert.equal(await resolvePending(third,next,'Wrong'),'DENIED');
assert.equal(await pair(third,next,name),'DENIED');
console.log('PASS 9 offline and lost reply require server confirmation of the original request');

const fourth=await identity(), fifth=await identity(), sixth=await identity();
const four=make(4), five=make(5), spare=make(5);
await ok(owner,[issue(four),issue(five),issue(spare)]);
assert.equal(await pair(fourth,four,name),'CONNECTED');
assert.equal(await pair(fifth,five,name),'CONNECTED');
assert.equal(await pair(sixth,spare,name),'DENIED');
for (const n of [1,2,3,4,5,6]) assert.equal(await commit(owner,[issue(make(n))]),403);
assert.equal((await read(owner,profile+'/slots')).data.documents.length,5);
for (const u of [first,second,third,fourth,fifth]) await status(u,profile,200);
await status(sixth,profile,403);
console.log('PASS 10 five active devices cannot be exceeded, even with an older invitation');

await ok(owner,disconnect(third,next));
assert.equal(await resolvePending(third,next,name),'DENIED');
const replacement=make(3);
await ok(owner,[issue(replacement)]);
assert.equal(await pair(sixth,replacement,name),'CONNECTED');
assert.equal(await resolvePending(third,next,name),'DENIED');
await status(third,profile,403);
await status(sixth,profile,200);
console.log('PASS 11 revocation takes priority over an earlier successful pairing');
