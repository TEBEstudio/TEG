import assert from 'node:assert/strict';
import {
  identity, create, patch, commit, read, fixture, ticket, issue, claim, disconnect
} from './emulator.mjs';

const owner = await fixture(), child = 'restore', name = 'Test';
const path = 'children/'+child;
const submit = async (actor,writes,status=200) => assert.equal(await commit(actor,writes),status);
const access = async (actor,status) => assert.equal((await read(actor,path)).status,status);
const enable = generation => patch(path,{active:true,generation});
const disable = patch(path,{active:false});

await submit(owner,[create(path,{name,active:true})]);
const devices = await Promise.all([identity(), identity(), identity()]);
const [a,b,c] = devices;
const [first,second,unused] = ['1','5','3'].map(slot => ticket(child,slot));
await submit(owner,[first,second,unused].map(t => issue(t)));
await submit(a,claim(a,first,name));
await submit(b,claim(b,second,name));
await submit(owner,[disable]);
await access(a,403);
await access(b,403);
await submit(owner,[enable(1)],403);
await submit(owner,disconnect(a,first));
await submit(owner,[enable(1)],403);
await submit(owner,disconnect(b,second));
await submit(a,[enable(1)],403);
await submit(owner,[enable(0)],403);
await submit(owner,[enable(2)],403);
await submit(owner,[enable(1)]);
for (const u of devices) await access(u,403);
await submit(c,claim(c,unused,name),403);
await submit(owner,[issue(ticket(child,'3'))],403);
const fresh=ticket(child,'3');
await submit(owner,[issue(fresh,undefined,1)]);
await submit(c,claim(c,fresh,name));
await access(c,200);
await access(a,403);
await access(b,403);
assert.equal((await read(owner,'devices/'+a.uid)).data.fields.active.booleanValue,false);
console.log('PASS 13 re-enabling a profile requires detached devices and invalidates outstanding invitations');

const old=ticket(child,'1');
await submit(owner,[issue(old,undefined,1)]);
await submit(owner,[disable]);
await submit(owner,disconnect(c,fresh));
await submit(owner,[enable(1)],403);
await submit(owner,[enable(2)]);
const later = await identity();
await submit(later,claim(later,old,name),403);
await access(c,403);
await access(owner,200);
console.log('PASS 14 consecutive profile reactivation cannot reuse a generation');
