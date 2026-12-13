// The Conversation (#901, #905): one collapsed line per command, newest first, opened to its answer, with what the AI
// Agent ran and both sides' notes, changes of Driver and hand actions, which the endpoint keeps and saves with the
// evidence. The person's own command lines are kept in this page, until Clear history; a command still waiting keeps
// its line.
import { html, nothing } from 'lit';
import { repeat } from 'lit/directives/repeat.js';
import { state, changed, StateElement } from './store.js';
import { renderAnswer } from './answers.js';
import { talk } from './commands.js';

/** ✓ or ✗: an error, a step or check that failed, a find that found nothing, or a step held again after failing. */
function passed(answer) {
  if (answer.error || answer.result === 'failed' || answer.held === true || answer.matches === 0) return false;
  return !(answer.checks || []).some(function (c) { return c && c.result === 'failed'; });
}

function line(entry) {
  const pending = entry.answer === undefined;
  const ok = !pending && passed(entry.answer);
  return html`<vaadin-details class="h-entry ${pending ? 'pending' : ok ? 'h-passed' : 'h-failed'}" theme="small"
    ><vaadin-details-summary slot="summary"><span class="h-line"><span class="h-ic">${pending ? '…' : ok ? '✓' : '✗'}</span><code
      class="h-cmd">${entry.verb}</code>${entry.step ? html`<span class="h-step">${'· step ' + entry.step}</span>` : nothing}${
      entry.to ? html`<span class="h-step">${'→ step ' + entry.to}</span>` : nothing}${
      entry.code ? html`<code class="h-code" title=${entry.code}>${'· ' + entry.code}</code>` : nothing}</span></vaadin-details-summary
    ><div class=${pending ? 'h-body muted' : 'h-body'}>${pending ? 'Waiting for the test thread…'
      : entry.answer.error ? html`<p class="h-error">${entry.answer.error}</p>` : renderAnswer(entry.answer)}</div></vaadin-details>`;
}

/**
 * One entry of the endpoint's conversation (#905): the AI Agent's command, a note, a change of Driver, hand actions;
 * and the person's own command sent from the served report's live panel (#1068), marked as from the report.
 */
function said(e) {
  const agent = e.from === 'agent';
  const who = agent ? 'AI agent' : 'You';
  if (e.kind === 'command') {
    let answer = null;
    try { answer = typeof e.answer === 'string' ? JSON.parse(e.answer) : e.answer; } catch (x) { answer = null; }
    const ok = answer && passed(answer);
    const report = !agent && e.via === 'report';
    return html`<vaadin-details class="h-entry ${agent ? 'h-agent' : 'h-person h-report'} ${ok ? 'h-passed' : 'h-failed'}" theme="small"
      ><vaadin-details-summary slot="summary"><span class="h-line"><span class="h-ic">${ok ? '✓' : '✗'}</span> <span
        class="h-who" title=${report ? 'Sent from the Live Replay panel of the served report' : ''}>${agent ? 'AI agent' : report ? 'You, from the report' : 'You'}</span> <code class="h-cmd">${e.text}</code></span></vaadin-details-summary
      ><div class="h-body">${!answer ? '' : answer.error ? html`<p class="h-error">${answer.error}</p>`
        : renderAnswer(answer)}</div></vaadin-details>`;
  }
  const text = e.kind === 'note' ? e.text
    : e.kind === 'driver' ? (e.text === 'agent' ? 'You let the AI agent drive.' : 'You took the drive back.')
    : 'The page was used by hand before step ' + e.text + ': it may no longer be the test’s.';
  return html`<div class="h-said ${agent ? 'h-agent' : 'h-person'} h-${e.kind}"><span class="h-who">${
    e.kind === 'note' ? who : '·'}</span> <span class="h-text">${text}</span></div>`;
}

/** The person's own lines and the conversation's, newest first. */
function lines() {
  const all = state.history.map(function (entry) { return { at: entry.at || 0, render: function () { return line(entry); }, key: 'h' + entry.id }; })
    .concat(state.conversation.map(function (e) { return { at: Date.parse(e.at) || 0, render: function () { return said(e); }, key: 'c' + e.number }; }));
  all.sort(function (a, b) { return b.at - a.at; });
  return all;
}

/** How many lines the Conversation tab has. */
export function lineCount() {
  return state.history.length + state.conversation.length;
}

function clear() {
  state.history = state.history.filter(function (entry) { return entry.answer === undefined; });
  changed();
}

function sendNote(field) {
  const text = (field.value || '').trim();
  if (!text || state.over) return;
  field.value = '';
  talk('note ' + text);
}

class History extends StateElement {
  render() {
    const n = lineCount();
    return html`<div class="tools">
        <p class="muted" id="history-empty" ?hidden=${n > 0}>Nothing yet: every command you send, and what an AI agent
          runs or writes in this Replay, adds a line here.</p>
        <vaadin-button theme="tertiary small" id="clear-history" ?disabled=${state.history.length === 0} @click=${clear}
          title="Clears your own command lines; what the AI agent ran and the notes stay">Clear history</vaadin-button>
      </div>
      <div class="note-row">
        <vaadin-text-field id="note-field" theme="small" placeholder="A note for the AI agent" ?disabled=${state.over}
          @keydown=${function (e) { if (e.key === 'Enter') sendNote(e.target); }}></vaadin-text-field>
        <vaadin-button id="send-note" theme="small" ?disabled=${state.over}
          @click=${function (e) { sendNote(e.target.parentElement.querySelector('#note-field')); }}>Send note</vaadin-button>
      </div>
      <div id="history">${repeat(lines(), function (l) { return l.key; }, function (l) { return l.render(); })}</div>`;
  }
}

customElements.define('console-history', History);

