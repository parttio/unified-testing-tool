// The Video Walkthrough page (ADR 0036): the run's recorded scenarios, and one scenario's video with its User Steps
// as chapters beside it. The page draws on the video, never in the recorded page (ADR 0010): the Step Target's box,
// read before the step acted, and the current User Step as a caption. The test ran at its own speed; the page holds
// on each step for as long as the person chooses.
import { LitElement, html, nothing } from 'lit';
import '@vaadin/button/vaadin-button.js';
import '@vaadin/badge/vaadin-badge.js';

const HOLDS = [0, 800, 1500, 3000];
const STOP = 'walkthrough/stop';

/** The User Steps in the order they ran, those inside a step group or Backend Step with its name. */
function userSteps(entries, within = null, out = []) {
  for (const e of entries || []) {
    if (e.type === 'step') out.push({ ...e, within });
    else if (e.type === 'group' || e.type === 'backend') userSteps(e.steps, e.name, out);
  }
  return out;
}

const isCheck = (s) => s.verb === 'see' || s.verb === 'expect' || (s.text || '').startsWith('see ');
const mark = (s) => (s.status === 'failed' ? '✗' : isCheck(s) ? '✓' : '•');
const noAssertion = (s) => (s.viewChanges || []).filter((c) => c.noAssertion);
const clock = (ms) => (Math.max(0, ms) / 1000).toFixed(1) + ' s';

/** Plays one video, holding on each User Step as it starts. */
class Playback {
  constructor(host, steps) {
    this.host = host;
    this.steps = steps;
    this.holdMs = 1500;
    this.rate = 1;
    this.current = -1;
    this.holding = false;
    this.playing = false;
    this.held = new Set();
    this.video = null;
  }

  attach(video) {
    if (this.video === video) return;
    this.video = video;
    video.playbackRate = this.rate;
    video.addEventListener('ended', () => { this.playing = false; this.host.requestUpdate(); });
    const loop = () => { if (this.video === video) { this.tick(); requestAnimationFrame(loop); } };
    requestAnimationFrame(loop);
  }

  stepAt(ms) {
    let at = -1;
    this.steps.forEach((s, i) => { if (s.video && s.video.startMs <= ms) at = i; });
    return at;
  }

  tick() {
    const v = this.video;
    const at = this.stepAt(v.currentTime * 1000);
    if (at === this.current) return;
    this.current = at;
    if (at >= 0 && this.playing && this.holdMs > 0 && !this.held.has(at)) {
      this.held.add(at);
      this.holding = true;
      v.pause();
      clearTimeout(this.timer);
      this.timer = setTimeout(() => {
        this.holding = false;
        if (this.playing) v.play();
        this.host.requestUpdate();
      }, this.holdMs / this.rate);
    }
    this.host.requestUpdate();
  }

  toggle() {
    const v = this.video;
    if (!v) return;
    if (this.playing) {
      this.playing = false;
      this.holding = false;
      clearTimeout(this.timer);
      v.pause();
    } else {
      if (v.ended) { this.held.clear(); v.currentTime = 0; }
      this.playing = true;
      v.play();
    }
    this.host.requestUpdate();
  }

  seek(i) {
    const v = this.video;
    if (!v || !this.steps[i] || !this.steps[i].video) return;
    clearTimeout(this.timer);
    this.holding = false;
    this.held = new Set(Array.from({ length: i + 1 }, (_, k) => k)); // no hold on the step just picked
    v.currentTime = this.steps[i].video.startMs / 1000 + 0.001;
    this.current = i;
    this.host.requestUpdate();
  }

  step(delta) {
    this.seek(Math.min(this.steps.length - 1, Math.max(0, this.current + delta)));
  }

  setRate(rate) {
    this.rate = rate;
    if (this.video) this.video.playbackRate = rate;
    this.host.requestUpdate();
  }
}

function changeLine(c) {
  return html`<div class="change ${c.noAssertion ? 'no-assertion' : ''}">${c.text}${c.noAssertion
    ? html` <span class="tag">no assertion</span>` : nothing}</div>`;
}

