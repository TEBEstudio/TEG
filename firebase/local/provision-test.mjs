import assert from 'node:assert/strict';
import { nonce, identity, read } from './emulator.mjs';
import { provision } from './provision.mjs';

const password=nonce();
await provision(password);
async function login(secret) {
  return fetch('http://127.0.0.1:19099/identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=demo-key',{
    method:'POST', redirect:'error', signal:AbortSignal.timeout(15000),
    headers:{'Content-Type':'application/json'},
    body:JSON.stringify({email:'owner@example.invalid',password:secret,returnSecureToken:true})
  });
}
assert.equal((await login(nonce())).status,400);
const response=await login(password);
assert.equal(response.status,200);
const {idToken:token}=await response.json();
const profile=await read({token},'children/lab-alfa');
assert.equal(profile.status,200);
assert.equal(profile.data.fields.name.stringValue,'Alfa');
assert.equal((await read(await identity(),'children/lab-alfa')).status,403);
console.log('PASS 15 isolated desktop fixture, temporary owner login and unpaired child refusal');
