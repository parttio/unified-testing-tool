// PROTOTYPE #768, throwaway. The Video Walkthrough player: chapters beside the video (variant A, chosen 2026-12-07).
import { LitElement, html, nothing } from 'lit';
import '@vaadin/button/vaadin-button.js';
import '@vaadin/badge/vaadin-badge.js';

const HOLDS = [0, 800, 1500, 3000];

// ------------------------------------------------------------------ the engine: one video, holds on each step

class Playback {
  constructor(host, data) {
    this.host = host;
    this.data = data;
    this.recording = 'normal';
    this.holdMs = 1500;
    this.rate = 1;
    this.current = -1;      // the step the video is in, -1 before the first
    this.holding = false;
    this.playing = false;
    this.video = null;
    this.held = new Set();  // steps already held in this pass, so a seek back doesn't hold twice in a row
  }
  get marks() { return this.data.recordings[this.recording].steps; }
  get src() { return this.data.recordings[this.recording].video; } // Serve.java answers range requests: it seeks
  attach(video) {
    if (this.video === video) return;
    this.video = video;
    video.playbackRate = this.rate;
    video.addEventListener('ended', () => { this.playing = false; this.host.requestUpdate(); });
    const loop = () => { this.tick(); requestAnimationFrame(loop); };
    requestAnimationFrame(loop);
  }
  stepAt(ms) {
    let i = -1;
    this.marks.forEach((m, k) => { if (m.startMs <= ms) i = k; });
    return i;
  }
  tick() {
    const v = this.video;
    if (!v) return;
    const i = this.stepAt(v.currentTime * 1000);
    if (i !== this.current) {
      this.current = i;
      if (i >= 0 && this.playing && this.holdMs > 0 && !this.held.has(i)) {
        this.held.add(i);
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
  }
  toggle() {
    const v = this.video;
    if (this.playing) {
      this.playing = false; this.holding = false; clearTimeout(this.timer); v.pause();
    } else {
      if (v.ended) { this.held.clear(); v.currentTime = 0; }
      this.playing = true; v.play();
    }
    this.host.requestUpdate();
  }
  seek(i) {
    const v = this.video;
    clearTimeout(this.timer);
    this.holding = false;
    this.held = new Set(Array.from({ length: i + 1 }, (_, k) => k)); // don't hold on the step just picked
    v.currentTime = Math.max(0, this.marks[i].startMs) / 1000 + 0.001;
    this.current = i;
    this.host.requestUpdate();
  }
  step(delta) {
    this.seek(Math.min(this.marks.length - 1, Math.max(0, this.current + delta)));
  }
  setRecording(key) {
    this.recording = key;
    this.playing = false; this.holding = false; this.current = -1; this.held.clear();
    clearTimeout(this.timer);
    this.host.requestUpdate();
  }
  setRate(rate) { this.rate = rate; if (this.video) this.video.playbackRate = rate; this.host.requestUpdate(); }
}

// ------------------------------------------------------------------ shared bits

const mark = (s) => s.status === 'failed' ? '✗' : (isCheck(s) ? '✓' : '•');
const isCheck = (s) => s.verb === 'see' || s.verb === 'expect' || (s.text || '').startsWith('see ');
const unchecked = (s) => (s.viewChanges || []).filter((c) => c.checked === false);
const clock = (ms) => (Math.max(0, ms) / 1000).toFixed(1) + ' s';

function changeLine(c, compact) {
  const cls = c.checked === false ? 'change unchecked' : (c.checked === null ? 'change nav' : 'change checked');
  const tag = c.checked === false ? html`<span class="tag">not checked</span>`
    : (c.checked === null || compact ? nothing : html`<span class="tag ok">checked</span>`);
  return html`<div class=${cls}>${c.text}${c.handAdded ? html`<sup title="hand-added for the prototype">*</sup>` : nothing} ${tag}</div>`;
}

/** The video with the Step Target highlight drawn over it, from the box the step recorded (ADR 0010). */
function stage(app, pb, overlay = nothing) {
  const s = pb.data.steps[pb.current];
  const h = s && s.highlight;
  return html`<div class="stage">
    <video src=${pb.src} muted playsinline preload="auto"
      @loadedmetadata=${(e) => pb.attach(e.target)} ${refVideo(pb)}></video>
    ${h && app.showHighlight ? html`<div class="spot" style="left:${h.x * 100}%;top:${h.y * 100}%;width:${h.width * 100}%;height:${h.height * 100}%"></div>` : nothing}
    ${pb.holding ? html`<div class="hold-dot" title="Holding on this step">❚❚ hold</div>` : nothing}
    ${overlay}
  </div>`;
}
// a stand-in for a ref directive: attach the engine as soon as the element exists
function refVideo(pb) { queueMicrotask(() => { const v = document.querySelector('.stage video'); if (v) pb.attach(v); }); return nothing; }

function controls(app, pb) {
  return html`<div class="controls">
    <vaadin-button theme="primary" @click=${() => pb.toggle()}>${pb.playing ? 'Pause' : 'Play'}</vaadin-button>
    <vaadin-button @click=${() => pb.step(-1)} title="Previous step (,)">‹ Step</vaadin-button>
    <vaadin-button @click=${() => pb.step(1)} title="Next step (.)">Step ›</vaadin-button>
    <span class="group"><span class="lbl">Hold on each step</span>
      ${HOLDS.map((ms) => html`<vaadin-button theme=${pb.holdMs === ms ? 'primary small' : 'tertiary small'}
          @click=${() => { pb.holdMs = ms; app.requestUpdate(); }}>${ms === 0 ? 'none' : clock(ms)}</vaadin-button>`)}</span>
    <span class="group"><span class="lbl">Speed</span>
      ${[0.5, 1].map((r) => html`<vaadin-button theme=${pb.rate === r ? 'primary small' : 'tertiary small'}
          @click=${() => pb.setRate(r)}>${r}×</vaadin-button>`)}</span>
    <label class="group"><input type="checkbox" .checked=${app.showHighlight}
      @change=${(e) => { app.showHighlight = e.target.checked; app.requestUpdate(); }}> Highlight (h)</label>
  </div>`;
}

// ------------------------------------------------------------------ chapters beside the video

function chapters(app, pb) {
  const steps = pb.data.steps;
  const s = steps[pb.current];
  return html`<div class="va">
    <div class="va-main">
      ${stage(app, pb)}
      <div class="va-caption">${s ? html`<span class="num">${s.number}</span> ${s.text}` : html`<span class="muted">Before the first step</span>`}</div>
    </div>
    <ol class="va-chapters">
      ${steps.map((st, i) => html`<li class=${i === pb.current ? 'on' : ''} @click=${() => pb.seek(i)}>
        <div class="row"><span class="mk ${mark(st) === '✓' ? 'ok' : ''}">${mark(st)}</span>
          <span class="txt">${st.text}</span>
          ${unchecked(st).length ? html`<vaadin-badge theme="warning small">${unchecked(st).length} not checked</vaadin-badge>` : nothing}
          <span class="t">${clock(pb.marks[i].startMs)}</span></div>
        ${i === pb.current && (st.viewChanges || []).length ? html`<div class="changes">${st.viewChanges.map((c) => changeLine(c))}</div>` : nothing}
      </li>`)}
    </ol>
  </div>`;
}

// ------------------------------------------------------------------ the page

class WalkthroughApp extends LitElement {
  createRenderRoot() { return this; } // styled by player.css, like the console page
  constructor() {
    super();
    this.showHighlight = true;
    this.pb = null;
    fetch('data/walkthrough.json').then((r) => r.json()).then((d) => { this.pb = new Playback(this, d); this.requestUpdate(); });
    addEventListener('keydown', (e) => {
      if (e.target.closest && e.target.closest('input, textarea, [contenteditable]')) return;
      if (!this.pb) return;
      else if (e.key === ' ') { e.preventDefault(); this.pb.toggle(); }
      else if (e.key === ',') this.pb.step(-1);
      else if (e.key === '.') this.pb.step(1);
      else if (e.key === 'h') { this.showHighlight = !this.showHighlight; this.requestUpdate(); }
    }, true);
  }
  render() {
    if (!this.pb) return html`<p class="muted">Loading…</p>`;
    const t = this.pb.data.test;
    return html`
      <header><div class="kind">Video Walkthrough <vaadin-badge theme="contrast small">prototype</vaadin-badge></div>
        <h1>${t.displayName}</h1>
        <div class="muted">${t.class.replace(/^.*\./, '')}.${t.method} · Playwright · ${t.viewport.width}×${t.viewport.height} · ${t.status}</div></header>
      ${controls(this, this.pb)}
      <main>${chapters(this, this.pb)}</main>
      <p class="note">* hand-added View Change, not in the real run: shows how a change no check reads looks.
        Keys: Space play/pause · , . previous/next step · h highlight.</p>`;
  }
}
customElements.define('walkthrough-app', WalkthroughApp);
