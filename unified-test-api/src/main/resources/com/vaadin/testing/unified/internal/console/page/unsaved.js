// Before end or resume while an edit isn't copied (#899): the edits, and End anyway, Copy it first or Cancel.
import { html } from 'lit';
import { state, changed, StateElement } from './store.js';
import { moveBy } from './commands.js';
import { oneLine, copyEdits } from './held-code.js';

class Unsaved extends StateElement {
  render() {
    const u = state.unsaved || { command: 'end', edits: [], open: false };
    const verb = u.command === 'resume' ? 'Resume' : 'End';
    return html`<vaadin-confirm-dialog id="unsaved" header="Your edit is not in the test" cancel-button-visible
      reject-button-visible reject-text="Copy it first" confirm-theme="error primary" .confirmText=${verb + ' anyway'}
      .opened=${u.open} @opened-changed=${this.openedChanged} @confirm=${this.confirm} @reject=${this.reject}
      ><div id="unsaved-message"><p>${u.edits.length === 1 ? 'This edit isn’t in the test yet:' : 'These edits aren’t in the test yet:'}</p>${
      u.edits.map(function (e) { return html`<code class="unsaved-edit">${oneLine(e) + ';'}</code>`; })}<p>Nothing is ever written to the test: copy it there yourself. ${
      verb} anyway?</p></div></vaadin-confirm-dialog>`;
  }

  // Escape and Cancel only close it; the command asked about stays until another is
  openedChanged(e) {
    if (state.unsaved && !e.detail.value && state.unsaved.open) {
      state.unsaved.open = false;
      changed();
    }
  }

  confirm() {
    const asked = state.unsaved;
    state.unsaved = null;
    changed();
    if (asked) moveBy(asked.command);
  }

  // Copy it first copies, and ends nothing
  reject() {
    if (state.unsaved) copyEdits(state.unsaved.edits);
  }
}

customElements.define('console-unsaved', Unsaved);
