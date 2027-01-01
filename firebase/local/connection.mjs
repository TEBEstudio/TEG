import { claim, commit, read } from './emulator.mjs';

// A timeout can hide a committed write. Never issue a new identity on that path.
async function outcome(operation) {
  try {
    return await operation();
  } catch (error) {
    if (error instanceof TypeError || ['AbortError','TimeoutError'].includes(error.name)) return 'PENDING';
    throw error;
  }
}
function failure(status) {
  return [400,401,403,404].includes(status) ? 'DENIED' : 'PENDING';
}

export function pair(actor, invitation, name, send = commit) {
  return outcome(async () => {
    const status = await send(actor, claim(actor,invitation,name));
    return status === 200 ? 'CONNECTED' : failure(status);
  });
}

// Read the authoritative session, which is protected by profile and slot checks.
export function resolvePending(actor, invitation, name, lookup = read) {
  return outcome(async () => {
    const result = await lookup(actor, 'devices/'+actor.uid);
    if (result.status !== 200) return failure(result.status);
    const d = result.data?.fields;
    return d?.active?.booleanValue === true && d.child?.stringValue === invitation.child
      && d.code?.stringValue === invitation.code && d.slot?.stringValue === invitation.slot
      && d.name?.stringValue === name ? 'CONNECTED' : 'DENIED';
  });
}
