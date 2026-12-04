// The top bar: the scenario, where the Replay is held, the commands that move it on (asked first while an edit isn't
// copied), and Copy prompt.
import { html, nothing, render } from 'lit';
import { state, scenario, changed, StateElement } from './store.js';
import { post, moveBy } from './commands.js';
import { heldRow, heldLine, heldTitle, heldFailed, targetLine, isEdited, oneLine, uncopiedEdits } from './held-code.js';
import { result } from './held-result.js';
import { copyText, notify } from './clipboard.js';

/** "Held before step 2 of 4 · Playwright · chromium", or what became of the Replay. */
function whereLine() {
  const s = state.status;
  if (state.over) return 'The Replay has ended.';
  if (!s) return 'Connecting…';
  let line = heldLine(s);
  if (s.held !== false && (s.tool || s.browser)) line += ' · ' + [s.tool, s.browser].filter(Boolean).join(' · ');
  return line;
}

/** End or resume, while an edit isn't copied: asked first (#899). */
function command(cmd) {
  const edits = /^(end|resume)\b/.test(cmd) ? uncopiedEdits() : [];
  if (!edits.length) {
    moveBy(cmd);
    return;
  }
  state.unsaved = { command: cmd, edits: edits, open: true };
  changed();
}

class TopBar extends StateElement {
  connectedCallback() {
    super.connectedCallback();
    this.measure = () => this.measureTop();
    window.addEventListener('resize', this.measure);
  }

  disconnectedCallback() {
    super.disconnectedCallback();
    window.removeEventListener('resize', this.measure);
  }

  /** The sidebar sits under the sticky top bar, whatever its height. */
  measureTop() {
    const top = this.closest('#top') || this;
    document.documentElement.style.setProperty('--top-height', top.offsetHeight + 'px');
  }

  updated() {
    this.measureTop();
  }

  render() {
    const disabled = state.busy || state.over;
    const button = (cmd, title, label, theme) => html`<vaadin-button data-cmd=${cmd} theme=${theme || nothing} title=${title}
      ?disabled=${disabled} @click=${() => command(cmd)}>${label}</vaadin-button>`;
    return html`<div class="title">
        <h1>${scenario}</h1>
        <p class="muted" id="where">${whereLine()}</p>
      </div>
      <div class="commands">
        ${button('finish', 'Run to the end of the User Task', 'finish')}
        ${button('resume', 'Run the rest of the test without holding', 'resume')}
        ${button('end', 'Stop the test now', 'end', 'error')}
        <vaadin-button data-cmd="end all" id="end-all" theme="error" ?hidden=${!(state.status && state.status.endAll)}
          title="Stop the test now and skip the remaining failed scenarios" ?disabled=${disabled}
          @click=${() => command('end all')}>end all</vaadin-button>
        <vaadin-button id="copy-prompt" theme="tertiary" ?disabled=${disabled} @click=${copyPrompt}
          title="Copy the held step, its failure, the current code and the page view, as a prompt for an AI Agent">Copy prompt</vaadin-button>
      </div>`;
  }
}

// ---------------------------------------------------------------- Copy prompt

function copyPrompt() {
  if (state.over) return;
  post('describe')
    .then(function (r) { return r.json(); })
    .catch(function () { return {}; })
    .then(function (answer) { return copyText(promptText(answer.view)); })
    .then(function () { notify('Copied: the step, its failure, the code and the page view, as a prompt for an AI Agent'); },
      function () { notify('Could not copy the prompt', 'error'); });
}

/** The held step, its failure, its code and the page's Findable View, as a prompt for an AI Agent. */
function promptText(view) {
  const s = state.status, h = state.held;
  const row = heldRow(s);
  const title = heldTitle(s);
  const lines = ['A Unified UI Test’s Replay is held before a step. Suggest the line the test needs, or say why the step fails.', '',
    'Scenario: ' + scenario,
    'Held: ' + whereLine(),
    'Step: ' + title.words + ' (' + title.kind + ')'];
  if (row && row.originalFailure) lines.push('Failed here before: ' + row.originalFailure);
  if (heldFailed(s)) lines.push('Failed now: ' + s.failure);
  const target = targetLine(s);
  if (target && target.text) lines.push(target.text);
  if (h.kind === 'backend') {
    lines.push('It is a Backend Step: it runs as one unit, and its code isn’t shown.');
  } else {
    lines.push('The test’s code: ' + (h.own || '(the console can’t write it)'));
    if (isEdited()) lines.push('The code now, edited: ' + oneLine(h.code));
  }
  // the last result, as the card shows it
  const shown = document.createElement('div');
  render(result(h.result), shown);
  const res = shown.textContent.trim();
  if (res) lines.push('The last result: ' + res);
  if (row == null && h.index == null) lines.push('No step is held now.');
  lines.push('', 'The page now (its Findable View, each component with the lookup that finds it):');
  return lines.concat(view && view.length ? view : ['(not available)']).join('\n');
}

customElements.define('console-top-bar', TopBar);
