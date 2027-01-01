import assert from 'node:assert/strict';
import { commit, create } from './emulator.mjs';

// The emulator owner privilege is confined to this desktop fixture.
export async function provision(password) {
  assert.ok(/^[A-Za-z0-9]{8,40}$/.test(password), 'Use a disposable test password (8-40 letters/digits)');
  const response = await fetch('http://127.0.0.1:19099/identitytoolkit.googleapis.com/v1/accounts:signUp?key=demo-key', {
    method:'POST', redirect:'error', signal:AbortSignal.timeout(15000),
    headers:{'Content-Type':'application/json'},
    body:JSON.stringify({email:'owner@example.invalid', password, returnSecureToken:true})
  });
  assert.equal(response.status,200,'Expected an empty Auth emulator');
  const { localId, idToken } = await response.json();
  assert.ok(localId && idToken);
  assert.equal(await commit({token:'owner'},[create('owners/'+localId,{fixture:true})]),200);
  assert.equal(await commit({token:idToken},[create('children/lab-alfa',{name:'Alfa',active:true})]),200);
}
