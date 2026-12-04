// The Page now tab (#898): the page's components in a grid, from the Findable View, refreshed after every step; the
// held step's target highlighted; a row's lookup offered to the held step on a click. A step that ran, clicked in the
// sidebar, shows the page right after it instead (#902). Pick in browser selects a row (#903).
import { html, nothing, render } from 'lit';
import { styleMap } from 'lit/directives/style-map.js';
import { state, changed, StateElement } from './store.js';
import { offerLookup } from './held-code.js';
import { offered, allRows, shownRows, backToLive } from './page.js';
import './pick.js';

const page = state.page;

function kindCell(root, column, model) {
  // indented inside the cell's own padding, one step per listed component it is inside
  const indent = { marginInlineStart: 'calc(var(--vaadin-gap-m) * ' + (model.item.depth || 0) + ')' };
  render(html`<span style=${styleMap(indent)}>${model.item.kind}</span>`, root);
}

function nameCell(root, column, model) {
  render(html`${model.item.name || ''}${model.item.held
    ? html`<vaadin-badge theme="small warning">held step’s target</vaadin-badge>` : nothing}`, root);
}

function stateCell(root, column, model) {
  render(html`${model.item.state || ''}`, root);
}

function lookupCell(root, column, model) {
  render(offered(model.item) ? html`<code>${model.item.lookup}</code>` : html`<span class="muted">${model.item.lookup}</span>`, root);
}

function partNames(column, model) {
  return [model.item.held ? 'held-target' : '', offered(model.item) ? 'offered' : '',
    model.item === page.pickedRow ? 'picked-row' : ''].join(' ').trim();
}

class PageNow extends StateElement {
  render() {
    const snapshot = page.snapshot;
    const rows = shownRows();
    const all = allRows();
    const shown = page.shown;
    const count = !shown || shown.error || (snapshot && snapshot.error) ? (shown ? '' : 'Reading the page…')
      : rows.length + ' of ' + all.length + (all.length === 1 ? ' component' : ' components')
        + (snapshot ? ' · right after step ' + snapshot.number + ' in this Replay' : ' · refreshed after every step');
    const header = !shown ? '' : shown.error ? html`<span class="failed">${shown.error}</span>`
      : (shown.header || '') + (shown.notListed && shown.notListed.length ? ' · not listed: ' + shown.notListed.join(', ') : '');
    return html`<div id="snapshot" class="aura-accent-orange aura-accent-surface" role="status" ?hidden=${!snapshot}>
        <div class="words">
          <p id="snapshot-title">${!snapshot ? '' : snapshot.error ? 'No snapshot of step ' + snapshot.number + ': ' + snapshot.error
            : 'The page after step ' + snapshot.number + ' in this Replay, not the live page.'}</p>
          <p class="muted">Lookups, Simulate and Run still act on the live page.</p>
        </div>
        <vaadin-button theme="small" id="snapshot-back" @click=${backToLive}>Back to the live page</vaadin-button>
      </div>
      <div class="tools">
        <vaadin-text-field id="page-filter" placeholder="Filter by kind, name or state" aria-label="Filter the page's components"
          clear-button-visible .value=${page.filter}
          @value-changed=${function (e) { if (page.filter !== e.detail.value) { page.filter = e.detail.value; changed(); } }}></vaadin-text-field>
        <vaadin-multi-select-combo-box id="page-kinds" placeholder="All kinds" aria-label="Kinds" .items=${page.allKinds}
          .selectedItems=${page.kinds} @selected-items-changed=${this.kindsPicked}></vaadin-multi-select-combo-box>
        <vaadin-checkbox id="page-interactive" label="Interactive only" .checked=${page.interactive}
          @checked-changed=${function (e) { if (page.interactive !== e.detail.value) { page.interactive = e.detail.value; changed(); } }}></vaadin-checkbox>
        <console-pick></console-pick>
      </div>
      <p class="muted" id="pick-note" role="status" ?hidden=${!state.pick.note}>${state.pick.note}</p>
      <p class="muted" id="page-count">${count}</p>
      <vaadin-grid id="page-grid" theme="row-stripes wrap-cell-content" aria-label="The page's components" .items=${rows}
        .cellPartNameGenerator=${partNames} @click=${this.rowClicked}>
        <vaadin-grid-column id="page-kind" header="Kind" auto-width flex-grow="0" .renderer=${kindCell}></vaadin-grid-column>
        <vaadin-grid-column id="page-name" header="Name" .renderer=${nameCell}></vaadin-grid-column>
        <vaadin-grid-column id="page-state" header="State" .renderer=${stateCell}></vaadin-grid-column>
        <vaadin-grid-column id="page-lookup" flex-grow="2" .renderer=${lookupCell}
          .header=${snapshot ? 'Lookup (on the page then)' : 'Lookup (click a row to try it)'}></vaadin-grid-column>
      </vaadin-grid>
      <p class="muted" id="page-header">${header || nothing}</p>`;
  }

  kindsPicked(e) {
    const kinds = e.detail.value || [];
    if (kinds === page.kinds) return;
    page.kinds = kinds;
    changed();
  }

  /** A row's lookup goes to the held step, in place of its code's lookup, and is simulated (#899). */
  rowClicked(e) {
    const grid = this.querySelector('#page-grid');
    const row = grid.getEventContext(e).item;
    if (row && offered(row) && !state.busy && !state.over) offerLookup(row.lookup);
  }

  /** A component picked in the browser (#903): its row selected, marked and scrolled to, once. */
  updated() {
    if (page.picks === (this.picks || 0)) return;
    this.picks = page.picks;
    const grid = this.querySelector('#page-grid');
    grid.selectedItems = [page.pickedRow];
    grid.generateCellPartNames();
    const at = grid.items.indexOf(page.pickedRow);
    if (at >= 0) grid.scrollToIndex(at);
  }
}

customElements.define('console-page-now', PageNow);
