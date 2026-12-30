import assert from 'node:assert/strict';
import {test} from 'node:test';

// In-memory fake, not Firebase, not production persistence or security.
class FakeStore {
  budget = 1;
  records = new Map();
  attempts = 0;
  loseResponse = false;
  async submit(id, payload) {
    this.attempts++;
    if (this.records.has(id)) {
      if (this.records.get(id) !== payload) throw Object.assign(new Error('conflict'), {code:'ALREADY_EXISTS'});
      return;
    }
    if (!this.budget) throw Object.assign(new Error('simulated quota'), {code:'RESOURCE_EXHAUSTED'});
    this.budget--;
    this.records.set(id,payload);
    if(this.loseResponse) { this.loseResponse=false; throw Object.assign(new Error('response lost'),{code:'UNAVAILABLE'}); }
  }
}
class Probe {
  drafts = new Map();
  blocked = false;
  busy = false;
  constructor(store) { this.store=store; }
  add(id,payload) {
    if(this.drafts.has(id) && this.drafts.get(id)!==payload) throw new Error('conflicting draft');
    this.drafts.set(id,payload);
  }
  async send(id) {
    if(this.blocked || this.busy) return 'BLOCKED';
    if(!this.drafts.has(id)) return 'NO_DRAFT';
    this.busy=true;
    try {
      await this.store.submit(id,this.drafts.get(id));
      this.drafts.delete(id);
      return 'CONFIRMED';
    } catch(e) {
      if(e.code==='RESOURCE_EXHAUSTED') {this.blocked=true;return 'QUOTA_BLOCKED';}
      if(e.code==='UNAVAILABLE') return 'UNKNOWN';
      return 'FAILED';
    } finally { this.busy=false; }
  }
  resumeAfterExplicitCheck() {this.blocked=false;}
}
test('quota refusal preserves draft and stops repeated submissions',async()=>{
  const store=new FakeStore(), probe=new Probe(store);
  probe.add('op-1','synthetic-1'); probe.add('op-2','synthetic-2');
  assert.equal(await probe.send('op-1'),'CONFIRMED');
  assert.equal(await probe.send('op-2'),'QUOTA_BLOCKED');
  assert.equal(probe.drafts.get('op-2'),'synthetic-2');
  assert.equal(store.records.size,1);
  assert.equal(await probe.send('op-2'),'BLOCKED');
  assert.equal(store.attempts,2);
  store.budget=1;probe.resumeAfterExplicitCheck();
  assert.equal(await probe.send('op-2'),'CONFIRMED');
  assert.equal(probe.drafts.size,0);
  assert.equal(store.records.size,2);
  assert.equal(store.attempts,3);
});
test('lost acknowledgement then retry with same ID commits once',async()=>{
  const store=new FakeStore(),probe=new Probe(store);
  store.loseResponse=true;probe.add('op-3','synthetic-3');
  assert.equal(await probe.send('op-3'),'UNKNOWN');
  assert.equal(probe.drafts.size,1);
  assert.equal(store.records.size,1);
  assert.equal(await probe.send('op-3'),'CONFIRMED');
  assert.equal(store.records.size,1);
  assert.equal(store.budget,0);
  assert.equal(probe.drafts.size,0);
});
test('parallel submit is blocked and changed payload cannot reuse ID',async()=>{
  const store=new FakeStore(),probe=new Probe(store);
  probe.add('op-4','original');
  assert.throws(()=>probe.add('op-4','changed'));
  const [a,b]=await Promise.all([probe.send('op-4'),probe.send('op-4')]);
  assert.equal(a,'CONFIRMED');assert.equal(b,'BLOCKED');
  assert.equal(store.attempts,1);
  probe.add('op-4','changed');
  assert.equal(await probe.send('op-4'),'FAILED');
  assert.equal(store.records.get('op-4'),'original');
  assert.equal(probe.drafts.get('op-4'),'changed');
});
