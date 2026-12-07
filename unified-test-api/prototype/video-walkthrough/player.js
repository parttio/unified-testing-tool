// PROTOTYPE #768, throwaway. One playback engine, three ways to show it (?variant=A|B|C).
import { LitElement, html, nothing } from 'lit';
import '@vaadin/button/vaadin-button.js';
import '@vaadin/badge/vaadin-badge.js';
import '@vaadin/grid/vaadin-grid.js';
import '@vaadin/tabs/vaadin-tabs.js';
import { columnBodyRenderer } from '@vaadin/grid/lit.js';

const VARIANTS = { A: 'Chapters beside the video', B: 'Subtitles over the video', C: 'Review table' };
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
  // a blob: URL, so the video seeks whatever the server (python's http.server answers no range requests)
  get src() { return this.blobs[this.recording] || ''; }
  async loadBlobs() {
    const blobs = {};
    for (const [k, r] of Object.entries(this.data.recordings)) {
      blobs[k] = URL.createObjectURL(await (await fetch(r.video)).blob());
    }
    this.blobs = blobs;
    this.host.requestUpdate();
  }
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
    <span class="group"><span class="lbl">Recording</span>
      <vaadin-tabs selected=${pb.recording === 'normal' ? 0 : 1}
        @selected-changed=${(e) => { const k = e.detail.value === 0 ? 'normal' : 'slowmo'; if (k !== pb.recording) pb.setRecording(k); }}>
        <vaadin-tab>Normal speed</vaadin-tab><vaadin-tab>slowMo 250 ms</vaadin-tab>
      </vaadin-tabs></span>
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

// ------------------------------------------------------------------ variant A: chapters beside the video

