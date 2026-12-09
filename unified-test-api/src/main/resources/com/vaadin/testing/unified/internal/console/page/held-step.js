// The held step's card (#899, #900): what is held, its failure while held, its target, its code (editable, with the
// live Found line, edited, Copy line, Reset), Run step or Simulate, Bypass, the result, and the end of the Replay.
import { html, nothing } from 'lit';
import { copyText, notify } from './clipboard.js';
import { state, StateElement } from './store.js';
import { moveBy, agentDrives } from './commands.js';
import { heldRow, heldTitle, heldFailed, targetLine, isEdited, setCode, setSimulate, resetCode, runHeld, copyLine }
  from './held-code.js';
import { result } from './held-result.js';

const HINT = { action: 'locate and spotlight, don’t act', assertion: 'evaluate it, stay held',
  backend: 'a Backend Step runs as one unit' };

/**
 * The Replay ended (#1036): why, and where its report is, the Unified Report of what it recorded, which the test
 * writes as it finishes. The page can't open a file itself: its path is copied, to open in the browser.
 */
function ended() {
  const report = state.status && state.status.report;
  return html`<div id="ended" class="aura-accent-red aura-accent-surface" ?hidden=${!state.over}>
      <p>${state.endedWhy}</p>
      ${report ? html`<p id="ended-report">Its report, once the test has finished: <code>${report}</code>
        <vaadin-button theme="tertiary small" id="copy-report" @click=${function () {
          copyText(report).then(function () { notify('Copied: open it in the browser'); },
            function () { notify('Could not copy: select the path and copy it', 'error'); });
        }}>Copy path</vaadin-button></p>` : nothing}
    </div>`;
}

class HeldStep extends StateElement {
  render() {
    const s = state.status, h = state.held;
    if (s && s.takenOver !== undefined) return this.takenOver(s);
    const row = heldRow(s);
    const title = heldTitle(s);
    // held before a step: the code can be edited and run
    const holding = !!s && s.held !== false && !!row;
    const held = holding && !state.over;
    const backend = h.kind === 'backend';
    // while the AI Agent drives, the step is its own (#905)
    const disabled = state.busy || state.over || agentDrives();
    const sim = h.simulate && !backend;
    const target = targetLine(s);
    return html`<section id="held-step" class="aura-accent-yellow" aria-label="The held step">
      <h2 id="held-kind">${title.kind}</h2>
      <h3 id="held-words">${title.words}</h3>
      <p class="of" id="held-of" ?hidden=${!(row && row.originalFailure)}>${
        row && row.originalFailure ? 'Failed here before: ' + row.originalFailure : ''}</p>
      ${this.failure(s)}
      <p class=${target && !target.found ? 'muted warn' : 'muted'} id="target" ?hidden=${!target}>${target ? target.text : ''}</p>
      <div id="held-step-code">
        <vaadin-text-area id="code" aria-label="The held step's code" spellcheck="false" autocapitalize="off"
          title="The step's own Java code. Edit it, then Run step or Simulate (Ctrl+Enter). Nothing is written to the test."
          .value=${h.code} .helperText=${h.found} .readonly=${!held || backend}
          .placeholder=${backend ? 'A Backend Step runs as one unit: run it as the test has it'
            : 'This step’s code can’t be written as code the console reads: write it, such as '
              + 'page.find(UnifiedButton.class).withText("Save").click()'}
          @value-changed=${function (e) { setCode(e.detail.value); }}
          @keydown=${function (e) { if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) { e.preventDefault(); runHeld(); } }}
        ></vaadin-text-area>
        <div class="edited" id="edited" ?hidden=${!isEdited()}>
          <vaadin-badge theme="warning small">edited, differs from the test</vaadin-badge>
          <vaadin-button theme="tertiary small" id="copy-line" title="Copy the edited line, to paste into the test"
            ?disabled=${disabled} @click=${function () { copyLine(h.code, null); }}>Copy line</vaadin-button>
          <vaadin-button theme="tertiary small" id="reset-code" ?disabled=${disabled} @click=${resetCode}>Reset to the test's code</vaadin-button>
        </div>
      </div>
      <div class="acts">
        <vaadin-button id="step" theme=${sim ? 'secondary' : 'primary'} ?disabled=${disabled} @click=${runHeld}
          title="Run the held step's code as it stands, edited or not; on a pass, hold before the next step">${sim ? 'Simulate' : 'Run step'}</vaadin-button>
        <vaadin-switch id="simulate" label="Simulate" .checked=${sim} ?hidden=${backend} ?disabled=${!held}
          @checked-changed=${function (e) { setSimulate(e.detail.value); }}></vaadin-switch>
        <span class="muted" id="simulate-hint">${holding ? HINT[h.kind] || '' : ''}</span>
        <vaadin-button data-cmd="bypass" id="bypass" ?hidden=${!(heldFailed(s) && s.bypassable)} ?disabled=${disabled}
          @click=${function () { moveBy('bypass'); }}
          title="Move past the failed step without running it again; the Replay records it bypassed">${
          s && s.heldStep ? 'Bypass step ' + s.heldStep : 'Bypass'}</vaadin-button>
      </div>
      <div id="held-result" aria-live="polite">${result(h.result)}</div>
      ${ended()}
    </section>`;
  }

  /** Taken over (#937): nothing is held to run; the person explores in the browser until they end the Replay. */
  takenOver(s) {
    const moments = s.explored || 0;
    return html`<section id="held-step" class="aura-accent-blue" aria-label="Taken over">
      <h2 id="held-kind">Taken over before step ${s.takenOverStep || s.takenOver}</h2>
      <h3 id="held-words">Explore the application in its browser window</h3>
      <p id="taken-over-hint">The test runs no more steps. Click, type and navigate in the application as you like: the
        Replay records the server logs, the console messages, a screenshot and what changed on the page each time the
        page settles after what you did. End the Replay when you are done; its report lists what was recorded.</p>
      <p class="muted" id="explored" aria-live="polite">${moments === 0 ? 'Nothing recorded yet.'
        : moments + (moments === 1 ? ' moment recorded.' : ' moments recorded.')}</p>
      ${ended()}
    </section>`;
  }

  /** Held after a failure (#900): the failure, what to do next, and whether the step can be bypassed. */
  failure(s) {
    const failed = heldFailed(s);
    const step = failed && s.heldStep ? 'step ' + s.heldStep : 'the step';
    return html`<div id="held-failed" class="aura-accent-red" role="status" ?hidden=${!failed}>
        <p class="of" id="held-failure">${failed ? 'Failed now: ' + s.failure : ''}</p>
        <p id="held-failed-hint">${failed ? 'The Replay stays held before ' + step + '. ' + (s.bypassable
          ? 'Edit and run again until it is green, or bypass it.'
          : 'Edit and run again until it is green, or end: it returns a value the test uses, so it can’t be bypassed.') : ''}</p>
        <p class="muted" id="held-failed-page">The page is as the failed attempt left it: running the step again doesn’t roll it back.</p>
      </div>`;
  }
}

customElements.define('console-held-step', HeldStep);
