// The page's one way to the Unified Console's endpoint: commands, the status it polls, and the page's rows. Every
// answer goes into the state; nothing here touches the page.
import { state, token, changed } from './store.js';

/** Posts one command and answers the response, without the History or the busy flag: Found, Copy prompt, cancel. */
export function post(command) {
  return fetch('/command?token=' + encodeURIComponent(token), { method: 'POST', body: command, cache: 'no-store' });
}

export function setBusy(busy) {
  state.busy = busy;
  changed();
}

/** The Replay ended, or the page lost it: says so, once, and sends nothing more. */
export function ended(why) {
  if (state.over) return;
  state.over = true;
  state.busy = false;
  state.endedWhy = why || 'No Replay is held here any more (it ended or was killed). This page can be closed.';
  state.held.found = '';
  changed();
}

// ---------------------------------------------------------------- commands, each a line in the History (#901)

/** The commands that act on the held step: their line names it, and its code unless the command gives its own. */
const STEP_COMMANDS = { step: { code: true }, run: { code: true }, simulate: { code: true }, bypass: { code: true },
  finish: { code: false }, 'run-to': { code: false, namesTarget: true } };

let entries = 0;

/** Whether the AI Agent drives (#905): the commands that act on the test are its own, and off here. */
export function agentDrives() {
  return !!state.status && state.status.driver === 'agent';
}

/** The commands only the Driver may send, as the endpoint has them. */
const ACTS = ['step', 'run', 'simulate', 'bypass', 'finish', 'run-to', 'resume', 'take-over'];

/** A History entry for `command`, sent while held as `s` says. */
function entry(command, s) {
  const words = command.trim().split(/\s+/), verb = words[0];
  const given = command.trim().substring(verb.length).trim();
  const held = STEP_COMMANDS[verb];
  let code = given || (held && held.code ? s.code || '' : '');
  let to = null;
  // run-to's line names the step it runs to by its number, as the sidebar does, not its index (#904)
  if (held && held.namesTarget) {
    to = stepNumber(s, given);
    code = '';
  }
  return { id: ++entries, at: Date.now(), verb: verb, step: held && s.heldStep ? s.heldStep : null, to: to,
    code: code, answer: undefined };
}

/** A row's number in the sidebar, from its index; the index itself when it isn't listed. */
function stepNumber(s, index) {
  const steps = s.steps || [];
  for (let i = 0; i < steps.length; i++) if (steps[i].index === index) return String(i + 1);
  return index;
}

/** Its answer, once: a later one (the page lost the Replay after answering) changes nothing. */
function answered(line, answer) {
  if (line.answer === undefined) line.answer = answer;
  changed();
}

/** Sends one command; its answer goes to the History, and the status is read again. Null or undefined: none. */
export function send(command) {
  if (state.busy || state.over) return Promise.resolve();
  if (agentDrives() && ACTS.indexOf(command.trim().split(/\s+/)[0]) >= 0) return Promise.resolve();
  const line = entry(command, state.status || {});
  state.history.unshift(line);
  setBusy(true);
  return post(command)
    .then(function (r) { return r.text(); })
    .then(function (text) {
      let answer;
      try { answer = JSON.parse(text); } catch (e) { answer = { error: text }; }
      answered(line, answer);
      setBusy(false);
      if (answer.ended !== undefined && answer.ended !== false && answer.heldBefore === undefined) {
        ended(answer.ended === true ? 'The Replay ended.' : 'The Replay ended: the test ' + answer.ended + '.');
        return null;
      }
      if (answer.resumed) {
        ended('The test runs to its end without holding.');
        return null;
      }
      return status(true).then(function () { return answer; });
    })
    .catch(function () {
      answered(line, { error: 'No answer: the Replay is gone.' });
      setBusy(false);
      ended();
      return null;
    });
}

/** A command of the top bar or the sidebar: sent, and the page read again when the test moved. */
export function moveBy(command) {
  return send(command).then(function (answer) {
    if (answer && (answer.heldBefore !== undefined || answer.heldAfter !== undefined || answer.takenOver !== undefined)) {
      describe();
    }
    return answer;
  });
}

// ---------------------------------------------------------------- status

/** Where the page last saw the Replay held, to tell a move made elsewhere. */
let heldAt = null;

/** `afterCommand`: the command's own handler reads the page, so a move is only recorded. */
export function status(afterCommand) {
  if (state.over) return Promise.resolve();
  return fetch('/status?token=' + encodeURIComponent(token), { cache: 'no-store' })
    .then(function (r) { if (!r.ok) throw new Error(r.status); return r.json(); })
    .then(function (s) {
      state.status = s;
      changed();
      if ((s.said || 0) > state.said) readConversation();
      // held somewhere else than the page last read: a step ran from elsewhere, such as the build's console program
      // (while a command runs, the page is read once it answers; until then this is seen again)
      // taken over (#937), the page changes by hand: read again with every moment recorded
      const at = s.held === false ? null : String(s.held) + '|' + (s.failure || '') + '|' + (s.explored || 0);
      if (at === null || state.busy) return;
      const moved = heldAt !== null && at !== heldAt;
      heldAt = at;
      if (moved && !afterCommand) describe();
    })
    .catch(function () { ended(); });
}

// ---------------------------------------------------------------- the conversation (#905)

let reading = false;

/**
 * Reads the conversation's new entries, but the person's own commands from this page: those are History lines
 * already. The person's commands from the served report's live panel (`via: 'report'`, #1068) have no line here, so
 * they are kept.
 */
function readConversation() {
  if (reading) return;
  reading = true;
  fetch('/conversation?after=' + state.said + '&token=' + encodeURIComponent(token), { cache: 'no-store' })
    .then(function (r) { if (!r.ok) throw new Error(r.status); return r.json(); })
    .then(function (c) {
      (c.entries || []).forEach(function (e) {
        if (e.number <= state.said) return;
        state.said = e.number;
        if (!(e.from === 'person' && e.kind === 'command' && !e.via)) state.conversation.push(e);
      });
      changed();
    })
    .catch(function () { /* read again with the next status */ })
    .then(function () { reading = false; });
}

/** A note to the AI Agent, or `drive` / `let-agent-drive`: answered by the endpoint at once, then read back. */
export function talk(command) {
  if (state.over) return Promise.resolve();
  return post(command)
    .then(function (r) { return r.json(); })
    .then(function (answer) { return status().then(function () { return answer; }); })
    .catch(function () { return { error: 'No answer: the Replay is gone.' }; });
}

// ---------------------------------------------------------------- the page's rows (#898)

/** Shows `answer`'s rows in the grid; the kinds picked in the filter stay, as long as the page has them. */
export function showPage(answer) {
  const page = state.page;
  page.shown = answer;
  const seen = {}, all = [];
  (answer.rows || []).forEach(function (r) { if (!seen[r.kind]) { seen[r.kind] = true; all.push(r.kind); } });
  page.allKinds = all;
  page.kinds = page.kinds.filter(function (k) { return seen[k]; });
  changed();
}

/** The Page now tab: the Findable View of the page as rows. Not in the History: it refreshes after every step. */
export function describe() {
  if (state.busy || state.over) return Promise.resolve();
  setBusy(true);
  return post('describe rows')
    .then(function (r) { return r.json(); })
    .then(function (answer) {
      state.page.live = answer;
      if (!state.page.snapshot) showPage(answer);
      setBusy(false);
    })
    .catch(function () { setBusy(false); ended(); });
}

/** Reads the status and the page, then the status every 2 s. */
export function start() {
  status().then(function () { if (!state.over) describe(); });
  setInterval(function () { if (!state.busy) status(); }, 2000);
}
