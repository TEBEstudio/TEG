import { provision } from './provision.mjs';

const password = process.env.TEG_PAIRING_LAB_PASSWORD;
delete process.env.TEG_PAIRING_LAB_PASSWORD;
await provision(password);
console.log('TEG READY | Alfa | USB | 127.0.0.1');
console.log('Ctrl+C to stop the local test.');
setInterval(() => {}, 60000);