function variantA(app, pb) {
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

// ------------------------------------------------------------------ variant B: subtitles over the video

function variantB(app, pb) {
  const steps = pb.data.steps;
  const s = steps[pb.current];
  const total = Math.max(...pb.marks.map((m) => m.endMs)) + 400;
  const sub = s ? html`<div class="vb-sub">
      <div class="vb-line"><span class="mk">${mark(s)}</span> ${s.text}</div>
      ${(s.viewChanges || []).filter((c) => c.checked !== null).length ? html`<div class="vb-chips">
        ${s.viewChanges.filter((c) => c.checked !== null).map((c) => html`<span class="chip ${c.checked ? '' : 'warn'}">${c.text}${c.checked ? ' ✓' : ' · not checked'}</span>`)}
      </div>` : nothing}
    </div>` : nothing;
  return html`<div class="vb">
    ${stage(app, pb, sub)}
    <div class="vb-timeline" title="Click a step to jump to it">
      ${steps.map((st, i) => {
        const m = pb.marks[i];
        const left = m.startMs / total * 100, width = Math.max(1.5, (m.endMs - m.startMs) / total * 100);
        return html`<div class="seg ${i === pb.current ? 'on' : ''} ${unchecked(st).length ? 'warn' : ''} ${isCheck(st) ? 'check' : ''}"
            style="left:${left}%;width:${width}%" @click=${() => pb.seek(i)} title=${st.text}>${st.number}</div>`;
      })}
      <div class="playhead" style="left:${(pb.video ? pb.video.currentTime * 1000 : 0) / total * 100}%"></div>
    </div>
    <div class="vb-legend"><span class="seg-k"></span> action <span class="seg-k check"></span> check <span class="seg-k warn"></span> changed something no check reads</div>
  </div>`;
}

// ------------------------------------------------------------------ variant C: review table under a small video

function variantC(app, pb) {
  const steps = pb.data.steps;
  const s = steps[pb.current];
  return html`<div class="vc">
    <div class="vc-top">
      <div class="vc-video">${stage(app, pb)}</div>
      <div class="vc-card">
        ${s ? html`<div class="vc-step">Step ${s.number} of ${steps.length} · ${clock(pb.marks[pb.current].startMs)}</div>
          <h2><span class="mk">${mark(s)}</span> ${s.text}</h2>
          <div class="vc-where">${s.callSite ? `${s.callSite.file}:${s.callSite.line}` : ''}</div>
          <h3>View Changes</h3>
          ${(s.viewChanges || []).length ? s.viewChanges.map((c) => changeLine(c)) : html`<div class="muted">None</div>`}
          ${s.assertionStatus ? html`<div class="vc-status">${s.assertionStatus.text}</div>` : nothing}`
          : html`<div class="muted">Press Play, or pick a step below.</div>`}
      </div>
    </div>
    <vaadin-grid .items=${steps} all-rows-visible theme="compact row-stripes"
      .selectedItems=${s ? [s] : []}
      @active-item-changed=${(e) => { const it = e.detail.value; if (it) pb.seek(steps.indexOf(it)); }}>
      <vaadin-grid-column header="#" width="3.5rem" flex-grow="0" ${columnBodyRenderer((st) => html`${st.number}`, [])}></vaadin-grid-column>
      <vaadin-grid-column header="" width="2.5rem" flex-grow="0" ${columnBodyRenderer((st) => html`<span class="mk">${mark(st)}</span>`, [])}></vaadin-grid-column>
      <vaadin-grid-column header="User Step" flex-grow="3" ${columnBodyRenderer((st) => html`${st.text}`, [])}></vaadin-grid-column>
      <vaadin-grid-column header="View Changes" flex-grow="2" ${columnBodyRenderer((st) => {
        const n = (st.viewChanges || []).length, u = unchecked(st).length;
        return n ? html`${n} ${u ? html`<vaadin-badge theme="warning small">${u} not checked</vaadin-badge>` : nothing}` : html`<span class="muted">–</span>`;
      }, [])}></vaadin-grid-column>
      <vaadin-grid-column header="At" width="5rem" flex-grow="0" ${columnBodyRenderer((st) => html`${clock(pb.marks[steps.indexOf(st)].startMs)}`, [pb.recording])}></vaadin-grid-column>
    </vaadin-grid>
  </div>`;
}

// ------------------------------------------------------------------ the page and the variant switcher

class WalkthroughApp extends LitElement {
  createRenderRoot() { return this; } // styled by player.css, like the console page
  constructor() {
    super();
    this.variant = new URLSearchParams(location.search).get('variant') || 'A';
    this.showHighlight = true;
    this.pb = null;
    fetch('data/walkthrough.json').then((r) => r.json()).then((d) => { this.pb = new Playback(this, d); this.pb.loadBlobs(); });
    addEventListener('keydown', (e) => { // capture: vaadin-tabs keeps the keys it gets
      if (e.target.closest && e.target.closest('input, textarea, [contenteditable]')) return;
      if (e.key === 'ArrowLeft' || e.key === 'ArrowRight') this.cycle(e.key === 'ArrowLeft' ? -1 : 1);
      else if (!this.pb) return;
      else if (e.key === ' ') { e.preventDefault(); this.pb.toggle(); }
      else if (e.key === ',') this.pb.step(-1);
      else if (e.key === '.') this.pb.step(1);
      else if (e.key === 'h') { this.showHighlight = !this.showHighlight; this.requestUpdate(); }
    }, true);
  }
  cycle(d) {
    const keys = Object.keys(VARIANTS);
    this.variant = keys[(keys.indexOf(this.variant) + d + keys.length) % keys.length];
    history.replaceState(null, '', '?variant=' + this.variant);
    if (this.pb) { this.pb.video = null; this.pb.playing = false; this.pb.current = -1; this.pb.held.clear(); }
    this.requestUpdate();
  }
  render() {
    if (!this.pb || !this.pb.blobs) return html`<p class="muted">Loading…</p>`;
    const t = this.pb.data.test;
    const body = { A: variantA, B: variantB, C: variantC }[this.variant](this, this.pb);
    return html`
      <header><div class="kind">Video Walkthrough <vaadin-badge theme="contrast small">prototype</vaadin-badge></div>
        <h1>${t.displayName}</h1>
        <div class="muted">${t.class.replace(/^.*\./, '')}.${t.method} · Playwright · ${t.viewport.width}×${t.viewport.height} · ${t.status}</div></header>
      ${controls(this, this.pb)}
      <main>${body}</main>
      <p class="note">* hand-added View Change, not in the real run: shows how a change no check reads looks.
        Keys: Space play/pause · , . previous/next step · h highlight · ← → variant.</p>
      <nav class="switcher" aria-label="Prototype variants">
        <button @click=${() => this.cycle(-1)} aria-label="Previous variant">←</button>
        <span>${this.variant} (${VARIANTS[this.variant]})</span>
        <button @click=${() => this.cycle(1)} aria-label="Next variant">→</button>
      </nav>`;
  }
}
customElements.define('walkthrough-app', WalkthroughApp);
