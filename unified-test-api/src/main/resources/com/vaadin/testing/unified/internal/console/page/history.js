// History (#901): one collapsed line per command, newest first, opened to its answer. Kept in this page only, until
// Clear history: nothing is written anywhere, so neither is the console token. A command still waiting keeps its line.
import { html, nothing } from 'lit';
import { repeat } from 'lit/directives/repeat.js';
import { state, changed, StateElement } from './store.js';
import { renderAnswer } from './answers.js';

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

function clear() {
  state.history = state.history.filter(function (entry) { return entry.answer === undefined; });
  changed();
}

class History extends StateElement {
  render() {
    const n = state.history.length;
    return html`<div class="tools">
        <p class="muted" id="history-empty" ?hidden=${n > 0}>Nothing yet: every command you send adds a line here.</p>
        <vaadin-button theme="tertiary small" id="clear-history" ?disabled=${n === 0} @click=${clear}>Clear history</vaadin-button>
      </div>
      <div id="history">${repeat(state.history, function (entry) { return entry.id; }, line)}</div>`;
  }
}

customElements.define('console-history', History);

