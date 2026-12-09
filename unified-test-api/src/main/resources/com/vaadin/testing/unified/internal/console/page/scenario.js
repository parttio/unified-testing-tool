// The Scenario sidebar (#897): the scenario's steps in their User Tasks, the held one, and the Replay's marks on each.
// A step still to come runs to it, once confirmed (Run to here, #904); a step that ran shows the page right after it
// (#902). Going back is a new Replay. Steps after a failed original run's failure are not listed until reached.
import { html, nothing } from 'lit';
import { styleMap } from 'lit/directives/style-map.js';
import { state, StateElement } from './store.js';
import { moveBy, agentDrives } from './commands.js';
import { showSnapshot } from './page.js';

const ICON = { ran: '✓', held: '▶', failed: '✗', takenOver: '⇢', toCome: '' };
/** The Replay's marks a row shows (#900): what it did to the step that the test doesn't have. */
const TAGS = ['edited', 'bypassed'];

/** A row's indent: one step per User Task it is in. */
function indent(taskIndex, extra) {
  const depth = taskIndex ? taskIndex.split('.').length - 1 + extra : 0;
  return { marginInlineStart: 'calc(var(--vaadin-gap-m) * ' + depth + ')' };
}

function badge(text, theme) {
  return html`<vaadin-badge theme=${'small' + (theme ? ' ' + theme : '')}>${text}</vaadin-badge>`;
}

class Scenario extends StateElement {
  render() {
    const s = state.status || {};
    const steps = s.steps || [];
    // Run to here: a step still to come, while the Replay is held
    // not while the AI Agent drives (#905)
    const runTo = (row) => row.state === 'toCome' && s.held !== false && s.takenOver === undefined && !state.over
      && !agentDrives();
    let task = null;
    const q = this.question;
    return html`<h2>Scenario</h2>
      <p class="muted" id="run-to-hint" ?hidden=${!steps.some(runTo)}>Click a step still to come to run to it.</p>
      <ol class="steps" id="steps" @click=${this.clicked} @keydown=${this.keydown}>${steps.map((row, i) => {
        const header = (row.taskIndex || null) !== task && row.taskIndex;
        task = row.taskIndex || null;
        return html`${header ? html`<li class="task" style=${styleMap(indent(task, 0))}>User Task · ${row.task}</li>` : nothing}${
          this.step(row, i + 1, runTo(row))}`;
      })}</ol>
      <p class="muted" id="steps-note" ?hidden=${s.stepsKnown !== false}>${s.stepsNote || ''}</p>
      <vaadin-confirm-dialog id="run-to" confirm-text="Run" cancel-button-visible
        .header=${q ? 'Run to step ' + q.number + '?' : ''}
        .message=${q ? 'Runs every step up to step ' + q.number + ' and holds before it. It stops at the first failure.' : ''}
        .opened=${!!this.asking} @opened-changed=${this.dialogOpened} @confirm=${this.confirmRunTo}></vaadin-confirm-dialog>`;
  }

  /** The step focused from the keyboard, by its index, before the list is drawn again. */
  willUpdate() {
    const focused = document.activeElement;
    this.focused = focused && this.contains(focused) && focused.matches('li.st') ? focused.dataset.index : null;
  }

  /** A step focused from the keyboard keeps its focus while it is still offered (#902, #904), and only then. */
  updated() {
    if (this.focused == null) return;
    const li = [...this.querySelectorAll('li.st')].find((x) => x.dataset.index === this.focused);
    const offered = li && (li.classList.contains('run-to') || li.classList.contains('viewable'));
    if (offered && document.activeElement !== li) li.focus();
    else if (!offered && this.contains(document.activeElement)) document.activeElement.blur();
  }

  step(row, number, runTo) {
    const s = state.status || {};
    const marks = row.marks || [];
    const bypassed = marks.indexOf('bypassed') >= 0;
    const snapshot = state.page.snapshot;
    // a step that ran with a view kept after it shows it (#902)
    const viewable = !!row.view;
    const viewing = viewable && !!snapshot && snapshot.index === row.index;
    const cls = 'st ' + row.state + (bypassed ? ' bypassed' : '') + (runTo ? ' run-to' : '')
      + (viewable ? ' viewable' : '') + (viewing ? ' viewing' : '') + (row.from ? ' borrowed' : '');
    const title = viewable ? 'Show the page right after step ' + number + ' in this Replay'
      : runTo ? 'Run to here: run every step before step ' + number + ' and hold before it' : nothing;
    return html`<li class=${cls} data-index=${row.index} data-number=${number} style=${styleMap(indent(row.taskIndex, 1))}
        tabindex=${runTo || viewable ? '0' : nothing} role=${runTo || viewable ? 'button' : nothing}
        aria-pressed=${viewable ? String(viewing) : nothing} title=${title}
      ><span class="ic">${bypassed && row.state === 'ran' ? '↷' : ICON[row.state] || ''}</span><span>${number + '. ' + row.words}${
        row.kind === 'backend' ? badge('backend') : nothing}${row.originalFailure ? badge('failed before', 'error') : nothing}${
        // a step after the original run's failure, from another run that passed: it may differ (#922)
        row.from ? html`<vaadin-badge theme="small contrast" title=${'From ' + row.from + ': the Replay may run another step here'}
          >${row.from.replace(/^the /, '')}</vaadin-badge>` : nothing}${
        TAGS.filter((mark) => marks.indexOf(mark) >= 0).map((mark) => badge(mark, 'warning'))}${
        // the page was used by hand before it, while held (#905)
        (s.handActions || []).indexOf(row.index) >= 0 ? badge('used by hand', 'warning') : nothing}</span>${
        row.originalFailure ? html`<span class="of">${row.originalFailure}</span>` : nothing}</li>`;
  }

  /** A click on a step: one that ran shows the page after it; one still to come asks to run to it. */
  clicked(e) {
    const li = e.target.closest('li.st');
    if (li) this.open(li);
  }

  keydown(e) {
    if (e.key !== 'Enter' && e.key !== ' ') return;
    const li = e.target.closest('li.st.viewable, li.st.run-to');
    if (!li) return;
    e.preventDefault();
    this.open(li);
  }

  open(li) {
    if (li.classList.contains('viewable')) {
      showSnapshot(li.dataset.index, Number(li.dataset.number));
    } else if (li.classList.contains('run-to') && !state.busy && !state.over) {
      // Run to step N? It stays the question until another is asked, so it doesn't change as the dialog closes
      this.question = { index: li.dataset.index, number: li.dataset.number };
      this.asking = true;
      this.requestUpdate();
    }
  }

  dialogOpened(e) {
    if (!e.detail.value && this.asking) {
      this.asking = false;
      this.requestUpdate();
    }
  }

  confirmRunTo() {
    if (this.question) moveBy('run-to ' + this.question.index);
  }
}

customElements.define('console-scenario', Scenario);
