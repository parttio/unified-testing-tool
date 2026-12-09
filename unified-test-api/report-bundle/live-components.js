// The Unified Report in live mode (#1036): its own components, those the held step's controls add, and Lit, which the
// live mode's modules import (as `lit`, through the page's import map and lit.js). Served by a Replay's console
// endpoint from the jar, never copied into an evidence directory: a run's report loads vaadin-components.js alone.
import './report-components.js';
import '@vaadin/checkbox';
import '@vaadin/confirm-dialog';
import '@vaadin/multi-select-combo-box';
import '@vaadin/notification';
import '@vaadin/switch';
import '@vaadin/tabs';
import '@vaadin/tabsheet';
import '@vaadin/text-area';
import { LitElement, html, nothing, render } from 'lit';
import { repeat } from 'lit/directives/repeat.js';
import { styleMap } from 'lit/directives/style-map.js';

// the one Lit the components themselves render with
window.UnifiedLit = Object.freeze({ LitElement, html, nothing, render, repeat, styleMap });
