// The result of Run step or Simulate, under the held step's card (#899): a pass and the edited line to copy, a
// simulated action's checks, a simulated assertion's expected and actual, and Did you mean.
import { html, nothing } from 'lit';
import { foundLine, copyLine, tryNearMiss } from './held-code.js';

function badge(text, theme, title) {
  return html`<vaadin-badge theme=${'small' + (theme ? ' ' + theme : '')} title=${title || nothing}>${text}</vaadin-badge>`;
}

function box(ok, title, body) {
  return html`<div class="res ${ok ? 'aura-accent-green' : 'aura-accent-red'}"><strong>${title}</strong>${body}</div>`;
}

/** The result of an answer, or nothing: a step that failed shows in the card's failure section (#900). */
export function result(answer) {
  if (!answer) return nothing;
  if (answer.error) return box(false, answer.error, nothing);
  if (answer.simulated !== undefined) return simulated(answer);
  if (answer.ran === undefined || answer.result !== 'passed') return nothing;
  return box(true, 'The step passed' + (answer.edited ? ' with your edit' : ''), html`${
    answer.failure ? html`<p>${answer.failure}</p>` : nothing}${answer.edited ? html`<p>Copy it into the test: the Replay records this step as edited.</p><p><code>${answer.edited + ';'}</code></p><vaadin-button
      theme="tertiary small" @click=${function () { copyLine(answer.edited, answer.ran); }}>Copy line</vaadin-button>` : nothing}`);
}

function simulated(answer) {
  const lookup = answer.lookup || {};
  let shown;
  if (answer.kind === 'assertion') {
    const passed = answer.result === 'passed';
    shown = box(passed, passed ? 'The check passes' : 'The check fails', html`${
      answer.expected !== undefined || answer.actual !== undefined
        ? html`<dl><dt>expected</dt><dd>${answer.expected}</dd><dt>actual</dt><dd>${answer.actual}</dd></dl>` : nothing}${
      answer.failure ? html`<p>${answer.failure}</p>` : nothing}<p class="muted">Simulated: the Replay stays held before this step.</p>${
      more(answer, lookup)}`);
  } else if (answer.kind === 'action') {
    const checks = answer.checks || [];
    const ok = checks.every(function (c) { return c.result !== 'failed'; });
    shown = box(ok, ok ? 'It would act on ' + foundLine(lookup).replace(/^Found: 1 · /, '') : 'It would fail: '
      + checks.filter(function (c) { return c.result === 'failed'; }).map(function (c) {
        return c.check + (c.found ? ' (' + c.found + ')' : '');
      }).join(', '), html`<div class="checks">${checks.map(function (c) {
        return badge((c.result === 'passed' ? '✓ ' : c.result === 'failed' ? '✗ ' : '– ') + c.check,
          c.result === 'passed' ? 'success' : c.result === 'failed' ? 'error' : null, c.found || c.why || c.result);
      })}</div><p class="muted">${answer.spotlighted ? 'Spotlighted on the page. Nothing was done to it.'
        : 'Nothing was done to the page' + (answer.spotlight ? '; the spotlight was ' + answer.spotlight : '') + '.'}</p>${
      more(answer, lookup)}`);
  } else {
    shown = box(lookup.matches === 1, foundLine(lookup), more(answer, lookup));
  }
  return shown;
}

/** What the lookup found, when not one, and the Near Misses to try. */
function more(answer, lookup) {
  return html`${lookup.matches !== 1 && answer.kind !== 'lookup' ? html`<p>${foundLine(lookup)}</p>` : nothing}${
    lookup.didYouMean && lookup.didYouMean.length ? html`<p>Did you mean:</p><div class="dym">${
      lookup.didYouMean.map(function (nearMiss) {
        return html`<vaadin-button theme="tertiary small" title="Put it in the code and simulate it"
          @click=${function () { tryNearMiss(answer.simulated, answer.kind, nearMiss); }}>${nearMiss}</vaadin-button>`;
      })}</div>` : nothing}`;
}
