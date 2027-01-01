// Reproducible, destructive only to the current in-memory lab session of these dedicated AVDs.
import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import { setTimeout as sleep } from 'node:timers/promises';
import { nonce } from './emulator.mjs';
import { provision } from './provision.mjs';

const parent='emulator-5562', child='emulator-5564';
const pkg='pl.tebestudio.teg.pairing';
function adb(serial,args,input) {
  const cmd = spawnSync('adb',['-s',serial,...args],{input,encoding:'utf8',timeout:30000,windowsHide:true});
  if (cmd.status !== 0) throw new Error('ADB operation failed for '+serial);
  return cmd.stdout;
}
for (const [s,name] of [[parent,'TEGC6Owner'],[child,'TEGC6Child']]) {
  assert.ok(adb(s,['emu','avd','name']).split(/[\r\n]+/).includes(name),'Expected isolated '+name);
}
const secret = nonce().slice(0,12);
await provision(secret);
const label = node => node.match(/ text="([^"]*)"/)?.[1];
async function find(s,text,last=false) {
  for (let i=0;i<5;i++) {
    const xml=adb(s,['exec-out','uiautomator','dump','/dev/tty']);
    const nodes=xml.match(/<node [^>]+>/g) ?? [];
    const matches=nodes.filter(n => n.includes('package="'+pkg+'"') &&
      (text instanceof RegExp ? text.test(label(n)) : label(n)===text));
    if (matches.length) return matches[last ? matches.length-1 : 0];
    await sleep(350);
  }
  throw new Error('Control missing on '+s+': '+text);
}
async function tap(s,text,last=false) {
  const node=await find(s,text,last);
  const [,l,t,r,b]=node.match(/bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"/).map(Number);
  adb(s,['shell','input','tap',String((l+r)>>1),String((t+b)>>1)]);
  await sleep(450);
}
async function fill(s,field,value) {
  await tap(s,field);
  assert.ok(/^[A-Za-z0-9._-]+$/.test(value));
  adb(s,['shell'],'input text '+value+'\n');
  await sleep(450);
  if (/mInputShown=true/.test(adb(s,['shell','dumpsys','input_method']))) {
    adb(s,['shell','input','keyevent','BACK']);
    await sleep(350);
  }
}
for (const s of [parent,child]) {
  adb(s,['shell','am','force-stop',pkg]);
  adb(s,['shell','cmd','locale','set-app-locales',pkg,'--user','0','--locales','pl-PL']);
  adb(s,['shell','am','start','-W','-n',pkg+'/pl.tebestudio.teg.MainActivity']);
}
await tap(parent,'Rodzic');
await fill(parent,'Tymczasowe hasło testowe',secret);
await tap(parent,'Zaloguj się');
await tap(parent,'Utwórz zaproszenie');
const invitation = label(await find(parent,/^TEG1\.demo-teg-stage-c\.lab-alfa\.1\.[a-f0-9]{32}$/));
console.log('PASS owner sign-in and invitation');
await tap(child,'Dziecko');
await fill(child,'Imię dziecka','Alfa');
await fill(child,'Kod zaproszenia',invitation);
await tap(child,'Połącz');
await find(child,'Potwierdzono dostęp do profilu Alfa');
await tap(parent,'Odśwież urządzenia');
await find(parent,'Urządzenie 1');
console.log('PASS Android pair and owner device list');
await tap(parent,'Odłącz');
await tap(parent,'Wróć',true);
await tap(child,'Sprawdź dostęp');
await find(child,'Potwierdzono dostęp do profilu Alfa');
console.log('PASS cancellation preserves access');
await tap(parent,'Odłącz');
await tap(parent,'Odłącz',true);
await find(parent,'Urządzenie odłączone');
await tap(child,'Sprawdź dostęp');
await find(child,/^Brak dostępu/);
console.log('PASS owner disconnect and child refusal');
