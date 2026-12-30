// Pure reference validators; no trusted-service or UI claim.
export function text(value,max,{trim=false,required=false}={}){
 if(typeof value!=='string'||!Number.isSafeInteger(max)||max<1)throw new TypeError('text');
 const normalized=(trim?value.trim():value).normalize('NFC');
 if(/[\uD800-\uDFFF]/u.test(normalized))throw new RangeError('unpaired surrogate');
 const length=[...normalized].length;
 if(length>max||(required&&length===0))throw new RangeError('text length');
 return normalized;
}
export const name=v=>text(v,100,{trim:true,required:true});
export const description=v=>text(v,2000);
export const comment=v=>text(v,1000);
