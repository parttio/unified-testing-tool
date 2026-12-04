// An answer of the console, rendered: a Findable View whose lookups can be offered to the held step, a lookup's
// matches, a step's View Changes, and any other answer as keys and values. The History shows its entries with it.
import { html, nothing } from 'lit';
import { state } from './store.js';
import { offerLookup } from './held-code.js';

/** A Findable View's lines; a lookup in a line is offered to the held step on a click. */
export function view(lines, header) {
  return html`<pre class="view">${lines.map(function (line, i) {
    const marked = /← held step/.test(line);
    const m = !(header && i === 0) && /^(.*?\s{2,})((?:page\.)?find\(.*)$/.exec(line);
    if (!m) return html`<span class="line${marked ? ' marked' : ''}">${line}</span>`;
    const found = m[2].replace(/\s+← held step.*$/, '');
    return html`<span class="line${marked ? ' marked' : ''}">${m[1]}<span class="lookup"
      title="Put it in the held step’s code and simulate it"
      @click=${function () { if (!state.busy && !state.over) offerLookup(found); }}>${found}</span>${
      found !== m[2] ? m[2].substring(found.length) : nothing}</span>`;
  })}</pre>`;
}

export function renderAnswer(answer) {
  if (answer.view) return view(answer.view, true);
  // a lookup's lines; a simulated check's found is one word, such as "found none"
  if (Array.isArray(answer.found)) {
    return html`<div><p>${answer.matches === 1 ? '1 match' : answer.matches + ' matches'}</p>${view(answer.found, false)}</div>`;
  }
  return html`<dl class="kv">${Object.keys(answer).map(function (k) {
    const v = answer[k];
    return html`<dt>${k}</dt><dd class=${k === 'result' ? String(v) : nothing}>${value(k, v)}</dd>`;
  })}</dl>`;
}

function value(k, v) {
  if (k === 'changes' && Array.isArray(v)) return v.length ? changes(v) : '(changed nothing)';
  if (Array.isArray(v) && v.length && typeof v[0] === 'object') return v.map(renderAnswer);
  if (Array.isArray(v)) return view(v, false);
  if (v && typeof v === 'object') return renderAnswer(v);
  return String(v);
}

const CHANGE = { '+': 'added', '-': 'removed', '~': 'changed' };

/** A step's View Changes, one line each: `+` appeared, `-` vanished, `~` changed. */
function changes(lines) {
  return html`<pre class="view">${lines.map(function (line) {
    return html`<span class="line change ${CHANGE[String(line).charAt(0)] || 'same'}">${line}</span>`;
  })}</pre>`;
}