class WalkthroughApp extends LitElement {
  createRenderRoot() { return this; } // styled by walkthrough.css

  constructor() {
    super();
    this.index = null;
    this.scenario = null;
    this.pb = null;
    this.showHighlight = true;
    this.stopped = false;
    this.error = null;
    addEventListener('hashchange', () => this.open());
    addEventListener('keydown', (e) => {
      if (!this.pb || (e.target.closest && e.target.closest('input, textarea, [contenteditable]'))) return;
      if (e.key === ' ') { e.preventDefault(); this.pb.toggle(); }
      else if (e.key === ',') this.pb.step(-1);
      else if (e.key === '.') this.pb.step(1);
      else if (e.key === 'h') { this.showHighlight = !this.showHighlight; this.requestUpdate(); }
    });
    fetch('walkthrough/index.json').then((r) => r.json())
      .then((index) => { this.index = index; this.open(); })
      .catch((e) => { this.error = 'The list of recorded tests could not be read: ' + e; this.requestUpdate(); });
  }

  /** The scenario the address names after #, or the list. */
  open() {
    const dir = decodeURIComponent(location.hash.slice(1));
    const entry = this.index && this.index.scenarios.find((s) => s.dir === dir && s.video);
    this.scenario = null;
    this.pb = null;
    if (!entry) { this.requestUpdate(); return; }
    fetch(entry.dir + 'user-steps.json').then((r) => r.json()).then((json) => {
      this.scenario = { entry, json, steps: userSteps(json.steps) };
      this.pb = new Playback(this, this.scenario.steps);
      this.requestUpdate();
    }).catch((e) => { this.error = 'The steps of ' + entry.dir + ' could not be read: ' + e; this.requestUpdate(); });
    this.requestUpdate();
  }

  stopServing() {
    fetch(STOP, { method: 'POST' }).finally(() => { this.stopped = true; this.requestUpdate(); });
  }

  updated() {
    const v = this.querySelector('.stage video');
    if (v && this.pb) this.pb.attach(v);
  }

  render() {
    return html`
      <header>
        <div class="kind">Video Walkthrough</div>
        ${this.scenario ? html`<h1>${this.scenario.json.displayName}</h1>
          <div class="muted">${(this.scenario.json.testClass || '').replace(/^.*\./, '')}.${this.scenario.json.testMethod}
            · ${this.scenario.json.tool} · ${this.scenario.json.viewport
              ? this.scenario.json.viewport.width + ' × ' + this.scenario.json.viewport.height : ''}
            · ${this.scenario.json.status} · <a href="#">all recorded tests</a> · <a href="report.html">report</a></div>`
          : html`<h1>Recorded tests</h1><div class="muted"><a href="report.html">report</a></div>`}
        <vaadin-button class="stop" theme="tertiary small" ?disabled=${this.stopped} @click=${() => this.stopServing()}
          title="Ends the wait of the run that serves this page">${this.stopped ? 'Stopped serving' : 'Stop serving'}</vaadin-button>
      </header>
      ${this.error ? html`<p class="error">${this.error}</p>` : nothing}
      ${this.scenario ? this.player() : this.list()}`;
  }

  list() {
    if (!this.index) return html`<p class="muted">Loading…</p>`;
    return html`<ul class="tests">${this.index.scenarios.map((s) => html`<li>
      <span class="mk ${s.status === 'failed' ? 'fail' : s.status === 'passed' ? 'ok' : ''}">${s.status === 'failed' ? '✗' : s.status === 'passed' ? '✓' : '–'}</span>
      ${s.video ? html`<a href="#${s.dir}">${s.displayName}</a>` : html`<span>${s.displayName}</span>`}
      <span class="muted">${s.testClass.replace(/^.*\./, '')}</span>
      ${s.video ? nothing : html`<div class="why">${s.missing}</div>`}</li>`)}</ul>`;
  }

