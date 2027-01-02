import assert from 'node:assert/strict';
import { identity, create, patch, read, commit, fixture, ticket, issue, claim, disconnect, nonce } from './emulator.mjs';

const parent = await fixture(), one = await identity(), two = await identity(), sibling = await identity();
const child = 'sync-one', other = 'sync-two';
const profile = id => 'children/'+id;
const view = id => profile(id)+'/view/current';
const queue = user => profile(child)+'/commands/'+user.uid;
const ok = async (actor,...writes) => assert.equal(await commit(actor,writes),200);
const deny = async (actor,...writes) => assert.equal(await commit(actor,writes),403);
await ok(parent,...[child,other].map(id=>create(profile(id),{name:id,active:true})));
const signIn = async (user,id,slot) => {
  const invite=ticket(id,slot);
  await ok(parent,issue(invite));
  await ok(user,...claim(user,invite,id));
  return invite;
};
const linked=await signIn(one,child,'1');
await signIn(two,child,'2');
await signIn(sibling,other,'1');
const snapshot={stamp:nonce(),body:'{"points":9}'};
await ok(parent,create(view(child),snapshot));
for (const user of [one,two]) assert.equal((await read(user,view(child))).data.fields.body.stringValue,snapshot.body);
for (const user of [sibling,null,await identity()]) assert.equal((await read(user,view(child))).status,403);
await deny(one,patch(view(child),{body:'{"points":99}'}));
console.log('PASS isolated sibling and owner-only shared view');
const command={nonce:nonce(),stamp:snapshot.stamp,action:'START',task:'TABLE',status:'PENDING',note:''};
for (const change of [{action:'APPROVE'},{points:10},{stamp:nonce()},{status:'APPLIED'},{note:'bad'}])
  await deny(one,create(queue(one),{...command,...change}));
await deny(one,create(queue(two),command));
await deny(sibling,create(queue(sibling),command));
await ok(one,create(queue(one),command));
await deny(one,create(queue(one),{...command,nonce:nonce()}));
await deny(one,patch(queue(one),{status:'APPLIED'}));
assert.equal((await read(two,queue(one))).status,403);
assert.equal((await read(parent,queue(one))).status,200);
console.log('PASS single pending command, no approval or spoofed user');
const next={stamp:nonce(),body:'{"points":10}'};
await ok(parent,patch(queue(one),{status:'APPLIED'}),create(view(child),next));
await deny(one,create(queue(one),{...command,nonce:nonce()}));
await deny(one,create(queue(one),{...command,stamp:next.stamp}));
await ok(one,create(queue(one),{...command,nonce:nonce(),stamp:next.stamp}));
await ok(parent,...disconnect(one,linked));
assert.equal((await read(one,view(child))).status,403);
assert.equal((await read(one,queue(one))).status,403);
assert.equal((await read(two,view(child))).status,200);
await ok(parent,patch(profile(child),{active:false}));
assert.equal((await read(two,view(child))).status,403);
console.log('PASS stale state, replay, revocation and disabled profile');

const qr = ticket(other,'3'), client = await identity();
const invitation = issue(qr);
invitation.update.fields.qrOnly={booleanValue:true};
await ok(parent,invitation);
assert.equal((await read(parent,'invites/'+qr.code)).status,200);
assert.equal((await read(client,'invites/'+qr.code)).status,403);
const writes = claim(client,qr,other);
await deny(client,...writes);
delete writes[1].update.fields.name;
await ok(client,...writes);
assert.equal((await read(client,profile(other))).status,200);
console.log('PASS QR-only device linked without disclosing or typing a name');

const bank = {nonce:nonce(),stamp:next.stamp,action:'DEPOSIT',units:300,note:'Test',status:'PENDING'};
const path = profile(other)+'/commands/'+client.uid;
await ok(parent,create(view(other),next));
for (const invalid of [{units:0},{units:10000001},{note:''},{task:'PLANTS'},{action:'POSTED'},{stage:'POSTED'},
    {action:'EXCHANGE',note:'',units:10001},{action:'EXCHANGE',note:'',rate:1}]) {
  await deny(client,create(path,{...bank,...invalid}));
}
for (const action of ['DEPOSIT','WITHDRAWAL','EXCHANGE']) {
  await ok(client,create(path,{...bank,action,nonce:nonce(),note:action==='DEPOSIT'?'Test':''}));
  await deny(client,patch(path,{status:'APPLIED'}));
  await ok(parent,patch(path,{status:'REFUSED'}));
}
console.log('PASS child bank requests are bounded and cannot set rates, decisions or ledger data');
