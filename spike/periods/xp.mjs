// Reference model only. Acceptance provenance must be enforced by trusted storage.
export const DEFAULT_THRESHOLDS=Object.freeze([0,10,25,50,100,200,350,500,750,1000]);
export function validateThresholds(values){
 if(!Array.isArray(values)||values.length!==10||values[0]!==0||values.some((v,i)=>!Number.isSafeInteger(v)||v<0||(i>0&&v<=values[i-1])))throw new RangeError('thresholds');
 return [...values];
}
export function level(xp,thresholds=DEFAULT_THRESHOLDS){
 if(!Number.isSafeInteger(xp)||xp<0)throw new RangeError('xp');
 return validateThresholds(thresholds).filter(v=>v<=xp).length;
}
export class XpReference {
 #seen=new Set(); #xp=0;
 get xp(){return this.#xp;}
 accept({executionId,accepted,enabled}){
  if(typeof executionId!=='string'||!executionId.trim()||typeof accepted!=='boolean'||typeof enabled!=='boolean')throw new TypeError('event');
  if(!accepted||this.#seen.has(executionId))return false;
  if(enabled&&this.#xp===Number.MAX_SAFE_INTEGER)throw new RangeError('xp overflow');
  this.#seen.add(executionId);
  if(enabled)this.#xp++;
  return enabled;
 }
}
export const CRITERIA=Object.freeze(['FIRST_TASK','TASK_COUNT','WORK_TIME','EARNED_POINTS','SAVINGS_BALANCE','GOAL_COMPLETED','LOAN_REPAID','MANUAL']);
export class BadgeReference {
 #earned=new Map();
 award({childId,definitionId,criterion,confirmed,enabled,qualified,rewardPoints=0}){
  if(typeof childId!=='string'||!childId.trim()||typeof definitionId!=='string'||!definitionId.trim()||!CRITERIA.includes(criterion)||![confirmed,enabled,qualified].every(x=>typeof x==='boolean')||!Number.isSafeInteger(rewardPoints)||rewardPoints<0||rewardPoints>1000000)throw new TypeError('badge');
  const key=JSON.stringify([childId,definitionId]);
  if(!confirmed||!enabled||!qualified||this.#earned.has(key))return false;
  this.#earned.set(key,{rewardPoints,rewardState:rewardPoints?'PENDING':'NONE',reviewRequired:false});
  return true;
 }
 get(childId,definitionId){const b=this.#earned.get(JSON.stringify([childId,definitionId]));return b?{...b}:null;}
 decideReward(childId,definitionId,approve){
  if(typeof approve!=='boolean')throw new TypeError('decision');
  const b=this.#earned.get(JSON.stringify([childId,definitionId]));
  if(!b||b.rewardState!=='PENDING')return false;
  b.rewardState=approve?'APPROVED':'REJECTED';return true;
 }
 review(childId,definitionId){const b=this.#earned.get(JSON.stringify([childId,definitionId]));if(!b)return false;b.reviewRequired=true;return true;}
}