  player() {
    const pb = this.pb;
    const steps = this.scenario.steps;
    const s = steps[pb.current];
    const box = s && s.video && s.video.box && !s.video.box.missing && !s.window ? s.video.box : null;
    const failure = this.scenario.json.failure;
    return html`
      <div class="controls">
        <vaadin-button theme="primary" @click=${() => pb.toggle()}>${pb.playing ? 'Pause' : 'Play'}</vaadin-button>
        <vaadin-button @click=${() => pb.step(-1)} title="Previous User Step (,)">‹ Step</vaadin-button>
        <vaadin-button @click=${() => pb.step(1)} title="Next User Step (.)">Step ›</vaadin-button>
        <span class="group"><span class="lbl">Hold on each step</span>${HOLDS.map((ms) => html`<vaadin-button
          theme=${pb.holdMs === ms ? 'primary small' : 'tertiary small'}
          @click=${() => { pb.holdMs = ms; this.requestUpdate(); }}>${ms === 0 ? 'none' : clock(ms)}</vaadin-button>`)}</span>
        <span class="group"><span class="lbl">Speed</span>${[0.5, 1].map((r) => html`<vaadin-button
          theme=${pb.rate === r ? 'primary small' : 'tertiary small'} @click=${() => pb.setRate(r)}>${r}×</vaadin-button>`)}</span>
        <label class="group"><input type="checkbox" .checked=${this.showHighlight}
          @change=${(e) => { this.showHighlight = e.target.checked; this.requestUpdate(); }}> Step Target (h)</label>
      </div>
      <div class="layout">
        <div class="main">
          <div class="stage">
            <video src=${this.scenario.entry.dir + this.scenario.entry.video} muted playsinline preload="auto"></video>
            ${box && this.showHighlight ? html`<div class="spot" style="left:${box.x * 100}%;top:${box.y * 100}%;width:${box.width * 100}%;height:${box.height * 100}%"></div>` : nothing}
            ${pb.holding ? html`<div class="hold" title="Holding on this User Step">❚❚ hold</div>` : nothing}
          </div>
          <div class="caption">${s ? html`<span class="num">${s.number}</span> ${s.text}
              ${s.window ? html`<span class="muted">· ran in ${s.window}, not recorded</span>` : nothing}
              ${s.status === 'failed' && failure ? html`<div class="failure">✗ ${failure.message}</div>` : nothing}`
            : html`<span class="muted">Before the first User Step</span>`}</div>
        </div>
        <ol class="chapters">${steps.map((st, i) => html`<li class=${i === pb.current ? 'on' : ''} @click=${() => pb.seek(i)}>
          <div class="row"><span class="mk ${mark(st) === '✓' ? 'ok' : mark(st) === '✗' ? 'fail' : ''}">${mark(st)}</span>
            <span class="txt">${st.within ? html`<span class="within">${st.within} ›</span> ` : nothing}${st.text}</span>
            ${noAssertion(st).length ? html`<vaadin-badge theme="warning small">${noAssertion(st).length} no assertion</vaadin-badge>` : nothing}
            <span class="t">${st.video ? clock(st.video.startMs) : ''}</span></div>
          ${i === pb.current ? this.details(st) : nothing}
        </li>`)}</ol>
      </div>
      <p class="note">Keys: Space plays or pauses · , and . go to the previous or next User Step · h shows the Step Target.
        The test ran at its own speed; the page holds on each User Step.</p>`;
  }

  /** The current User Step's View Changes, Assertion Status and Misplaced Assertion. */
  details(st) {
    const changes = st.viewChanges || [];
    return html`<div class="details">
      ${changes.length ? changes.map(changeLine) : nothing}
      ${st.viewChangesLeftOut ? html`<div class="muted">and ${st.viewChangesLeftOut} more</div>` : nothing}
      ${st.assertionStatus ? html`<div class="status">${st.assertionStatus.text}</div>` : nothing}
      ${st.misplacedAssertion ? html`<div class="status warn">${st.misplacedAssertion.text}</div>` : nothing}
    </div>`;
  }
}
customElements.define('walkthrough-app', WalkthroughApp);
