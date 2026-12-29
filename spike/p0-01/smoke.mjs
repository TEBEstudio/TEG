import assert from 'node:assert/strict';
const project = 'demo-teg-p001';
assert.equal(process.env.FIRESTORE_EMULATOR_HOST, '127.0.0.1:8080');
assert.equal(process.env.FIREBASE_AUTH_EMULATOR_HOST, '127.0.0.1:9099');
const auth = await fetch('http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/accounts:signUp?key=demo-key', {
  method:'POST', headers:{'Content-Type':'application/json'}, body:JSON.stringify({returnSecureToken:true})
});
assert.equal(auth.status, 200);
const identity = await auth.json();
assert.ok(identity.localId && identity.idToken);
const url = 'http://127.0.0.1:8080/v1/projects/' + project + '/databases/(default)/documents/probes/synthetic';
const headers = {'Content-Type':'application/json', Authorization:'Bearer '+identity.idToken};
const write = await fetch(url,{method:'PATCH',headers,body:JSON.stringify({fields:{probe:{booleanValue:true}}})});
assert.equal(write.status,403);
const read = await fetch(url,{headers});
assert.equal(read.status,403);
console.log(JSON.stringify({project,anonymousAuth:'PASS',authenticatedWriteDenied:'PASS',authenticatedReadDenied:'PASS',cloudRequests:0,scope:'local smoke only; G01 remains incomplete'}));
