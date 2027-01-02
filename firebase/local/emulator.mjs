// Emulator-only integration test helpers. Never resolve a user-supplied host.
import assert from 'node:assert/strict';
import { randomBytes } from 'node:crypto';

export const project = 'demo-teg-stage-c';
assert.equal(process.env.FIRESTORE_EMULATOR_HOST, '127.0.0.1:18080');
assert.equal(process.env.FIREBASE_AUTH_EMULATOR_HOST, '127.0.0.1:19099');
assert.equal(process.env.GCLOUD_PROJECT, project);

const root = 'projects/' + project + '/databases/(default)/documents';
const base = 'http://127.0.0.1:18080/v1/' + root;
const auth = 'http://127.0.0.1:19099/identitytoolkit.googleapis.com/v1/accounts:signUp?key=demo-key';
const json = {'Content-Type': 'application/json'};

export const nonce = () => randomBytes(16).toString('hex');
export async function identity(adult = false) {
  const account = adult ? {email: nonce() + '@example.invalid', password: nonce()} : {};
  const r = await fetch(auth, {method:'POST', redirect:'error', signal:AbortSignal.timeout(15000), headers:json,
    body:JSON.stringify({...account, returnSecureToken:true})});
  assert.equal(r.status, 200);
  const {localId:uid, idToken:token} = await r.json();
  assert.ok(uid && token);
  return {uid, token};
}

const fields = obj => Object.fromEntries(Object.entries(obj).map(([k,v]) => [k,
  v instanceof Date ? {timestampValue:v.toISOString()} :
  typeof v === 'number' ? {integerValue:String(v)} :
  typeof v === 'boolean' ? {booleanValue:v} : {stringValue:v}]));
export const create = (path, data) => ({update:{name:root+'/'+path, fields:fields(data)}});
export const patch = (path, data) => ({...create(path,data), updateMask:{fieldPaths:Object.keys(data)}});
export const remove = path => ({delete:root+'/'+path});

async function request(actor, path, body) {
  const r = await fetch(base + path, {redirect:'error', signal:AbortSignal.timeout(15000), method:body ? 'POST' : 'GET',
    headers: actor ? {...json, Authorization:'Bearer '+actor.token} : json,
    body:body ? JSON.stringify(body) : undefined});
  // Do not copy tokens, codes or raw server diagnostics to test reports.
  return {status:r.status, data:r.ok ? await r.json() : null};
}
export const commit = async (actor,writes) => (await request(actor, ':commit', {writes})).status;
export const read = (actor,path) => request(actor, '/'+path);

// Only this fixture uses emulator administration. All operations under test use Auth-issued tokens.
export async function fixture() {
  const owner = await identity(true);
  assert.equal(await commit({token:'owner'},[create('owners/'+owner.uid, {fixture:true})]),200);
  return owner;
}
export async function expiredFixture(invitation) {
  assert.equal(await commit({token:'owner'}, [issue(invitation, new Date(Date.now()-301000))]),200);
}
export const ticket = (child, slot) => ({child, slot, code:nonce()});
export const issue = ({child,slot,code}, issuedAt, generation = 0) => {
  const write = create('invites/'+code, {child,slot,status:'OPEN',generation,...(issuedAt ? {issuedAt} : {})});
  if (!issuedAt) write.updateTransforms = [{fieldPath:'issuedAt',setToServerValue:'REQUEST_TIME'}];
  return write;
};
export const cancel = ({code}) => patch('invites/'+code,{status:'REVOKED'});
export const claim = ({uid}, {child,slot,code}, name) => [
  patch('invites/'+code,{status:'USED',uid}),
  create('devices/'+uid,{child,slot,code,name,active:true}),
  create('children/'+child+'/slots/'+slot,{uid,code})
];
export const disconnect = ({uid},{child,slot}) => [
  patch('devices/'+uid,{active:false}), remove('children/'+child+'/slots/'+slot)
];
