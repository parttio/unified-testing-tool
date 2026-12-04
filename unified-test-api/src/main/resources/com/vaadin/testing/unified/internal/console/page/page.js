// The Page now tab's rows (#898): those the filters let through, which of them offer their lookup to the held step,
// and the page after a step that ran (#902), shown until Back to the live page. State only; the tab renders it.
import { state, changed } from './store.js';
import { post, setBusy, ended, showPage, describe } from './commands.js';

const page = state.page;

/** Whether a row's lookup is code the held step can use, not what tells it apart ("not unique: 2 alike"). */
export function offered(row) {
  return !page.snapshot && /^page\./.test(row.lookup || '');
}

/** Every row of the page shown. */
export function allRows() {
  return (page.shown && page.shown.rows) || [];
}

let memo = { key: [], rows: [] };

/**
 * The rows the filters let through: text over kind, name and state; the kinds picked; interactive only. The same
 * array while none of these changes, so the grid isn't given its rows again.
 */
export function shownRows() {
  const key = [page.shown, page.filter, page.kinds, page.interactive];
  if (key.every(function (k, i) { return k === memo.key[i]; })) return memo.rows;
  const q = (page.filter || '').trim().toLowerCase();
  const rows = allRows().filter(function (r) {
    return (!page.kinds.length || page.kinds.indexOf(r.kind) >= 0) && (!page.interactive || r.interactive)
      && (!q || [r.kind, r.name || '', r.state || ''].join(' ').toLowerCase().indexOf(q) >= 0);
  });
  memo = { key: key, rows: rows };
  return rows;
}

/** Every row through: no text, no kind, not interactive only. */
export function clearFilters() {
  page.filter = '';
  page.kinds = [];
  page.interactive = false;
  changed();
}

/** Shows in the grid the page right after the step `index` (number `number` in the sidebar), in this Replay. */
export function showSnapshot(index, number) {
  if (state.busy || state.over) return;
  setBusy(true);
  post('describe rows after ' + index)
    .then(function (r) { return r.json(); })
    .then(function (answer) {
      page.snapshot = { index: index, number: number, error: answer.error || null };
      state.tab = 0;
      showPage(answer.error ? { rows: [], header: '' } : answer);
      setBusy(false);
    })
    .catch(function () { setBusy(false); ended(); });
}

/** The live page's rows again, as last read; true when a snapshot was shown. */
export function leaveSnapshot() {
  if (!page.snapshot) return false;
  page.snapshot = null;
  if (page.live) showPage(page.live);
  changed();
  return true;
}

export function backToLive() {
  if (leaveSnapshot()) describe();
}
