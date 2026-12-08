// ---- shared by the three variants (PROTOTYPE, #1030): the data's model, no layout ----
const esc = (s) => String(s ?? '').replace(/[&<>"]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' })[c]);
const Notification = customElements.get('vaadin-notification');
const notYet = () => Notification.show('Not part of this prototype', { position: 'bottom-center', duration: 2000 });
const ms = (n) => (n == null ? '' : n < 1000 ? `${n} ms` : `${(n / 1000).toFixed(1)} s`);
const SCENARIOS = DATA.scenarios;
const shortClass = (sc) => sc.testClass.replace(/^demo\./, '').replace('$', ' › ');

function statusIcon(status, extra = '') {
  const [icon, cls] = { passed: ['vaadin:check-circle', 'ok'], failed: ['vaadin:close-circle', 'ko'], aborted: ['vaadin:ban', 'muted'] }[status] || ['vaadin:circle-thin', 'muted'];
  return `<vaadin-icon icon="${icon}" class="st-icon ${cls} ${extra}" aria-label="${status}"></vaadin-icon>`;
}

// The User Steps in reading order: User Tasks become headings over the steps they hold.
function rows(sc) {
  const out = [];
  (function walk(entries, depth, task) {
    for (const e of entries || []) {
      // row, not kind: a step's own kind is its component's ("text field")
      if (e.type === 'group') { out.push({ row: 'task', name: e.name, depth, status: e.status }); walk(e.steps, depth + 1, e.name); }
      else if (e.type === 'backend') { out.push({ ...e, row: 'step', text: 'backend: ' + e.name, depth, task }); }
      else if (e.type === 'gap') { out.push({ ...e, row: 'gap', depth, task }); }
      else out.push({ ...e, row: 'step', depth, task });
    }
  })(sc.steps, 0, null);
  return out;
}
const steps = (sc) => rows(sc).filter((r) => r.row === 'step');
const failedStep = (sc) => steps(sc).find((s) => s.status === 'failed');

function picture(sc, step) {
  if (!step || !step.snapshot) return null;
  return DATA.pictures[sc.evidenceDir + step.snapshot] || null;
}
function failurePicture(sc) {
  const png = (sc.failure?.evidence || []).find((e) => e.endsWith('.png'));
  return png ? DATA.pictures[sc.evidenceDir + png] : null;
}
function shot(src, box, alt = 'The page') {
  if (!src) return `<div class="no-shot"><vaadin-icon icon="vaadin:picture"></vaadin-icon><span>No screenshot kept for this step in the prototype's sample</span></div>`;
  const b = box && box.width != null
    ? `<div class="target" style="left:${box.x * 100}%;top:${box.y * 100}%;width:${box.width * 100}%;height:${box.height * 100}%"></div>` : '';
  return `<div class="shot"><img src="${src}" alt="${esc(alt)}">${b}</div>`;
}

// What an action changed, as the View Diff says, with the changes no assertion reads marked.
function changes(step) {
  if (!step.viewChanges) return step.verb === 'see' || /^see /.test(step.text) ? '<p class="muted">A check: it changes nothing.</p>' : '<p class="muted">No View Diff was recorded for this step.</p>';
  if (!step.viewChanges.length) return `<p class="muted">${step.statedChange ? 'It changed only what it typed.' : 'It changed nothing on the page.'}</p>`;
  return '<ul class="changes">' + step.viewChanges.map((c) =>
    `<li><code>${esc(c.text)}</code>${c.noAssertion ? ' <vaadin-badge theme="warning small">no assertion</vaadin-badge>' : ''}` +
    (c.suggestion ? `<div class="suggest"><vaadin-icon icon="vaadin:lightbulb"></vaadin-icon><code>${esc(c.suggestion)}</code></div>` : '') + '</li>').join('') + '</ul>';
}
function assertionBadge(step) {
  const a = step.assertionStatus;
  if (!a || a.status === 'asserted') return '';
  return `<vaadin-badge theme="warning small">${esc(a.text)}</vaadin-badge>`;
}

// Why a reviewer should look at a scenario: one line per kind, never one per step.
function attention(sc) {
  const out = [];
  if (sc.status === 'failed') out.push({ level: 'error', text: 'Failed at ' + (sc.failedStep || 'a step') });
  const kinds = {};
  for (const f of sc.findings || []) kinds[f.kind] = (kinds[f.kind] || 0) + 1;
  const words = { 'not-asserted': ['action not asserted', 'actions not asserted'], 'partly-asserted': ['action partly asserted', 'actions partly asserted'],
    'changed-nothing': ['action changed nothing', 'actions changed nothing'], 'misplaced-assertion': ['misplaced assertion', 'misplaced assertions'] };
  for (const [k, n] of Object.entries(kinds)) out.push({ level: 'warning', text: `${n} ${(words[k] || [k, k])[n > 1 ? 1 : 0]}` });
  if (sc.unchecked) out.push({ level: 'warning', text: sc.unchecked === 'all' ? 'No check at all' : 'Ends without a check' });
  if (sc.other && sc.other.status !== sc.status) out.push({ level: 'info', text: `${sc.other.status} on Browserless` });
  return out;
}
const needsReview = (sc) => attention(sc).length > 0;
function attentionBadges(sc) {
  return attention(sc).filter((a) => a.level !== 'error').map((a) => `<vaadin-badge theme="${a.level} small">${esc(a.text)}</vaadin-badge>`).join(' ');
}

// The failure, as the failure message has it.
function failureBox(sc) {
  const f = sc.failure;
  if (!f) return '';
  const row = (k, v) => (v ? `<tr><th>${k}</th><td>${v}</td></tr>` : '');
  const changedBy = f.changedBy ? `${esc(f.changedBy.step)} (step ${f.changedBy.stepNumber})` +
    (f.changedBy.viewChanges?.length ? '<ul class="changes">' + f.changedBy.viewChanges.map((c) => `<li><code>${esc(c.text)}</code></li>`).join('') + '</ul>' : ' changed nothing') : '';
  return `<div class="failure aura-accent-red">
    <table class="kv">
      ${row('Failed at', `Step ${f.stepNumber ?? '?'}: ${esc(sc.failedStep || '')}`)}
      ${row('Expected', esc(f.expected))}${row('Found', esc(f.found))}
      ${row('Nearby', esc((f.nearMisses || []).join(', ')))}
      ${row('Did you mean', f.suggestion ? `<code>${esc(f.suggestion)}</code>` : '')}
      ${row('Changed by', changedBy)}
      ${row('Code', f.codePath?.length ? `<code>${esc(f.codePath.map((c) => `${c.file}:${c.line}`).join(' ← '))}</code>` : '')}
    </table>
    ${f.message && !f.expected ? `<pre>${esc(f.message)}</pre>` : ''}
  </div>`;
}
function copyReplay(sc, stepIndex) {
  let line = sc.failure?.replay || '';
  if (!line) { notYet(); return; }
  if (stepIndex) line = line.replace(/replay\.step=[^ ]+/, 'replay.step=' + stepIndex);
  navigator.clipboard?.writeText(line).catch(() => {});
  Notification.show('Replay line copied: paste it in a terminal to hold the test before this step', { position: 'bottom-center', theme: 'success', duration: 3000 });
}

// The same step on the other Testing Tool.
function twinStep(sc, step) {
  if (!sc.other) return null;
  const all = [];
  (function walk(es) { for (const e of es || []) { if (e.type === 'step') all.push(e); walk(e.steps); } })(sc.other.steps);
  const t = all.find((x) => x.number === step.number);
  return t ? { step: t, tree: sc.other.trees[String(step.number).padStart(3, '0')] } : null;
}
function onOtherTool(sc, step) {
  if (!sc.other) return '<p class="muted">This scenario did not run on Browserless.</p>';
  const t = twinStep(sc, step);
  if (!t) return `<p class="muted">Browserless has no step ${step.number}.</p>`;
  const same = t.step.text === step.text;
  return `<p>${statusIcon(t.step.status)} <code>${esc(t.step.text)}</code> ${same ? '<vaadin-badge theme="success small">same step</vaadin-badge>' : '<vaadin-badge theme="warning small">different step</vaadin-badge>'}</p>` +
    (t.tree ? `<pre class="tree">${esc(t.tree).replace(/^(.*← this step.*)$/m, '<mark>$1</mark>')}</pre>` : '<p class="muted">No component tree kept for this step in the sample.</p>');
}
