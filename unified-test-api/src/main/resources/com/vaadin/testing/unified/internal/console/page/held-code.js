// The held step and its code (#899, #900): what is held, the code in the editor and its live Found line, Run step and
// Simulate, a lookup offered by another feature, and the edits not copied yet. State only; the card renders it.
import { state, changed, subscribe } from './store.js';
import { post, send, describe } from './commands.js';
import { copyText, notify } from './clipboard.js';

const held = state.held;

// ---------------------------------------------------------------- what is held

const KIND = { action: 'action', assertion: 'assertion', backend: 'Backend Step' };

/** The held step's row in the status, or undefined. */
export function heldRow(s) {
  return ((s && s.steps) || []).filter(function (r) { return r.state === 'held'; })[0];
}

/** "Held before step 2 of 4", "Running…", or where else it is held. */
export function heldLine(s) {
  if (s.held === false) return 'Running…';
  if (!s.heldStep) return 'Held ' + s.held;
  return 'Held before step ' + s.heldStep + (s.stepCount ? ' of ' + s.stepCount : '');
}

/** The card's title: {kind, words}, such as "Held before step 2 · action" and the step's words. */
export function heldTitle(s) {
  if (!s) return { kind: 'Held step', words: '' };
  const row = heldRow(s);
  if (s.held === false) return { kind: 'Running…', words: '' };
  if (row) return { kind: heldLine(s) + ' · ' + (KIND[row.kind] || row.kind), words: row.words };
  return { kind: 'Held', words: s.held };
}

/** Held after a failure (#900). */
export function heldFailed(s) {
  return !!s && s.held !== false && !!s.failure;
}

/** What the card says of the held step's target on the live page, {text, found}; null when nothing. */
export function targetLine(s) {
  if (!s || !s.target || state.over) return null;
  const found = /^(spotlighted|marked)/.test(s.target);
  return { text: found ? 'The held step’s target is ' + s.target : s.target, found: found };
}

// a new held step: its own code in the editor. Held again before the same one (it failed), the edit stays
let seen = null;
subscribe(function () {
  const s = state.status;
  if (!s || s === seen) return;
  seen = s;
  const row = heldRow(s);
  const index = row ? row.index : null;
  if (index != null && (index !== held.index || (s.code || '') !== held.own)) {
    held.index = index;
    held.own = s.code || '';
    held.kind = row.kind;
    held.code = held.own;
    held.found = '';
    found();
  }
  // not offered for a Backend Step
  if (held.kind === 'backend') held.simulate = false;
  changed();
});

// ---------------------------------------------------------------- the code

/** The code as one line, as the commands take it: no line breaks, no closing semicolon. */
export function oneLine(c) { return (c || '').trim().replace(/;\s*$/, '').replace(/\s*\n\s*/g, ' '); }

/** The code without the spaces outside its strings: an edit is a change of anything else. */
function norm(c) {
  c = oneLine(c);
  let out = '', quoted = false;
  for (let i = 0; i < c.length; i++) {
    const ch = c.charAt(i);
    if (quoted) {
      out += ch;
      if (ch === '\\') out += c.charAt(++i);
      else if (ch === '"') quoted = false;
    } else if (ch === '"') {
      quoted = true;
      out += ch;
    } else if (!/\s/.test(ch)) {
      out += ch;
    }
  }
  return out;
}

export function isEdited() {
  return held.index != null && held.kind !== 'backend' && norm(held.code) !== '' && norm(held.code) !== norm(held.own);
}

/** Edits not copied yet: those that ran, and the one in the editor. */
export function uncopiedEdits() {
  const edits = Object.keys(held.uncopied).map(function (i) { return held.uncopied[i]; });
  if (isEdited() && !held.copied[norm(held.code)]
      && edits.every(function (e) { return norm(e) !== norm(held.code); })) edits.push(oneLine(held.code));
  return edits;
}

/** The code typed or put in the editor. */
export function setCode(code) {
  if (code === held.code) return;
  held.code = code;
  changed();
  scheduleFound();
}

export function setSimulate(on) {
  held.simulate = on;
  changed();
}

/** Back to the test's own code. */
export function resetCode() {
  setCode(held.own);
}

// ---------------------------------------------------------------- Found: N, live under the code

let foundTimer = 0, foundSeq = 0;

function scheduleFound() {
  clearTimeout(foundTimer);
  foundTimer = setTimeout(found, 300);
}

function found() {
  const c = oneLine(held.code);
  if (state.over || held.index == null || held.kind === 'backend' || !c) { held.found = ''; changed(); return; }
  if (state.busy) { scheduleFound(); return; }
  const seq = ++foundSeq;
  post('find ' + c)
    .then(function (r) { return r.json(); })
    .then(function (answer) { if (seq === foundSeq) { held.found = foundLine(answer); changed(); } })
    .catch(function () { /* the status poll notices an ended Replay */ });
}

