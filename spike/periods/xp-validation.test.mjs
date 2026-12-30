import test from 'node:test';
import assert from 'node:assert/strict';
import {name,description,comment} from './validation.mjs';
import {DEFAULT_THRESHOLDS,level,validateThresholds,XpReference,BadgeReference,CRITERIA} from './xp.mjs';
test('R03 text NFC, code points, limits and trim',()=>{
 assert.equal(name('  e\u0301  '),'é');assert.equal(name('😀'.repeat(100)).length,200);
 assert.throws(()=>name('😀'.repeat(101)));assert.throws(()=>name('   '));
 assert.throws(()=>name('\ud800'));assert.equal(description('a'.repeat(2000)).length,2000);assert.throws(()=>comment('a'.repeat(1001)));
});
test('AC-R-18 threshold and acceptance-time XP, replay and no backfill',()=>{
 const x=new XpReference();
 for(let i=0;i<9;i++)assert.equal(x.accept({executionId:'e'+i,accepted:true,enabled:true}),true);
 assert.equal(level(x.xp),1);
 assert.equal(x.accept({executionId:'e9',accepted:false,enabled:true}),false);
 assert.equal(x.accept({executionId:'e9',accepted:true,enabled:true}),true);
 assert.equal(level(x.xp),2);
 assert.equal(x.accept({executionId:'e9',accepted:true,enabled:true}),false);
 assert.equal(x.accept({executionId:'off',accepted:true,enabled:false}),false);
 assert.equal(x.accept({executionId:'off',accepted:true,enabled:true}),false);
 assert.equal(x.xp,10);assert.throws(()=>validateThresholds([0,10,10,50,100,200,350,500,750,1000]));
 const changed=[...DEFAULT_THRESHOLDS];changed[1]=11;assert.equal(level(x.xp,changed),1);assert.equal(x.xp,10);
});
test('AC-R-17 criterion catalog, one badge per definition, reward decision and review',()=>{
 const b=new BadgeReference();assert.equal(CRITERIA.length,8);
 for(const criterion of CRITERIA){
 const e={childId:'child',definitionId:criterion,criterion,confirmed:true,enabled:true,qualified:true,rewardPoints:5};
 assert.equal(b.award({...e,confirmed:false}),false);assert.equal(b.award({...e,enabled:false}),false);assert.equal(b.award(e),true);
 assert.equal(b.award({...e,rewardPoints:10}),false);assert.equal(b.get('child',criterion).rewardPoints,5);
 assert.equal(b.decideReward('child',criterion,false),true);assert.equal(b.decideReward('child',criterion,true),false);
 assert.equal(b.get('child',criterion).rewardState,'REJECTED');assert.equal(b.review('child',criterion),true);assert.equal(b.get('child',criterion).reviewRequired,true);
 }
});
