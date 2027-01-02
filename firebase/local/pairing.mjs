import assert from 'node:assert/strict';
import {
  identity, create, patch, commit, read, fixture, expiredFixture,
  ticket, issue, cancel, claim, disconnect
} from './emulator.mjs';

const owner = await fixture();
const [a,b,c,outsider] = await Promise.all([identity(), identity(), identity(), identity(true)]);
const child = 'alfa', name = 'Alfa';
const profile = 'children/'+child;
const invite = ticket(child,'1');
const device = u => 'devices/'+u.uid;
const ok = async (actor,writes) => assert.equal(await commit(actor,writes),200);
const denied = async (actor,writes) => assert.equal(await commit(actor,writes),403);
const status = async (actor,path,n) => assert.equal((await read(actor,path)).status,n);

await ok(owner, [create(profile,{name,active:true}),create('children/beta',{name:'Beta',active:true})]);
await denied(outsider,[issue(invite)]);
await denied(a,[issue(invite)]);
await denied(owner,[issue(ticket(child,'6'))]);
await denied(owner,[issue(ticket('absent','2'))]);
await denied(owner,[issue(ticket(child,'1'),new Date(Date.now()-1000))]);
await denied(owner,[issue({...invite,code:'1234'})]);
await denied(owner,[issue(ticket(child,'1'),new Date(Date.now()+3600000))]);
await ok(owner,[issue(invite)]);
await denied(owner,[patch('invites/'+invite.code,{issuedAt:new Date(Date.now()+10000)})]);
console.log('PASS only server-issued 300-second invites, no client extension');
for (const path of ['invites', 'invites/'+invite.code, 'devices', profile, 'children', profile+'/slots']) {
  await status(a,path,403);
}
await status(null,profile,403);
console.log('PASS 1 owner invitation, slot range, expiry and private collections');

const writes = claim(a,invite,name);
for (let mask=1; mask<7; ++mask) {
  await denied(a,writes.filter((_,i) => mask & (1<<i)));
}
await denied(b,writes);
await denied(outsider,claim(outsider,invite,name));
await denied(a,claim(a,invite,'Wrong'));
await denied(a,claim(a,ticket(child,'1'),name));
await denied(a,claim(a,{...invite,child:'beta'},'Beta'));
await denied(a,claim(a,{...invite,slot:'2'},name));
const tampered = structuredClone(writes);
tampered[1].update.fields.role = {stringValue:'OWNER'};
await denied(a,tampered);
await status(owner,device(a),404);
await status(owner,profile+'/slots/1',404);
console.log('PASS 2 all partial writes, wrong identity, name, code, target and role rejected');

await ok(a,writes);
await status(a,profile,200);
await status(a,'children/beta',403);
await status(a,device(a),200);
await status(b,device(a),403);
await denied(a,writes);
await denied(b,claim(b,invite,name));
await denied(owner,[cancel(invite)]);
await denied(a,[patch(profile,{name:'Other'})]);
assert.equal((await read(a,profile)).data.fields.name.stringValue,name);
console.log('PASS 3 one-time pairing and own profile only');

const expired=ticket(child,'2'), cancelled=ticket(child,'2');
await expiredFixture(expired);
await ok(owner,[issue(cancelled)]);
await ok(owner,[cancel(cancelled)]);
for (const t of [expired,cancelled]) await denied(b,claim(b,t,name));
await status(owner,device(b),404);
console.log('PASS 4 expired and cancelled invitations leave no device');

const second=ticket(child,'2');
await ok(owner,[issue(second)]);
await ok(b,claim(b,second,name));
const revoke=disconnect(a,invite);
await denied(a,revoke);
for (const write of revoke) await denied(owner,[write]);
await ok(owner,revoke);
await status(a,profile,403);
await status(a,device(a),403);
await status(b,profile,200);
await denied(owner,[patch(device(a),{active:true})]);
const again=ticket(child,'1');
await ok(owner,[issue(again)]);
await denied(a,claim(a,again,name));
await ok(c,claim(c,again,name));
await status(a,profile,403);
await status(c,profile,200);
console.log('PASS 5 selective revocation, stale token blocked and free slot reused by new UID');

const outstanding=ticket(child,'3');
await ok(owner,[issue(outstanding)]);
await ok(owner,[patch(profile,{active:false})]);
for (const u of [b,c]) await status(u,profile,403);
const fresh=await identity();
await denied(fresh,claim(fresh,outstanding,name));
await denied(owner,[issue(ticket(child,'3'))]);
await status(owner,profile,200);
console.log('PASS 6 disabled profile blocks sessions and pending invitation, owner retains access');