/** "Found: 1 · button “Save”", "Found: 3", "No match on the page", or "Can't read this lookup yet". */
export function foundLine(lookup) {
  if (!lookup || lookup.error) return 'Can’t read this lookup yet';
  if (!lookup.matches) return 'No match on the page' + (lookup.scope ? ': ' + lookup.scope : '');
  if (lookup.matches === 1 && lookup.found && lookup.found.length) return 'Found: 1 · ' + lookup.found[0].split(/\s{2,}/)[0];
  return 'Found: ' + lookup.matches;
}

// ---------------------------------------------------------------- Run step, Simulate

/** Runs or simulates the code in the editor: `step` when it is the test's own, `run <code>` when edited. */
export function runHeld() {
  if (state.busy || state.over || held.index == null) return;
  const sim = held.simulate && held.kind !== 'backend';
  const edited = isEdited();
  // unedited, run is step: the History says step
  const command = sim ? 'simulate' + (edited ? ' ' + oneLine(held.code) : '') : edited ? 'run ' + oneLine(held.code) : 'step';
  send(command).then(function (answer) {
    if (!answer) return;
    if (!sim && answer.result === 'passed' && answer.edited && !held.copied[norm(answer.edited)]) {
      held.uncopied[answer.ran] = answer.edited;
    }
    held.result = answer;
    changed();
    if (!sim && (answer.heldBefore !== undefined || answer.heldAfter !== undefined)) describe();
  });
}

/** One click on a Near Miss under Did you mean: it goes into the code in place of the lookup, and is simulated. */
export function tryNearMiss(simulatedCode, kind, nearMiss) {
  const at = lookupIn(simulatedCode, kind);
  held.code = simulatedCode.substring(0, at[0]) + nearMiss + simulatedCode.substring(at[1]);
  held.simulate = true;
  changed();
  scheduleFound();
  runHeld();
}

/**
 * A lookup offered to the held step, by a Page now row (#898), a pick (#903) or the History: it goes into the code in
 * place of the code's lookup, and is simulated. A Backend Step takes none.
 */
export function offerLookup(lookup) {
  if (state.over || state.busy || held.index == null || held.kind === 'backend') return;
  const c = oneLine(held.code);
  const at = c ? lookupIn(c, held.kind) : [0, 0];
  held.code = c.substring(0, at[0]) + lookup + c.substring(at[1]);
  held.simulate = true;
  changed();
  scheduleFound();
  runHeld();
}

/** Where the lookup is in the code the console wrote back: [start, end]. */
function lookupIn(c, kind) {
  if (kind === 'assertion') return [c.indexOf('(') + 1, closing(c, c.indexOf('('))];
  if (kind === 'action') return [0, lastCall(c)];
  return [0, c.length];
}

/** The index of the parenthesis that closes the one at `open`, skipping strings. */
function closing(c, open) {
  let depth = 0, quoted = false;
  for (let i = open; i < c.length; i++) {
    const ch = c.charAt(i);
    if (quoted) { if (ch === '\\') i++; else if (ch === '"') quoted = false; }
    else if (ch === '"') quoted = true;
    else if (ch === '(') depth++;
    else if (ch === ')' && --depth === 0) return i;
  }
  return c.length;
}

/** The index of the dot before the code's last call, outside parentheses and strings. */
function lastCall(c) {
  let depth = 0, quoted = false, dot = c.length;
  for (let i = 0; i < c.length; i++) {
    const ch = c.charAt(i);
    if (quoted) { if (ch === '\\') i++; else if (ch === '"') quoted = false; }
    else if (ch === '"') quoted = true;
    else if (ch === '(') depth++;
    else if (ch === ')') depth--;
    else if (ch === '.' && depth === 0) dot = i;
  }
  return dot;
}

// ---------------------------------------------------------------- Copy line, and the edits not copied

/** Copies an edited line, to paste into the test, and counts it as copied. */
export function copyLine(c, index) {
  const line = oneLine(c) + ';';
  return copyText(line).then(function () {
    held.copied[norm(c)] = true;
    if (index != null) delete held.uncopied[index];
    Object.keys(held.uncopied).forEach(function (i) { if (held.copied[norm(held.uncopied[i])]) delete held.uncopied[i]; });
    changed();
    notify('Copied: ' + line);
  }, function () { notify('Could not copy: select the code and copy it', 'error'); });
}

/** Copies every edit not copied yet, one line each. */
export function copyEdits(edits) {
  copyText(edits.map(function (e) { return oneLine(e) + ';'; }).join('\n')).then(function () {
    edits.forEach(function (e) { held.copied[norm(e)] = true; });
    held.uncopied = {};
    changed();
    notify(edits.length === 1 ? 'Copied the edited line' : 'Copied the ' + edits.length + ' edited lines');
  }, function () { notify('Could not copy: select the code and copy it', 'error'); });
}
