// Pick in browser (#903): the button arms pick mode in the replayed browser. Hovering outlines a component, and a
// click selects its row in Page now and offers its lookup, as clicking the row does; the click never reaches the
// application. Esc, in either window, or a second press cancels. One History line per pick, with what was picked.
import { html } from 'lit';
import { state, changed, StateElement } from './store.js';
import { post, send, describe } from './commands.js';
import { offerLookup } from './held-code.js';
import { offered, allRows, shownRows, clearFilters, leaveSnapshot } from './page.js';

const pick = state.pick;

/** What the pick did, under the filters. */
function say(text) {
  pick.note = text || '';
  changed();
}

function startPick() {
  if (state.busy || state.over || pick.picking) return;
  pick.picking = true;
  say('Hover the replayed browser and click a component. Esc or a second press cancels.');
  send('pick').then(function (answer) {
    pick.picking = false;
    changed();
    if (!answer) return;
    if (answer.picked) picked(answer.picked, answer.row);
    else say(answer.error || 'Pick cancelled.');
  });
}

function cancelPick() {
  post('pick cancel').catch(function () { /* the pick's own answer says the Replay is gone */ });
}

/**
 * The grid's row of a picked component: the row at its place, when the grid still shows the rows it was picked
 * from; else the first with the same lookup, kind and name.
 */
function rowOf(p, at) {
  const rows = allRows();
  const same = function (r) { return r && r.lookup === p.lookup && r.kind === p.kind && r.name === p.name; };
  return same(rows[at]) ? rows[at] : rows.filter(same)[0];
}

/** Selects the picked component's row, shown and scrolled to, and offers its lookup to the held step. */
function picked(p, at) {
  // a pick is on the live page: its row is the live grid's (#902)
  leaveSnapshot();
  const name = p.kind + (p.name ? ' “' + p.name + '”' : '');
  // read before the pick, the page may have changed since: read it again once
  const ready = rowOf(p, at) ? Promise.resolve() : describe();
  ready.then(function () {
    const row = rowOf(p, at);
    if (!row) { say('Picked ' + name + ', which the page no longer lists.'); return; }
    // the filters hide it: let it through
    if (shownRows().indexOf(row) < 0) clearFilters();
    state.tab = 0;
    state.page.pickedRow = row;
    state.page.picks++;
    if (offered(row)) {
      say('Picked ' + name + ': its lookup is offered to the held step.');
      offerLookup(row.lookup);
    } else {
      say('Picked ' + name + '. Its lookup is not offered: ' + row.lookup + '.');
    }
  });
}

class Pick extends StateElement {
  connectedCallback() {
    super.connectedCallback();
    this.escape = function (e) {
      if (e.key === 'Escape' && pick.picking) { e.preventDefault(); cancelPick(); }
    };
    document.addEventListener('keydown', this.escape);
  }

  disconnectedCallback() {
    super.disconnectedCallback();
    document.removeEventListener('keydown', this.escape);
  }

  render() {
    const s = state.status;
    // only where there is a browser to pick in: not on Browserless
    const shown = !!s && s.held !== false && !!s.pick;
    return html`<vaadin-button id="pick" ?hidden=${!shown} aria-pressed=${pick.picking ? 'true' : 'false'}
        theme=${pick.picking ? 'primary' : ''} ?disabled=${state.over || (state.busy && !pick.picking)}
        @click=${function () { if (pick.picking) cancelPick(); else startPick(); }}
        title="Click a component in the replayed browser to find its row here. Esc or a second press cancels."
      ><svg slot="prefix" viewBox="0 0 16 16" aria-hidden="true"><path d="M7.5 0h1v4l-.5 2-.5-2zm1 16h-1v-4l.5-2 .5 2zM16 7.5v1h-4l-2-.5 2-.5zM0 8.5v-1h4l2 .5-2 .5zM8 2.5a5.5 5.5 0 1 1 0 11 5.5 5.5 0 0 1 0-11zm0-1a6.5 6.5 0 1 0 0 13 6.5 6.5 0 0 0 0-13z"/></svg><span
        id="pick-label">${pick.picking ? 'Picking… (Esc cancels)' : 'Pick in browser'}</span></vaadin-button>`;
  }
}

customElements.define('console-pick', Pick);
