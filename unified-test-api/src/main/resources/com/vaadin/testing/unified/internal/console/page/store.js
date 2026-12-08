// The console page's one state (#933): every component renders from it, and every feature changes it here rather
// than in another feature's DOM. A change is announced with changed(); components then render again.
import { LitElement } from 'lit';

/** The console's token, from the page's own URL: every request to the endpoint carries it. */
export const token = new URLSearchParams(location.search).get('token') || '';

/** The scenario this Replay holds, as the page's shell names it. */
export const scenario = document.documentElement.dataset.scenario || '';

export const state = {
  /** The last `status` answer; null until the first. */
  status: null,
  /** A command is waiting for its answer: nothing else is sent meanwhile. */
  busy: false,
  /** The Replay ended, or the page lost it: nothing more is sent. */
  over: false,
  /** Why it ended, as the held step's card says it. */
  endedWhy: '',

  /** The held step's card (#899): its code, as the test has it and as edited, and what became of the edits. */
  held: {
    index: null,      // the held step's index, while held before one
    own: '',          // its own code, as the test has it ('' when the console can't write it)
    kind: null,       // action, assertion or backend
    code: '',         // the code in the editor, edited or not
    simulate: false,  // Simulate is on: the step button simulates instead of running
    found: '',        // "Found: N" under the code
    result: null,     // the last answer of Run step or Simulate, shown under the buttons
    copied: {},       // the code copied, normalised, as keys
    uncopied: {}      // edits that ran and passed, by step index, not copied yet
  },
  /** End or resume, asked first while an edit isn't copied: {command, edits, open}; null before any. */
  unsaved: null,

  /** One entry per command sent, newest first (#901): {id, verb, step, to, code, answer}; answer undefined until it comes. */
  history: [],

  /**
   * The conversation the endpoint keeps (#905), but the person's own commands, which `history` has: the AI Agent's
   * commands, both sides' notes, changes of Driver and hand actions, oldest first: {number, at, from, kind, text,
   * answer}. `said`: how many entries the page has read.
   */
  conversation: [],
  said: 0,

  /** The Page now tab (#898, #902). */
  page: {
    live: null,       // the live page's last `describe rows` answer
    shown: null,      // the answer the grid shows: the live page's, or a snapshot's
    allKinds: [],     // the kinds on the shown page, for the filter
    snapshot: null,   // the step whose page the grid shows, {index, number, error}; null: the live page
    filter: '',       // the text filter
    kinds: [],        // the kinds picked in the filter
    interactive: false,
    pickedRow: null,  // the row of the last component picked in the browser (#903)
    picks: 0          // how many were picked: each pick selects its row and scrolls to it
  },
  /** Pick in browser (#903). */
  pick: { picking: false, note: '' },
  /** The selected tab: 0 Page now, 1 Conversation. */
  tab: 0
};

const listeners = new Set();

/** Tells every component, and every feature that follows the state, that it changed. */
export function changed() {
  listeners.forEach(function (listener) { listener(); });
}

/** Calls `listener` on every change, from now on. */
export function subscribe(listener) {
  listeners.add(listener);
  return function () { listeners.delete(listener); };
}

/**
 * A component of the page: rendered from the state, again on every change. It renders into the page itself, not a
 * shadow root, so that the page's one stylesheet styles it and its ids are the page's.
 */
export class StateElement extends LitElement {
  createRenderRoot() {
    return this;
  }

  connectedCallback() {
    super.connectedCallback();
    this.unsubscribe = subscribe(() => this.requestUpdate());
  }

  disconnectedCallback() {
    super.disconnectedCallback();
    this.unsubscribe();
  }
}
