// The Page now | Conversation tabs under the held step's card (#905: the History became the Conversation). A snapshot or
// a pick shows Page now.
import { html } from 'lit';
import { state, changed, StateElement } from './store.js';
import './page-now.js';
import { lineCount } from './history.js';

class Tabs extends StateElement {
  render() {
    return html`<vaadin-tabsheet id="tabs" .selected=${state.tab}
        @selected-changed=${function (e) { if (state.tab !== e.detail.value) { state.tab = e.detail.value; changed(); } }}>
      <vaadin-tabs slot="tabs">
        <vaadin-tab id="page-now-tab">Page now</vaadin-tab>
        <vaadin-tab id="history-tab">Conversation <vaadin-badge theme="small" id="history-count">${lineCount()}</vaadin-badge></vaadin-tab>
      </vaadin-tabs>
      <div tab="page-now-tab" id="page-now"><console-page-now></console-page-now></div>
      <div tab="history-tab" id="history-panel"><console-history></console-history></div>
    </vaadin-tabsheet>`;
  }
}

customElements.define('console-tabs', Tabs);
