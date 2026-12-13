/*
 * The Unified Report (ADR 0039): a run's evidence for a person, opened from disk.
 *
 * It reads window.unifiedReport, which data.js sets: the run's summary.json and each scenario's user-steps.json as
 * they are. Views, in the URL's hash so that a link or the Back button can return to them:
 *  - a run's own report opens on its To do list (#1050, #1082): the headline, how many are done in this session, then
 *    the To-dos in order, Start on the next; the map of its views is a page of its own (#view=map); a To-do opens a
 *    coach for one test (#1051): Understand, See it, Fix, Recheck. Its main menu keeps only ways to browse (#1056):
 *    All tests, Videos, Changed in this PR, each a searchable grid that names each scenario's To-do;
 *  - a report written before To-dos (ADR 0041) opens on All tests;
 *  - a Replay's report, and a recheck job's, is a page of the To-do it was run for (#1085): a verdict, the steps,
 *    what was tried on the page or what changed since the run, the page and the video;
 *  - a scenario, Test details: a page of two columns, the test and its User Steps, then the selected step's evidence,
 *    in sections that stay open from step to step.
 * Every page is in one shell (#1081): a top bar naming the run in words, a main menu on the left (To do, All tests,
 * Videos, Compare, Help) that folds into a drawer, and a breadcrumb whose Back returns to where the page was opened
 * from. A Replay's and a recheck's shell are the run's they were run on: its words, its menu, its To-do.
 * CompareRuns writes the same page for runs compared (#1035): summary.runs lists them, each scenario has its tool.
 * Its To-dos (#1057) are a scenario that differs on another Testing Tool, and what a Viewport loses, whose coach
 * shows both runs side by side; its Compare page (#1094, #view=compare) is a table of tests × runs for each
 * comparison, Testing Tools, a Parity Check or Viewports, each cell opening that test on that run.
 * A scenario's text evidence (component trees, Findable Views, network requests) is in its report-texts.js,
 * loaded by a <script> when the scenario is opened. Screenshots and videos are linked files.
 */
(function () {
  'use strict';

  const R = window.unifiedReport;
  if (!R || !R.summary) {
    document.getElementById('missing').hidden = false;
    return;
  }
  const SUM = R.summary;
  /** Runs compared by CompareRuns, rather than one run. */
  const COMPARED = Array.isArray(SUM.runs);
  const app = document.getElementById('app');
  /** The test page's own left column (#1081), once a test is open. */
  let drawer = null;
  /** Where a view draws: the page under the shell's breadcrumb. */
  let main = document.getElementById('main');

  // ---------------------------------------------------------------------------------------------- words and marks

  const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c]);
  /** A relative link to a file of the evidence directory, each segment encoded ($ in a nested class's name). */
  const href = (path) => String(path).split('/').map(encodeURIComponent).join('/');
  const plural = (n, one, many) => `${n} ${n === 1 ? one : many}`;
  const TOOLS = { browserless: 'Browserless', playwright: 'Playwright', selenium: 'Selenium', vaadin8: 'Vaadin 8' };
  const toolName = (id) => TOOLS[id] || id || '';

  // ---------------------------------------------------------------------------------------------- help in place (#1084)

  /** The report's glossary, glossary.js: each word's definition in plain words, for its underlined words and Help. */
  const GLOSSARY = Array.isArray(window.unifiedGlossary) ? window.unifiedGlossary : [];
  const GLOSS = new Map(GLOSSARY.map((g) => [g.term, g]));
  const termId = (t) => 'def-' + String(t).toLowerCase().replace(/[^a-z0-9]+/g, '-');
  /**
   * A word of the glossary where the report's own text uses it, never in the run's (a step's text): underlined, its
   * definition its description, shown on hover and on focus. Only in text, never inside a link or a button.
   */
  const term = (t, shown) => `<span class="term" tabindex="0" data-term="${esc(t)}" aria-describedby="${termId(t)}">${esc(shown || t)}</span>`;
  /** What a page is for and what to do next, in one line at its top (ADR 0041): on a run's own report's pages. */
  const intro = (html) => `<p class="intro" id="intro"><span class="q" aria-hidden="true"></span><span>${html}</span></p>`;

  /** The definitions the underlined words point to, and the one tooltip that shows them. */
  function initTerms() {
    const defs = document.createElement('div');
    defs.id = 'glossary-defs';
    defs.hidden = true;
    defs.innerHTML = GLOSSARY.map((g) => `<span id="${termId(g.term)}">${esc(g.def)}</span>`).join('');
    const tip = document.createElement('div');
    tip.id = 'term-tip';
    tip.className = 'term-tip';
    tip.setAttribute('role', 'tooltip');
    tip.hidden = true;
    document.body.append(defs, tip);
    let shown = null;
    const show = (el) => {
      const g = GLOSS.get(el.dataset.term);
      shown = el;
      tip.textContent = g ? g.def : '';
      tip.hidden = false;
      const r = el.getBoundingClientRect(), w = tip.offsetWidth, h = tip.offsetHeight;
      const below = r.bottom + 6 + h <= innerHeight || r.top - 6 - h < 0;
      tip.style.left = Math.max(8, Math.min(r.left, innerWidth - w - 8)) + 'px';
      tip.style.top = (below ? r.bottom + 6 : r.top - 6 - h) + 'px';
    };
    const hide = (el) => {
      if (el && el !== shown) return;
      shown = null;
      tip.hidden = true;
    };
    document.addEventListener('mouseover', (e) => { const el = e.target.closest && e.target.closest('.term'); if (el) show(el); });
    document.addEventListener('mouseout', (e) => {
      const el = e.target.closest && e.target.closest('.term');
      if (el && !(e.relatedTarget && el.contains(e.relatedTarget)) && document.activeElement !== el) hide(el);
    });
    document.addEventListener('focusin', (e) => { if (e.target.classList && e.target.classList.contains('term')) show(e.target); });
    document.addEventListener('focusout', (e) => { if (e.target.classList && e.target.classList.contains('term')) hide(e.target); });
    addEventListener('scroll', () => hide(), true);
    // Esc closes the definition first, then the Help panel, before it means Back on the page
    addEventListener('keydown', (e) => {
      if (e.key !== 'Escape') return;
      if (!tip.hidden) { hide(); e.preventDefault(); e.stopImmediatePropagation(); return; }
      if (S.help && e.target.closest && !e.target.closest('vaadin-text-field, input, textarea, select')) {
        e.preventDefault();
        e.stopImmediatePropagation();
        closeHelp();
      }
    }, true);
  }

  function duration(ms) {
    if (ms == null) return '';
    if (ms < 1000) return `${ms} ms`;
    if (ms < 60000) return `${(ms / 1000).toFixed(1)} s`;
    return `${Math.floor(ms / 60000)} min ${Math.floor((ms % 60000) / 1000)} s`;
  }

  function statusMark(status) {
    const [mark, cls, label] = { passed: ['✔', 'ok', 'passed'], failed: ['✘', 'ko', 'failed'] }[status] || ['–', 'muted', status || 'aborted'];
    return `<span class="mark ${cls}" role="img" aria-label="${esc(label)}">${mark}</span>`;
  }

  /** An action's Assertion Status as user-steps.txt marks it: ✔ 3/3, ⚠ Partly asserted (1/3), …; null for none. */
  function assertionMark(e) {
    const a = e.assertionStatus;
    if (a && a.status) {
      const n = a.changes, k = a.asserted;
      switch (a.status) {
        case 'asserted': return n ? `✔ ${k}/${n}` : null;
        case 'partly-asserted': return `⚠ Partly asserted (${k}/${n})`;
        case 'not-asserted': return `✗ Not asserted (${k}/${n})`;
        case 'changed-nothing': return '✗ Changed nothing';
      }
    }
    if (e.misplacedAssertion && e.misplacedAssertion.text) return '⚠ ' + e.misplacedAssertion.text;
    return null;
  }
  function assertionBadge(e) {
    const mark = assertionMark(e);
    if (!mark) return '';
    const key = e.assertionStatus ? e.assertionStatus.status : 'misplaced';
    return `<span class="astatus ${esc(key)}">${esc(mark)}</span>`;
  }

  /** The View Change lines user-steps.txt lists: at most 10, then “… n more”; null for a step without a View Diff. */
  function viewChangeLines(e) {
    if (!Array.isArray(e.viewChanges) || (e.viewChanges.length === 0 && e.statedChange)) return null;
    const total = e.viewChanges.length + (e.viewChangesLeftOut || 0);
    const lines = e.viewChanges.slice(0, 10).map((c) => ({ text: c.text || '', noAssertion: !!c.noAssertion, suggestion: c.noAssertion ? c.suggestion : null }));
    if (total > lines.length) lines.push({ text: `… ${total - lines.length} more`, more: true });
    return lines;
  }

  /** {@code UnifiedAssertionError: Expected …, found …}, as summary.md says a failure in one line. */
  function errorLine(failure) {
    if (!failure) return '';
    const simple = String(failure.type || 'failure').replace(/.*\./, '');
    if (failure.expected) return `${simple}: Expected ${failure.expected}${failure.found ? ', found ' + failure.found : ''}`;
    const first = String(failure.message || '').split('\n').map((l) => l.trim()).find((l) => l);
    return first ? `${simple}: ${first}` : simple;
  }

  const site = (c) => c ? `${c.file || c.className}${c.line >= 0 ? ':' + c.line : ''} (${c.method})` : '';
  const where = (e) => e.callSite && e.callSite.file && e.callSite.line != null ? `${e.callSite.file}:${e.callSite.line}` : null;

  // ---------------------------------------------------------------------------------------------- the scenarios

  const SCENARIOS = SUM.scenarios.map((s, i) => {
    const us = (R.userSteps || {})[s.evidenceDir] || {};
    return Object.assign({}, s, { i, us, steps: us.steps || [] });
  });
  const byDir = new Map(SCENARIOS.map((s) => [s.evidenceDir, s]));
  const shortClass = (sc) => String(sc.testClass || '').replace(/^.*\./, '').replace(/\$/g, ' › ');

  /**
   * The scenario's entries in reading order. A User Task is a heading over the steps it holds; a Backend Step is a
   * step a Replay can hold before, over the User Steps it ran, which it can't; a gap is a muted line.
   */
  function rows(sc) {
    if (sc._rows) return sc._rows;
    const out = [];
    (function walk(entries, depth, task, inBackend) {
      for (const e of entries || []) {
        if (e.type === 'group') {
          out.push({ row: 'task', e, depth });
          walk(e.steps, depth + 1, e.name, inBackend);
        } else if (e.type === 'backend') {
          out.push({ row: 'step', e, depth, task, backend: true, replayable: !inBackend, text: 'backend: ' + (e.name || '') });
          walk(e.steps, depth + 1, task, true);
        } else if (e.type === 'gap') {
          out.push({ row: 'gap', e, depth });
        } else {
          out.push({ row: 'step', e, depth, task, replayable: !inBackend, text: e.text || '' });
        }
      }
    })(sc.steps, 0, null, false);
    sc._rows = out;
    return out;
  }
  const stepRows = (sc) => rows(sc).filter((r) => r.row === 'step');
  const failedRow = (sc) => {
    const at = sc.us.failure && sc.us.failure.stepIndex;
    return stepRows(sc).find((r) => at != null ? r.e.index === at : r.e.status === 'failed');
  };

  function searchText(sc) {
    if (sc._search == null) {
      sc._search = [sc.displayName, shortClass(sc), sc.testMethod, ...rows(sc).map((r) => r.text || (r.e && r.e.name) || (r.e && r.e.text) || '')]
        .join('\n').toLowerCase();
    }
    return sc._search;
  }

  const uncheckedBadge = (sc) => ({ level: 'warning', text: sc.escapeHatch ? 'Escape Hatch, no check seen' : sc.unchecked === 'all' ? 'no check' : 'ends without a check' });
  const badges = (list) => list.map((a) => `<span class="badge ${a.level}">${esc(a.text)}</span>`).join(' ');

  // ---------------------------------------------------------------------------------------------- the views' state

  const changedRun = SUM.changedSince != null;
  const VIEWS = [];
  /** A Replay's report (ADR 0026): its summary.json says what it replayed, and how it ended. */
  const REPLAY = SUM.replay || null;
  /**
   * A job's report in the Review Session (#1085): where the page is, from the session's directory, as the job's
   * directory names it; null for any other page. A recheck's is its job's report.html, a Replay's its job's
   * replay/<Class>.<method>/report.html.
   */
  const JOB_PAGE = (() => {
    const m = /\/session\/(\d+)-(recheck|replay)-[^/]*\/(replay\/[^/]+\/)?report\.html$/.exec(decodeURIComponent(location.pathname));
    if (!m || (m[2] === 'replay') !== !!m[3] || (m[2] === 'replay') !== !!REPLAY) return null;
    return { id: Number(m[1]), action: m[2], up: m[3] ? '../../../' : '../' };
  })();
  /** A recheck's report: a page of the To-do it rechecked, not a run's report with its own To do list. */
  const RECHECK = !!JOB_PAGE && JOB_PAGE.action === 'recheck';
  /** A page of a To-do of another run (#1085): a Replay's report, or a recheck's. */
  const AWAY = !!REPLAY || RECHECK;
  /** A job's report served by the Review Server: the base's report is at its root. */
  const SERVED_SESSION = /^https?:$/.test(location.protocol) && /^\/session\//.test(location.pathname);
  /** The run a Replay's or a recheck's page is of, once read (#1085); null when it isn't on this machine. */
  let ORIGIN = null;
  /** The Review Session, from session.js, on a job's page; null elsewhere. */
  let SESSION = null;
  /** A run's own report, which summary.json gives its To-dos (#1049): it opens on them; one written before, on All tests. */
  const HAS_TODOS = !AWAY && typeof SUM.headline === 'string';
  const TODOS = HAS_TODOS ? (SUM.todos || []) : [];
  const unchecked = SCENARIOS.filter((s) => s.unchecked);
  // a Replay's or a recheck's page first (#1085), else the To do list, else All tests
  if (AWAY) VIEWS.push({ id: REPLAY ? 'replay' : 'recheck', label: REPLAY ? 'Replay' : 'Recheck', list: SCENARIOS });
  if (HAS_TODOS) {
    const dirs = new Set(TODOS.flatMap((p) => p.scenarios || []));
    VIEWS.push({ id: 'home', label: 'To do', list: SCENARIOS.filter((s) => dirs.has(s.evidenceDir)) });
  }
  if (changedRun) VIEWS.push({ id: 'changed', label: 'Changed in this PR', list: SCENARIOS.filter((s) => s.change) });
  if (HAS_TODOS) {
    // the tests that end without a check, which the To-dos list under Later, open from there
    if (unchecked.length) VIEWS.push({ id: 'unchecked', label: 'Without a check', list: unchecked });
    // the map of views, a page of its own from the To do list (#1082)
    VIEWS.push({ id: 'map', label: 'Where they are in the app', list: [] });
  }
  // runs compared, Testing Tools, a Parity Check or Viewports: one Compare page of tests × runs (#1094)
  const COMPARISONS = comparisons();
  if (COMPARISONS.length) {
    VIEWS.push({ id: 'compare', label: 'Compare', list: [...new Set(COMPARISONS.flatMap((c) => c.rows.flatMap((r) => r.cells.map((x) => x.sc).filter(Boolean))))] });
  }
  const recorded = SCENARIOS.filter((s) => s.us.video && s.us.video.file);
  if (recorded.length) VIEWS.push({ id: 'video', label: 'Videos', list: recorded });
  VIEWS.push({ id: 'all', label: 'All tests', list: SCENARIOS });
  const view = (id) => VIEWS.find((v) => v.id === id);
  const firstView = AWAY || HAS_TODOS ? VIEWS[0] : view('all');

  // open: which evidence sections are open, kept from step to step and scenario to scenario
  const S = { view: firstView.id, query: '', open: { video: true, page: true, view: true, changes: true, failure: true, tried: true, ended: true, since: true } };
  initShell();
  initTerms();

  /** The state in the URL's hash: #view=failed&q=save, or #scenario=<evidence dir>&step=3&view=failed. */
  function readHash() {
    const p = new URLSearchParams(location.hash.slice(1));
    const v = p.get('view');
    // the Viewports table of before #1094, #view=viewports-playwright, is the Compare page now
    S.view = v && view(v) ? v : v && /^viewports-/.test(v) && view('compare') ? 'compare' : firstView.id;
    S.query = (p.get('q') || '').trim().toLowerCase();
    S.scenario = p.get('scenario') ? byDir.get(p.get('scenario')) || null : null;
    S.step = p.get('step');
    // a To-do's coach: #todo=2&stage=1&tab=video, its number counted from 1 as the home page shows it; an old
    // #problem=2 (before #1080) still opens its To-do
    const n = Number(p.get('todo') ?? p.get('problem'));
    const todo = HAS_TODOS && Number.isInteger(n) && TODOS[n - 1] && TODOS[n - 1].kind !== 'later' ? n - 1 : null;
    S.stage = Math.min(3, Math.max(0, Number(p.get('stage')) || 0));
    S.tab = p.get('tab');
    S.todo = S.scenario ? null : todo;
    // the test a To-do's coach shows: the one it was opened from (#1083), else the To-do's first
    S.test = S.scenario ? null : p.get('test');
    // a test's page opened from a To-do's coach keeps where it came from, for its breadcrumb and Back (#1081): the
    // coach of that To-do on this test
    S.from = S.scenario && todo != null ? { todo, stage: S.stage, tab: S.tab, test: S.scenario.evidenceDir } : null;
    // the home page's filter: only the To-dos in tests this PR changed
    S.changed = p.get('changed') === '1';
    // the Compare page's filter: every test, not only those that differ
    S.all = p.get('all') === '1';
  }
  function writeHash(push) {
    const p = new URLSearchParams();
    if (S.scenario) p.set('scenario', S.scenario.evidenceDir);
    if (S.scenario && S.step) p.set('step', S.step);
    if (S.scenario && S.from) {
      p.set('todo', S.from.todo + 1);
      if (S.from.stage) p.set('stage', S.from.stage);
      if (S.from.tab && S.from.stage === 1) p.set('tab', S.from.tab);
    }
    if (!S.scenario && S.todo != null) {
      p.set('todo', S.todo + 1);
      if (S.stage) p.set('stage', S.stage);
      if (S.tab && S.stage === 1) p.set('tab', S.tab);
      if (testParam(S.todo, S.test)) p.set('test', S.test);
    }
    if (S.view !== firstView.id) p.set('view', S.view);
    if (!S.scenario && S.todo == null && S.changed && S.view === 'home') p.set('changed', '1');
    if (S.query) p.set('q', S.query);
    if (S.all && S.view === 'compare') p.set('all', '1');
    const hash = '#' + p.toString();
    if (hash === location.hash || (hash === '#' && !location.hash)) return;
    if (push) history.pushState(null, '', hash);
    else history.replaceState(null, '', hash);
  }
  /** The test of a To-do's coach, in its hash only when it isn't the To-do's first. */
  const testParam = (todo, test) => !!test && ((TODOS[todo] || {}).scenarios || []).indexOf(test) > 0;
  function render() {
    if (PLAYER && (S.scenario ? PLAYER.sc !== S.scenario : S.todo == null && !awayPage())) { PLAYER.stop(); PLAYER = null; }
    if (S.scenario) scenarioView();
    else if (S.todo != null) coachView();
    else runView();
  }
  /** A Replay's or a recheck's own page, not its Test details. */
  const awayPage = () => AWAY && !S.scenario && S.view === firstView.id;
  addEventListener('popstate', () => { readHash(); render(); });

  // ---------------------------------------------------------------------------------------------- the shell (#1081)

  /*
   * The guided report's shell, on every one of its pages (ADR 0041): a top bar naming the run in words, a main menu
   * as a rail on the left (a drawer below about 50rem), and under the top bar the Experimental notice and a
   * breadcrumb that says where you are and the way back.
   */
  function initShell() {
    app.classList.add('guided');
    const brand = document.getElementById('brand');
    const top = document.createElement('header');
    top.className = 'topbar';
    top.slot = 'navbar';
    brand.removeAttribute('slot');
    top.append(brand);
    top.insertAdjacentHTML('beforeend', '<p class="run-words" id="run-words"></p>');
    app.append(top);
    app.querySelector('vaadin-drawer-toggle').setAttribute('aria-label', 'Show or hide the main menu');
    const rail = document.getElementById('side');
    rail.id = 'rail';
    rail.className = 'rail';
    const shellMain = main;
    shellMain.removeAttribute('id');
    shellMain.className = 'shell';
    shellMain.innerHTML = `<div class="shell-top"><div id="notice"></div><nav class="crumbs" id="crumbs" aria-label="Breadcrumb"></nav>
      <section class="help" id="help" aria-labelledby="help-title" hidden></section></div><div class="content page" id="main"></div>`;
    main = shellMain.querySelector('#main');
    rail.addEventListener('click', (e) => {
      const a = e.target.closest('a[data-view]');
      if (a) {
        e.preventDefault();
        go({ view: a.dataset.view });
        return;
      }
      if (e.target.closest('#help-toggle')) toggleHelp();
    });
    shellMain.querySelector('#crumbs').addEventListener('click', (e) => {
      const a = e.target.closest('a[data-crumb]');
      if (!a) return;
      const k = a.dataset.crumb;
      const c = k === 'back' ? CRUMBS.back : CRUMBS.list[Number(k)];
      // a crumb of the run a Replay or a recheck is a page of is a link to its report
      if (!c || !c.go) return;
      e.preventDefault();
      c.go();
    });
  }

  /**
   * The run in words, as the top bar names it: its Testing Tool, when, its commit, and its counts. A Replay's and a
   * recheck's top bar names the run they were run on, once it is read; a Replay of a run not on this machine names
   * itself.
   */
  function runWords() {
    const sum = AWAY && ORIGIN ? ORIGIN.sum : SUM, compared = Array.isArray(sum.runs);
    const parts = [];
    if (compared) parts.push(`<b>Runs compared</b> on ${esc(andList([...new Set(sum.runs.map((r) => toolName(r.tool)))]))}`);
    else parts.push(`<b>${esc(toolName(sum.tool))} ${REPLAY && !ORIGIN ? 'Replay' : 'run'}</b>`);
    const at = shortWhen(REPLAY && !ORIGIN ? (SCENARIOS[0] || {}).startedAt : sum.startedAt);
    if (at) parts.push(esc(at));
    if (!compared && sum.commit) parts.push(`commit <code>${esc(sum.commit.slice(0, 7))}</code>${sum.uncommittedChanges ? ' with uncommitted changes' : ''}`);
    const total = sum.passed + sum.failed + sum.skipped;
    if (!(REPLAY && !ORIGIN)) parts.push(`<span class="ok">${sum.passed} of ${plural(total, 'test', 'tests')} passed</span>${sum.failed ? `, <span class="ko">${sum.failed} failed</span>` : ''}${sum.skipped ? `, ${sum.skipped} skipped` : ''}`);
    return parts.join('<span class="sep" aria-hidden="true"> · </span>');
  }
  const andList = (xs) => xs.length > 1 ? xs.slice(0, -1).join(', ') + ' and ' + xs[xs.length - 1] : xs[0] || '';
  const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
  /** When the run started, in the reader's time: “3 Dec 17:25”, with its year when it isn't this one. */
  function shortWhen(iso) {
    const d = new Date(iso || '');
    if (isNaN(d) || d.getTime() <= 0) return '';
    const pad = (n) => String(n).padStart(2, '0');
    return `${d.getDate()} ${MONTHS[d.getMonth()]}${d.getFullYear() !== new Date().getFullYear() ? ' ' + d.getFullYear() : ''} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }

  /** Every test of the run, as the top bar counts them: those it skipped without starting are in no list. */
  const testCount = () => SUM.passed + SUM.failed + SUM.skipped;
  /** The views runs are compared in: the Compare page of runs compared (#1094), Changed in this PR against the base. */
  const compareViews = () => VIEWS.filter((v) => v.id === 'compare' || v.id === 'changed');
  const todosLeft = () => TO_FIX.filter((p) => rechecked(p) !== 'fixed').length;
  /** The main menu's item the page is under. */
  function menuItem() {
    if (AWAY) return ORIGIN && ORIGIN.todo != null ? 'home' : ORIGIN ? 'all' : 'here';
    if (S.scenario && S.from) return 'home';
    // a To-do opened from the Compare page is under Compare (#1094)
    if (!S.scenario && S.todo != null) return S.view === 'compare' ? 'compare' : 'home';
    if (S.view === 'unchecked' || S.view === 'map') return 'home';
    return compareViews().some((v) => v.id === S.view) ? 'compare' : S.view;
  }

  function railHtml() {
    if (AWAY) return awayRail();
    const current = menuItem();
    const item = (id, label, count, view = id) => `<li><a href="#${view === firstView.id ? '' : 'view=' + encodeURIComponent(view)}" data-view="${esc(view)}" data-item="${esc(id)}"${current === id ? ' aria-current="page"' : ''}>
      <span class="label">${esc(label)}</span> <span class="count">${esc(count)}</span></a></li>`;
    let items = (HAS_TODOS ? item('home', 'To do', `${todosLeft()} left`) : '')
      + item('all', 'All tests', plural(testCount(), 'test', 'tests'));
    const video = view('video');
    if (video) items += item('video', 'Videos', plural(video.list.length, 'video', 'videos'));
    const compares = compareViews();
    if (compares.length) {
      const words = (v) => v.id === 'compare' ? differenceWords() : `${v.list.length} changed`;
      items += item('compare', 'Compare', compares.length === 1 ? words(compares[0]) : `${compares.length} ways`, compares[0].id);
      if (compares.length > 1) {
        items = items.replace(/<\/li>$/, `<ul class="sub">${compares.map((v) => `<li><a href="#view=${encodeURIComponent(v.id)}" data-view="${esc(v.id)}"${S.view === v.id && !S.scenario ? ' aria-current="page"' : ''}>
          <span class="label">${esc(v.label)}</span><span class="count">${esc(words(v))}</span></a></li>`).join('')}</ul></li>`);
      }
    }
    const files = (COMPARED ? '' : '<a href="summary.md">summary.md</a> · ') + '<a href="summary.json">summary.json</a>'
      + ((R.viewportComparisons || []).length ? ' · <a href="viewport-comparison.json">viewport-comparison.json</a>' : '');
    return `<nav class="menu" aria-label="Main menu"><p class="rail-head">${COMPARED ? 'These runs' : 'This run'}</p><ul>${items}</ul></nav>
      ${railFoot(files)}`;
  }
  const railFoot = (files) => `<div class="rail-foot"><button type="button" class="rail-help" id="help-toggle" aria-expanded="${!!S.help}" aria-controls="help"><span class="rail-help-q" aria-hidden="true"></span> Help</button>
      ${COMPARED ? comparedHead() : ''}<p class="small muted files">The same results as text: ${files}</p></div>`;

  /**
   * The main menu of a Replay's or a recheck's page (#1085): the run's it was run on, each item a link to that run's
   * report, To do current when it is a page of a To-do; this page's own files below. Without the run, this page.
   */
  function awayRail() {
    const files = '<a href="summary.md">summary.md</a> · <a href="summary.json">summary.json</a>';
    const current = menuItem(), o = ORIGIN;
    const item = (id, label, count, to) => `<li><a href="${esc(to)}" data-item="${esc(id)}"${current === id ? ' aria-current="page"' : ''}>
      <span class="label">${esc(label)}</span> <span class="count">${esc(count)}</span></a></li>`;
    let items;
    if (o) {
      items = (o.todos.length || o.sum.headline != null ? item('home', 'To do', `${o.left()} left`, o.href + '#') : '')
        + item('all', 'All tests', plural(o.sum.passed + o.sum.failed + o.sum.skipped, 'test', 'tests'), o.href + '#view=all')
        + (o.videos ? item('video', 'Videos', plural(o.videos, 'video', 'videos'), o.href + '#view=video') : '');
    } else {
      items = item('here', REPLAY ? 'This Replay' : 'This recheck', plural(SCENARIOS.length, 'test', 'tests'), '#');
    }
    return `<nav class="menu" aria-label="Main menu"><p class="rail-head">${o ? (REPLAY ? 'The run it replayed' : 'The run it rechecked') : 'This run'}</p><ul>${items}</ul></nav>
      ${railFoot(files)}`;
  }

  /** The guide's page on reports, which Help links. */
  const GUIDE = 'https://parttio.github.io/unified-testing-tool/guide/reports-and-failures/';
  /**
   * Help (#1084): how to use the report in four lines, the glossary, the same definitions as under its underlined
   * words, and a link to the guide. A panel beside the page, which Close or Esc closes, back to the Help button.
   */
  function toggleHelp() {
    S.help = !S.help;
    const help = document.getElementById('help');
    help.hidden = !S.help;
    help.innerHTML = S.help ? `<div class="help-head"><h2 id="help-title" tabindex="-1">Help</h2>
        <button type="button" class="g-btn" id="help-close">Close <span aria-hidden="true">✕</span></button></div>
      <h3>How to use this report</h3>
      <ol class="help-how" id="help-how">
        <li><b>To do</b> lists what this run asks of you, in the order to do it.</li>
        <li>Press <b>Start</b> on the next To-do: it walks you through it in four stages, Understand, See it, Fix and Recheck.</li>
        <li>Change the code, then recheck: from a file each button copies its line to run in the project; the Review Server runs it for you.</li>
        <li><b>All tests</b> and <b>Videos</b> show every test of the run, with a To-do or not. An underlined word says what it means when you point at it or tab to it.</li>
      </ol>
      <h3>Words used in this report</h3>
      <dl class="help-words" id="help-words">${GLOSSARY.map((g) => `<div><dt>${esc(g.term)}${g.also ? ` <span class="small muted">(${esc(g.also)})</span>` : ''}</dt><dd>${esc(g.def)}</dd></div>`).join('')}</dl>
      <p class="small">More in the guide: <a href="${GUIDE}" target="_blank" rel="noopener" id="help-guide">Reports and failures</a>.</p>` : '';
    const close = help.querySelector('#help-close');
    if (close) close.onclick = closeHelp;
    if (S.help) help.querySelector('#help-title').focus();
    document.getElementById('help-toggle').setAttribute('aria-expanded', String(!!S.help));
  }
  function closeHelp() {
    if (!S.help) return;
    toggleHelp();
    document.getElementById('help-toggle').focus();
  }

  /** Goes to a view of the run, or to a To-do's coach where its stage and tab were: a new entry in the history. */
  function go(to) {
    if (PLAYER) { PLAYER.stop(); PLAYER = null; }
    S.scenario = null;
    S.step = null;
    S.from = null;
    if (to.todo != null) {
      S.todo = to.todo;
      S.stage = to.stage || 0;
      S.tab = to.tab || null;
      S.test = to.test || null;
    } else {
      S.todo = null;
      S.view = to.view;
    }
    if (app.overlay) app.drawerOpened = false;
    writeHash(true);
    render();
  }

  const todoHash = (f) => `#todo=${f.todo + 1}${f.stage ? '&stage=' + f.stage : ''}${f.tab && f.stage === 1 ? '&tab=' + encodeURIComponent(f.tab) : ''}${testParam(f.todo, f.test) ? '&test=' + encodeURIComponent(f.test) : ''}`;
  const viewHash = (id) => id === firstView.id && id !== 'compare' ? '#' : '#view=' + encodeURIComponent(id);
  /** A view's own crumbs: its place under the main menu. */
  function viewCrumbs(id) {
    const home = { label: 'To do', href: '#', go: () => go({ view: 'home' }) };
    const v = view(id);
    if (id === 'home' || !v) return [home];
    if (id === 'unchecked') return [home, { label: 'Later: tests without a check', href: viewHash(id), go: () => go({ view: id }) }];
    if (id === 'map') return [home, { label: 'Where they are in the app', href: viewHash(id), go: () => go({ view: id }) }];
    const label = { all: 'All tests' }[id] || v.label;
    const here = { label, href: viewHash(id), go: () => go({ view: id }) };
    if (id === 'compare') return [here];
    if (compareViews().includes(v)) return [{ label: 'Compare', href: viewHash(compareViews()[0].id), go: () => go({ view: compareViews()[0].id }) }, here];
    return [here];
  }
  let CRUMBS = { list: [], back: null };
  /** Where the page is, and the way back: to where the person came from, never home by default. */
  function crumbs() {
    let list, back = null;
    if (AWAY) {
      list = awayCrumbs();
      if (S.scenario) {
        const here = list[list.length - 1];
        here.href = '#';
        here.go = () => go({ view: firstView.id });
        list = list.concat([{ label: 'Test details' }]);
        back = { label: `← Back to the ${REPLAY ? 'Replay' : 'recheck'}`, href: '#', go: here.go };
      } else {
        back = ORIGIN && ORIGIN.back;
      }
    } else if (S.scenario) {
      const f = S.from;
      if (f) {
        const p = TODOS[f.todo];
        list = [viewCrumbs(S.view === 'compare' ? 'compare' : 'home')[0], { label: `${f.todo + 1}. ${todoName(p)}`, href: todoHash(f), go: () => go(f) }];
        back = { label: '← Back to the to-do', href: todoHash(f), go: () => go(f) };
      } else {
        list = viewCrumbs(S.view);
        const to = list[list.length - 1];
        back = { label: S.view === 'home' ? '← Back to the To do list' : `← Back to ${to.label}`, href: to.href, go: to.go };
      }
      list = list.concat([{ label: 'Test details' }]);
    } else if (S.todo != null) {
      // a To-do opened from the map of views goes back there (#1082), one opened from the Compare page to it (#1094)
      const map = S.view === 'map', cmp = S.view === 'compare' && !!view('compare');
      list = (map || cmp ? viewCrumbs(S.view) : [viewCrumbs('home')[0]]).concat([{ label: `${S.todo + 1}. ${todoName(TODOS[S.todo])}` }]);
      back = map ? { label: '← Back to where they are in the app', href: viewHash('map'), go: () => go({ view: 'map' }) }
        : cmp ? { label: '← Back to Compare', href: viewHash('compare'), go: () => go({ view: 'compare' }) }
        : { label: '← Back to the To do list', href: '#', go: () => go({ view: 'home' }) };
    } else {
      list = viewCrumbs(S.view);
      if (S.view === 'unchecked' || S.view === 'map') back = { label: '← Back to the To do list', href: '#', go: () => go({ view: 'home' }) };
    }
    CRUMBS = { list, back };
    const last = list.length - 1;
    return `<ol>${list.map((c, k) => k === last ? `<li><span aria-current="page">${esc(c.label)}</span></li>`
      : `<li><a href="${esc(c.href)}" data-crumb="${k}">${esc(c.label)}</a></li>`).join('')}</ol>
      ${back ? `<a class="crumb-back" id="crumb-back" href="${esc(back.href)}" data-crumb="back">${esc(back.label)}</a>` : ''}`;
  }

  /** Draws the shell around the page: the run's words, the main menu, the notice and the breadcrumb. */
  function drawShell() {
    document.getElementById('run-words').innerHTML = runWords();
    document.getElementById('rail').innerHTML = railHtml();
    document.getElementById('notice').innerHTML = experimentalBanner();
    document.getElementById('crumbs').innerHTML = crumbs();
    main.classList.toggle('split', !!S.scenario);
  }

  // ---------------------------------------------------------------------------------------------- the run

  const matches = (sc) => !S.query || searchText(sc).includes(S.query);
  const visible = () => view(S.view).list.filter(matches);

  function hit(text, q) {
    const t = String(text || '');
    const i = q ? t.toLowerCase().indexOf(q) : -1;
    if (i < 0) return esc(t);
    return esc(t.slice(0, i)) + '<mark>' + esc(t.slice(i, i + q.length)) + '</mark>' + esc(t.slice(i + q.length));
  }

  /** Runs compared: each run, the reference first, with its counts and what it tested. */
  function comparedHead() {
    const runs = SUM.runs.map((r) => {
      const commit = r.commit ? ` · <code>${esc(r.commit.slice(0, 7))}</code>${r.uncommittedChanges ? ' with uncommitted changes' : ''}` : '';
      return `<li><strong>${esc(toolName(r.tool))}</strong>${r.tool === SUM.reference ? ' <span class="small muted">(reference)</span>' : ''}${r.browser ? ` <span class="small muted">(${esc(r.browser)})</span>` : ''}
        <div class="small"><span class="ok">${r.passed} passed</span> · <span class="ko">${r.failed} failed</span> · <span class="muted">${r.skipped} skipped</span>${commit}</div></li>`;
    }).join('');
    return `<div class="runhead"><div class="tool">Runs compared</div><ul class="runs">${runs}</ul></div>`;
  }

  /** What the view is about, above its grid. */
  function lead(v) {
    if (v.id === 'changed') {
      const n = v.list.length;
      return `<p class="lead">${n ? plural(n, 'test calls', 'tests call') : 'No test calls'} code changed since <code>${esc(SUM.changedSince)}</code>.</p>`;
    }
    if (v.id === 'unchecked') {
      const hatch = v.list.filter((s) => s.escapeHatch).length;
      return `<p class="lead">Passing tests that end on User Steps nothing checks: no <code>see</code> step follows them, and the test reads no value after them.`
        + (hatch ? ` ${plural(hatch, 'of them uses', 'of them use')} the Escape Hatch: their checks may be assertions the report can't see. Move checks of the UI to <code>assertThat(..)</code>, and declare the others with <code>page.backendStep(..)</code>.` : '') + '</p>';
    }
    if (v.id === 'all' && testCount() > SCENARIOS.length) {
      // the top bar counts every test of the run: those skipped without starting left no evidence to list (#1081)
      const gone = testCount() - SCENARIOS.length;
      return `<p class="lead" id="not-started">${testCount()} tests: the ${plural(SCENARIOS.length, 'one', 'ones')} below, and ${plural(gone, 'test', 'tests')} skipped without starting, which left no evidence. The build's own test report names ${gone === 1 ? 'it' : 'them'}.</p>`;
    }
    return '';
  }

  /**
   * The grid's third column: each scenario's To-dos, as the To do list numbers them; in a report written before
   * To-dos, where a failed one failed.
   */
  function lookCell(sc, v) {
    const parts = [];
    if (v.id === 'changed' || (changedRun && sc.change)) {
      parts.push(`<span class="badge ${sc.change === 'new' ? 'success' : ''}">${esc(sc.change)}</span>`);
      if (sc.stepsDiff) parts.push(sc.stepsDiff.added || sc.stepsDiff.removed ? `<span class="small"><span class="ok">+${sc.stepsDiff.added}</span> <span class="ko">−${sc.stepsDiff.removed}</span> against the base run</span>` : '<span class="small muted">same User Steps as the base run</span>');
    }
    if (!HAS_TODOS && sc.status === 'failed') parts.push(`<span class="small">Failed at <code>${esc(sc.failedStep || 'no User Step')}</code></span>`);
    parts.push(todosOf(sc).map((p) => todoTag(p)).join(' ') || (sc.unchecked ? badges([uncheckedBadge(sc)]) : ''));
    return parts.join(' ');
  }
  /** `code` in a hint, as summary.json phrases it, shown as code. */
  const inlineCode = (text) => esc(text).replace(/`([^`]+)`/g, '<code>$1</code>');

  function runView() {
    S.scenario = null;
    S.step = null;
    S.todo = null;
    S.from = null;
    document.title = COMPARED ? 'Unified UI Tests · Runs compared' : `Unified UI Tests · ${toolName(SUM.tool)}`;
    const v = view(S.view);
    drawShell();
    if (v.id === 'replay') {
      replayView();
      return;
    }
    if (v.id === 'recheck') {
      recheckView();
      return;
    }
    if (v.id === 'home') {
      homeView();
      return;
    }
    if (v.id === 'map') {
      mapView();
      return;
    }
    if (v.id === 'compare') {
      compareView();
      return;
    }
    runGrid(v);
  }

  /** A list's line of what it is for and what to do next, on a run's own report (#1084). */
  function gridIntro(v) {
    const line = {
      all: HAS_TODOS ? `Every ${term('Test', 'test')} of this run, passing or not. <b>Next:</b> pick one to open its details; the To-do column says which ${term('To-do')} it is in.`
        : `Every ${term('Test', 'test')} of this run, passing or not. This report was written before reports had a To do list. <b>Next:</b> pick a test to open its details.`,
      video: `The ${term('Test', 'tests')} recorded on ${term('Video', 'video')}. <b>Next:</b> pick one to play it, its ${term('Step', 'steps')} as chapters.`,
      changed: `The ${term('Test', 'tests')} that call code this PR changed. <b>Next:</b> pick one to open its details; the To-do column says what to do about it.`,
      unchecked: `${term('Later')}: passing ${term('Test', 'tests')} whose last ${term('Step', 'steps')} nothing checks. Nothing breaks now. <b>Next:</b> when you next change one, end it with a check.`,
    }[v.id];
    return line ? intro(line) : '';
  }

  function runGrid(v) {
    main.innerHTML = `<h2 class="view-title">${esc(v.label)}</h2>${gridIntro(v)}${lead(v)}
      <div class="listbar"><vaadin-text-field id="search" placeholder="Search tests, test classes and steps, e.g. “Save” or “combo box”" clear-button-visible aria-label="Search tests, test classes and steps">
        <vaadin-icon icon="vaadin:search" slot="prefix"></vaadin-icon></vaadin-text-field><span class="muted" id="count" role="status"></span></div>
      <vaadin-grid id="grid" theme="row-stripes wrap-cell-content" aria-label="${esc(v.label)}">
        <vaadin-grid-column id="c-st" width="3rem" flex-grow="0" header=""></vaadin-grid-column>
        <vaadin-grid-column id="c-name" header="Test" flex-grow="3"></vaadin-grid-column>
        <vaadin-grid-column id="c-look" header="${HAS_TODOS ? 'To-do' : 'Result'}" flex-grow="2"></vaadin-grid-column>
        <vaadin-grid-column id="c-time" header="Time" width="5.5rem" flex-grow="0" text-align="end"></vaadin-grid-column>
      </vaadin-grid>
      <p class="muted" id="empty" hidden></p>`;
    const grid = main.querySelector('#grid');
    const search = main.querySelector('#search');
    main.querySelector('#c-st').renderer = (root, _, m) => { root.innerHTML = statusMark(m.item.status); };
    main.querySelector('#c-name').renderer = (root, _, m) => {
      const sc = m.item, q = S.query;
      let inStep = '';
      if (q && !(String(sc.displayName) + '\n' + shortClass(sc) + '\n' + sc.testMethod).toLowerCase().includes(q)) {
        const r = stepRows(sc).find((x) => x.text.toLowerCase().includes(q));
        inStep = r ? ` · step ${esc(r.e.number ?? r.e.index)}: ${hit(r.text, q)}` : '';
      }
      const on = COMPARED ? ` <span class="badge">${esc(toolName(sc.tool))}${sc.us.viewport ? ' · ' + esc(sc.us.viewport.name || sc.us.viewport.width + ' × ' + sc.us.viewport.height) : ''}</span>` : '';
      root.innerHTML = `<div class="cell-name"><span>${hit(sc.displayName, q)}${on}</span><small>${hit(shortClass(sc), q)}${sc.invocation ? ` [${esc(sc.invocation)}]` : ''}${inStep}</small></div>`;
    };
    main.querySelector('#c-look').renderer = (root, _, m) => { root.innerHTML = lookCell(m.item, v); };
    main.querySelector('#c-time').renderer = (root, _, m) => { root.textContent = duration(m.item.durationMs); };
    const filter = () => {
      const items = v.list.filter(matches);
      grid.items = items;
      main.querySelector('#count').textContent = `${items.length} of ${v.list.length}`;
      const empty = main.querySelector('#empty');
      empty.hidden = items.length > 0;
      grid.hidden = items.length === 0;
      empty.textContent = v.list.length ? 'No test matches.' : { changed: '' }[v.id] ?? 'None.';
    };
    search.value = S.query;
    search.addEventListener('value-changed', (e) => {
      S.query = String(e.detail.value || '').trim().toLowerCase();
      writeHash(false);
      filter();
      grid.requestContentUpdate();
    });
    filter();
    grid.addEventListener('active-item-changed', (e) => {
      if (e.detail.value) open(e.detail.value);
    });
    if (!S.query) requestAnimationFrame(() => search.focus());
  }

  // ---------------------------------------------------------------------------------------------- the To-dos (#1050)

  /** A To-do's kind: its words, its colour, and how its step is named. */
  const KINDS = {
    fails: { cls: 'fails', word: 'Failing test', at: 'Failed at step', ran: 'failed' },
    'proves-nothing': { cls: 'doubt', word: 'Proves nothing', at: 'Doubt at step', ran: 'passed, but may prove nothing' },
    finding: { cls: 'finding', word: 'Unnamed controls', at: 'Seen at step', ran: 'passed, with a Finding' },
    later: { cls: 'later', word: 'Later', at: '', ran: 'passed' },
    compared: { cls: 'compared', word: 'Differs on another Testing Tool', at: 'Parts at step', ran: 'ran differently' },
    viewport: { cls: 'viewport', word: 'Lost at a Viewport', at: 'At step', ran: 'lost something at a Viewport' },
  };
  const kind = (p) => KINDS[p.kind] || KINDS.fails;
  /** How a To-do names its step in a scenario: a comparison's test that failed failed there, else they part there. */
  const atWords = (p, sc) => p.kind === 'compared' && sc && sc.status === 'failed' ? 'Failed at step' : kind(p).at;
  /** Whether a step chip counts the test's steps: not for a Finding, or a point of a Viewport Comparison. */
  const countsSteps = (p) => p.kind !== 'finding' && p.kind !== 'viewport';
  /** The To-dos a person fixes, in the suggested order; later ones are listed apart. */
  const TO_FIX = TODOS.filter((p) => p.kind !== 'later');
  const LATER = TODOS.filter((p) => p.kind === 'later');
  const scenarioOf = (dir) => byDir.get(dir);
  const todoScenarios = (p) => (p.scenarios || []).map(scenarioOf).filter(Boolean);

  /** The views the run reached, by name: those a step opened by their class (open Profile), in the run's order. */
  function reachedViews() {
    const out = [];
    for (const sc of SCENARIOS) for (const r of stepRows(sc)) {
      const t = r.e.verb === 'open' ? String(r.text || '') : '';
      if (t.startsWith('open ') && !t.startsWith('open “')) {
        const name = t.slice(5).trim();
        if (name && !out.includes(name)) out.push(name);
      }
    }
    return out;
  }

  /** The step a To-do is about in a scenario: its failing or doubtful step, or the first that showed the Finding. */
  function todoRow(p, sc) {
    const all = stepRows(sc);
    if (p.kind === 'fails') return failedRow(sc) || null;
    if (p.step && sc.evidenceDir === (p.scenarios || [])[0]) {
      const r = all.find((x) => x.e.index === p.step.index);
      if (r) return r;
    }
    if (p.kind === 'proves-nothing') {
      const f = (sc.findings || []).find((x) => x.kind === 'changed-nothing' || x.kind === 'misplaced-assertion');
      return f ? all.find((x) => x.e.index === f.stepIndex) || null : null;
    }
    if (p.kind === 'finding') return all.find((x) => (x.e.unnamed || []).length) || null;
    if (p.kind === 'compared') return failedRow(sc) || null;
    return null;
  }

  /** A title that already names the step: “Step 3 fails: see text “Paid””, “A step changes nothing: click …”. */
  const saysStep = (p, sc) => {
    const r = sc && todoRow(p, sc);
    return !!r && String(p.title).includes(r.text);
  };

  /** The To-do's step at a glance, as a chip: “Failed at step 3 of 5: see text “Paid””. */
  function stepChip(p, sc) {
    const r = sc && todoRow(p, sc);
    const all = sc ? stepRows(sc) : [];
    const words = r ? `${atWords(p, sc)} ${r.e.number ?? r.e.index}${countsSteps(p) ? ` of ${all.length}` : ''}: ${r.text}`
      : p.kind === 'fails' ? 'Failed outside its User Steps' : '';
    return words ? `<span class="g-chip ${kind(p).cls}">${esc(words)}</span>` : '';
  }

  /**
   * A To-do as what to do, in a few words (ADR 0041): “Fix a failing test”, “Make a test check something”, “Name 2
   * controls”. The run words it once, in summary.json's name, as summary.md and the build log say it (#1086). Its
   * title, what the run found, is the line of why under it.
   */
  function todoName(p) {
    return p.name || p.title;
  }
  /** Where a To-do is, in words: its first test, how many more, and the views it shows in. */
  function todoWhere(p) {
    const list = todoScenarios(p), sc = list[0];
    const test = sc ? `${shortClass(sc)} › ${sc.testMethod}${COMPARED && sc.tool ? ` on ${toolName(sc.tool)}` : ''}` : '';
    const more = list.length > 1 ? ` and ${plural(list.length - 1, 'other test', 'other tests')}` : '';
    const views = p.everyView ? 'in every view' : (p.views || []).length ? `on the ${andList(p.views)} ${p.views.length > 1 ? 'views' : 'view'}` : '';
    return [test + more, views].filter(Boolean).map(esc).join('<span class="sep" aria-hidden="true"> · </span>');
  }
  /** A To-do's kind as a word, in its colour: never the colour alone. */
  const kindChip = (p) => `<span class="g-chip ${kind(p).cls} g-kind">${esc(kind(p).word)}</span>`;

  /** A To-do in one line, for the map of views: its number in grey, what to do, its kind as a word. */
  function todoLine(p) {
    const n = TODOS.indexOf(p) + 1;
    return `<a class="g-todo" href="#todo=${n}" data-todo="${n - 1}"><span class="g-num">${n}.</span>
      <span class="g-what"><span class="g-line1"><b>${esc(todoName(p))}</b> ${kindChip(p)}</span> <span class="small">${esc(p.title)}</span>${sessionChip(p) ? ` <span class="g-line1">${sessionChip(p)}</span>` : ''}</span></a>`;
  }

  /** The To-dos to fix a scenario is in, in their order. */
  const todosOf = (sc) => TO_FIX.filter((p) => (p.scenarios || []).includes(sc.evidenceDir));
  /** A To-do in one line: its number, what to do, and why. */
  function todoTag(p) {
    const n = TODOS.indexOf(p) + 1;
    return `<span class="g-tag"><span class="g-num">${n}.</span> <span>${esc(todoName(p))}</span> <span class="small muted">${esc(p.title)}</span></span>`;
  }

  /** Changed in this PR is a filter, not a To-do (#1057): whether a To-do is in a test the PR changed. */
  const changedTests = new Set(SCENARIOS.filter((s) => s.change).map((s) => s.evidenceDir));
  const inChanged = (p) => (p.scenarios || []).some((d) => changedTests.has(d));

  /**
   * One To-do as a row of the To do list: its number in grey, what to do, its kind as a word, its test and views,
   * one line of why; Start on the next, Open on the others.
   */
  function todoItem(p, next) {
    const n = TODOS.indexOf(p) + 1, name = todoName(p);
    const pr = changedRun && inChanged(p) ? '<span class="g-chip g-pr">In a test this PR changed</span>' : '';
    return `<li class="g-item ${kind(p).cls}${next ? ' next' : ''}" data-item-todo="${n - 1}"><span class="g-num" aria-hidden="true">${n}</span>
      <div class="g-what">
        <div class="g-line1">${next ? '<span class="g-next" id="next-label">Next</span> ' : ''}<h3 class="g-name" id="todo-name-${n}"><span class="sr-only">${n}. </span>${esc(name)}</h3> ${kindChip(p)} ${pr} ${sessionChip(p)}</div>
        <div class="g-where small muted">${todoWhere(p)}</div>
        <div class="g-reason small">${esc(p.title)}</div></div>
      <a class="g-btn${next ? ' pri' : ''} g-go" href="#todo=${n}" data-todo="${n - 1}" aria-label="${next ? 'Start' : 'Open'} to-do ${n}: ${esc(name)}">${next ? 'Start →' : 'Open'}</a></li>`;
  }

  /**
   * The home page, the To do list (ADR 0041): a sentence of what the run found, how many are done in this session,
   * then the To-dos in order, each a row with Start on the next; below them those done in this session, Later folded,
   * and links to the map of views and to every test.
   */
  function homeView() {
    // a To-do rechecked and fixed in this session leaves the list, for those done in this session (#1047)
    const fixedNow = TO_FIX.filter((p) => rechecked(p) === 'fixed');
    const changedCount = TO_FIX.filter(inChanged).length;
    const onlyChanged = changedRun && S.changed && changedCount > 0;
    const open = TO_FIX.filter((p) => !fixedNow.includes(p));
    const left = open.filter((p) => !onlyChanged || inChanged(p));
    const total = testCount();
    const ranOn = COMPARED ? ranOnWords() : 'on ' + toolName(SUM.tool);
    const progress = !TO_FIX.length ? '' : served()
      ? `<p class="g-progress" id="progress"><span class="g-bar" aria-hidden="true"><b style="width:${Math.round(100 * fixedNow.length / TO_FIX.length)}%"></b></span><span><b>${fixedNow.length} of ${TO_FIX.length} done</b> in this session${open.length ? '' : '. Recheck everything, then commit'}</span></p>`
      : `<p class="g-progress" id="progress"><span><b>0 of ${TO_FIX.length} done.</b> <span class="muted">Opened from a file, this page can’t tell what you fixed: the ${term('Review Server')} keeps track.</span></span></p>`;
    const filter = changedRun && TO_FIX.length ? `<p class="g-filter" id="changed-filter"><span class="small muted">Changed in this PR:</span> <button type="button" class="g-btn${onlyChanged ? ' on' : ''}" id="only-changed" aria-pressed="${onlyChanged}"${changedCount ? '' : ' disabled'}>
        ${changedCount ? `${changedCount === 1 ? '1 of these To-dos is' : `${changedCount} of these To-dos are`} in tests this PR changed` : 'None of these To-dos is in a test this PR changed'}</button>
        ${onlyChanged ? `<span class="small muted">Showing only those. <a href="#" id="all-todos">Show all ${plural(TO_FIX.length, 'To-do', 'To-dos')}</a></span>` : ''}</p>` : '';
    const list = left.length ? `<ol class="g-list" id="todos" role="list" aria-label="To-dos, in the order to do them">${left.map((p, k) => todoItem(p, k === 0)).join('')}</ol>` : '';
    const clear = !TO_FIX.length ? `<section class="g-clear" id="nothing-to-do" aria-label="Nothing to do"><p><b>✓ Nothing to do.</b> ${SUM.failed ? '' : SUM.skipped
      ? `${SUM.passed} of ${plural(total, 'test', 'tests')} passed, and ${SUM.skipped} ${SUM.skipped === 1 ? 'was' : 'were'} skipped`
      : total === 1 ? 'The test passed' : `All ${total} tests passed`} ${esc(ranOn)}${LATER.length ? '. Nothing needs you now: see Later, below' : ', with nothing to look at'}.</p></section>`
      : !left.length && !onlyChanged ? `<section class="g-clear" id="nothing-to-do" aria-label="Nothing left to do"><p><b>✓ All ${plural(TO_FIX.length, 'To-do', 'To-dos')} done in this session.</b> Recheck everything, then commit.</p></section>` : '';
    const done = served() ? `<section class="g-done" id="fixed" aria-labelledby="done-title"><h3 id="done-title">Done in this session</h3>
      ${fixedNow.length ? `<ol class="g-done-list" role="list">${fixedNow.map((p) => `<li>${todoLine(p)} ${sessionLines(p)}</li>`).join('')}</ol>`
        : '<p class="small muted g-empty">Nothing yet. When you recheck a To-do and it passes after a change, it moves here.</p>'}</section>` : '';
    const later = LATER.map((p) => {
      const tests = todoScenarios(p);
      return `<details class="g-later" id="later"><summary><b>Later</b>: ${esc(p.title.charAt(0).toLowerCase() + p.title.slice(1))} <span class="muted">· not urgent</span></summary>
        <p class="small">${esc(p.detail)}</p><ul class="small">${tests.slice(0, 10).map((sc) => `<li>${esc(shortClass(sc))} › ${esc(sc.testMethod)}</li>`).join('')}</ul>
        ${view('unchecked') ? `<p class="small"><a href="#view=unchecked" data-view-link="unchecked">Open the list of ${plural(tests.length, 'test', 'tests')} without a check</a></p>` : ''}</details>`;
    }).join('');
    const everything = COMPARED || !TO_FIX.length ? '' : act({ action: 'recheck-all', scenarios: [], label: 'Recheck everything', line: wholeRunLine(), pri: served() && !open.length });
    const links = [TO_FIX.length && view('map') ? '<a href="#view=map" data-view-link="map" id="map-link">See where they are in the app →</a>' : '',
      view('compare') ? `<a href="#view=compare" data-view-link="compare" id="compare-link">Compare the runs, test by test: ${esc(differenceWords())} →</a>` : '',
      `<a href="#view=all" data-view-link="all">${total === 1 ? 'Browse the test' : `Browse all ${total} tests`} →</a>`].filter(Boolean).join(' ');
    main.innerHTML = `<div class="g-home">
      <h2 class="view-title">To do</h2>
      ${intro(TO_FIX.length ? `What this run asks of you, in the order to do it. <b>Next:</b> press <b>Start</b> on the first ${term('To-do')}; it walks you through it.`
        : `What this run asks of you: nothing now. Browse the ${term('Test', 'tests')} in <b>All tests</b>${view('video') ? `, or watch a ${term('Video', 'video')} in <b>Videos</b>` : ''}.`)}
      <p class="g-summary" id="headline">${esc(SUM.headline)}</p>
      ${TO_FIX.length ? `<p class="muted small g-sub">${SUM.passed} of ${plural(total, 'test', 'tests')} passed ${esc(ranOn)}.</p>` : ''}
      ${progress}${filter}${comparedLines()}${clear}${list}${done}${later}
      ${everything ? `<section class="g-everything" aria-label="Recheck everything"><p class="small muted">Once the To-dos are done, run every test of the module again: a fix can break another test, and this is the run to commit with.</p>${everything}</section>` : ''}
      <p class="g-links">${links}</p>
      ${TO_FIX.length ? serverLine() : ''}</div>`;
    main.querySelectorAll('[data-todo]').forEach((a) => a.addEventListener('click', (e) => {
      e.preventDefault();
      openTodo(Number(a.dataset.todo));
    }));
    const toggle = (on) => (e) => {
      e.preventDefault();
      S.changed = on;
      writeHash(true);
      render();
    };
    const only = main.querySelector('#only-changed');
    if (only) only.onclick = toggle(!onlyChanged);
    const all = main.querySelector('#all-todos');
    if (all) all.onclick = toggle(false);
    main.querySelectorAll('[data-line]').forEach((b) => (b.onclick = () => showLine(b)));
    viewLinks();
  }
  /** Links to another view of the run, as a new entry in the history. */
  function viewLinks() {
    main.querySelectorAll('[data-view-link]').forEach((a) => a.addEventListener('click', (e) => {
      e.preventDefault();
      go({ view: a.dataset.viewLink });
    }));
  }

  /**
   * Where the To-dos are in the app (ADR 0041): a tile per view of the application with its To-dos in order, those
   * seen in every view first, and the views whose tests pass folded into one tile. A page of its own, from the To do
   * list.
   */
  function mapView() {
    const reached = reachedViews();
    const left = TO_FIX.filter((p) => rechecked(p) !== 'fixed');
    const shared = left.filter((p) => p.everyView);
    const byView = new Map();
    const nowhere = [];
    for (const p of left) {
      if (p.everyView) continue;
      if (!(p.views || []).length) { nowhere.push(p); continue; }
      for (const v of p.views) {
        if (!byView.has(v)) byView.set(v, []);
        byView.get(v).push(p);
      }
    }
    const passing = reached.filter((v) => !byView.has(v));
    const tile = (name, list) => `<section class="g-view" aria-label="${esc(name)}"><h3>${esc(name)} <span class="small muted">${plural(list.length, 'To-do', 'To-dos')}</span></h3>
      <ul class="g-view-list" role="list">${list.map((p) => `<li>${todoLine(p)}</li>`).join('')}</ul></section>`;
    const tiles = [...byView.entries()].map(([v, list]) => tile(v, list));
    if (nowhere.length) tiles.push(tile('Other places', nowhere));
    if (passing.length) {
      tiles.push(`<section class="g-view ok" aria-label="Views whose tests pass"><h3>${plural(passing.length, 'other view', 'other views')}</h3>
        <p class="small ok">✓ Their tests pass</p><p class="small muted">${passing.map(esc).join(', ')}</p></section>`);
    }
    main.innerHTML = `<div class="g-home g-map">
      <h2 class="view-title">Where they are in the app</h2>
      ${intro(`Each view of the app the run reached, with the ${term('To-do', 'To-dos')} that show in it, numbered in the order to do them. <b>Next:</b> pick one to open it.`)}
      ${shared.length ? `<section class="g-every" aria-label="In every view"><h3>In every view <span class="small muted">${plural(shared.length, 'To-do', 'To-dos')}</span></h3><ul class="g-view-list" role="list">${shared.map((p) => `<li>${todoLine(p)}</li>`).join('')}</ul></section>` : ''}
      ${tiles.length ? `<div class="g-views">${tiles.join('')}</div>` : '<p class="muted">No To-do is left.</p>'}</div>`;
    main.querySelectorAll('[data-todo]').forEach((a) => a.addEventListener('click', (e) => {
      e.preventDefault();
      openTodo(Number(a.dataset.todo));
    }));
  }

  /** Each comparison with another Testing Tool as a whole, its differences being To-dos (#1057): counts, and whether it is the same code. */
  const comparedLines = () => (SUM.comparedWith || []).map((c) => `<p class="small muted g-compared">${c.of ? `${esc(toolName(c.of))} compared with ${esc(toolName(c.tool))}` : `Compared with ${esc(toolName(c.tool))}`}:
    ${esc(c.parityCheck ? c.parityCheck.verdict : c.lead)}${c.sameCode === false ? ' <strong>Not the same code.</strong>' : ''} ${esc(c.commitLine || '')}</p>`).join('');

  /** Runs compared, as the home page says where they ran: “on Browserless and Playwright”, and the Viewports. */
  function ranOnWords() {
    const tools = [...new Set(SUM.runs.map((r) => toolName(r.tool)))];
    const sizes = (R.viewportComparisons || []).reduce((n, vc) => n + vc.sizes.length, 0);
    const list = tools.length > 1 ? tools.slice(0, -1).join(', ') + ' and ' + tools[tools.length - 1] : tools[0];
    return `on ${list}${sizes ? `, at ${plural(sizes, 'Viewport', 'Viewports')}` : ''}`;
  }

  function openTodo(i, test) {
    S.todo = i;
    S.stage = 0;
    S.tab = null;
    S.test = test || null;
    writeHash(true);
    render();
  }

  // ---------------------------------------------------------------------------------------------- the coach (#1051)

  const STAGES = ['Understand', 'See it', 'Fix', 'Recheck'];
  /** What each stage is for, under its name in the stage header. */
  const STAGE_HINTS = ['What went wrong', 'Watch it happen', 'Change the code', 'Run it again'];

  /** The guided report, its coach and the Review Server are experimental: said on each of their pages. */
  function experimentalBanner() {
    return `<p class="g-experimental" role="note"><b>Experimental.</b> This guided report${served() ? ' and the Review Server behind it are' : ' is'} new and may change.
      Tell us what helps and what doesn’t in <a href="https://github.com/parttio/unified-testing-tool/issues" target="_blank" rel="noopener">the project’s issues</a>.</p>`;
  }

  /** The test a To-do's coach shows: the one it was opened from (#1083), else the To-do's first. */
  function coachTest(p) {
    const list = todoScenarios(p);
    return (S.todo != null && TODOS[S.todo] === p && list.find((x) => x.evidenceDir === S.test)) || list[0] || null;
  }

  /**
   * One To-do, on the test it was opened from, in four stages; the failing step stays in the top bar through all of
   * them, and the test's full details are a link away.
   */
  function coachView() {
    const p = TODOS[S.todo], sc = coachTest(p);
    if (!sc) { S.todo = null; runView(); return; }
    drawShell();
    document.title = `${todoName(p)} · Unified UI Tests`;
    const g = S.stage, r = todoRow(p, sc);
    const body = [understand, seeIt, fix, recheck][g](p, sc, r);
    const next = TO_FIX[TO_FIX.indexOf(p) + 1];
    const tests = todoScenarios(p), k = tests.indexOf(sc);
    main.innerHTML = `<div class="g-coach">${intro(coachIntro(p, g))}
      <div class="g-top"><span class="small muted">${esc(shortClass(sc))} › ${esc(sc.testMethod)}${tests.length > 1 ? ` · test ${k + 1} of ${tests.length}` : ''}</span>
        <a class="small" id="open-details" href="#scenario=${encodeURIComponent(sc.evidenceDir)}" data-scenario="${esc(sc.evidenceDir)}">Open the full test details</a>
        <span class="spacer"></span>${stepChip(p, sc)}${sessionChip(p)}</div>
      <ol class="g-stages" aria-label="Stages">${STAGES.map((s, k) => `<li><button type="button" data-stage="${k}" class="${k === g ? 'on' : k < g ? 'seen' : ''}" ${k === g ? 'aria-current="step"' : ''}>
        <span class="g-stage-name">${k + 1}. ${s}</span> <span class="g-stage-hint">${STAGE_HINTS[k]}</span></button></li>`).join('')}</ol>
      <div class="g-card">${body}
        <div class="g-nav"><button type="button" class="g-btn" data-stage="${g - 1}" ${g ? '' : 'disabled'}>← Back</button>
          ${g < 3 ? `<button type="button" class="g-btn pri" data-stage="${g + 1}">Next: ${STAGES[g + 1]} →</button>`
            : next ? `<button type="button" class="g-btn pri" data-next="${TODOS.indexOf(next)}">Next To-do: ${esc(todoName(next))} →</button>`
            : '<button type="button" class="g-btn pri" id="done">Back to all To-dos</button>'}</div></div>${serverLine()}</div>`;
    main.scrollTop = 0;
    const done = main.querySelector('#done');
    if (done) done.onclick = goHome;
    main.querySelectorAll('[data-stage]').forEach((b) => (b.onclick = () => {
      S.stage = Number(b.dataset.stage);
      S.tab = null;
      writeHash(true);
      render();
    }));
    main.querySelectorAll('[data-next]').forEach((b) => (b.onclick = () => openTodo(Number(b.dataset.next))));
    main.querySelectorAll('[data-tab]').forEach((b) => (b.onclick = () => {
      S.tab = b.dataset.tab;
      writeHash(false);
      render();
      const on = main.querySelector('[data-tab][aria-selected=true]');
      if (on) on.focus();
    }));
    const tabs = main.querySelector('.g-tabs');
    if (tabs) tabs.addEventListener('keydown', tabKeys);
    // another test of the To-do: the coach on it
    main.querySelectorAll('[data-coach-test]').forEach((a) => (a.onclick = (e) => {
      e.preventDefault();
      S.test = a.dataset.coachTest;
      writeHash(true);
      render();
    }));
    main.querySelectorAll('[data-option]').forEach((b) => (b.onclick = () => {
      S.option = { todo: S.todo, k: Number(b.dataset.option) };
      render();
    }));
    main.querySelectorAll('[data-line]').forEach((b) => (b.onclick = () => showLine(b)));
    main.querySelectorAll('[data-scenario]').forEach((a) => (a.onclick = (e) => {
      e.preventDefault();
      // the test's page keeps the coach it came from: its breadcrumb and Back return to this stage, on this test (#1081)
      const from = { todo: S.todo, stage: S.stage, tab: S.tab, test: sc.evidenceDir };
      S.todo = null;
      open(byDir.get(a.dataset.scenario), r && a.dataset.scenario === sc.evidenceDir ? r.e.index : null, from);
    }));
    const slot = main.querySelector('.player-slot');
    if (slot) {
      const pl = player(sc);
      slot.append(pl.wrap);
      if (r && pl.current == null) pl.seek(r.e.index);
    }
    main.querySelectorAll('[data-live]').forEach((el) => liveRefresh(el));
    viewLinks();
    if (g === 1 && !textsLoaded(sc)) loadTexts(sc, () => S.todo != null && S.stage === 1 && render());
  }

  /** A To-do's kind in words, its glossary word underlined. */
  function kindWords(p) {
    if (p.kind === 'proves-nothing') return `a test that ${term('Proves nothing', 'may prove nothing')}`;
    if (p.kind === 'finding') return `${term('Unnamed controls', 'unnamed controls')} on the page`;
    if (p.kind === 'compared') return `a test that ends otherwise on another ${term('Testing Tool')}`;
    if (p.kind === 'viewport') return `a component lost at a ${term('Viewport')}`;
    return `a failing ${term('Test', 'test')}`;
  }
  /** The coach's line, for its stage: what this stage is for, and what comes next. */
  function coachIntro(p, g) {
    return [
      `One ${term('To-do')}, ${kindWords(p)}, in four stages. <b>Here:</b> read what the run found. <b>Next:</b> See it.`,
      `<b>Here:</b> look at the ${term('Step', 'steps')}, the page with the ${term('Step Target', 'step’s target')} outlined, ${term('What the test could find', 'what the test could find')} and the ${term('Video', 'video')}. <b>Next:</b> Fix.`,
      `<b>Here:</b> change the code, in the test or in the app. <b>Next:</b> ${term('Recheck')}, to see that it worked.`,
      `<b>Here:</b> run the test again, a ${term('Recheck', 'recheck')}, and see whether the To-do is done. <b>Next:</b> the next To-do.`,
    ][g];
  }

  /** The tabs' keys, as a tab list has them: ← → Home End move to a tab and show it. */
  function tabKeys(e) {
    const list = [...e.currentTarget.querySelectorAll('[role=tab]')], k = list.indexOf(document.activeElement);
    if (k < 0) return;
    const to = { ArrowRight: k + 1, ArrowLeft: k - 1, Home: 0, End: list.length - 1 }[e.key];
    if (to == null) return;
    e.preventDefault();
    list[(to + list.length) % list.length].click();
  }

  function goHome() {
    S.todo = null;
    S.view = S.view === 'map' ? 'map' : 'home';
    writeHash(true);
    render();
  }

  /** The step at a glance: what kind of To-do, at which step, and what the run says about it; a failure is the failure. */
  function stepCard(p, sc, r) {
    if (p.kind === 'fails') return failurePart(sc);
    const all = stepRows(sc);
    const at = r ? `${atWords(p, sc)} ${r.e.number ?? r.e.index}${countsSteps(p) ? ` of ${all.length}` : ''}`
      : kind(p).at.replace(/ at step$/, '');
    return `<div class="g-step-card ${kind(p).cls}"><div class="k">${esc(at)}</div>${r ? `<div class="s">${esc(r.text)}</div>` : ''}
      <div class="small">${esc(p.detail)}</div></div>`;
  }

  /** The To-do's other tests, each a link to the coach on it. */
  const otherTests = (p, sc) => todoScenarios(p).filter((o) => o !== sc)
    .map((o) => `<a href="#todo=${TODOS.indexOf(p) + 1}&test=${encodeURIComponent(o.evidenceDir)}" data-coach-test="${esc(o.evidenceDir)}">${esc(shortClass(o))} › ${esc(o.testMethod)}</a>`).join(', ');

  function understand(p, sc, r) {
    if (p.compared || p.viewport) return understandBoth(p, sc, r);
    const others = otherTests(p, sc);
    const tool = toolName(sc.tool || SUM.tool);
    return `<h2>What’s going on</h2>
      <p class="g-big"><b>${esc(shortClass(sc))} › ${esc(sc.testMethod)}</b> checks that <i>${esc(sc.displayName)}</i>. It ran on ${esc(tool)} and
        <b class="${kind(p).cls}">${esc(kind(p).ran)}</b>.</p>
      ${stepCard(p, sc, r)}
      ${saysStep(p, sc) ? '' : `<p class="g-explain">${esc(p.title)}.</p>`}
      ${p.decision ? `<p>The run offers a decision on it: <b>${esc(p.decision.question)}</b> See Fix.</p>` : ''}
      ${p.kind !== 'fails' && (sc.changedByLines || []).length ? `<p class="small">Changed by ${esc(sc.changedByLines[0])}</p>` : ''}
      ${others ? `<p class="small muted">The same ${p.kind === 'fails' ? 'failure' : 'To-do'} is in ${others}. Fix it here, and recheck them together.</p>` : ''}`;
  }

  /** The tab See it opens on: the one picked, else the video when it explains what the steps and the page can’t. */
  function seeTab(p, sc, tabs) {
    if (tabs.some(([k]) => k === S.tab)) return S.tab;
    if (p.compared || p.viewport) return tabs[0][0];
    return videoIsNext(p, sc) && videoOf(sc) ? 'video' : 'steps';
  }
  /** A failure the steps and the page don’t explain: no Did you mean, nothing nearby, nothing it changed. */
  const videoIsNext = (p, sc) => {
    const f = sc.us.failure || sc.failure || {};
    return p.kind === 'fails' && !p.decision && !(f.nearMisses || []).length && !(sc.changedByLines || []).length;
  };

  /**
   * See it: the To-do's card, then the test's parts as tabs, the same parts as Test details has for the step and in its
   * order (#1083): the steps list, the page, what the test could find, what the step changed, the video. Runs compared
   * show both runs, or both sizes, first (#1057).
   */
  function seeIt(p, sc, r) {
    const parts = stepParts(sc, r, markWords(sc, p, r));
    const tabs = [['steps', 'Steps']].concat(parts.map((x) => [x.id, x.title]));
    if (p.compared) tabs.unshift(['both', 'Both runs']);
    if (p.viewport) tabs.unshift(['sizes', 'Both sizes'], ['both', 'Both runs']);
    const tab = seeTab(p, sc, tabs), recorded = !!videoOf(sc), next = videoIsNext(p, sc) && !recorded;
    const b = tab === 'both' ? bothRuns(p, sc) : tab === 'sizes' ? bothSizes(p, sc)
      : tab === 'steps' ? stepsPart(sc, { mark: r && { index: r.e.index, cls: kind(p).cls, why: p.kind === 'fails' ? failureLine(sc) : p.detail } })
      : parts.find((x) => x.id === tab).body();
    return `<h2>See it</h2>${stepCard(p, sc, r)}
      ${next ? '<p class="g-explain">The steps and the page don’t say why this failed: the video is the next thing to look at.</p>' : ''}
      <div class="g-tabs" role="tablist" aria-label="See it">${tabs.map(([k, n]) => `<button type="button" role="tab" id="tab-${k}" aria-controls="tab-panel" data-tab="${k}" aria-selected="${k === tab}" tabindex="${k === tab ? 0 : -1}" class="${k === tab ? 'on' : ''}">${esc(n)}${k === 'video' && next ? ' <small>next</small>' : ''}${k === 'video' && !recorded ? ' <span class="muted" aria-label="not recorded">○</span>' : ''}</button>`).join('')}</div>
      <div class="g-tab" role="tabpanel" id="tab-panel" aria-labelledby="tab-${esc(tab)}">${b}</div>
      ${r ? replayPart(sc, r) : ''}`;
  }

  /** The names a failure is about: what Did you mean and Nearby name, quoted as the Findable View quotes them. */
  function markWords(sc, p, r) {
    const f = sc.us.failure || sc.failure || {};
    const out = new Set();
    const quoted = (s) => { for (const m of String(s || '').matchAll(/“([^”]+)”|"((?:[^"\\]|\\.)*)"/g)) out.add('“' + (m[1] ?? m[2]) + '”'); };
    if (!p || p.kind === 'fails') {
      if (!r || r.e.status === 'failed') {
        quoted(f.suggestion);
        (f.nearMisses || []).forEach(quoted);
      }
    } else if (p.kind === 'finding' && r) {
      (r.e.unnamed || []).forEach((u) => out.add(String(u)));
    }
    return [...out];
  }

  /** No video yet: the line that records one, from summary.json's runAgain, and why it runs on Playwright. */
  function recordVideo(sc) {
    const o = (sc.runAgain || []).find((x) => x.evidence === 'video');
    const recordable = !!(o || (served() && sc.us.replay));
    if (sc.us.video && sc.us.video.missing && !recordable) return `<p class="muted">${esc(sc.us.video.missing)}</p>`;
    if (!recordable) return '<p>This run kept no video. Run the test again on Playwright with <code>-Dvaadin.testing.video=on</code> to record one, its steps as chapters.</p>';
    return `<p>This run kept no video. Recording runs this one test again${o && o.hint ? `: ${esc(o.hint)}` : '.'}</p>
      ${act({ action: 'video', scenarios: [sc.evidenceDir], label: 'Record a video', line: o && o.line, pri: true })}`;
  }

  function fix(p, sc, r) {
    const d = p.decision;
    if (d) {
      const k = S.option && S.option.todo === S.todo ? S.option.k : null;
      const o = k != null ? d.options[k] : null;
      const recipe = o && /ApplyDidYouMean/.test(o.note);
      const line = 'mvn -U org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run -Drewrite.recipeArtifactCoordinates=org.vaadin.addons:unified-test-rewrite:<version> -Drewrite.activeRecipes=org.vaadin.addons.unified.rewrite.ApplyDidYouMean';
      return `<h2>Fix</h2><p><b>${esc(d.question)}</b> <span class="small muted">your decision</span></p>
        <div class="g-options">${d.options.map((x, i) => `<button type="button" class="g-btn g-option ${i === k ? 'on' : ''}" data-option="${i}" aria-pressed="${i === k}">${esc(x.label)}</button>`).join('')}</div>
        ${o ? `<p class="small">${esc(o.note)}</p>${recipe ? served()
          ? act({ action: 'apply', scenarios: todoScenarios(p).filter((x) => (x.us.failure || {}).suggestion).map((x) => x.evidenceDir), label: 'Apply the suggested change', pri: true })
          : `<p class="small muted">In the project, after the run, with this version of Unified UI Tests:</p><code class="replay-line g-cmd">${esc(line)}</code>` : ''}` : ''}
        <p class="small muted">${recipe && served() ? 'Nothing is applied until you click, and nothing is committed. Then go on to Recheck.' : 'Make the change, then go on to Recheck.'}</p>`;
    }
    const intro = `<h2>Fix</h2><p>The run shows <i>what</i> happened, not <i>what to change</i>. Ask your AI Agent for a Test Diagnosis: it reads the test’s code and the application’s with this evidence, and comes back with a cause and a decision for you. It changes nothing.</p>`;
    if (served()) {
      return intro + (p.compared && p.compared.hint ? hintHtml(p.compared) : '') + `<section class="g-diagnosis" data-diagnosis="${esc(sc.evidenceDir)}" aria-label="Test Diagnosis">${diagnosisHtml(sc.evidenceDir)}</section>
        <p class="small muted">Make the change, or apply an option, then go on to Recheck.</p>`;
    }
    const ask = p.compared || p.viewport ? askBoth(p, sc)
      : `Read the Unified UI Tests evidence in ${sc.evidenceDir} (user-steps.json, and the run's summary.json beside it) and the code of ${shortClass(sc)}#${sc.testMethod} and of the view it tests. Tell me why “${p.title}” and what the choices are; change nothing yet.`;
    return intro + (p.compared && p.compared.hint ? hintHtml(p.compared) : '') + `<button type="button" class="g-btn pri" data-line="${esc(ask)}">Ask your AI Agent</button><div class="g-line" hidden></div>
      <p class="small muted">Make the change, then go on to Recheck.</p>`;
  }

  /** The build line that runs the To-do's tests again: each one's Replay line without the Replay, else Maven's. */
  function recheckLine(p) {
    const scs = todoScenarios(p);
    const lines = scs.map((sc) => {
      const replay = sc.us.replay || (sc.us.failure && sc.us.failure.replay);
      return replay ? replay.replace(/ -Dvaadin\.testing\.replay\.[a-z]+=\S+/g, '') : `mvn test -Dtest=${shell(shortClass(sc).replace(/ › /g, '$') + '#' + sc.testMethod)}`;
    });
    const maven = lines.every((l) => /^mvn test -Dtest=/.test(l));
    if (maven && lines.length > 1) {
      const tests = scs.map((sc) => String(sc.testClass || '').replace(/^.*\./, '') + '#' + sc.testMethod);
      return lines[0].replace(/-Dtest=('[^']*'|\S+)/, '-Dtest=' + shell([...new Set(tests)].join(',')));
    }
    return lines[0];
  }

  function recheck(p) {
    if (p.compared || p.viewport) return recheckBoth(p);
    const n = (p.scenarios || []).length;
    const line = recheckLine(p);
    const fixedNow = rechecked(p) === 'fixed';
    return `<h2>Recheck</h2><p>Run ${n > 1 ? `the ${n} tests` : 'the test'} again, and see whether ${p.kind === 'fails' ? (n > 1 ? 'they pass' : 'it passes') : 'the To-do is gone'}.</p>
      ${act({ action: 'recheck', scenarios: todoScenarios(p).map((sc) => sc.evidenceDir), label: 'Recheck now', line, pri: !fixedNow })}
      ${sessionLines(p)}
      ${fixedNow ? '<p class="ok" id="fixed-note"><b>✓ Fixed and rechecked.</b> It is listed under “fixed in this session” on the To do list.</p>'
        : `<p class="small muted">${!served() ? 'Then open this report again: a fixed To-do leaves the list.'
          : byEvidence(p) ? `A To-do gone from the recheck’s own evidence moves under “fixed in this session”, once ${n > 1 ? 'its tests pass' : 'the test passes'} after a change. A recheck with nothing changed doesn’t move it.`
          : 'A To-do whose tests pass after a change moves under “fixed in this session”.'}</p>`}`;
  }

  /** An action from disk: it copies its line and shows it, to run in the project or paste to an AI Agent. */
  function showLine(button) {
    const box = button.parentElement.querySelector('.g-line') || button.nextElementSibling;
    if (box) copyInto(box, button.dataset.line, button.textContent.includes('AI Agent') ? 'Paste it to your AI Agent, in the project:' : 'Run it in the project:', 'replay-line g-cmd');
  }

  // ---------------------------------------------------------------------------------------------- a Replay's and a recheck's page (#1085)

  /*
   * A Replay's report and a recheck job's report are pages of the To-do they were run for (ADR 0041): in the shell of
   * the run they were run on, its words in the top bar, its menu, and a breadcrumb back to the To-do. That run is
   * read from its own data.js beside its report.html: a Replay's summary.json names it (replay.reportPage), a job of
   * the Review Session finds it from the session (session.js, beside session.json). Opened alone, with neither on
   * this machine, the page is the Replay's or the recheck's own.
   */

  /** Reads a classic script; done(true) once it ran, done(false) when it isn't there. */
  function loadScript(src, done) {
    const script = document.createElement('script');
    script.src = src;
    script.onload = () => done(true);
    script.onerror = () => done(false);
    document.head.append(script);
  }

  /**
   * Reads another run's data.js, which sets window.unifiedReport: this page's own stays, a scenario's report-texts.js
   * still finds it there, and the other run's is handed to done; null when it isn't there.
   */
  function loadRun(src, done) {
    let got = null;
    Object.defineProperty(window, 'unifiedReport', { configurable: true, get: () => R, set: (v) => { got = v; } });
    loadScript(src, () => done(got && got.summary ? got : null));
  }

  /** Reads the run this page is of, then draws. */
  function loadOrigin(then) {
    if (!AWAY) { then(); return; }
    const withRun = (page) => {
      if (!page) { then(); return; }
      loadRun(page.replace(/[^/]*$/, '') + 'data.js', (run) => {
        if (run) ORIGIN = origin(run, page);
        then();
      });
    };
    if (JOB_PAGE) {
      loadScript(JOB_PAGE.up + 'session.js', () => {
        SESSION = window.unifiedSession || null;
        const page = SESSION && SESSION.baseReport;
        withRun(SERVED_SESSION ? '/report.html' : !page ? null : /^[a-z]+:/.test(page) ? page : JOB_PAGE.up + page);
      });
      return;
    }
    const page = REPLAY.reportPage;
    withRun(page && /(^|\/)report\.html$/.test(page) && !(REPLAY.origin || {}).ci ? page : null);
  }

  /** This page's job in the Review Session; null for a Replay run on its own, or without the session. */
  const awayJob = () => JOB_PAGE && SESSION ? (SESSION.jobs || []).find((j) => j.id === JOB_PAGE.id) || null : null;

  /**
   * The run this page is of: its summary, its report's address, its To-dos, the test this page is about in it, and
   * the To-do it was run for: the one the page asked from, else the first To-do of the test.
   */
  function origin(run, page) {
    const sum = run.summary;
    const todos = typeof sum.headline === 'string' && !sum.replay ? sum.todos || [] : [];
    const job = awayJob(), mine = SCENARIOS[0] || {};
    const dir = job && job.scenarios[0] ? job.scenarios[0] : mine.evidenceDir;
    const row = (sum.scenarios || []).find((s) => s.evidenceDir === dir) || (sum.scenarios || []).find((s) => s.testClass === mine.testClass
      && s.testMethod === mine.testMethod && String(s.invocation || '') === String(mine.invocation || ''));
    const us = row ? (run.userSteps || {})[row.evidenceDir] || {} : null;
    const test = row ? Object.assign({}, row, { us, steps: us.steps || [] }) : null;
    const inTodo = (i) => !!todos[i] && todos[i].kind !== 'later' && !!test && (todos[i].scenarios || []).includes(test.evidenceDir);
    let todo = job && job.todo && inTodo(job.todo - 1) ? job.todo - 1 : null;
    if (todo == null && test) {
      const i = todos.findIndex((p, k) => inTodo(k));
      todo = i >= 0 ? i : null;
    }
    const o = { sum, href: page, todos, todo, test, videos: Object.values(run.userSteps || {}).filter((x) => x.video && x.video.file).length };
    o.left = () => todos.filter((p, i) => p.kind !== 'later' && todoState(i) !== 'fixed').length;
    const p = todo != null ? todos[todo] : null;
    // back to the To-do's coach on this test, at See it for a Replay, at Recheck for a recheck
    const coach = p ? `#todo=${todo + 1}&stage=${REPLAY ? 1 : 3}${(p.scenarios || []).indexOf(test.evidenceDir) > 0 ? '&test=' + encodeURIComponent(test.evidenceDir) : ''}` : null;
    o.todoHref = coach && page + coach;
    o.back = p ? { label: '← Back to the to-do', href: o.todoHref }
      : test ? { label: '← Back to the test', href: page + '#scenario=' + encodeURIComponent(test.evidenceDir) }
      : { label: '← Back to the run', href: page };
    return o;
  }

  /** What the Review Session says of a To-do of the run: fixed, flaky or still; null when no recheck told. */
  function todoState(i) {
    const told = served() ? LIVE.review.todos : SESSION && SESSION.todos;
    const x = (told || []).find((t) => t.index === i);
    return x ? x.state || null : null;
  }

  /** 17:40: when the Replay or the recheck ran, in the reader's time. */
  function hhmm(iso) {
    const d = new Date(iso || '');
    return isNaN(d) || d.getTime() <= 0 ? '' : `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
  }
  /** When this page's Replay or recheck started: its job's start, else its test's. */
  const awayAt = () => { const j = awayJob(); return (j && (j.startedAt || j.queuedAt)) || (SCENARIOS[0] || {}).startedAt; };

  /** The Replays and rechecks of this page's To-do in the session, in the order they ran; [] without the session. */
  function triedJobs() {
    if (!SESSION || !ORIGIN) return [];
    const o = ORIGIN, p = o.todo != null ? o.todos[o.todo] : null;
    const dirs = p ? p.scenarios || [] : o.test ? [o.test.evidenceDir] : [];
    return (SESSION.jobs || []).filter((j) => (j.action === 'replay' || j.action === 'recheck')
      && (j.todo && p ? j.todo === o.todo + 1 : j.scenarios.some((d) => dirs.includes(d))));
  }
  /** A step of the run by its index, as it numbers it. */
  const stepNumber = (index) => {
    const r = ORIGIN && ORIGIN.test ? stepRows(ORIGIN.test).find((x) => x.e.index === String(index)) : null;
    return r ? r.e.number ?? r.e.index : index;
  };

  /** Where the page is, as the breadcrumb's last crumb says it: “Replay before step 7, 17:40”, “Recheck 2, 18:03”. */
  function awayLabel() {
    const at = hhmm(awayAt());
    if (REPLAY) return `Replay before step ${stepNumber(REPLAY.heldBefore)}${at ? ', ' + at : ''}`;
    const job = awayJob(), k = job ? triedJobs().filter((j) => j.action === 'recheck' && j.id <= job.id).length : 0;
    return `Recheck${k ? ' ' + k : ''}${at ? ', ' + at : ''}`;
  }

  /** The breadcrumb of a Replay's or a recheck's page: To do › the To-do › this page, each a link to the run's report. */
  function awayCrumbs() {
    const here = { label: awayLabel() }, o = ORIGIN;
    if (!o) return [here];
    if (o.todo != null) {
      const p = o.todos[o.todo];
      return [{ label: 'To do', href: o.href + '#' }, { label: `${o.todo + 1}. ${todoName(p)}`, href: o.todoHref }, here];
    }
    const all = { label: 'All tests', href: o.href + '#view=all' };
    return o.test ? [all, { label: `${shortClass(o.test)} › ${o.test.testMethod}`, href: o.back.href }, here] : [all, here];
  }

  /** The code a Replay or a recheck ran on: the job's working tree, else the commit its summary names. */
  function codeWords() {
    const t = (awayJob() || {}).workingTree;
    if (t && t.commit) {
      const files = Object.keys(t.files || {});
      const names = files.map((f) => f.replace(/^.*\//, ''));
      return `on commit <code>${esc(t.commit.slice(0, 7))}</code>${files.length ? ` + ${plural(files.length, 'changed file', 'changed files')}: ${esc(names.length > 3 ? names.slice(0, 3).join(', ') + ` and ${names.length - 3} more` : names.join(', '))}` : ''}`;
    }
    return SUM.commit ? `on commit <code>${esc(SUM.commit.slice(0, 7))}</code>${SUM.uncommittedChanges ? ' with uncommitted changes' : ''}` : '';
  }

  /** Where a Replay ran, in words: “Playwright (chromium)”. */
  const ranOn = (tool, browser) => toolName(tool) + (browser ? ` (${browser})` : '');

  /** A page's verdict: what happened in a few words, what it ran on, and its one button. */
  function verdictBox(cls, big, meta, more, acts) {
    return `<section class="verdict ${cls}" id="verdict" aria-label="Verdict"><div class="grow"><p class="big" id="verdict-words">${big}</p>
      <p class="small muted">${meta.filter(Boolean).join('<span class="sep" aria-hidden="true"> · </span>')}</p>${more}</div>${acts ? `<div class="verdict-acts">${acts}</div>` : ''}</section>`;
  }

  /** The step list's “ran”, “held before”, “not run” and “was ✘”, on a Replay's and a recheck's page. */
  const ranMark = (words, cls = 'muted') => `<span class="st ${cls}">${words}</span>`;

  /** A Replay's page, its To-do's: where it held and how it ended, its steps, what was tried on the page, the page, the video. */
  function replayView() {
    const sc = SCENARIOS[0], r = REPLAY;
    if (!sc) { main.innerHTML = '<p class="muted">The Replay recorded no test.</p>'; return; }
    document.title = `Replay of ${sc.displayName} · Unified UI Tests`;
    const end = replayEnd(sc, r), job = awayJob();
    const start = new Date(sc.startedAt || ''), span = isNaN(start) ? '' : `${hhmm(sc.startedAt)} – ${hhmm(new Date(start.getTime() + (sc.durationMs || 0)).toISOString())}`;
    const verdict = (r.header || []).find((l) => /^\s*Verdict: /.test(l));
    const words = verdict ? verdict.replace(/^\s*Verdict: (?:[a-z-]+|none) — /, '') : '';
    const base = job ? job.scenarios[0] : ORIGIN && ORIGIN.test ? ORIGIN.test.evidenceDir : sc.evidenceDir;
    const again = served() ? act({ action: 'replay', scenarios: [base], step: r.heldBefore, label: 'Replay again' })
      : againLine(sc) ? `<button type="button" class="g-btn" data-line="${esc(againLine(sc))}">Replay again</button><div class="g-line" hidden></div>` : '';
    const parts = replayParts(sc);
    main.innerHTML = `<div class="a-page">
      <h2 class="view-title">${term('Replay')} of ${esc(shortClass(sc))} › ${esc(sc.displayName)}</h2>
      ${intro(`What happened in a ${term('Replay')} you ran: where it held, what you tried on the page, and how it ended. <b>Next:</b> ${ORIGIN && ORIGIN.todo != null ? 'back to the to-do, to fix the code' : 'back to the test'}.`)}
      ${verdictBox(end.cls, esc(end.words), [esc(ranOn(r.tool, r.browser)), span, codeWords()], words ? `<p class="small" id="verdict-line">Verdict: ${esc(words)}</p>` : '', again)}
      ${served() ? livePanel({ evidenceDir: base }) : ''}
      <div class="a-layout"><section class="a-panel" aria-labelledby="a-steps"><h3 id="a-steps">Steps</h3>${replaySteps(sc, r)}
        <p class="small"><a id="open-details" href="#scenario=${encodeURIComponent(sc.evidenceDir)}" data-scenario="${esc(sc.evidenceDir)}">Open the full test details</a></p></section>
        <div class="a-parts">${sectionsHtml(parts)}</div></div></div>`;
    awayWire(sc, parts);
  }

  /** Where a Replay held and how it ended, in words: “Held before step 7, then ended by you”. */
  function replayEnd(sc, r) {
    const n = stepNumber(r.heldBefore);
    const start = r.heldBefore == null ? 'Held nowhere' : String((r.header || [])[0] || '').includes('which it never reached')
      ? `Never reached step ${n}` : `Held before step ${n}`;
    const f = sc.us.failure || sc.failure || {};
    const ended = /Replay\$Ended$/.test(f.type || '') ? String(f.message || '').replace(/^Replay ended: /, '') : null;
    const said = (((sc.us.replayEvidence || {}).conversation) || []).filter((c) => c.kind === 'command' && /^end( all)?$/.test(c.text || '')).pop();
    let then, cls = '';
    if (r.takenOverAt) then = `taken over by you before step ${stepNumber(r.takenOverAt)}`;
    else if (ended != null) then = /by the end (all )?command/.test(ended) ? `ended by ${said && said.from === 'agent' ? 'the AI Agent' : 'you'}` : `ended: ${ended}`;
    else if (sc.status === 'passed') {
      then = r.verdict === 'passed-with-changes' ? 'passed, only with the changes made while held' : 'passed';
      cls = r.verdict === 'passed-with-changes' ? 'warn' : 'ok';
    } else if (sc.status === 'failed') {
      const at = failedRow(sc);
      then = at ? `failed at step ${at.e.number ?? at.e.index}` : 'failed';
      cls = 'ko';
    } else then = `ended ${sc.status || 'without a result'}`;
    return { words: `${start}, then ${then}`, cls };
  }

  /** The Replay's line, held before the same step: Replay again from a file copies it. */
  function againLine(sc) {
    const t = ORIGIN && ORIGIN.test;
    const line = sc.us.replay || (sc.us.failure && sc.us.failure.replay) || (t && (t.us.replay || (t.us.failure && t.us.failure.replay)));
    if (!line || REPLAY.heldBefore == null) return null;
    const step = ' -Dvaadin.testing.replay.step=' + shell(REPLAY.heldBefore);
    return / -Dvaadin\.testing\.replay\.step=\S+/.test(line) ? line.replace(/ -Dvaadin\.testing\.replay\.step=\S+/, step) : line + step;
  }

  /**
   * The Replay's steps: those it ran, the step it held before, and the run's steps after it, which it didn't run. A
   * step it never ran is the run's, when the run is here.
   */
  function replaySteps(sc, r) {
    const ran = stepRows(sc), held = r.heldBefore, base = ORIGIN && ORIGIN.test ? stepRows(ORIGIN.test) : [];
    const heldRan = ran.some((x) => x.e.index === held);
    const more = [];
    if (held != null && !heldRan) {
      const b = base.find((x) => x.e.index === held);
      more.push({ num: b ? b.e.number ?? b.e.index : held, text: b ? b.text : `step ${held}`, cls: 'held', st: ranMark('held before', 'held') });
    }
    const last = heldRan || held == null ? (ran[ran.length - 1] || {}).e : { index: held };
    const k = last ? base.findIndex((x) => x.e.index === last.index) : -1;
    if (k >= 0) base.slice(k + 1).forEach((b) => more.push({ num: b.e.number ?? b.e.index, text: b.text, cls: 'notrun', st: ranMark('not run') }));
    return stepsPart(sc, {
      st: (x) => x.e.status === 'failed' ? null : x.e.index === held ? ranMark('held before, then ran', 'held') : ranMark('ran'),
      mark: failedRow(sc) && { index: failedRow(sc).e.index, cls: 'fails', why: failureLine(sc) }, more,
    });
  }

  /** The parts of a Replay's page: what was tried on the page, the page when it ended, the video. */
  function replayParts(sc) {
    const out = [];
    const saved = R.conversation && Array.isArray(R.conversation.entries) ? R.conversation.entries : null;
    const said = (saved || ((sc.us.replayEvidence || {}).conversation) || []).filter((c) => c.kind === 'command' || c.kind === 'hands' || c.kind === 'note');
    if (said.length) {
      const n = said.filter((c) => c.kind === 'command').length;
      out.push({ id: 'tried', title: 'What you tried on the page', hint: plural(n, 'command', 'commands'), body: () => triedHtml(said, !!saved) });
    }
    const shotAt = endedShot(sc);
    out.push({ id: 'ended', title: `The page when the Replay ended: ${shotAt && shotAt.tree ? 'component tree' : 'screenshot'}`, hint: shotAt ? shotAt.hint : 'not kept',
      body: () => !shotAt ? '<p class="muted">The Replay kept no picture of the page when it ended.</p>'
        : shotAt.tree ? treeView(sc, shotAt.tree) : shot(shotAt.file, shotAt.box, `The page when the Replay of ${sc.displayName} ended`) });
    out.push(awayVideo(sc, 'This Replay'));
    return out;
  }

  /** The commands of a Replay, in order, each with its answer when its conversation.json kept it. */
  function triedHtml(said, answers) {
    const who = (c) => c.from === 'agent' ? 'AI Agent' : 'You';
    const line = (c) => c.kind === 'note' ? `<span class="muted">note:</span> ${esc(c.text || '')}`
      : c.kind === 'hands' ? `<span class="muted">used the page by hand before step ${esc(stepNumber(c.text || ''))}</span>`
      : `<code>${esc(c.text || '')}</code>${c.via === 'report' ? ' <span class="small muted">from the report</span>' : ''}`;
    const answer = (c) => {
      if (c.kind !== 'command' || c.answer == null) return '';
      const a = typeof c.answer === 'string' ? (() => { try { return JSON.parse(c.answer); } catch (e) { return { answer: c.answer }; } })() : c.answer;
      // “ok: true” says nothing; an answer of one line reads as that line
      const rest = a && typeof a === 'object' && !Array.isArray(a) ? Object.fromEntries(Object.entries(a).filter(([k, v]) => !(k === 'ok' && v === true))) : a;
      const one = rest && typeof rest === 'object' ? Object.values(rest) : [];
      const body = rest && typeof rest === 'object' ? (one.length === 1 && typeof one[0] === 'string' && !rest.error ? esc(one[0]) : answerHtml(rest)) : esc(String(rest));
      return `<div class="a"><span aria-hidden="true">→</span><div>${body}</div></div>`;
    };
    return `<ol class="cmdlog" id="tried">${said.map((c) => `<li><span class="at small muted">${esc(c.at ? hhmm(c.at) : '')}</span> <b>${who(c)}</b> ${line(c)}${answer(c)}</li>`).join('')}</ol>
      <p class="small muted">Kept: the commands that act on the test, those sent from this report, and the AI Agent’s. A lookup tried on the console page itself isn’t.${answers ? '' : ' Their answers weren’t kept with this report.'}</p>`;
  }

  /**
   * The page when the Replay ended: the last moment of a Replay taken over, else its failure's screenshot, else the
   * snapshot after the last step it ran; null when it kept none.
   */
  function endedShot(sc) {
    const taken = ((sc.us.replayEvidence || {}).takenOver || {}).moments || [];
    const moment = taken.filter((m) => m.screenshot).pop();
    if (moment) return { file: sc.evidenceDir + moment.screenshot, hint: 'the last moment you explored by hand' };
    const png = (sc.us.failure ? failureFiles(sc) : []).find((x) => x.endsWith('.png'));
    if (png) return { file: sc.evidenceDir + png, box: sc.us.failure.highlight, hint: 'as it failed' };
    const last = stepRows(sc).filter((x) => x.e.snapshot).pop();
    if (!last) return null;
    const n = last.e.number ?? last.e.index;
    return last.e.snapshot.endsWith('.png') ? { file: sc.evidenceDir + last.e.snapshot, box: last.e.highlight, hint: `after step ${n}, the last it ran` }
      : { tree: last.e.snapshot, hint: `after step ${n}, the last it ran` };
  }

  /** The video of a Replay's or a recheck's page: its own Video Walkthrough, else that it recorded none. */
  const awayVideo = (sc, what) => ({ id: 'video', title: 'Video', hint: videoOf(sc) ? 'the Video Walkthrough' : 'not recorded',
    body: () => videoOf(sc) ? '<div class="player-slot"></div>' : `<p class="muted">${what} recorded no video. A To-do’s See it records one.</p>` });

  /** A recheck's page, its To-do's: passes or still fails, what it was tried with, the steps, what changed since the run. */
  function recheckView() {
    const job = awayJob(), o = ORIGIN;
    const sc = (job && byDir.get(job.scenarios[0])) || SCENARIOS[0];
    if (!sc) { main.innerHTML = '<p class="muted">The recheck recorded no test.</p>'; return; }
    document.title = `Recheck of ${sc.displayName} · Unified UI Tests`;
    const n = o && o.todo != null ? o.todo + 1 : null, base = o && o.test;
    const rechecks = triedJobs().filter((j) => j.action === 'recheck' && j.scenarios.includes(sc.evidenceDir));
    const latest = !job || !rechecks.length || rechecks[rechecks.length - 1].id === job.id;
    const state = latest && n ? todoState(n - 1) : null;
    let cls, big, next = '';
    if (sc.status === 'passed') {
      [cls, big] = state === 'fixed' ? ['ok', `✓ Passes. To-do ${n} is done.`] : state === 'flaky' ? ['warn', 'Passes now, with nothing changed: flaky, not fixed.']
        : state === 'still' ? ['warn', 'Passes, but its evidence still has the To-do.'] : ['ok', '✓ Passes.'];
      if (state === 'fixed') {
        const after = o.todos.findIndex((p, i) => i > o.todo && p.kind !== 'later' && todoState(i) !== 'fixed');
        next = after >= 0 ? `<a class="g-btn pri" id="next-todo" href="${esc(o.href + '#todo=' + (after + 1))}">Next to-do →</a>`
          : `<a class="g-btn pri" id="next-todo" href="${esc(o.href + '#')}">Back to the To do list</a>`;
      }
    } else if (sc.status === 'failed') {
      const at = failedRow(sc);
      cls = 'ko';
      big = `✘ ${base && base.status === 'failed' ? 'Still fails' : 'Fails'}${at ? ` at step ${at.e.number ?? at.e.index}` : ''}`;
    } else {
      cls = '';
      big = `The test didn’t end: ${sc.status || 'no result'}`;
    }
    const all = stepRows(sc);
    const r = failedRow(sc) || (base && failedRow(base) && all.find((x) => x.e.index === failedRow(base).e.index)) || all[all.length - 1] || null;
    const parts = recheckParts(sc, base, r);
    const nextLine = sc.status === 'passed' ? (state === 'fixed' ? 'it passes, so this To-do is done: go to the next one' : 'look at what changed since the run')
      : 'back to the to-do, to change the code again';
    main.innerHTML = `<div class="a-page">
      <h2 class="view-title">${term('Recheck')}${n ? ` of to-do ${n}` : ''}: ${esc(shortClass(sc))} › ${esc(sc.displayName)}</h2>
      ${intro(`The result of running the ${term('Test', 'test')} again, a ${term('Recheck', 'recheck')}, on your code as it was then. <b>Next:</b> ${nextLine}.`)}
      ${verdictBox(cls, esc(big), [esc(toolName(SUM.tool)), esc(hhmm(awayAt())), plural(all.length, 'step', 'steps'), codeWords()], '', next)}
      ${triedChips(job)}
      <div class="a-layout"><section class="a-panel" aria-labelledby="a-steps"><h3 id="a-steps">Steps</h3>${recheckSteps(sc, base)}
        <p class="small"><a id="open-details" href="#scenario=${encodeURIComponent(sc.evidenceDir)}" data-scenario="${esc(sc.evidenceDir)}">Open the full test details</a></p></section>
        <div class="a-parts">${sectionsHtml(parts)}</div></div></div>`;
    awayWire(sc, parts);
  }

  /** Every Replay and recheck of the To-do, in the order they ran, each a link to its page; this one marked. */
  function triedChips(job) {
    const list = triedJobs();
    if (!list.length) return '';
    let k = 0;
    const chip = (j) => {
      const at = hhmm(j.startedAt || j.queuedAt), dir = j.scenarios[0], result = (j.results || {})[dir];
      let words, cls;
      if (j.action === 'replay') {
        words = `Replay before step ${stepNumber(j.step)}`;
        cls = 'rp';
      } else {
        k++;
        words = `Recheck ${k}: ${result === 'passed' ? 'passes' : result === 'failed' ? 'still fails' : j.state === 'queued' || j.state === 'running' ? 'running' : 'no result'}`;
        cls = result === 'passed' ? 'ok' : result === 'failed' ? 'ko' : '';
      }
      const text = `${at ? at + ' ' : ''}${words}`, here = job && j.id === job.id;
      return j.report && !here ? `<a class="chip ${cls}" href="${esc(href(JOB_PAGE.up + j.dir + '/' + j.report))}">${esc(text)}</a>`
        : `<span class="chip ${cls}"${here ? ' aria-current="page"' : ''}>${esc(text)}</span>`;
    };
    return `<nav class="tried" id="tried-chips" aria-label="Tried on this to-do"><span class="small">Tried on this to-do:</span> ${list.map(chip).join(' ')}</nav>`;
  }

  /** A recheck's steps: each as it ended, a step that ended otherwise in the run marked with how it was. */
  function recheckSteps(sc, base) {
    const was = new Map(base ? stepRows(base).map((x) => [x.e.index, x]) : []);
    const bad = failedRow(sc);
    return stepsPart(sc, {
      st: (x) => {
        const b = was.get(x.e.index);
        if (!b || b.e.status === x.e.status || x.e.status === 'failed') return null;
        return b.e.status === 'failed' ? ranMark('✓ passed, was ✘', 'ok') : null;
      },
      mark: bad && { index: bad.e.index, cls: 'fails', why: failureLine(sc) },
    });
  }

  /** The parts of a recheck's page: what changed since the run, the page at its step, the video. */
  function recheckParts(sc, base, r) {
    const since = sinceRun(sc, base);
    const out = [{ id: 'since', title: 'What changed since the run', hint: since.hint, body: () => since.body }];
    const page = r ? stepParts(sc, r, []).find((x) => x.id === 'page') : null;
    if (page) out.push(page);
    out.push(awayVideo(sc, 'This recheck'));
    return out;
  }

  /** The recheck's steps against the run's: what reads otherwise, what ends otherwise, what is the same. */
  function sinceRun(sc, base) {
    const s = sessionWord(sc);
    const history = s ? `<p class="small g-history" id="history">${inlineCode(s.line)}</p>` : '';
    if (!base) return { hint: 'the run isn’t on this machine', body: history + '<p class="muted">The run’s steps aren’t here, so this page can’t compare them.</p>' };
    const now = stepRows(sc), then = stepRows(base), lines = [], same = [];
    let first = null;
    const num = (x) => x.e.number ?? x.e.index;
    for (let k = 0; k < Math.max(now.length, then.length); k++) {
      const a = then[k], b = now[k];
      if (!a) { lines.push(`Step ${num(b)} is new: “${esc(b.text)}”.`); continue; }
      if (!b) {
        lines.push(sc.status === 'failed' ? `Steps ${num(a)}–${num(then[then.length - 1])} didn’t run: the test stopped before them.` : `Steps ${num(a)}–${num(then[then.length - 1])} are gone.`);
        break;
      }
      const ended = a.e.status !== b.e.status ? (b.e.status === 'passed' ? `passes now (it ${a.e.status} in the run)` : b.e.status === 'failed' ? `fails now (it ${a.e.status} in the run)` : `${b.e.status} now`) : '';
      if (a.text !== b.text) lines.push(`Step ${num(b)} now reads “${esc(b.text)}” (was “${esc(a.text)}”)${ended ? ', and ' + ended : ''}.`);
      else if (ended) lines.push(`Step ${num(b)} ${ended}.`);
      else { same.push(num(b)); continue; }
      first = first || `step ${num(b)} ${ended ? ended.replace(/ \(.*\)$/, '') : 'reads otherwise'}`;
    }
    if (same.length && lines.length) lines.push(same.length === 1 ? `Step ${same[0]} is the same.` : `Steps ${ranges(same)} are the same.`);
    const body = lines.length ? `<ul class="small" id="since">${lines.map((l) => `<li>${l}</li>`).join('')}</ul>`
      : `<p class="small" id="since">The same ${plural(now.length, 'step', 'steps')} as in the run, ending the same.</p>`;
    return { hint: first || 'the same steps', body: history + body };
  }

  /** Step numbers as ranges: “1–6”, “1–3 and 5”. */
  function ranges(nums) {
    const out = [];
    for (const n of nums) {
      const last = out[out.length - 1], k = Number(n);
      if (last && Number.isInteger(k) && k === last[1] + 1) last[1] = k;
      else out.push([k, k, n]);
    }
    return andList(out.map(([a, b, n]) => Number.isInteger(a) ? (a === b ? String(a) : `${a}–${b}`) : String(n)));
  }

  /** The Review Session's word on the recheck's test: its history since the run; null without the session. */
  function sessionWord(sc) {
    const dir = (awayJob() || { scenarios: [sc.evidenceDir] }).scenarios[0];
    const list = served() ? LIVE.review.scenarios : SESSION && SESSION.scenarios;
    const s = (list || []).find((x) => x.evidenceDir === dir);
    return s && (s.history || []).length > 1 ? s : null;
  }

  /** A Replay's or a recheck's page, once drawn: its sections, its links, and Replay again from a file. */
  function awayWire(sc, parts) {
    wireSections(main, parts, sc);
    main.querySelectorAll('[data-line]').forEach((b) => (b.onclick = () => showLine(b)));
    main.querySelectorAll('a[data-scenario]').forEach((a) => (a.onclick = (e) => {
      e.preventDefault();
      open(byDir.get(a.dataset.scenario));
    }));
    main.querySelectorAll('[data-live]').forEach((el) => liveRefresh(el));
    // a component tree waits for the test's texts
    if (!textsLoaded(sc) && main.querySelector('.a-parts').textContent.includes('Loading…')) loadTexts(sc, () => !S.scenario && S.todo == null && render());
  }

  // ---------------------------------------------------------------------------------------------- runs compared (#1057)

  /** “passed on Browserless, failed on Playwright”, or “passed on both”: a comparison's sides in its order. */
  function sidesWords(c) {
    const [a, b] = c.sides;
    return a.status === b.status ? `${a.status} on both` : `${a.status} on ${toolName(a.tool)}, ${b.status} on ${toolName(b.tool)}`;
  }
  /** The Parity Check's hint: the Migration Constraint the failure on the migrated app points at, never a verdict. */
  const hintHtml = (c) => `<p class="g-hint"><b>The Parity Check’s hint:</b> ${inlineCode(c.hint)}</p>`;
  /** A scenario of the report, or null: a run compared with another holds only its own. */
  const inReport = (dir) => dir && byDir.has(dir) ? byDir.get(dir) : null;
  const evidenceLink = (sc, words) => sc ? `<a href="#scenario=${encodeURIComponent(sc.evidenceDir)}" data-scenario="${esc(sc.evidenceDir)}">${esc(words)}</a>` : '';

  function understandBoth(p, sc, r) {
    const others = todoScenarios(p).slice(1);
    const test = `<b>${esc(shortClass(sc))} › ${esc(sc.testMethod)}</b> checks that <i>${esc(sc.displayName)}</i>.`;
    let ran;
    if (p.compared) {
      const c = p.compared;
      ran = `It ran on ${esc(toolName(c.sides[0].tool))} and on ${esc(toolName(c.sides[1].tool))}${c.parityCheck ? ', in a Parity Check' : ''}, and <b class="compared">${esc(sidesWords(c))}</b>${c.sides[0].status === c.sides[1].status ? ', with other User Steps' : ''}.`;
    } else {
      const v = p.viewport;
      ran = `It ran on ${esc(toolName(sc.tool || SUM.tool))} at ${esc(v.reference)}, the widest, and at ${esc(v.size)}, and <b class="viewport">${v.line ? 'loses a component' : 'shows a Layout Finding'} at ${esc(v.size)}</b>.`;
    }
    return `<h2>What’s going on</h2><p class="g-big">${test} ${ran}</p>
      ${stepCard(p, sc, r)}
      <p class="g-explain">${esc(p.title)}.</p>
      ${p.compared && p.compared.hint ? hintHtml(p.compared) : ''}
      ${others.length ? `<p class="small muted">The same is in ${others.map((o) => `${esc(shortClass(o))} › ${esc(o.testMethod)}`).join(', ')}.</p>` : ''}`;
  }

  /**
   * Both runs side by side (#1094): each run a panel with its result, in the shared steps list (#1083), the steps both
   * take, the step where they part marked, the failed step, and the steps it didn't run; each links to that test on
   * that run. A difference on another Testing Tool's, and a Viewport's, the widest and that size.
   */
  function bothRuns(p, sc) {
    let sides, part;
    if (p.compared) {
      const c = p.compared;
      part = c.partsAt ? c.partsAt.step : null;
      sides = c.sides.map((x) => ({ name: toolName(x.tool), reference: COMPARED && x.tool === SUM.reference, sc: x.here ? sc : inReport(x.evidenceDir) || linesRun(x) }));
      // the reference first, as the Compare page has it
      sides.sort((a, b) => b.reference - a.reference);
    } else {
      const v = p.viewport, row = vcRow(sc);
      part = row && row.x.partings[v.size] ? row.x.partings[v.size].position : null;
      sides = v.shots.map((x) => ({ name: x.size, reference: x.size === v.reference && v.shots.length > 1, sc: inReport(x.evidenceDir) || (x.size === v.size ? sc : null) }))
        .filter((x) => x.sc);
    }
    const panel = (x, k) => {
      const other = sides[1 - k] && sides[1 - k].sc;
      return `<section class="g-side" aria-label="On ${esc(x.name)}"><h3>${statusMark(x.sc.status)} ${esc(x.name)} <span class="small muted">${x.reference ? `${term('Reference', 'reference')} · ` : ''}${esc(endedWords(x.sc))}</span></h3>
        ${runSteps(x.sc, part, other)}
        ${x.sc.evidenceDir ? `<p class="small">${evidenceLink(x.sc, `This test on ${x.name} →`)}</p>` : ''}</section>`;
    };
    const line = part ? `The runs take the same ${term('Step', 'steps')} up to step ${part - 1}, then part at step ${part}.`
      : `Both runs take the same ${term('Step', 'steps')}${p.compared ? ', and end differently' : ''}.`;
    return `<p class="small">${line}</p><div class="g-sides">${sides.map(panel).join('')}</div>${p.compared && p.compared.hint ? hintHtml(p.compared) : ''}`;
  }
  /** A run compared with this one whose evidence this report doesn't hold: its steps, from the comparison's lines. */
  const linesRun = (x) => ({ status: x.status, us: {}, steps: (x.steps || []).map((t, k) => ({ type: 'step', index: String(k + 1), number: k + 1, text: t, status: k + 1 === x.failedAt ? 'failed' : 'passed' })) });
  /** How a test ended, in words: passed, or failed at step N. */
  function endedWords(sc) {
    if (sc.status !== 'failed') return sc.status || 'not run';
    const r = failedRow(sc);
    return r ? `failed at step ${r.e.number ?? r.e.index}` : 'failed';
  }
  /**
   * One run's steps in the shared steps list: where the runs part (part, 1-based among its entries as the comparison
   * counts them) marked, its failure marked, and the steps the other run took that this one never reached.
   */
  function runSteps(sc, part, other) {
    const all = rows(sc), at = part ? all[part - 1] : null, bad = failedRow(sc);
    const more = part && !at ? [{ cls: 'part', num: part, text: 'no more steps', st: '', parts: true }] : [];
    const last = (x) => { const r = stepRows(x); return r.length ? Number(r[r.length - 1].e.number ?? r.length) : 0; };
    const mine = last(sc), theirs = other ? last(other) : 0;
    const skipped = sc.status === 'failed' && theirs > mine ? `<p class="small muted">${theirs > mine + 1 ? `Steps ${mine + 1}–${theirs}` : `Step ${theirs}`} didn’t run.</p>` : '';
    return stepsPart(sc, { part: at && at.e, more, quiet: true, mark: bad && { index: bad.e.index, cls: 'fails', why: failureLine(sc) } }) + skipped;
  }

  /** A Viewport's To-do, Both sizes: the widest and that size at each point, the point the To-do is about open (#1097). */
  function bothSizes(p, sc) {
    const v = p.viewport, row = vcRow(sc);
    return `${row ? atEachViewport(row, sc, [v.reference, v.size].filter((s, k, a) => a.indexOf(s) === k), { focus: v.point }) : `<p class="muted">The Viewport Comparison of this test isn’t in this report.</p>`}
      ${view('compare') ? '<p class="small"><a href="#view=compare" data-view-link="compare">Every test at every Viewport, in Compare</a></p>' : ''}`;
  }

  /**
   * At each Viewport (#1097): every point where the run measured the layout, each with the screenshot at each size,
   * its Layout Findings, the components the widest reaches and that size doesn't (lost), and those a size hides on
   * purpose (explained, as Vaadin's AppLayout drawer and MenuBar overflow do), then where a size's steps part from the
   * widest's. One part, on Test details and in a Viewport To-do's Both sizes. o.focus opens that point and folds the
   * others; o.pick makes each point's step pick it on Test details.
   */
  function atEachViewport(row, sc, sizes, o) {
    const { vc, x } = row, ref = vc.reference;
    const measured = rows(sc).filter((r) => r.e.layout);
    const name = (size) => size + (size === ref ? ' (widest)' : '');
    const parts = sizes.filter((size) => x.partings[size]).map((size) => {
      const at = x.partings[size];
      return `<p class="vp-fork">⑂ <b>At ${esc(size)} the ${term('Step', 'steps')} part from the widest’s at step ${esc(at.position)}</b>: ${at.here ? `<code>${esc(at.here)}</code>` : 'no more steps'} where the widest has ${at.reference ? `<code>${esc(at.reference)}</code>` : 'no more steps'}. The points after it aren’t compared at ${esc(size)}.</p>`;
    }).join('');
    const point = (pt) => {
      const r = measured[pt.point - 1], n = r ? r.e.number ?? r.e.index : null;
      const step = n == null ? '' : o.pick ? `<button type="button" class="vp-step" data-pick="${esc(r.e.index)}">step ${esc(n)}</button>` : `step ${esc(n)}`;
      const shot = (size) => {
        const at = pt.atSize[size];
        return `<figure>${at && at.screenshot ? `<a href="${href(at.screenshot)}"><img src="${href(at.screenshot)}" alt="${esc(name(size))}, point ${pt.point}" loading="lazy"></a>` : `<div class="muted small vp-none">${at ? 'no screenshot' : 'not compared'}</div>`}
          <figcaption>${esc(name(size))}${inReport((x.evidenceDirs || {})[size]) && !(o.pick && x.evidenceDirs[size] === sc.evidenceDir) ? ' · ' + evidenceLink(inReport(x.evidenceDirs[size]), 'its run') : ''}</figcaption></figure>`;
      };
      let found = 0, lost = 0, explained = 0, apart = 0;
      const lines = sizes.map((size) => {
        const at = pt.atSize[size];
        if (!at) { apart++; return `<li class="muted">At ${esc(size)}: not compared, its steps part from the widest’s before this point.</li>`; }
        found += at.findings.length;
        const mine = at.findings.map((f) => `<li class="finding">⚠ ${esc(f)} <small>at ${esc(size)}</small></li>`)
          .concat(at.lost.map((l) => l.review ? (lost++, `<li class="lost">− ${esc(l.line)} <small>${esc(l.why)} at ${esc(size)}, needs review</small></li>`)
            : (explained++, `<li class="explained">◌ ${esc(l.line)} <small>${esc(l.why)} at ${esc(size)}: explained, Vaadin tucks it away there on purpose and a user opens it to reach it</small></li>`)));
        return mine.join('');
      }).join('') || '<li class="muted small">Nothing found, nothing lost.</li>';
      const words = [found ? plural(found, 'Layout Finding', 'Layout Findings') : '', lost ? `${lost} lost` : '', explained ? `${explained} explained` : '', apart ? 'not compared' : ''].filter(Boolean);
      const open = o.focus != null ? pt.point === o.focus : words.length > 0;
      return `<details class="vp-point" data-point="${pt.point}"${open ? ' open' : ''}><summary><b>Point ${pt.point}</b>${step ? ' · ' + step : ''}: <code>${esc(pt.step)}</code> <span class="small muted">${esc(words.join(' · ') || 'nothing found, nothing lost')}</span></summary>
        <div class="vp-shots g-shots">${sizes.map(shot).join('')}</div><ul class="vp-lines">${lines}</ul></details>`;
    };
    return `<section class="vp-part" aria-labelledby="vp-part-title"><h3 id="vp-part-title">At each ${term('Viewport')}</h3><p class="small">${plural(x.points.length, 'point', 'points')} where the run measured the layout, ${sizes.length > 1 ? `at ${andList(sizes.map((s) => esc(name(s))))}` : `at ${esc(name(sizes[0]))}`}: each ${term('Layout Finding')}, the components the widest reaches and a size doesn’t (lost), and those a size hides on purpose (explained).</p>
      ${parts}${x.points.length ? x.points.map(point).join('') : '<p class="muted">The run measured no layout: turn on <code>-Dvaadin.testing.layout-checks=on</code>.</p>'}</section>`;
  }
  /** The Viewport Comparison's row of this run, and the comparison; null when it has none. */
  function vcRow(sc) {
    for (const vc of R.viewportComparisons || []) {
      const x = vc.scenarios.find((y) => Object.values(y.evidenceDirs || {}).includes(sc.evidenceDir));
      if (x) return { vc, x };
    }
    return null;
  }

  /** What to ask an AI Agent about a comparison: both sides' evidence, and why they differ. */
  function askBoth(p, sc) {
    const dirs = p.compared ? p.compared.sides.map((x) => `${toolName(x.tool)}: ${x.here ? sc.evidenceDir : x.evidenceDir || 'its run compared with'}`)
      : p.viewport.shots.map((x) => `${x.size}: ${x.evidenceDir || sc.evidenceDir}`);
    return `Read the Unified UI Tests evidence of ${shortClass(sc)}#${sc.testMethod} (user-steps.json, and summary.json) in ${dirs.join('; ')}, and the code of the test and of the view it tests. Tell me why “${p.title}” and what the choices are; change nothing yet.`;
  }

  /**
   * A comparison's recheck: its line from summary.json, which runs the tests again on both Testing Tools, or at both
   * Viewports, and compares them. The Review Server runs one build at a time on one run (ADR 0040), so it is a line.
   */
  function recheckBoth(p) {
    const c = p.compared, v = p.viewport, n = (p.scenarios || []).length;
    const line = (c || v).recheck;
    const tests = n > 1 ? `the ${n} tests` : 'the test';
    const where = c ? `on ${toolName(c.sides[0].tool)} and on ${toolName(c.sides[1].tool)}, and compares the runs` : `at ${v.reference} and at ${v.size}, and compares the runs with CompareRuns`;
    const dirs = [...String(line || '').matchAll(c ? / -Dvaadin\.testing\.evidence-dir=(\S+)/g : /--out (\S+)/g)].map((m) => m[1]);
    const report = dirs.length ? dirs[dirs.length - 1] + '/report.html' : null;
    return `<h2>Recheck</h2><p>Run ${tests} again ${where}: this line runs ${c ? 'both' : 'both sizes'}, one after the other.</p>
      ${line ? `<button type="button" class="g-btn pri" data-line="${esc(line)}">Copy the line</button><div class="g-line" hidden></div>` : ''}
      <p class="small muted">${report ? `Then open <code>${esc(report)}</code>: it opens on what still differs.` : 'Then open the report it writes.'}${served() ? ' The Review Server runs one Testing Tool and one Viewport at a time, so run this line in the project. This To-do stays on the list until then: no recheck here runs both, so none can tell it gone, and it never moves under “fixed in this session”.' : ''}</p>`;
  }

  // ---------------------------------------------------------------------------------------------- the Compare page (#1094)

  /*
   * Runs compared on one page, whatever is compared: two Testing Tools, a Parity Check (the old Vaadin 8 app and the
   * migrated one), or one Testing Tool at several Viewports. Each comparison is a table of tests × runs, the reference
   * first; a cell says in words how the test ended on that run and opens it there, and a row that differs opens its
   * To-do's both runs.
   */

  /** The last two directories of a test's evidence, EditPersonTest/edits: the same test on every run. */
  function evidenceKey(dir) {
    return String(dir || '').split('/').filter(Boolean).slice(-2).join('/');
  }
  /** The To-dos a test's runs are in, by their evidence directories: its own and, a difference's, the other run's. */
  function todoDirs(p) {
    return (p.scenarios || []).concat(p.compared ? p.compared.sides.map((x) => x.evidenceDir).filter(Boolean) : []);
  }

  /** Each comparison of the runs: its columns, the reference first, and a row per test, from summary.json and viewport-comparison.json. */
  function comparisons() {
    if (!COMPARED) return [];
    const out = [];
    const runs = SUM.runs.filter((r, k) => SUM.runs.findIndex((x) => x.tool === r.tool) === k);
    if (runs.length >= 2) {
      // each Testing Tool at its widest Viewport, as CompareRuns compares them
      const width = (sc) => sc.us.viewport && !sc.us.viewport.fixed ? sc.us.viewport.width : Infinity;
      const byTest = new Map();
      for (const sc of SCENARIOS) {
        const k = sc.testClass + '\n' + evidenceKey(sc.evidenceDir);
        if (!byTest.has(k)) byTest.set(k, new Map());
        const m = byTest.get(k), had = m.get(sc.tool);
        if (!had || width(sc) > width(had)) m.set(sc.tool, sc);
      }
      const parity = runs.some((r) => r.tool === 'vaadin8');
      const cols = runs.map((r) => ({ id: r.tool, name: toolName(r.tool), reference: r.tool === SUM.reference,
        what: [parity ? (r.tool === 'vaadin8' ? 'the old app' : 'the migrated app') : '', r.browser || (r.tool === 'browserless' ? 'no browser' : '')].filter(Boolean).join(' · ') }));
      const rows = [...byTest.values()].map((m) => testRow(cols.map((c) => cell(m.get(c.id))), 'compared'));
      out.push({ kind: parity ? 'parity' : 'tools', title: parity ? 'Parity Check' : 'Testing Tools', cols, rows, tool: null });
    }
    for (const vc of R.viewportComparisons || []) {
      const cols = vc.sizes.map((size) => ({ id: size, name: size, reference: size === vc.reference, what: size === vc.reference ? 'the widest' : `on ${toolName(vc.tool)}` }));
      const rows = vc.scenarios.map((x) => testRow(vc.sizes.map((size) => {
        let lost = 0, findings = 0;
        for (const pt of x.points) {
          const at = pt.atSize[size];
          if (at) { findings += at.findings.length; if (size !== vc.reference) lost += at.lost.filter((l) => l.review).length; }
        }
        return cell(byDir.get((x.evidenceDirs || {})[size]) || null, (x.status || {})[size], findings, lost, x.partings && x.partings[size]);
      }), 'viewport', x));
      out.push({ kind: 'viewports', title: `Viewports on ${toolName(vc.tool)}`, cols, rows, tool: vc.tool, fixed: vc.fixed || [] });
    }
    return out;
  }

  /** A test on one run: how it ended, its Layout Findings, the components it lost and where it parts from the reference. */
  function cell(sc, status, findings, lost, parting) {
    const st = status || (sc ? sc.status : 'missing');
    if (findings == null && sc) findings = stepRows(sc).reduce((n, r) => n + (r.e.layout && Array.isArray(r.e.layout.findings) ? r.e.layout.findings.length : 0), 0);
    return { sc, status: st, findings: findings || 0, lost: lost || 0, parting: parting || null };
  }

  /**
   * A row of the table: the test, its cells, whether it differs and the To-do that is about it. It differs when it
   * ends otherwise on a run, or loses a component, or is in a To-do of runs compared.
   */
  function testRow(cells, todoKind, x) {
    const first = (cells.find((c) => c.sc) || {}).sc;
    const dirs = cells.map((c) => c.sc && c.sc.evidenceDir).filter(Boolean);
    const ran = cells.filter((c) => c.status !== 'missing');
    const ofIt = TODOS.map((p, i) => ({ p, i })).filter(({ p }) => p.kind !== 'later' && todoDirs(p).some((d) => dirs.includes(d)));
    const todo = ofIt.find(({ p }) => p.kind === todoKind) || (ran.length > 1 ? ofIt.find(({ p }) => p.kind === 'compared' || p.kind === 'viewport') : null) || null;
    const diff = ran.length > 1 && (new Set(ran.map((c) => c.status)).size > 1 || cells.some((c) => c.lost || c.parting) || !!todo);
    // the To-do's test: the run of this row it is about
    const test = todo ? (todo.p.scenarios || []).find((d) => dirs.includes(d)) : null;
    return { name: first ? first.displayName : x ? x.displayName : '', where: first ? `${shortClass(first)} › ${first.testMethod}` : x ? `${String(x.testClass).replace(/^.*\./, '')} › ${x.testMethod}` : '',
      cells, ran: ran.length, diff, todo, test };
  }

  /** How many tests differ, in words, as the main menu counts them. */
  function differenceWords() {
    const n = COMPARISONS.reduce((k, c) => k + c.rows.filter((r) => r.diff).length, 0);
    return n ? plural(n, 'difference', 'differences') : 'no differences';
  }

  /** A cell in words: ✓ passed, ✘ failed at step N, ⚠ passed but lost a component, not run; its Layout Findings beside. */
  function cellHtml(c, col) {
    if (c.status === 'missing') return '<span class="cell na">not run</span>';
    let words, cls;
    if (c.status === 'failed') { words = '✘ ' + (c.sc ? endedWords(c.sc) : 'failed'); cls = 'ko'; }
    else if (c.status === 'passed' && c.lost) { words = `⚠ passed but lost ${c.lost === 1 ? 'a component' : c.lost + ' components'}`; cls = 'warn'; }
    else if (c.status === 'passed') { words = '✓ passed'; cls = 'ok'; }
    else { words = '– ' + c.status; cls = 'na'; }
    const label = `${words.slice(2)} on ${col.name}`;
    const shown = c.sc ? `<a class="cell ${cls}" href="#scenario=${encodeURIComponent(c.sc.evidenceDir)}" data-cell="${esc(c.sc.evidenceDir)}" aria-label="${esc(label)}: open this test on ${esc(col.name)}">${esc(words)}</a>`
      : `<span class="cell ${cls}">${esc(words)}</span>`;
    const more = [c.lost && c.status !== 'passed' ? `lost ${c.lost === 1 ? 'a component' : c.lost + ' components'}` : '', c.findings ? plural(c.findings, 'Layout Finding', 'Layout Findings') : '',
      c.parting ? `other steps from step ${c.parting.position}` : ''].filter(Boolean);
    return shown + (more.length ? ` <span class="cell-more small">· ${esc(more.join(' · '))}</span>` : '');
  }

  /** What a comparison found, in one sentence: how many ran on every run, how many end the same, and those that ran on one only. */
  function comparisonSentence(c) {
    const n = c.cols.length, two = n === 2;
    const onAll = c.rows.filter((r) => r.ran === n), differ = onAll.filter((r) => r.diff).length;
    const where = c.kind === 'viewports' ? (two ? 'at both sizes' : `at all ${n} sizes`) : two ? 'on both' : `on all ${n} runs`;
    let s = `${plural(onAll.length, 'test', 'tests')} ran ${where}.`;
    if (onAll.length) s += differ === onAll.length ? ` ${differ === 1 ? 'It ends differently' : `All ${differ} end differently`}.` : differ ? ` ${onAll.length - differ} ${onAll.length - differ === 1 ? 'ends' : 'end'} the same; ${differ} ${differ === 1 ? 'ends' : 'end'} differently.` : ` ${onAll.length === 1 ? 'It ends' : 'All end'} the same.`;
    const only = c.cols.map((col, k) => ({ col, k: c.rows.filter((r) => r.ran === 1 && r.cells[k].status !== 'missing').length })).filter((x) => x.k);
    if (only.length) {
      const prep = c.kind === 'viewports' ? 'at' : 'on';
      const ran = only.map((x, i) => i ? `${x.k} ${prep} ${x.col.name} only` : `${plural(x.k, 'test', 'tests')} ran ${prep} ${x.col.name} only`);
      s += ` ${andList(ran)}, so ${only.reduce((a, x) => a + x.k, 0) === 1 ? 'it can’t' : 'they can’t'} be compared.`;
    }
    return s;
  }

  function compareView() {
    const all = S.all, many = COMPARISONS.length > 1;
    const diffs = COMPARISONS.reduce((k, c) => k + c.rows.filter((r) => r.diff).length, 0);
    const total = COMPARISONS.reduce((k, c) => k + c.rows.length, 0);
    const kinds = new Set(COMPARISONS.map((c) => c.kind));
    const what = many ? 'on each run' : kinds.has('parity') ? `on the old Vaadin 8 app and on the migrated one, a ${term('Parity Check')}` : kinds.has('tools') ? `on each of ${COMPARISONS[0].cols.length === 2 ? 'two' : COMPARISONS[0].cols.length} ${term('Testing Tool', 'Testing Tools')}` : `at each ${term('Viewport')}`;
    const title = many ? 'Compare' : kinds.has('parity') ? 'Compare the old app and the migrated one' : kinds.has('tools') ? `Compare ${COMPARISONS[0].cols.length === 2 ? 'two' : COMPARISONS[0].cols.length} Testing Tools` : `Compare ${COMPARISONS[0].cols.length} Viewports on ${toolName(COMPARISONS[0].tool)}`;
    const section = (c, k) => {
      const shown = c.rows.filter((r) => all || r.diff);
      const verdicts = c.kind === 'viewports' ? [] : (SUM.comparedWith || []);
      const head = c.cols.map((col) => `<th scope="col">${esc(col.name)}${col.reference || col.what ? `<small>${col.reference ? term('Reference', 'reference') + (col.what ? ' · ' : '') : ''}${esc(col.what)}</small>` : ''}</th>`).join('');
      const body = shown.map((r) => `<tr class="${r.diff ? 'diff' : 'same'}"><th scope="row"><div class="tn">${esc(r.name)}</div><div class="tc">${esc(r.where)}</div>${r.diff && r.todo ? `<div class="small td">${esc(r.todo.p.title)}</div>` : ''}</th>
        ${r.cells.map((x, i) => `<td class="c">${cellHtml(x, c.cols[i])}</td>`).join('')}
        <td class="see">${r.diff && r.todo ? `<a href="#todo=${r.todo.i + 1}&stage=1&tab=${seeBothTab(r.todo.p)}" data-see="${r.todo.i}" data-test="${esc(r.test || '')}">${r.todo.p.compared || r.todo.p.viewport ? 'See both →' : 'Open its To-do →'}</a>` : ''}</td></tr>`).join('');
      return `<section class="cmp" aria-labelledby="cmp-${k}">${many ? `<h3 id="cmp-${k}">${c.kind === 'parity' ? term('Parity Check') : esc(c.title)}</h3>` : `<h3 class="sr-only" id="cmp-${k}">${esc(c.title)}</h3>`}
        ${verdicts.filter((v) => v.parityCheck).map((v) => `<p class="cmp-verdict"><b>${esc(v.parityCheck.verdict)}</b></p>`).join('')}
        <p class="cmp-sentence">${esc(comparisonSentence(c))}</p>
        ${verdicts.filter((v) => v.sameCode === false).map((v) => `<p class="cmp-warn" role="note"><b>Not the same code.</b> ${esc(v.commitLine || '')} A difference may come from the code, not from the ${c.kind === 'parity' ? 'migration' : 'Testing Tool'}.</p>`).join('')}
        ${shown.length ? `<div class="mx-wrap"><table class="mx" aria-label="${esc(c.title)}: tests × runs"><thead><tr><th scope="col">Test</th>${head}<th scope="col"><span class="sr-only">Both runs</span></th></tr></thead><tbody>${body}</tbody></table></div>`
          : `<p class="muted" >No test differs${c.rows.length ? `: <a href="#view=compare&all=1" data-all="1">show all ${plural(c.rows.length, 'test', 'tests')}</a>` : ''}.</p>`}
        ${(c.fixed || []).length ? `<p class="small muted">Not compared, as they declare their Viewport (<code>@Viewport</code>) and run at that size every time: ${c.fixed.map((x) => esc(x.displayName)).join(', ')}.</p>` : ''}</section>`;
    };
    main.innerHTML = `<div class="g-compare"><h2 class="view-title">${esc(title)}</h2>
      ${intro(`Every ${term('Test', 'test')} ${what}, one row each, the reference first. <b>Next:</b> pick a cell to open that test on that run, or <b>See both</b> on a highlighted row to see the runs side by side${kinds.has('viewports') ? `; a ${term('Layout Finding')} is counted beside its cell` : ''}.`)}
      <div class="cmp-filter" role="group" aria-label="Show"><button type="button" class="g-btn${all ? '' : ' on'}" id="only-differences" aria-pressed="${!all}">Only differences <b>${diffs}</b></button><button type="button" class="g-btn${all ? ' on' : ''}" id="all-tests" aria-pressed="${all}">All ${total}</button></div>
      ${COMPARISONS.map(section).join('')}</div>`;
    const filter = (on) => () => {
      if (S.all === on) return;
      S.all = on;
      writeHash(true);
      compareView();
    };
    main.querySelector('#only-differences').onclick = filter(false);
    main.querySelector('#all-tests').onclick = filter(true);
    main.querySelectorAll('[data-all]').forEach((a) => (a.onclick = (e) => { e.preventDefault(); filter(true)(); }));
    main.querySelectorAll('[data-cell]').forEach((a) => (a.onclick = (e) => {
      e.preventDefault();
      open(byDir.get(a.dataset.cell));
    }));
    main.querySelectorAll('[data-see]').forEach((a) => (a.onclick = (e) => {
      e.preventDefault();
      const i = Number(a.dataset.see);
      go({ todo: i, stage: 1, tab: seeBothTab(TODOS[i]), test: a.dataset.test || null });
    }));
  }
  /** The tab of See it that shows a difference's runs: Both runs, or a Viewport's Both sizes; none for another To-do. */
  const seeBothTab = (p) => p.compared ? 'both' : p.viewport ? 'sizes' : '';

  function open(sc, step, from) {
    S.scenario = sc;
    S.step = step || null;
    S.from = from || null;
    writeHash(true);
    scenarioView();
  }

  // ---------------------------------------------------------------------------------------------- a scenario

  function scenarioView() {
    const sc = S.scenario;
    const all = stepRows(sc);
    let st = (S.step && all.find((r) => r.e.index === S.step)) || failedRow(sc) || all[0] || null;
    S.step = st ? st.e.index : null;
    document.title = `${sc.displayName} · Unified UI Tests`;
    const list = visible(), i = list.findIndex((x) => x.evidenceDir === sc.evidenceDir), prev = list[i - 1], next = list[i + 1];
    // the test's page is two columns of the page: the test and its steps, then the step's evidence
    main.innerHTML = '<div class="t-page"><aside class="side" id="side" aria-label="The test"></aside><section class="t-step" id="step" aria-label="The step’s evidence"></section></div>';
    drawer = main.querySelector('#side');
    drawShell();
    const kept = REPLAY ? `Everything the ${term('Replay')} kept for this ${term('Test', 'test')}` : RECHECK ? `Everything the ${term('Recheck', 'recheck')} kept for this ${term('Test', 'test')}`
      : `Everything the run kept for this ${term('Test', 'test')}`;
    let d = `${intro(`${kept}. <b>Next:</b> pick a ${term('Step', 'step')} to see its evidence, or ${term('Replay')} the test up to it${todosOf(sc).length ? '; to fix it, continue its To-do' : ''}.`)}<div class="nav-row">
        <span class="spacer"></span>
        ${i >= 0 ? `<span class="small muted">${i + 1} of ${list.length}</span>` : ''}
        <vaadin-button theme="tertiary small icon" id="prev-sc" ${prev ? '' : 'disabled'} aria-label="Previous test" title="Previous test"><vaadin-icon icon="vaadin:angle-up"></vaadin-icon></vaadin-button>
        <vaadin-button theme="tertiary small icon" id="next-sc" ${next ? '' : 'disabled'} aria-label="Next test" title="Next test"><vaadin-icon icon="vaadin:angle-down"></vaadin-icon></vaadin-button>
      </div>
      <h2 class="side-title">${statusMark(sc.status)}<span>${esc(sc.displayName)}</span></h2>
      <div class="small muted">${COMPARED ? `On ${esc(toolName(sc.tool))} · ` : ''}${esc(shortClass(sc))}#${esc(sc.testMethod)}${sc.invocation ? ` [${esc(sc.invocation)}]` : ''} · ${esc(duration(sc.durationMs))}${sc.us.viewport ? ` · <span title="The Viewport this test ran at">${esc(viewportText(sc.us.viewport))}</span>` : ''}${sc.browser || sc.us.browser ? ' · ' + esc(sc.browser || sc.us.browser) : ''}</div>`;
    // a run's own report: the To-dos the test is in, each continued in its coach on this test (#1083)
    if (HAS_TODOS) d += inTodos(sc);
    if (sc.status === 'failed') d += failurePart(sc);
    if (sc.change || sc.unchecked || (sc.us.video && sc.us.video.missing)) d += `<h3>Worth knowing</h3>${worthKnowing(sc)}`;
    d += sideFiles(sc) + sizesOf(sc);
    const bad = failedRow(sc);
    d += `<h3>Steps</h3>${all.length ? '<div class="small muted">Pick a step to see its evidence. ↑ ↓ move between steps.</div>' : ''}
      ${stepsPart(sc, { pick: true, sel: st && st.e.index, mark: bad && { index: bad.e.index, cls: 'fails', why: failureLine(sc) } })}`;
    d += takenOver(sc) + conversation(sc) + runAgain(sc);
    drawer.innerHTML = d;
    const again = drawer.querySelector('#run-again');
    if (again) {
      const select = again.querySelector('select'), hint = again.querySelector('.hint'), shown = again.querySelector('.again-line');
      select.onchange = () => { hint.textContent = sc.runAgain[select.selectedIndex].hint || ''; shown.hidden = true; };
      again.querySelector('vaadin-button').onclick = () => copyInto(shown, sc.runAgain[select.selectedIndex].line, 'Run it in the project:');
    }
    // Continue this to-do: its coach, on this test, where it was left if the page came from it
    drawer.querySelectorAll('[data-continue]').forEach((a) => (a.onclick = (e) => {
      e.preventDefault();
      const i = Number(a.dataset.continue);
      go(S.from && S.from.todo === i ? S.from : { todo: i, test: sc.evidenceDir });
    }));
    drawer.querySelectorAll('a[data-scenario]').forEach((a) => (a.onclick = (e) => { e.preventDefault(); open(byDir.get(a.dataset.scenario), null, S.from); }));
    drawer.querySelectorAll('[data-pick]').forEach((b) => (b.onclick = (e) => { e.preventDefault(); selectStep(b.dataset.pick); }));
    drawer.querySelector('#prev-sc').onclick = () => prev && open(prev);
    drawer.querySelector('#next-sc').onclick = () => next && open(next);
    drawer.querySelectorAll('.sstep').forEach((el) => (el.onclick = () => selectStep(el.dataset.i)));
    const diff = drawer.querySelector('#steps-diff');
    if (diff) diff.addEventListener('opened-changed', (e) => (S.open.diff = e.detail.value));
    loadTexts(sc, () => S.scenario === sc && stepView());
    stepView();
    const sel = drawer.querySelector('.sstep.sel');
    if (sel) sel.scrollIntoView({ block: 'nearest' });
  }

  /** Esc on Test details: the breadcrumb's Back, to where the page was opened from. */
  function back() {
    if (CRUMBS.back && CRUMBS.back.go) CRUMBS.back.go();
  }

  function selectStep(index, fromVideo) {
    S.step = index;
    if (!fromVideo && PLAYER && PLAYER.sc === S.scenario) PLAYER.seek(index);
    writeHash(false);
    drawer.querySelectorAll('.sstep').forEach((el) => {
      const sel = el.dataset.i === index;
      el.classList.toggle('sel', sel);
      el.setAttribute('aria-selected', sel);
      el.tabIndex = sel ? 0 : -1;
      if (sel) el.scrollIntoView({ block: 'nearest' });
    });
    stepView();
  }

  const viewportText = (v) => `${v.name ? v.name + ' ' : ''}${v.width} × ${v.height}${v.fixed ? ' (fixed)' : ''}`;

  // ---------------------------------------------------------------------------------------------- the shared parts

  /*
   * The parts a To-do's coach and Test details both show (#1083, ADR 0041), each one component with one name on both
   * pages: the failure, the steps list, the page at step N (its screenshot, or on Browserless its component tree), what
   * the test could find at step N (the Findable View), what step N changed, and the video. The coach shows them as See
   * it's tabs, Test details as its step's sections, in the same order.
   */

  /** The failure in one line, as the steps list says it under its step. */
  function failureLine(sc) {
    const f = sc.us.failure || sc.failure;
    if (!f) return '';
    return f.expected ? `Expected ${f.expected}, found ${f.found || 'none'}.${(f.nearMisses || []).length ? ' Nearby: ' + f.nearMisses.join(', ') + '.' : ''}` : errorLine(f);
  }

  /** The failure: at which step, then as its failure message has it: Expected, Found, Changed by, Nearby, Did you mean, Code. */
  function failurePart(sc) {
    const f = sc.us.failure || sc.failure;
    if (!f) return '<p class="muted">The run recorded no failure.</p>';
    const row = (k, v) => (v ? `<tr><th scope="row">${k}</th><td>${v}</td></tr>` : '');
    const at = failedRow(sc), all = stepRows(sc);
    // as the failure message says it, from summary.json: the action, then at most five of its View Changes
    const lines = sc.changedByLines || [];
    const changedBy = lines.length ? esc(lines[0]) + (lines.length > 1
      ? '<ul class="changes">' + lines.slice(1).map((l) => `<li class="${l.startsWith('… ') ? 'more' : ''}"><code>${esc(l)}</code></li>`).join('') + '</ul>' : '') : '';
    return `<section class="failure g-step-card fails" aria-label="The failure">
      <div class="k">${at ? `Failed at step ${esc(at.e.number ?? at.e.index)} of ${all.length}` : 'Failed outside its User Steps'}</div>${at ? `<div class="s">${esc(at.text)}</div>` : ''}
      <table class="kv">
      ${f.expected ? row('Expected', esc(f.expected)) + row('Found', esc(f.found)) : row('Error', `<code>${esc(errorLine(f))}</code>`)}
      ${row('Changed by', changedBy)}
      ${row('Nearby', esc((f.nearMisses || []).join(', ')))}
      ${row('Did you mean', f.suggestion ? `<code>${esc(f.suggestion)}</code>` : '')}
      ${row('Code', (f.codePath || []).length ? `<code>${esc(f.codePath.slice().reverse().map(site).join(' ← '))}</code>` : '')}
    </table>${f.message ? `<details class="message"><summary>The whole message</summary><pre>${esc(f.message)}</pre></details>` : ''}</section>`;
  }

  /**
   * The steps list: every User Step under its User Tasks, each with its number, its words and how it ended, the step
   * a To-do or the failure is about marked with why under it. Test details picks a step in it, as a list box. A
   * Replay's and a recheck's page say how each step ran (o.st, null for the usual), and add the steps it didn't run
   * (o.more). Two runs side by side mark the entry where they part (o.part), and say no more under the failed step
   * (o.quiet).
   */
  function stepsPart(sc, o) {
    const all = stepRows(sc);
    if (!all.length && !(o.more || []).length) return '<p class="muted">The test recorded no User Step.</p>';
    const mark = o.mark, last = all[all.length - 1];
    let h = `<ol class="steps${o.pick ? ' pick' : ''}" ${o.pick ? 'id="steps" role="listbox"' : ''} aria-label="User Steps">`;
    for (const r of rows(sc)) {
      const pad = r.depth ? ` style="margin-inline-start:${r.depth * 0.9}rem"` : '';
      // where two runs part (#1094): marked, with the words that say so
      const parts = o.part && r.e === o.part;
      const pn = parts ? '<div class="pn">⑂ the runs part here</div>' : '';
      if (r.row === 'task') {
        h += `<li class="stask ${r.e.status === 'failed' ? 'ko' : ''}${parts ? ' part' : ''}" role="presentation"${pad}><vaadin-icon icon="vaadin:folder-open-o" aria-hidden="true"></vaadin-icon>${esc(r.e.name)}${pn}</li>`;
      } else if (r.row === 'gap') {
        h += `<li class="sgap small muted${parts ? ' part' : ''}" role="presentation"${pad}>${r.e.window ? `<span class="window">${esc(r.e.window)}</span>` : ''}${esc(r.e.text)}${pn}</li>`;
      } else {
        const e = r.e, failed = e.status === 'failed', sel = o.sel != null && e.index === o.sel, m = mark && e.index === mark.index;
        const cls = [m ? mark.cls : failed ? 'fails' : '', sel ? 'sel' : '', r.backend ? 'backend' : '', parts ? 'part' : ''].filter(Boolean).join(' ');
        const ended = (o.st && o.st(r)) || (failed ? '<span class="st ko">✘ failed</span>' : `<span class="st">${assertionBadge(e) || `<span class="muted">${esc(duration(e.durationMs))}</span>`}</span>`);
        h += `<li class="sstep ${cls}" data-i="${esc(e.index)}"${o.pick ? ` role="option" aria-selected="${sel}" tabindex="${sel ? 0 : -1}"` : ''}${pad}>
          <span class="num ${failed ? 'ko' : ''}" title="User Step ${esc(e.index)}">${esc(e.number ?? e.index)}</span>
          <span class="txt">${e.window ? `<span class="window">${esc(e.window)}</span>` : ''}${esc(r.text)}</span> ${ended}
          ${pn} ${m && mark.why ? `<div class="why">${esc(mark.why)}</div>` : ''} ${m && failed && r === last && !o.pick && !o.quiet && !(o.more || []).length ? '<div class="why-more small muted">The test stopped here: no step after it ran.</div>' : ''}</li>`;
      }
    }
    for (const x of o.more || []) {
      h += `<li class="sstep ${x.cls}"><span class="num">${esc(x.num)}</span><span class="txt">${esc(x.text)}</span> ${x.st}${x.parts ? '<div class="pn">⑂ the runs part here</div>' : ''}</li>`;
    }
    return h + '</ol>';
  }

  /** The failure's files, relative to the test's evidence directory: as its user-steps.json names them, and as summary.json lists them. */
  function failureFiles(sc) {
    const own = (sc.us.failure || {}).evidence || [];
    const listed = (sc.evidence || []).filter((x) => x.startsWith(sc.evidenceDir)).map((x) => x.slice(sc.evidenceDir.length));
    return [...new Set(own.concat(listed))];
  }

  /**
   * The parts of the test at step r, the same in the coach and on Test details, in this order: the page at step N,
   * what the test could find at step N, what step N changed, the video. Each has an id, a title, a hint and a body;
   * words are the names the Findable View marks.
   */
  function stepParts(sc, r, words) {
    const e = r ? r.e : {}, n = r ? r.e.number ?? r.e.index : null;
    // the failing step's evidence is the failure's, else the step's own
    const failed = r ? e.status === 'failed' && failedRow(sc) === r : sc.status === 'failed';
    const files = failed ? failureFiles(sc) : [];
    const at = r ? `at step ${n}` : 'when it failed';
    const png = failed ? files.find((x) => x.endsWith('.png')) : e.snapshot && e.snapshot.endsWith('.png') ? e.snapshot : null;
    const tree = failed ? files.find((x) => x.endsWith('.tree.txt')) : e.snapshot && e.snapshot.endsWith('.tree.txt') ? e.snapshot : null;
    const viewFile = failed ? files.find((x) => x.endsWith('.view.txt')) : e.view;
    const box = failed ? (sc.us.failure || {}).highlight : e.highlight;
    const recorded = videoOf(sc);
    const out = [];
    if (png) {
      out.push({ id: 'page', title: `The page ${at}: screenshot`, hint: (failed ? 'when it failed; ' : '') + (box && box.width != null ? 'the Step Target outlined' : box && box.missing ? `the Step Target: ${box.missing}` : 'no Step Target'),
        body: () => shot(sc.evidenceDir + png, box, `The page ${at} of ${sc.displayName}`) });
    } else if (tree) {
      out.push({ id: 'page', title: `The page ${at}: component tree`, hint: 'the Step Target marked', body: () => treeView(sc, tree) });
    } else if (!(recorded && r && e.video && !e.window)) { // a video shows the page
      out.push({ id: 'page', title: `The page ${at}: screenshot`, hint: 'not kept',
        body: () => `<p class="muted">The run kept no picture of the page here. Run it again with <code>-Dvaadin.testing.user-steps.snapshots=true</code>, record a video, or Replay it: a Replay keeps one after every step.</p>` });
    }
    if (viewFile) {
      out.push({ id: 'view', title: `What the test could find ${at}`, hint: 'the Findable View' + (words.length ? ', the names the failure is about marked' : ': each component and its lookup'),
        body: () => findablePart(sc, viewFile, words) });
    }
    if (r) {
      const lines = viewChangeLines(e), mark = assertionMark(e);
      const k = e.viewChanges ? e.viewChanges.length + (e.viewChangesLeftOut || 0) : 0;
      out.push({ id: 'changes', title: `What step ${n} changed`,
        hint: lines ? (k ? plural(k, 'change', 'changes') : 'nothing') + (mark ? ' · ' + mark : '') : e.statedChange ? 'only what it typed' : r.backend ? 'a Backend Step: no View Diff' : /^see( no)? /.test(r.text) ? 'a check: it changes nothing' : 'no View Diff for this step',
        body: () => changes(e, r) });
    }
    out.push({ id: 'video', title: 'Video', hint: !recorded ? 'not recorded' : e.window ? `step ${n} ran in ${e.window}, which the video doesn’t record` : r && e.video && e.video.startMs != null ? `the Video Walkthrough, at step ${n}` : 'the Video Walkthrough',
      body: () => recorded ? '<div class="player-slot"></div>' : recordVideo(sc) });
    return out;
  }

  /** What the test could find: the Findable View, the lines with the names the failure is about marked. */
  function findablePart(sc, file, words) {
    const t = text(sc, file);
    if (t == null) return textBlock(sc, file, 'findable');
    const lines = t.replace(/\n+$/, '').split('\n').map((l) => words.some((w) => l.includes(w)) ? `<span class="hit">${esc(l)}</span>` : esc(l));
    return `<pre class="text findable">${lines.join('\n')}</pre><p class="small"><a href="${href(sc.evidenceDir + file)}">${esc(file)}</a></p>`;
  }

  /** Replay before step N: served, it starts a Replay held there, live under it; from disk, it copies its line. */
  function replayPart(sc, r) {
    const line = replayLine(sc, r);
    if (!line) return '';
    const n = r.e.number ?? r.e.index;
    return `<div class="small muted g-replay"><p>Still not sure? Replay it, held before step ${esc(n)}: the test runs again up to it and waits, so you can try things on the real page.</p>
      ${act({ action: 'replay', scenarios: [sc.evidenceDir], step: r.e.index, label: `Replay before step ${n}`, line })}</div>${livePanel(sc, r)}`;
  }

  /** The To-dos a test is in, each with Continue this to-do: its coach, on this test. */
  function inTodos(sc) {
    const own = todosOf(sc);
    if (!own.length) return '<p class="small muted g-in-todos">This test is in no To-do.</p>';
    return `<section class="g-in-todos" aria-label="Its To-dos"><p class="small">This test is in ${own.length > 1 ? `${own.length} To-dos` : 'a To-do'}:</p>
      <ul>${own.map((p) => {
        const i = TODOS.indexOf(p);
        return `<li>${todoTag(p)}<a class="g-btn pri" href="${esc(todoHash({ todo: i, test: sc.evidenceDir }))}" data-continue="${i}" aria-label="Continue this to-do: ${i + 1}. ${esc(todoName(p))}">Continue this to-do →</a></li>`;
      }).join('')}</ul></section>`;
  }

  /**
   * What no To-do says of a test: why it is in Changed in this PR with its steps' diff, and the steps nothing checks.
   * The Unnamed Controls and how it went on another Testing Tool are its To-dos'.
   */
  function worthKnowing(sc) {
    const look = sc.unchecked ? [uncheckedBadge(sc)] : [];
    let h = `<div class="badges">${sc.change ? `<span class="badge ${sc.change === 'new' ? 'success' : ''}">${esc(sc.change)} in this PR</span> ` : ''}${badges(look)}</div>`;
    if (sc.unchecked && sc.unchecked !== 'all' && (sc.uncheckedSteps || []).length) {
      const steps = sc.uncheckedSteps;
      h += `<p class="small">No check after: ${steps.slice(0, 3).map((s) => `“${esc(s)}”`).join(', ')}${steps.length > 3 ? ` and ${steps.length - 3} more` : ''}</p>`;
    }
    if (sc.calledFromChangedFiles) {
      h += `<p class="small">Called from changed files: ${sc.calledFromChangedFiles.map((w) => `<code>${esc(w.file)}</code>${w.methods && w.methods.length ? ' (' + esc(w.methods.join(', ')) + ')' : ''}`).join(', ')}</p>`;
    }
    if (sc.stepsDiff && sc.stepsDiff.lines && (sc.stepsDiff.added || sc.stepsDiff.removed)) {
      h += `<vaadin-details id="steps-diff" theme="small" ${S.open.diff ? 'opened' : ''}><vaadin-details-summary slot="summary">User Steps against the base run: <span class="ok">+${sc.stepsDiff.added}</span> <span class="ko">−${sc.stepsDiff.removed}</span></vaadin-details-summary>
        <pre class="diff">${sc.stepsDiff.lines.map((l) => `<span class="${l.kind}">${l.kind === 'added' ? '+ ' : l.kind === 'removed' ? '- ' : '  '}${esc(l.text)}</span>`).join('')}</pre></vaadin-details>`;
    } else if (sc.change === 'changed' && sc.stepsDiff) {
      h += '<p class="small muted">Same User Steps as the base run.</p>';
    }
    if (sc.us.video && sc.us.video.missing) h += `<p class="small muted">${esc(sc.us.video.missing)}</p>`;
    return h;
  }

  /** A run of a Viewport Comparison, on Test details: At each Viewport, this size against the widest, or every size at the widest (#1097). */
  function sizesOf(sc) {
    const row = vcRow(sc);
    if (!row) return '';
    const size = Object.keys(row.x.evidenceDirs).find((k) => row.x.evidenceDirs[k] === sc.evidenceDir);
    const sizes = size === row.vc.reference ? row.vc.sizes.filter((k) => row.x.evidenceDirs[k]) : [row.vc.reference, size];
    return atEachViewport(row, sc, sizes, { pick: true });
  }

  /** The scenario's files, for whoever wants them as they are. */
  function sideFiles(sc) {
    const dir = sc.evidenceDir;
    const links = [`<a href="${href(dir + 'user-steps.txt')}">user-steps.txt</a>`, `<a href="${href(dir + 'user-steps.json')}">user-steps.json</a>`];
    if (sc.trace) links.push(`<a href="${href(sc.trace)}" title="Playwright trace: open it at trace.playwright.dev, or with Playwright's show-trace">trace.zip</a>`);
    if (sc.us.video && sc.us.video.file) {
      links.push(`<a href="${href(dir + sc.us.video.file)}">${esc(sc.us.video.file)}</a>`);
    }
    if (sc.network) links.push(`<a href="${href(sc.network)}">network.txt</a>`);
    return `<p class="small files">${links.join(' · ')}</p>` + replayEvidence(sc);
  }

  /** What a Replay recorded of the scenario (ADR 0026), or why it left a kind out. */
  function replayEvidence(sc) {
    const r = sc.us.replayEvidence;
    if (!r) return '';
    const leftOut = {};
    for (const l of r.leftOut || []) leftOut[l.evidence] = l.why;
    const item = (what, key, where) => leftOut[key] ? `<li class="muted">${what}: <strong>left out</strong>, ${esc(leftOut[key])}</li>` : `<li>${what}: ${where}</li>`;
    const packages = r.debugPackages || [];
    return `<vaadin-details theme="small" class="replay-evidence"><vaadin-details-summary slot="summary">Evidence of this Replay</vaadin-details-summary><ul class="small">
      <li>A snapshot after every User Step, with its Step Target: the page section of each step</li>
      <li>The Findable View after every User Step</li>
      ${item("Playwright's trace", 'trace', sc.trace ? `<a href="${href(sc.trace)}">trace.zip</a>` : 'not kept')}
      ${item('Network requests', 'network', sc.network ? `<a href="${href(sc.network)}">network.txt</a>` : 'not kept')}
      <li>The application's log lines, down to DEBUG for ${packages.length ? packages.map((p) => `<code>${esc(p)}</code>`).join(', ') : 'none of its packages (none known)'}: under each step</li>
      ${item('Every browser console message', 'console', 'under each step')}
      ${Array.isArray(r.conversation) && r.conversation.length ? '<li>The conversation of the person and the AI Agent: below the steps, and in <code>conversation.json</code> next to the Replay\'s <code>console.json</code></li>' : ''}
    </ul></vaadin-details>`;
  }

  /** A Replay a person took over (#937), after its steps: each moment of their exploration. */
  function takenOver(sc) {
    const r = sc.us.replayEvidence, t = r && r.takenOver;
    if (!t) return '';
    const moments = t.moments || [];
    return `<h3 id="taken-over">Taken over before step ${esc(t.before)}</h3>
      <p class="small muted">A person explored the application by hand from here; the test ran no more steps. Each moment is the page once it settled after their hand actions.</p>
      ${moments.length ? '' : '<p class="small muted">Nothing was recorded: no hand action, and nothing logged.</p>'}
      <ol class="moments small">${moments.map((m) => `<li><span class="at">${esc(m.at ? new Date(m.at).toLocaleTimeString() : '')}</span> · ${m.handActions ? plural(m.handActions, 'hand action', 'hand actions') : 'no hand action'}
        ${m.screenshot ? ` · <a href="${href(sc.evidenceDir + m.screenshot)}">screenshot</a>` : ''}
        ${Array.isArray(m.changes) ? (m.changes.length ? `<ul class="changes">${m.changes.map((c) => `<li><code>${esc(c)}</code></li>`).join('')}</ul>` : '<div class="muted">changed nothing</div>') : ''}
        ${logLines(m.logs)}</li>`).join('')}</ol>`;
  }

  /** The conversation of a Replay a person and an AI Agent paired on (#905): who drove last, then each entry in order. */
  function conversation(sc) {
    const r = sc.us.replayEvidence, said = r && Array.isArray(r.conversation) ? r.conversation : [];
    if (!said.length) return '';
    const what = (c) => c.kind === 'note' ? esc(c.text || '')
      : c.kind === 'driver' ? (c.text === 'agent' ? 'let the AI Agent drive' : 'took the drive back')
      : c.kind === 'hands' ? `used the page by hand before step ${esc(c.text || '')}`
      : `ran <code>${esc(c.text || '')}</code>${c.via === 'report' ? ' <span class="muted">from the report</span>' : ''}`;
    return `<h3 id="conversation">Conversation</h3>
      ${r.driver ? `<p class="small muted">${r.driver === 'agent' ? 'The AI Agent' : 'The person'} drove last.</p>` : ''}
      <ol class="said small">${said.map((c) => `<li class="${esc(c.kind || '')}"><span class="at">${esc(c.at ? new Date(c.at).toLocaleTimeString() : '')}</span> <strong>${c.from === 'agent' ? 'AI Agent' : 'Person'}</strong> ${what(c)}</li>`).join('')}</ol>`;
  }

  /** The evidence the scenario can be run again with (#1028), from summary.json: pick one, copy its build command. */
  function runAgain(sc) {
    const options = sc.runAgain || [];
    if (!options.length) return '';
    return `<div id="run-again" class="small"><label>Run again with <select aria-label="The evidence to run this test again with">${options.map((o) => `<option>${esc(o.label)}</option>`).join('')}</select></label>
      <vaadin-button theme="tertiary small icon" aria-label="Copy the build command that runs this test again with this evidence" title="Copy the build command that runs this test again with this evidence"><vaadin-icon icon="vaadin:copy-o"></vaadin-icon></vaadin-button>
      <div class="hint muted">${esc(options[0].hint || '')}</div><div class="again-line" hidden></div></div>`;
  }

  // ---------------------------------------------------------------------------------------------- one step

  /** The text evidence of a scenario, by its path in the scenario's directory; set by its report-texts.js. */
  const TEXTS = {};
  const WAITING = {};
  // a report-texts.js names no scenario: it is the one whose script loaded it, since a run's report and a comparison
  // of runs reach the same directory by different paths
  R.texts = (script, texts) => {
    const dir = typeof script === 'string' ? script : script && script.dataset.dir;
    if (dir == null) return;
    TEXTS[dir] = texts || {};
    (WAITING[dir] || []).forEach((f) => f());
    delete WAITING[dir];
  };
  function loadTexts(sc, then) {
    const dir = sc.evidenceDir;
    if (TEXTS[dir]) return;
    if (WAITING[dir]) { WAITING[dir].push(then); return; }
    WAITING[dir] = [then];
    const script = document.createElement('script');
    script.dataset.dir = dir;
    script.src = href(dir + 'report-texts.js');
    script.onerror = () => R.texts(dir, {});
    document.head.append(script);
  }
  const text = (sc, name) => (TEXTS[sc.evidenceDir] || {})[name];
  const textsLoaded = (sc) => !!TEXTS[sc.evidenceDir];

  /**
   * The evidence of one step, one section per kind, each with a line that says what it holds: the parts the coach
   * shows too, in its order, then what only Test details has: the step's Findings, logs, other Testing Tools, network.
   */
  function evidence(sc, r) {
    const e = r.e, out = stepParts(sc, r, markWords(sc, null, r));
    const layout = e.layout && e.layout.findings || [];
    if (layout.length || (e.unnamed || []).length) {
      out.push({ id: 'findings', title: 'Findings', hint: [layout.length ? plural(layout.length, 'Layout Finding', 'Layout Findings') : '', (e.unnamed || []).length ? plural(e.unnamed.length, 'Unnamed Control', 'Unnamed Controls') : ''].filter(Boolean).join(' · '),
        body: () => findings(sc, e) });
    }
    const logs = e.logs || [];
    if (logs.length) {
      const warnings = logs.filter((l) => l.level === 'ERROR' || l.level === 'WARN').length;
      out.push({ id: 'logs', title: 'Logs', hint: plural(logs.length, 'line', 'lines') + (warnings ? ` · ${plural(warnings, 'warning or error', 'warnings or errors')}` : ''), body: () => logLines(logs) });
    }
    for (const d of sc.differsOn || []) {
      out.push({ id: 'other-' + d.tool, title: `On ${toolName(d.tool)}`, hint: `${d.status}${d.partsAt ? `, parts at step ${d.partsAt.step}` : ''}`, body: () => otherTool(sc, d) });
    }
    if (sc.network) out.push({ id: 'network', title: 'Network requests', hint: 'the whole Replay', body: () => textBlock(sc, 'network.txt', 'network') });
    return out;
  }

  /** The player is in full screen: the step's evidence waits, since drawing it again would take the player out of it. */
  const playerFullscreen = () => !!(PLAYER && document.fullscreenElement && document.fullscreenElement.contains(PLAYER.el));
  document.addEventListener('fullscreenchange', () => {
    if (!document.fullscreenElement && S.staleView) {
      S.staleView = false;
      if (S.scenario) stepView();
    }
  });

  function stepView() {
    if (playerFullscreen()) {
      S.staleView = true;
      return;
    }
    const sc = S.scenario;
    const pane = stepPane();
    const all = stepRows(sc);
    const k = all.findIndex((r) => r.e.index === S.step);
    const r = all[k];
    if (!r) {
      pane.innerHTML = '<p class="muted">This test has no User Step.</p>';
      return;
    }
    const e = r.e, failed = e.status === 'failed';
    const ev = evidence(sc, r);
    pane.innerHTML = `<div class="stephead">
        <span class="num ${failed ? 'ko' : 'sel'}">${esc(e.number ?? e.index)}</span>
        <h2>${failed ? 'Failed at' : 'After'} step ${esc(e.number ?? e.index)} of ${all.length}: <code>${esc(r.text)}</code></h2>
        <vaadin-button theme="tertiary small" id="open-all">Open all</vaadin-button>
        <vaadin-button theme="tertiary small" id="close-all">Close all</vaadin-button>
      </div>
      <div class="small muted stepmeta">${[r.task ? `in “${esc(r.task)}”` : '', e.window ? esc(e.window) : '', duration(e.durationMs), esc(site(e.callSite))].filter(Boolean).join(' · ')}</div>
      ${failed && e.error ? `<p class="error">${esc(e.error)}</p>` : ''}
      ${replayPart(sc, r)}
      ${sectionsHtml(ev)}`;
    if (S.shown !== sc.evidenceDir + '#' + e.index) {
      pane.scrollTop = 0;
      S.shown = sc.evidenceDir + '#' + e.index;
    }
    wireSections(pane, ev, sc);
    pane.querySelector('#open-all').onclick = () => { ev.forEach((x) => (S.open[x.id] = true)); stepView(); };
    pane.querySelector('#close-all').onclick = () => { ev.forEach((x) => (S.open[x.id] = false)); stepView(); };
    // from disk, Replay before step N and Record a video copy their lines; served, main's listener runs them
    pane.onclick = (event) => {
      const b = event.target.closest('button[data-line]');
      if (b) showLine(b);
    };
    pane.querySelectorAll('[data-live]').forEach((el) => liveRefresh(el));
    const target = pane.querySelector('.tree .target');
    if (target) target.scrollIntoView({ block: 'center' });
  }

  /** Where the step's evidence goes: the main area, or in the shell the test page's right column. */
  const stepPane = () => main.querySelector('#step') || main;

  /** The parts of a page as sections, each with what it holds; open as they were left. */
  const sectionsHtml = (list) => `<div class="sections">${list.map((x) => `<vaadin-details theme="filled" data-id="${esc(x.id)}" ${S.open[x.id] ? 'opened' : ''}>
      <vaadin-details-summary slot="summary"><span class="sum"><b>${esc(x.title)}</b> <span class="muted small">${esc(x.hint)}</span></span></vaadin-details-summary>
      <div class="sec-body">${S.open[x.id] ? x.body() : ''}</div></vaadin-details>`).join('')}</div>`;
  /** A section opened draws its part, and is kept open from page to page. */
  function wireSections(pane, list, sc) {
    pane.querySelectorAll('vaadin-details[data-id]').forEach((el) => el.addEventListener('opened-changed', (event) => {
      const id = el.dataset.id, was = !!S.open[id];
      S.open[id] = event.detail.value;
      if (event.detail.value && !was) {
        el.querySelector('.sec-body').innerHTML = list.find((x) => x.id === id).body();
        started(el, sc);
      }
    }));
    pane.querySelectorAll('vaadin-details[data-id]').forEach((el) => started(el, sc));
  }

  /** A section opened: the Video section takes the test's player, which keeps playing from step to step. */
  function started(el, sc) {
    const slot = el.querySelector('.player-slot');
    if (slot) slot.append(player(sc).wrap);
  }

  // ---------------------------------------------------------------------------------------------- the video

  /**
   * The video player, the same in the coach and on Test details (#1073, #1083): the test's Video Walkthrough (ADR 0036),
   * played from disk, with the step's target outlined where it was just before the step acted, the step as a caption,
   * a timeline with a tick where each step starts, and the steps as chapters beside it, the failing one red. Picking a
   * chapter, or a step of Test details, pauses the video where that step starts; the video, played, picks the step it
   * reaches. It holds on each step a while. Its own full-screen button puts the whole player in full screen, outline,
   * caption and chapters with it: the video's native one would show the bare video, so it is hidden. One player a
   * test, drawn once: it keeps playing as the page around it is drawn again.
   */
  const HOLDS = [0, 800, 1500, 3000];
  let PLAYER = null;
  function player(test) {
    if (PLAYER && PLAYER.sc === test) return PLAYER;
    if (PLAYER) PLAYER.stop();
    // the run's own video, else one recorded in this session
    const sc = videoOf(test);
    const rowsOf = stepRows(sc).filter((x) => x.e.video && x.e.video.startMs != null);
    const steps = rowsOf.map((x) => x.e);
    const bad = (steps.find((e) => e.status === 'failed') || {}).index;
    const time = (ms) => `${Math.floor(ms / 60000)}:${String(Math.floor(ms / 1000) % 60).padStart(2, '0')}`;
    const wrap = document.createElement('div');
    wrap.className = 'g-player';
    wrap.innerHTML = `<div class="g-film"></div><div class="g-chapters-box"><div class="small muted" id="chapters-label">Jump to a step</div>
      <ol class="g-chapters" aria-labelledby="chapters-label">${rowsOf.map((x) => `<li><button type="button" data-ch="${esc(x.e.index)}" aria-pressed="false" class="${x.e.index === bad ? 'bad' : ''}">
      <span class="num ${x.e.index === bad ? 'ko' : ''}">${esc(x.e.number ?? x.e.index)}</span><span>${esc(x.text)}${x.e.index === bad ? '<br><span class="small">✘ failed here</span>' : ''}</span><span class="t">${time(x.e.video.startMs)}</span></button></li>`).join('')}</ol></div>`;
    const el = document.createElement('div');
    el.className = 'player';
    wrap.querySelector('.g-film').append(el);
    el.innerHTML = `<div class="stage"><video controls controlslist="nofullscreen" disablepictureinpicture muted playsinline preload="auto" src="${href(sc.evidenceDir + sc.us.video.file)}"></video><span class="target" hidden></span><span class="hold small" hidden>❚❚ holding on this step</span></div>
      <div class="g-timeline" aria-hidden="true"><b></b></div>
      <div class="caption"></div>
      <div class="pcontrols small">
        <vaadin-button theme="primary small" class="play">Play</vaadin-button>
        <span>Hold on each step ${HOLDS.map((ms) => `<button type="button" class="hold-ms" data-ms="${ms}">${ms ? (ms / 1000).toFixed(1) + ' s' : 'none'}</button>`).join('')}</span>
        <span>Speed ${[0.5, 1].map((r) => `<button type="button" class="rate" data-rate="${r}">${r}×</button>`).join('')}</span>
        <label><input type="checkbox" class="show-target" checked> Step Target (h)</label>
        <button type="button" class="fullscreen" aria-pressed="false" title="Full screen (f), with the Step Target and the caption">⛶ Full screen</button>
        <span class="muted">Space plays or pauses</span>
      </div>`;
    const video = el.querySelector('video'), box = el.querySelector('.target'), hold = el.querySelector('.hold');
    const caption = el.querySelector('.caption'), play = el.querySelector('.play');
    const p = { sc: test, el, wrap, video, holdMs: 1500, rate: 1, playing: false, holding: false, held: new Set(), current: null, highlight: true, timer: null, live: true, pin: null };
    const order = (index) => steps.findIndex((x) => x.index === index);
    const stepAt = (ms) => { let at = null; for (const e of steps) if (e.video.startMs <= ms) at = e; return at; };
    const startOf = (index) => { const e = steps.find((x) => x.index === index); return e ? e.video.startMs / 1000 + 0.001 : null; };
    const draw = () => {
      const e = steps.find((x) => x.index === p.current);
      const b = e && !e.window && e.video.box && e.video.box.width != null ? e.video.box : null;
      box.hidden = !(b && p.highlight);
      if (b) Object.assign(box.style, { left: b.x * 100 + '%', top: b.y * 100 + '%', width: b.width * 100 + '%', height: b.height * 100 + '%' });
      hold.hidden = !p.holding;
      const failure = sc.us.failure;
      caption.innerHTML = e ? `<span class="num ${e.status === 'failed' ? 'ko' : ''}">${esc(e.number ?? e.index)}</span> ${esc(e.text)}${e.window ? ` <span class="muted">· ran in ${esc(e.window)}, not recorded</span>` : ''}${e.status === 'failed' && failure ? `<div class="ko">✘ ${esc(errorLine(failure))}</div>` : ''}`
        : '<span class="muted">Before the first User Step</span>';
      play.textContent = p.playing ? 'Pause' : 'Play';
      el.querySelectorAll('.hold-ms').forEach((b2) => { const on = Number(b2.dataset.ms) === p.holdMs; b2.classList.toggle('on', on); b2.setAttribute('aria-pressed', on); });
      el.querySelectorAll('.rate').forEach((b2) => { const on = Number(b2.dataset.rate) === p.rate; b2.classList.toggle('on', on); b2.setAttribute('aria-pressed', on); });
    };
    /** The chapter of the step the video is on, marked. */
    const chapter = (index) => wrap.querySelectorAll('[data-ch]').forEach((b2) => {
      const on = b2.dataset.ch === index;
      b2.classList.toggle('on', on);
      b2.setAttribute('aria-pressed', on);
    });
    const tick = () => {
      if (!p.live) return;
      // a seek in flight says nothing yet; and a step picked stays picked until the video has gone past it, so a seek
      // landing a frame early, or two steps within one frame, can't move the pick to the step before
      let at = video.seeking ? steps.find((x) => x.index === p.current) || null : stepAt(video.currentTime * 1000);
      if (p.pin && !video.seeking) {
        if (order(at ? at.index : null) <= order(p.pin.index)) at = steps.find((x) => x.index === p.pin.index);
        else p.pin = null;
      }
      const index = at ? at.index : null;
      if (index !== p.current) {
        p.current = index;
        if (at && p.playing && p.holdMs > 0 && !p.held.has(index)) {
          p.held.add(index);
          p.holding = true;
          video.pause();
          clearTimeout(p.timer);
          p.timer = setTimeout(() => { p.holding = false; if (p.playing) video.play(); draw(); }, p.holdMs / p.rate);
        }
        draw();
        chapter(index);
        if (index && index !== S.step && S.scenario === test) selectStep(index, true);
      }
      requestAnimationFrame(tick);
    };
    p.toggle = () => {
      if (p.playing) {
        p.playing = false;
        p.holding = false;
        clearTimeout(p.timer);
        video.pause();
      } else {
        if (video.ended) { p.held.clear(); p.pin = null; video.currentTime = 0; }
        p.playing = true;
        video.play();
      }
      draw();
    };
    /** A step picked: the video pauses where it starts, and Play goes on from there. */
    p.seek = (index) => {
      const t = startOf(index);
      if (t == null) return;
      clearTimeout(p.timer);
      p.holding = false;
      p.playing = false;
      video.pause();
      const k = order(index);
      p.held = new Set(steps.slice(0, k + 1).map((x) => x.index)); // no hold on the step just picked
      p.current = index;
      p.pin = { index, t };
      if (video.readyState >= 1) video.currentTime = t;
      else video.addEventListener('loadedmetadata', () => { video.currentTime = t; }, { once: true });
      draw();
      chapter(index);
    };
    /** Full screen: the coach's whole player, its chapters with it, else this one; Esc leaves. */
    p.fullscreen = () => {
      if (document.fullscreenElement) document.exitFullscreen().catch(() => {});
      else {
        if (wrap.requestFullscreen) wrap.requestFullscreen().catch(() => {});
      }
    };
    const fs = el.querySelector('.fullscreen');
    const onFullscreen = () => {
      const on = !!document.fullscreenElement && document.fullscreenElement.contains(el);
      el.classList.toggle('fs', on);
      fs.setAttribute('aria-pressed', on);
      fs.textContent = on ? '⛶ Exit full screen' : '⛶ Full screen';
    };
    document.addEventListener('fullscreenchange', onFullscreen);
    fs.addEventListener('click', p.fullscreen);
    // a double-click goes to this full screen, not the video's own, which would leave the outline and caption behind
    video.addEventListener('dblclick', (ev) => { ev.preventDefault(); p.fullscreen(); });
    // the stage takes the video's own shape, so the outline, in % of it, sits on the component at any size
    const shape = () => { if (video.videoWidth && video.videoHeight) el.style.setProperty('--ar', video.videoWidth / video.videoHeight); };
    video.addEventListener('loadedmetadata', shape);
    shape();
    // a seek of the video's own (its timeline, a key) ends the pick: the position picks the step again
    video.addEventListener('seeked', () => { if (p.pin && Math.abs(video.currentTime - p.pin.t) > 0.1) p.pin = null; });
    p.toggleTarget = () => { p.highlight = !p.highlight; el.querySelector('.show-target').checked = p.highlight; draw(); };
    p.stop = () => {
      p.live = false;
      clearTimeout(p.timer);
      video.pause();
      document.removeEventListener('fullscreenchange', onFullscreen);
      if (document.fullscreenElement && document.fullscreenElement.contains(el)) document.exitFullscreen().catch(() => {});
    };
    play.addEventListener('click', p.toggle);
    el.querySelectorAll('.hold-ms').forEach((b2) => (b2.onclick = () => { p.holdMs = Number(b2.dataset.ms); draw(); }));
    el.querySelectorAll('.rate').forEach((b2) => (b2.onclick = () => { p.rate = Number(b2.dataset.rate); video.playbackRate = p.rate; draw(); }));
    el.querySelector('.show-target').onchange = (ev) => { p.highlight = ev.target.checked; draw(); };
    // the video's own controls play and pause it too
    video.addEventListener('play', () => { if (!p.holding) p.playing = true; draw(); });
    video.addEventListener('pause', () => { if (!p.holding) p.playing = false; draw(); });
    video.addEventListener('ended', () => { p.playing = false; draw(); });
    // the timeline: how far the video is, a tick where each step starts, the failing one red
    const line = el.querySelector('.g-timeline');
    const marks = () => {
      const d = video.duration;
      if (!isFinite(d) || d <= 0) return;
      line.querySelectorAll('i').forEach((i) => i.remove());
      for (const x of rowsOf) line.insertAdjacentHTML('beforeend', `<i class="${x.e.index === bad ? 'bad' : ''}" style="left:${Math.min(100, x.e.video.startMs / 10 / d)}%" title="${esc(x.text)}"></i>`);
    };
    video.addEventListener('loadedmetadata', marks);
    video.addEventListener('durationchange', marks);
    video.addEventListener('timeupdate', () => {
      const d = video.duration;
      if (isFinite(d) && d > 0) line.querySelector('b').style.width = Math.min(100, video.currentTime / d * 100) + '%';
    });
    // a chapter picked: the video pauses where its step starts, and Test details shows that step
    wrap.querySelectorAll('[data-ch]').forEach((b2) => (b2.onclick = () => {
      p.seek(b2.dataset.ch);
      if (S.scenario === test && b2.dataset.ch !== S.step) selectStep(b2.dataset.ch, true);
    }));
    PLAYER = p;
    if (S.scenario === test && S.step) p.seek(S.step);
    draw();
    requestAnimationFrame(tick);
    return p;
  }

  function shot(file, box, alt) {
    const outline = box && box.width != null
      ? `<span class="target" style="left:${box.x * 100}%;top:${box.y * 100}%;width:${box.width * 100}%;height:${box.height * 100}%"></span>` : '';
    return `<a class="shot" href="${href(file)}" title="Open the screenshot"><img src="${href(file)}" alt="${esc(alt)}" loading="lazy">${outline}</a>`;
  }

  /** What an action changed, as its View Diff says, the changes no assertion reads marked, with what to assert. */
  function changes(e, r) {
    let h = '';
    if (e.misplacedAssertion && e.misplacedAssertion.text) {
      h += `<p class="warn">⚠ ${esc(e.misplacedAssertion.text)}</p>`;
      if (e.misplacedAssertion.suggestion) h += `<p class="suggest">suggest: ${esc(e.misplacedAssertion.suggestion)}</p>`;
    }
    const lines = viewChangeLines(e);
    const mark = assertionBadge(e);
    if (!lines) {
      return h + `<p class="muted">${e.statedChange ? 'It changed only what it typed.' : r.backend ? 'A Backend Step runs outside the page: no View Diff.' : /^see( no)? /.test(r.text) ? 'A check: it changes nothing.' : 'No View Diff was recorded for this step.'}</p>`;
    }
    if (!lines.length) return h + `<p>It changed nothing a user sees. ${mark}</p>`;
    const at = where(e);
    return h + (mark ? `<p>${mark}</p>` : '') + '<ul class="changes">' + lines.map((l) => `<li class="${l.more ? 'more' : ''}"><code>${esc(l.text)}</code>${l.noAssertion ? ' <span class="badge warning">No assertion</span>' : ''}`
      + (l.suggestion ? `<div class="suggest"><vaadin-icon icon="vaadin:lightbulb"></vaadin-icon>suggest: <code>${esc(l.suggestion)}</code><vaadin-button theme="tertiary small icon" class="copy" data-copy="${esc(l.suggestion)}" aria-label="Copy the suggested assertion" title="Copy the suggested assertion"><vaadin-icon icon="vaadin:copy-o"></vaadin-icon></vaadin-button>${at ? ` after ${esc(at)}` : ''}</div>` : '') + '</li>').join('') + '</ul>';
  }

  /** A measured step's Layout Findings over its screenshot (ADR 0011), and the Unnamed Controls it first showed. */
  function findings(sc, e) {
    let h = '';
    const layout = e.layout || {};
    const vp = sc.us.viewport;
    const icons = { scroll: '⇿', clipped: '▭', overlap: '⧉' };
    if ((layout.findings || []).length) {
      h += '<ul class="findings">' + layout.findings.map((f) => `<li>${icons[f.kind] || '•'} ${esc(f.text)}</li>`).join('') + '</ul>';
      if (layout.screenshot) {
        const boxes = vp ? layout.findings.filter((f) => Array.isArray(f.box) && f.box.length === 4).map((f) =>
          `<span class="target finding" title="${esc(f.text)}" style="left:${f.box[0] / vp.width * 100}%;top:${f.box[1] / vp.height * 100}%;width:${f.box[2] / vp.width * 100}%;height:${f.box[3] / vp.height * 100}%"></span>`).join('') : '';
        h += `<a class="shot" href="${href(sc.evidenceDir + layout.screenshot)}"><img src="${href(sc.evidenceDir + layout.screenshot)}" alt="The page the Layout Findings were measured on" loading="lazy">${boxes}</a>`;
      }
    }
    if ((e.unnamed || []).length) {
      h += '<p class="small muted">Controls with no name, which a screen reader can’t name either (ADR 0038):</p><ul class="findings">' + e.unnamed.map((u) => `<li><code>${esc(u)}</code></li>`).join('') + '</ul>';
    }
    return h;
  }

  function logLines(logs) {
    if (!(logs || []).length) return '';
    return '<ul class="logs">' + logs.map((l) => {
      const cls = l.level === 'ERROR' ? 'error-line' : l.level === 'WARN' ? 'warn-line' : 'info-line';
      return `<li class="${cls}">${cls === 'info-line' ? '·' : '⚠'} ${esc(l.text)}</li>`;
    }).join('') + '</ul>';
  }

  function textBlock(sc, name, cls) {
    const t = text(sc, name);
    if (t == null) {
      return textsLoaded(sc) ? `<p class="muted">Not in the report: <a href="${href(sc.evidenceDir + name)}">${esc(name)}</a></p>` : '<p class="muted">Loading…</p>';
    }
    return `<pre class="text ${cls}">${esc(t)}</pre><p class="small"><a href="${href(sc.evidenceDir + name)}">${esc(name)}</a></p>`;
  }

  /** How the scenario went on another Testing Tool, as summary.json's differsOn says. */
  function otherTool(sc, d) {
    const name = toolName(d.tool);
    let h = `<p>${statusMark(d.status)} ${esc(d.status)} on ${esc(name)}, ${esc(sc.status)} here.</p>`;
    if (d.partsAt) {
      h += `<table class="kv"><tr><th scope="row">Parts at</th><td>step ${esc(d.partsAt.step)}</td></tr>
        <tr><th scope="row">Here</th><td>${d.partsAt.here ? `<code>${esc(d.partsAt.here)}</code>` : 'no more steps'}</td></tr>
        <tr><th scope="row">On ${esc(name)}</th><td>${d.partsAt.there ? `<code>${esc(d.partsAt.there)}</code>` : 'no more steps'}</td></tr></table>`;
    }
    if (d.failure) h += `<p class="small"><code>${esc(errorLine(d.failure))}</code></p>`;
    return h;
  }

  // ---------------------------------------------------------------------------------------------- component trees

  /**
   * A component tree as Browserless writes it (<name>.tree.txt: a Location: line, then Karibu's pretty tree), as
   * foldable nodes: each component's type, then the attributes that name it, the rest muted. The line marked
   * “← this step” is the Step Target.
   */
  const NAMING = new Set(['label', 'caption', 'text', 'value', 'placeholder', 'title', 'header', 'helperText', 'errorMessage', 'ariaLabel', '@aria-label', 'href', 'src', 'alt']);
  const TARGET_MARK = '  ← this step';

  function treeView(sc, name) {
    const t = text(sc, name);
    if (t == null) return textBlock(sc, name, 'tree');
    const tree = parseTree(t);
    return `${tree.location != null ? `<p class="small muted">Location: <code>${esc(tree.location)}</code></p>` : ''}<div class="tree" role="tree">${tree.roots.map(treeNode).join('')}</div>
      <p class="small"><a href="${href(sc.evidenceDir + name)}">${esc(name)}</a></p>`;
  }

  /** The tree's Location: and its root components, as Karibu prints them, with box characters or ASCII. */
  function parseTree(t) {
    const lines = t.replace(/\r\n/g, '\n').replace(/\n+$/, '').split('\n');
    let location = null, i = 0;
    if (lines[0] && lines[0].startsWith('Location:')) {
      location = lines[0].slice('Location:'.length).trim();
      i = 1;
    }
    const roots = [], stack = [];
    let last = null;
    for (; i < lines.length; i++) {
      const line = lines[i];
      const start = labelStart(line);
      if (start < 0) {
        if (last) last.label += '\n' + line; // a value with a line break: the line goes on its component's label
        else if (line.trim()) {
          last = { label: line.trim(), children: [] };
          roots.push(last);
          stack.length = 0;
          stack.push(last);
        }
        continue;
      }
      const node = { label: line.slice(start), children: [] };
      while (stack.length > start / 4 - 1) stack.pop(); // the label comes after its own "├── "
      (stack.length ? stack[stack.length - 1].children : roots).push(node);
      stack.push(node);
      last = node;
    }
    return { location, roots };
  }
  function labelStart(line) {
    let i = 0;
    while (i < line.length && (line[i] === ' ' || line[i] === '│' || line[i] === '|') && !line.startsWith('|-- ', i)) i++;
    for (const branch of ['├── ', '└── ', '|-- ', '\\-- ']) if (line.startsWith(branch, i)) return i + 4;
    return -1;
  }

  function treeNode(node) {
    const target = node.label.endsWith(TARGET_MARK);
    const label = target ? node.label.slice(0, -TARGET_MARK.length) : node.label;
    const line = `<span class="${target ? 'target-line' : ''}">${component(label)}${target ? ' <span class="badge">this step</span>' : ''}</span>`;
    if (!node.children.length) return `<div class="leaf${target ? ' target' : ''}" role="treeitem">${line}</div>`;
    return `<details open role="treeitem"${target ? ' class="target"' : ''}><summary>${line}</summary><div class="kids" role="group">${node.children.map(treeNode).join('')}</div></details>`;
  }

  /** {@code TextField[label='Name', value='', #id, DISABLED]}: the type bold, naming attributes first. */
  function component(label) {
    const m = /^([^[\s]+)\[([\s\S]*)\]$/.exec(label);
    if (!m) return esc(label);
    const parts = splitAttributes(m[2]);
    const naming = [], rest = [];
    for (const p of parts) {
      const eq = p.indexOf('=');
      const key = eq > 0 ? p.slice(0, eq) : '';
      (NAMING.has(key) || /^#/.test(p) || /\{.*\}$/.test(p) ? naming : rest).push(p);
    }
    return `<b>${esc(m[1])}</b> ${naming.map((p) => `<span class="attr">${esc(p)}</span>`).join(' ')}${rest.length ? ` <span class="attr muted">${esc(rest.join(', '))}</span>` : ''}`;
  }

  /** Attributes split at the commas between them, not at those inside a quoted value or braces. */
  function splitAttributes(text) {
    const out = [];
    let depth = 0, quote = false, start = 0;
    for (let i = 0; i < text.length; i++) {
      const c = text[i];
      if (c === "'" && (i === 0 || text[i - 1] !== '\\')) quote = !quote;
      else if (!quote && (c === '{' || c === '[')) depth++;
      else if (!quote && (c === '}' || c === ']')) depth--;
      else if (!quote && depth === 0 && c === ',' && text[i + 1] === ' ') {
        out.push(text.slice(start, i));
        start = i + 2;
      }
    }
    if (text.slice(start)) out.push(text.slice(start));
    return out;
  }

  // ---------------------------------------------------------------------------------------------- the Review Server (#1047)

  /**
   * Served by the Review Server (ADR 0040), the page finds it at /api/review and its buttons run the run's own lines,
   * one job at a time: each shows its progress and its result where its button is, a recheck that passes moves its
   * To-do under “fixed in this session”, a recorded video plays in See it, and a Replay is held live there. Opened
   * from disk, each button copies its line, and the page says how to start the server. A job's own evidence is served
   * under session/, as its dir names it.
   */
  const LIVE = { review: null, probing: /^https?:$/.test(location.protocol), outputs: {}, errors: {}, videos: {}, loading: {},
    replay: null, answers: [], sending: false, timer: null, asking: false, diagnosisTimer: null };
  /** A job's own report, served from the session: the server's files are at its root, not beside the page. */
  const ROOT = SERVED_SESSION ? '/' : '';
  const served = () => !!LIVE.review;
  const jobDone = (j) => j.state !== 'queued' && j.state !== 'running';
  const GRADLE = SCENARIOS.some((sc) => /^\.\/gradlew /.test(sc.us.replay || (sc.us.failure && sc.us.failure.replay) || ''));

  function fetchJson(url, options) {
    return fetch(url, Object.assign({ cache: 'no-store', credentials: 'same-origin' }, options || {})).then((r) => r.json()
      .catch(() => ({ error: `${r.status} ${r.statusText}` })).then((j) => (r.ok ? j : Promise.reject(new Error(j.error || r.status)))));
  }
  const postJson = (url, body) => fetchJson(url, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });

  /** Opened from disk: the goal's line that serves this page, so its buttons run their lines. */
  function serverLine() {
    // runs compared have no build of their own: a comparison's recheck is a line to run (#1057)
    if (served() || LIVE.probing || AWAY || COMPARED) return '';
    const from = SUM.runUrl ? ` -Dunified.from=${shell(SUM.runUrl)}` : '';
    const maven = `mvn unified:review${from}`, gradle = `./gradlew unifiedReview${from}`;
    return `<p class="small muted g-serve" id="serve">Opened from a file, each button copies its line, to run in the project. To run them from this page, and see each result here, start the ${term('Review Server')} in the project:
      <code>${esc(GRADLE ? gradle : maven)}</code>${GRADLE ? '' : `, or <code>${esc(gradle)}</code> with Gradle`}.</p>`;
  }

  /** The session's word on a scenario: its latest result and how it got there; null from disk. */
  const sessionOf = (dir) => served() ? (LIVE.review.scenarios || []).find((s) => s.evidenceDir === dir) || null : null;
  /**
   * A To-do rechecked in this session, as the Review Session tells it (#1068): `fixed`, `flaky` (on the same code:
   * not fixed) or `still`; null when no recheck told. A failure is fixed when each of its tests passes after a change;
   * a doubt or Unnamed Controls when each test passes and its recheck's own evidence no longer has it, after a change.
   * Any change to the working tree counts. A comparison's or a Viewport's To-do is never told: the server doesn't
   * run its recheck.
   */
  function rechecked(p, dir) {
    if (!served()) return null;
    const i = TODOS.indexOf(p);
    const told = (LIVE.review.todos || []).find((x) => x.index === i && x.kind === p.kind);
    if (!told) return null;
    return (dir === undefined ? told.state : (told.scenarios || {})[dir]) || null;
  }
  /** Whether a To-do is told by its test's own evidence, not by its passing: a doubt, or Unnamed Controls. */
  const byEvidence = (p) => p.kind === 'proves-nothing' || p.kind === 'finding';
  function sessionChip(p) {
    const r = rechecked(p);
    return r === 'fixed' ? '<span class="g-chip ok">✓ Fixed, rechecked</span>'
      : r === 'flaky' ? (byEvidence(p) ? '<span class="g-chip doubt">Gone now, with nothing changed: not fixed</span>'
        : '<span class="g-chip doubt">Passes now, with nothing changed: flaky, not fixed</span>')
      : r === 'still' ? '<span class="g-chip doubt">Rechecked: its evidence still has it</span>' : '';
  }
  function sessionLines(p) {
    return todoScenarios(p).map((sc) => {
      const s = sessionOf(sc.evidenceDir);
      return s && (s.history || []).length > 1 ? `<p class="small g-history${s.flaky ? ' warn' : s.result === 'passed' ? ' ok' : ''}">${todoScenarios(p).length > 1 ? esc(shortClass(sc)) + ' › ' + esc(sc.testMethod) + ': ' : ''}${inlineCode(s.line)}</p>` : '';
    }).join('');
  }

  /** The jobs an action's button shows: a recheck, a video or a Replay per scenario, else the one for these scenarios. */
  function jobsOf(action, scenarios) {
    if (!served()) return [];
    const all = LIVE.review.jobs || [];
    const same = (j, list) => j.action === action && j.scenarios.length === list.length && j.scenarios.every((d, i) => d === list[i]);
    const perScenario = ['recheck', 'video', 'replay'].includes(action);
    return (perScenario ? scenarios.map((d) => [d]) : [scenarios]).map((list) => all.filter((j) => same(j, list)).pop()).filter(Boolean);
  }
  const jobKey = (action, scenarios) => action + ':' + scenarios.join(',');

  /**
   * An action's button. Served, it runs the action as a job, and its progress and result show under it; from disk,
   * it copies its line and shows it, or, with no line, isn't there.
   */
  function act(o) {
    const scenarios = o.scenarios || [];
    if (served()) {
      const holding = o.action === 'replay' && jobsOf('replay', scenarios).some((j) => !jobDone(j));
      return `<button type="button" class="g-btn ${o.pri ? 'pri' : ''}"${holding ? ' disabled' : ''} data-act="${esc(o.action)}" data-scenarios="${esc(JSON.stringify(scenarios))}"${o.step ? ` data-step="${esc(o.step)}"` : ''}>${esc(o.label)}</button>
        <div class="g-job" data-job="${esc(o.action)}" data-job-scenarios="${esc(JSON.stringify(scenarios))}">${jobBoxes(o.action, scenarios)}</div>`;
    }
    return o.line ? `<button type="button" class="g-btn ${o.pri ? 'pri' : ''}" data-line="${esc(o.line)}">${esc(o.label)}</button><div class="g-line" hidden></div>` : '';
  }

  function jobBoxes(action, scenarios) {
    const error = LIVE.errors[jobKey(action, scenarios)];
    // on a Replay's or a recheck's page, only the jobs started after it: not the page's own
    const later = (j) => !JOB_PAGE || j.id > Number(JOB_PAGE.id);
    return (error ? `<p class="small ko" role="alert">${esc(error)}</p>` : '') + jobsOf(action, scenarios).filter(later).map(jobBox).join('');
  }

  const RUNNING = {
    recheck: 'Rechecking: running the test again…', video: 'Recording: running the test again, with a video…',
    replay: 'Starting the Replay: running the test up to the step, to hold it there…', apply: 'Applying the suggested change…',
    'recheck-all': 'Rechecking everything: running every test of the module…', 'apply-patch': 'Applying the change: git apply --check, then git apply…',
  };
  const jobFile = (j, name) => ROOT + href(j.dir + '/' + name);

  function jobBox(j) {
    const tail = (LIVE.outputs[j.id] || []).slice(-12);
    if (j.state === 'queued') return `<p class="small muted" role="status">Queued${j.waitingFor ? `: ${esc(j.waitingFor)}` : ''}.</p>`;
    if (j.state === 'running' && j.action === 'replay' && LIVE.replay && LIVE.replay.job === j.id && LIVE.replay.status) {
      return `<p class="small" role="status"><span class="g-dot" aria-hidden="true"></span> The Replay runs, held below. <span class="muted">Job ${j.id}</span></p>`;
    }
    if (j.state === 'running') {
      return `<p class="small" role="status"><span class="g-spin" aria-hidden="true"></span>${esc(RUNNING[j.action] || 'Running…')} <span class="muted">Job ${j.id}</span></p>`
        + (tail.length ? `<pre class="g-out" aria-label="The build's last lines">${esc(tail.join('\n'))}</pre>` : '');
    }
    return `<div class="g-result" role="status">${jobResult(j)}</div>`;
  }

  /** What an ended job did, in words, with its evidence a click away. */
  function jobResult(j) {
    const log = `<a href="${jobFile(j, 'build.log')}">build.log</a>`;
    const why = j.error ? `: ${esc(j.error)}` : '';
    const dir = j.scenarios[0];
    switch (j.action) {
      case 'recheck': {
        const result = (j.results || {})[dir];
        const s = sessionOf(dir);
        const latest = jobsOf('recheck', [dir])[0] === j;
        // the recheck's report, a page of its To-do (#1085)
        const report = `<a href="${jobFile(j, j.report || 'report.html')}">its report</a>`;
        // a doubt or Unnamed Controls: told by the recheck's own evidence, not by its passing (#1068)
        const coached = S.todo != null ? TODOS[S.todo] : null;
        if (result === 'passed' && latest && coached && byEvidence(coached) && (coached.scenarios || []).includes(dir)) {
          const r = rechecked(coached, dir);
          return r === 'fixed' ? `<p class="ok"><b>✓ Passes, and the To-do is gone from its evidence.</b> ${report}</p>`
            : r === 'flaky' ? `<p class="warn"><b>The To-do is gone, with nothing changed.</b> Not fixed: the same code had it. ${report}</p>`
            : r === 'still' ? `<p class="warn"><b>Passes, but its evidence still has the To-do.</b> ${report}</p>`
            : `<p class="ok"><b>✓ Passes.</b> ${report}</p>`;
        }
        if (result === 'passed') {
          return latest && s && s.flaky ? `<p class="warn"><b>Passes now, with nothing changed.</b> The test is flaky, not fixed: it failed and passed on the same code. ${report}</p>`
            : `<p class="ok"><b>✓ Passes now.</b> ${report}</p>`;
        }
        if (result) return `<p class="ko"><b>✘ Still ${result === 'failed' ? 'fails' : esc(result)}.</b> ${report} · ${log}</p>`;
        return `<p class="ko"><b>The build ended before the test ran</b>${why}. ${log}</p>`;
      }
      case 'video': {
        const v = LIVE.videos[dir];
        if (v && v.job === j.id) return '<p class="ok"><b>✓ Recorded.</b> It plays in the Video tab.</p>';
        if (LIVE.loading[j.id]) return '<p class="small muted">Reading the video…</p>';
        return `<p class="ko"><b>No video was recorded</b>${why}. ${log}</p>`;
      }
      case 'replay':
        // once it ends, the Replay's own report, a page of its To-do (#1085)
        return `<p class="small muted">The Replay ended${j.state === 'error' ? why : ''}. ${j.report ? `<a href="${jobFile(j, j.report)}">Its report</a> · ` : ''}${log}</p>`;
      case 'apply':
      case 'apply-patch':
        return j.state === 'passed' ? '<p class="ok"><b>✓ Applied</b> to the working tree, not committed. Review it with <code>git diff</code>, then Recheck.</p>'
          : `<p class="ko"><b>Nothing was applied</b>${why}. ${log}</p>`;
      case 'recheck-all': {
        const results = Object.entries(j.results || {});
        if (!results.length) return `<p class="ko"><b>The build ended before the tests ran</b>${why}. ${log}</p>`;
        const failed = results.filter(([, st]) => st === 'failed').map(([d]) => d);
        const fresh = failed.filter((d) => (sessionOf(d) || {}).newFailure);
        return `<p class="${failed.length ? 'ko' : 'ok'}"><b>${failed.length ? '✘' : '✓'} ${results.length - failed.length} passed, ${failed.length} failed.</b> <a href="${jobFile(j, 'report.html')}">Its report</a></p>`
          + (fresh.length ? `<p class="small ko">New failures, after a fix: ${fresh.map((d) => esc((byDir.get(d) ? shortClass(byDir.get(d)) + ' › ' + byDir.get(d).testMethod : d))).join(', ')}.</p>` : '');
      }
      default:
        return `<p class="small muted">${esc(j.state)}${why}. ${log}</p>`;
    }
  }

  /** Runs an action: one job, or a recheck per scenario. */
  function submit(action, scenarios, step) {
    const key = jobKey(action, scenarios);
    delete LIVE.errors[key];
    // the To-do it is run for, numbered from 1: the job's report is a page of it (#1085)
    const todo = AWAY ? (ORIGIN && ORIGIN.todo != null ? ORIGIN.todo + 1 : undefined)
      : S.todo != null ? S.todo + 1 : S.from ? S.from.todo + 1 : undefined;
    const bodies = (action === 'recheck' || action === 'video' ? scenarios.map((d) => ({ action, scenario: d }))
      : action === 'replay' ? [{ action, scenario: scenarios[0], step }]
      : action === 'recheck-all' ? [{ action }] : [{ action, scenarios }]).map((b) => Object.assign(b, { todo }));
    let chain = Promise.resolve();
    for (const body of bodies) {
      chain = chain.then(() => postJson('/api/jobs', body)).then((job) => { LIVE.review.jobs = (LIVE.review.jobs || []).concat([job]); });
    }
    if (action === 'replay') LIVE.answers = [];
    // a Replay's live panel is drawn with the coach: draw it again once its job is there
    return chain.catch((e) => { LIVE.errors[key] = String(e.message || e); }).then(() => { if (action === 'replay') render(); else refresh(); poll(); });
  }

  const busy = () => served() && (LIVE.review.jobs || []).some((j) => !jobDone(j));

  /** Reads the review again while a job runs: progress in place, and the whole page again once one ends. */
  function poll() {
    clearTimeout(LIVE.timer);
    if (!served()) return;
    const before = new Map((LIVE.review.jobs || []).map((j) => [j.id, j.state]));
    fetchJson('/api/review').then((review) => {
      LIVE.review = review;
      const running = review.jobs.filter((j) => !jobDone(j));
      return Promise.all(running.map((j) => fetchJson('/api/jobs/' + j.id).then((full) => { LIVE.outputs[j.id] = full.output || []; }, () => {})))
        .then(() => pollReplay())
        .then(() => {
          const ended = review.jobs.filter((j) => jobDone(j) && before.has(j.id) && !jobDone({ state: before.get(j.id) }));
          if (!ended.length) { refresh(); return; }
          ended.forEach((j) => { if (j.state !== 'queued') LIVE.outputs[j.id] = LIVE.outputs[j.id] || []; });
          return loadVideos(true).then(() => render());
        });
    }).catch(() => {}).then(() => { if (busy()) LIVE.timer = setTimeout(poll, 1000); });
  }

  /** The progress boxes and the live Replay, again, without drawing the page again: a video plays on, a lookup typed stays. */
  function refresh() {
    refreshDiagnoses();
    main.querySelectorAll('[data-job]').forEach((el) => { el.innerHTML = jobBoxes(el.dataset.job, JSON.parse(el.dataset.jobScenarios || '[]')); });
    main.querySelectorAll('[data-live]').forEach((el) => liveRefresh(el));
    // the build's last lines, its newest at the bottom
    main.querySelectorAll('.g-job .g-out, .g-live-state .g-out').forEach((el) => { el.scrollTop = el.scrollHeight; });
  }

  /** A recorded video's scenario: the job's own user-steps.json, its files under the job's dir. */
  function loadVideos(fresh) {
    const jobs = (LIVE.review.jobs || []).filter((j) => j.action === 'video' && jobDone(j) && !(LIVE.videos[j.scenarios[0]] && LIVE.videos[j.scenarios[0]].job >= j.id) && !LIVE.loading[j.id]);
    return Promise.all(jobs.map((j) => {
      const dir = j.scenarios[0], base = byDir.get(dir);
      if (!base) return null;
      LIVE.loading[j.id] = true;
      return fetchJson('/' + href(j.dir + '/summary.json')).then((sum) => {
        const row = (sum.scenarios || []).find((x) => x.evidenceDir === dir)
          || (sum.scenarios || []).find((x) => x.testClass === base.testClass && x.testMethod === base.testMethod && String(x.invocation || '') === String(base.invocation || ''));
        return row ? fetchJson('/' + href(j.dir + '/' + row.evidenceDir + 'user-steps.json')).then((us) => {
          if (!us.video || !us.video.file) return;
          LIVE.videos[dir] = { job: j.id, sc: Object.assign(Object.create(base), { evidenceDir: j.dir + '/' + row.evidenceDir, us, steps: us.steps || [], _rows: null, _search: null }) };
          if (fresh && S.todo != null && coachTest(TODOS[S.todo]) === base) S.tab = 'video';
        }) : null;
      }).catch(() => {}).then(() => { delete LIVE.loading[j.id]; });
    }));
  }
  /** The scenario whose video See it plays: the run's own, else one recorded in this session. */
  const videoOf = (sc) => sc.us.video && sc.us.video.file ? sc : (LIVE.videos[sc.evidenceDir] || {}).sc || null;

  // ---------------------------------------------------------------- live Replay

  /** The held Replay's status, through the server, while the Replay job runs. */
  function pollReplay() {
    const job = (LIVE.review.jobs || []).filter((j) => j.action === 'replay').pop();
    if (!job || job.state !== 'running') { LIVE.replay = null; return Promise.resolve(); }
    return fetchJson('/api/replay').then((about) => (about.state === 'held'
      ? fetchJson('/api/replay/status').then((status) => { LIVE.replay = { job: about.job, status }; }, () => { LIVE.replay = { job: about.job }; })
      : (LIVE.replay = { job: about.job })), () => {});
  }

  /** The live Replay in See it, while its job is queued or running: where it is held, and its commands. */
  function livePanel(sc, r) {
    const job = jobsOf('replay', [sc.evidenceDir])[0];
    if (!job || jobDone(job)) return '';
    return `<section class="g-live" data-live="${esc(sc.evidenceDir)}" aria-label="Live Replay">
      <div class="g-live-state"></div>
      <div class="g-live-acts">
        <button type="button" class="g-btn pri" data-replay="step"></button>
        <button type="button" class="g-btn" data-replay="describe">Describe the page</button>
        <button type="button" class="g-btn" data-replay="resume">Resume</button>
        <button type="button" class="g-btn" data-replay="end">End Replay</button>
        <a class="g-btn g-console" id="open-console" href="/replay/console" target="_blank" rel="noopener noreferrer"
          title="The Replay's own console page, in a window of its own: edit and run the held step, Simulate, Page now, Run to here, Take over, the Conversation">Open the full console</a>
      </div>
      <form class="g-find"><input aria-label="A lookup to try on the live page" placeholder="Try a lookup on the live page, e.g. page.find(UnifiedButton.class).withText(&quot;Save&quot;)"><button type="submit" class="g-btn">Find</button></form>
      <div class="g-live-answers" aria-live="polite"></div></section>`;
  }

  function liveRefresh(el) {
    const job = jobsOf('replay', [el.dataset.live])[0];
    if (!job) return;
    const st = LIVE.replay && LIVE.replay.job === job.id ? LIVE.replay.status : null;
    const held = !!(st && st.held && !st.takenOver);
    const n = st && st.heldStep;
    let h;
    if (job.state === 'queued') h = `<p class="small muted"><b>Replay queued</b>${job.waitingFor ? `: ${esc(job.waitingFor)}` : ''}.</p>`;
    else if (!st) {
      const tail = (LIVE.outputs[job.id] || []).slice(-8);
      h = `<p class="small"><span class="g-spin" aria-hidden="true"></span><b>Starting the Replay:</b> the test runs again up to the step and waits there, its application in a browser window of its own.</p>`
        + (tail.length ? `<pre class="g-out">${esc(tail.join('\n'))}</pre>` : '');
    } else if (!st.held) h = '<p class="small"><span class="g-spin" aria-hidden="true"></span>The test runs…</p>';
    else {
      h = `<p class="g-live-head"><span class="g-dot" aria-hidden="true"></span><b>Live: the test is held ${esc(st.takenOver ? 'and taken over' : st.held)}</b></p>
        ${st.failure ? `<p class="small ko">✘ ${esc(st.failure)}</p>` : ''}
        ${st.code ? `<code class="g-cmd">${esc(st.code)}</code>` : ''}
        ${st.target ? `<p class="small muted">${esc(/^held step/.test(st.target) ? 'The ' + st.target : 'The held step’s target is ' + st.target)}.</p>` : ''}
        <p class="small muted">The application waits in its own browser window: look around it, try a lookup here, then run the step.</p>`;
    }
    const state = el.querySelector('.g-live-state');
    if (state.innerHTML !== h) state.innerHTML = h;
    const acts = el.querySelector('.g-live-acts'), find = el.querySelector('.g-find');
    acts.hidden = find.hidden = job.state !== 'running' || !st;
    const stepButton = el.querySelector('[data-replay=step]');
    stepButton.textContent = n ? `Run step ${n}` : 'Run the step';
    stepButton.disabled = !held || LIVE.sending;
    el.querySelectorAll('[data-replay]:not([data-replay=step]), .g-find button, .g-find input').forEach((b) => {
      b.disabled = LIVE.sending || (!held && b.dataset.replay !== 'end');
    });
    const answers = LIVE.answers.slice(0, 5).map((x) => `<div class="g-answer"><code>› ${esc(x.command)}</code>${x.answer ? answerHtml(x.answer) : ' <span class="small muted">…</span>'}</div>`).join('');
    const box = el.querySelector('.g-live-answers');
    if (box.innerHTML !== answers) box.innerHTML = answers;
  }

  /** A Replay's answer, as the console page shows it: an error, a Findable View, a lookup's matches, or its words. */
  function answerHtml(a) {
    if (a.error) {
      const rest = Object.assign({}, a);
      delete rest.error;
      return `<div class="small ko">${esc(a.error)}</div>` + (Object.keys(rest).length ? answerHtml(rest) : '');
    }
    if (Array.isArray(a.view)) return `<pre class="g-out">${esc(a.view.join('\n'))}</pre>`;
    if (Array.isArray(a.found)) return `<div class="small">${plural(a.matches ?? a.found.length, 'match', 'matches')}</div><pre class="g-out">${esc(a.found.join('\n'))}</pre>`;
    const plain = Object.entries(a).filter(([, v]) => v != null && v !== '' && (typeof v !== 'object' || (Array.isArray(v) && v.every((x) => typeof x !== 'object'))));
    return `<dl class="g-kv small">${plain.map(([k, v]) => `<dt>${esc(k)}</dt><dd>${esc(Array.isArray(v) ? v.join('\n') : v)}</dd>`).join('')}</dl>`;
  }

  function replaySend(command) {
    if (LIVE.sending) return;
    const entry = { command, answer: null };
    LIVE.answers.unshift(entry);
    LIVE.sending = true;
    refresh();
    postJson('/api/replay/command', { command }).then((a) => { entry.answer = a; }, (e) => { entry.answer = { error: String(e.message || e) }; })
      .then(() => { LIVE.sending = false; return pollReplay(); }).then(() => { refresh(); poll(); });
  }

  // ---------------------------------------------------------------- Test Diagnosis (#1048)

  /**
   * A Test Diagnosis, served: Ask your AI Agent writes a request, and the page shows the one line to paste into the
   * AI Agent session the person has open. The answer, diagnoses/<scenario>.json, shows here as soon as the server sees
   * it, marked as the AI Agent's: its finding, the files it read, its question and options, an option's patch applied
   * only on a click. An answer not in the format shows as its text, with no options; files the AI Agent changed,
   * though asked to change none, show with their diff beside it.
   */
  const diagnosisOf = (dir) => served() ? (LIVE.review.diagnoses || []).find((d) => d.scenario === dir) || null : null;

  function diagnosisHtml(dir) {
    const d = diagnosisOf(dir);
    const error = LIVE.errors['ask:' + dir] ? `<p class="small ko" role="alert">${esc(LIVE.errors['ask:' + dir])}</p>` : '';
    const ask = (label, pri) => `<button type="button" class="g-btn ${pri ? 'pri' : ''}" data-ask="${esc(dir)}"${LIVE.asking ? ' disabled' : ''}>${label}</button>`;
    if (!d) return ask('Ask your AI Agent', true) + error;
    const line = `<p class="small">Paste this line into the AI Agent session you have open in the project:</p>
      <div class="g-paste"><code class="g-cmd" id="diagnosis-line">${esc(d.line)}</code><button type="button" class="g-btn" data-copy-line="${esc(d.line)}">Copy</button></div>`;
    if (d.state === 'waiting') {
      return line + `<p class="small" role="status"><span class="g-spin" aria-hidden="true"></span>Waiting for the answer in <code>${esc(d.answerFile)}</code>. It shows here as soon as it is written.</p>`
        + `<p class="small muted">The request, <code>${esc(d.requestFile)}</code>, names the test, its evidence and the session’s history, and asks for a cause and a decision, with no file changed. Nothing is started here: the answer comes from your own session.</p>` + error;
    }
    const head = `<p class="g-agent-head"><span class="g-agent-tag">AI Agent</span> <b>Test Diagnosis</b> <span class="small muted">by your AI Agent, from request ${esc(d.request)}: its reading of the code, not the run’s</span></p>`;
    let body;
    if (d.state === 'answered') {
      const x = d.diagnosis;
      const k = S.doption && S.doption.dir === dir ? S.doption.k : null;
      const o = k != null ? x.options[k] : null;
      body = `<p class="g-finding">${inlineCode(x.finding)}</p>
        <details class="small"><summary>${plural(x.filesRead.length, 'file', 'files')} read</summary><ul>${x.filesRead.map((f) => `<li><code>${esc(f)}</code></li>`).join('')}</ul></details>
        <p><b>${inlineCode(x.question)}</b> <span class="small muted">your decision</span></p>
        <div class="g-options">${x.options.map((y, i) => `<button type="button" class="g-btn g-option ${i === k ? 'on' : ''}" data-doption="${i}" data-dir="${esc(dir)}" aria-pressed="${i === k}">${esc(y.label)}${y.patch ? ' <span class="small muted">· a change to apply</span>' : ''}</button>`).join('')}</div>
        ${o ? `${o.note ? `<p class="small">${inlineCode(o.note)}</p>` : ''}${o.patch
          ? `<pre class="g-out g-diff" aria-label="The option’s change">${esc(o.patch)}</pre>
            <button type="button" class="g-btn pri" data-apply-diagnosis="${esc(d.answerName)}" data-k="${k}" data-dir="${esc(dir)}">Apply this change</button>
            <div class="g-job" data-job="apply-patch" data-job-scenarios="${esc(JSON.stringify([dir]))}">${jobBoxes('apply-patch', [dir])}</div>
            <p class="small muted">Nothing is applied until you click: <code>git apply --check</code>, then <code>git apply</code>, and nothing is committed.</p>`
          : '<p class="small muted">No change to apply: make it yourself, then go on to Recheck.</p>'}` : ''}
        ${(x.otherDecisions || []).length ? `<p class="small"><b>Also worth deciding</b></p><ul class="small">${x.otherDecisions.map((t) => `<li>${inlineCode(t)}</li>`).join('')}</ul>` : ''}`;
    } else {
      body = `<p class="warn small"><b>Not in the Test Diagnosis format</b>, so it has no options: ${esc((d.errors || []).join('; '))}.</p>
        <pre class="g-out g-answer-text" aria-label="The answer as written">${esc(d.text)}${d.textCut ? '\n…' : ''}</pre>`;
    }
    const changed = (d.changed || []).length ? `<div class="g-changed" role="alert"><p class="warn"><b>The AI Agent changed ${plural(d.changed.length, 'file', 'files')}</b>, though the request said to change none:</p>
        <ul class="small">${d.changed.map((f) => `<li><code>${esc(f)}</code></li>`).join('')}</ul>
        ${d.diff ? `<pre class="g-out g-diff" aria-label="What changed">${esc(d.diff)}</pre>` : ''}${d.diffCut ? '<p class="small muted">The diff is cut here: see <code>git diff</code>.</p>' : ''}</div>` : '';
    const note = d.treeNote ? `<p class="small muted">${esc(d.treeNote)}.</p>` : '';
    return `<div class="g-agent">${head}${body}</div>${changed}${note}
      <p class="small muted">Answered in <code>${esc(d.answerFile)}</code>. ${ask('Ask again', false)}</p>` + error;
  }

  function refreshDiagnoses() {
    main.querySelectorAll('[data-diagnosis]').forEach((el) => {
      const h = diagnosisHtml(el.dataset.diagnosis);
      if (el.dataset.drawn !== h) { el.innerHTML = h; el.dataset.drawn = h; }
    });
  }

  function askAgent(dir) {
    delete LIVE.errors['ask:' + dir];
    LIVE.asking = true;
    refreshDiagnoses();
    postJson('/api/diagnoses', { scenario: dir }).then((d) => {
      LIVE.review.diagnoses = (LIVE.review.diagnoses || []).filter((x) => x.scenario !== dir).concat([d]);
      if (S.doption && S.doption.dir === dir) S.doption = null;
      copy(d.line).catch(() => {});
    }, (e) => { LIVE.errors['ask:' + dir] = String(e.message || e); })
      .then(() => { LIVE.asking = false; refreshDiagnoses(); pollDiagnoses(); });
  }

  /** Reads the answers while one is awaited, every second, then every few: an answer written again shows again. */
  function pollDiagnoses() {
    clearTimeout(LIVE.diagnosisTimer);
    if (!served() || !(LIVE.review.diagnoses || []).length) return;
    fetchJson('/api/diagnoses').then((r) => { LIVE.review.diagnoses = r.diagnoses || []; refreshDiagnoses(); }, () => {})
      .then(() => {
        const waiting = (LIVE.review.diagnoses || []).some((d) => d.state === 'waiting');
        LIVE.diagnosisTimer = setTimeout(pollDiagnoses, waiting ? 1000 : 3000);
      });
  }

  main.addEventListener('click', (e) => {
    const a = e.target.closest('[data-ask]');
    if (a && served()) { askAgent(a.dataset.ask); return; }
    const o = e.target.closest('[data-doption]');
    if (o && served()) { S.doption = { dir: o.dataset.dir, k: Number(o.dataset.doption) }; refreshDiagnoses(); return; }
    const ap = e.target.closest('[data-apply-diagnosis]');
    if (ap && served()) {
      const dir = ap.dataset.dir, key = jobKey('apply-patch', [dir]);
      delete LIVE.errors[key];
      postJson('/api/jobs', { action: 'apply-patch', diagnosis: ap.dataset.applyDiagnosis, option: Number(ap.dataset.k), scenario: dir })
        .then((job) => { LIVE.review.jobs = (LIVE.review.jobs || []).concat([job]); }, (err) => { LIVE.errors[key] = String(err.message || err); })
        .then(() => { refresh(); poll(); });
      return;
    }
    const c = e.target.closest('[data-copy-line]');
    if (c) copy(c.dataset.copyLine).then(() => { c.textContent = 'Copied'; }, () => { c.textContent = 'Select it, and copy'; });
  });

  main.addEventListener('click', (e) => {
    const b = e.target.closest('[data-act]');
    if (b && served()) {
      submit(b.dataset.act, JSON.parse(b.dataset.scenarios || '[]'), b.dataset.step || null);
      return;
    }
    const c = e.target.closest('[data-replay]');
    if (c && served()) replaySend(c.dataset.replay);
  });
  main.addEventListener('submit', (e) => {
    const form = e.target.closest('.g-find');
    if (!form) return;
    e.preventDefault();
    const lookup = form.querySelector('input').value.trim();
    if (lookup) replaySend('find ' + lookup);
  });

  /** Served by the Review Server: its review, read once, turns the buttons on. */
  function connect() {
    if (!LIVE.probing) return;
    fetchJson('/api/review').then((review) => {
      if (review && Array.isArray(review.actions)) LIVE.review = review;
    }, () => {}).then(() => {
      LIVE.probing = false;
      return served() ? loadVideos(false).then(pollReplay) : null;
    }).then(() => { render(); if (busy()) poll(); pollDiagnoses(); });
  }

  /** The run's own build line, every test of the module, from a scenario's line: what Recheck everything runs. */
  function wholeRunLine() {
    const sc = SCENARIOS.find((x) => x.us.replay || (x.us.failure && x.us.failure.replay));
    if (!sc) return null;
    return (sc.us.replay || sc.us.failure.replay).replace(/ -Dvaadin\.testing\.replay\.[a-z.-]+=('[^']*'|\S+)/g, '')
      .replace(/ -D(?:it\.)?test=('[^']*'|\S+)/g, '').replace(/ --tests ('[^']*'|\S+)/g, '');
  }

  // ---------------------------------------------------------------------------------------------- Replay lines

  /** The scenario's Replay line, held before this step (#781); null inside a Backend Step, or without a line. */
  function replayLine(sc, r) {
    const line = sc.us.replay || (sc.us.failure && sc.us.failure.replay);
    if (!line || !r.replayable) return null;
    return line.replace(/ -Dvaadin\.testing\.replay\.step=\S+/, ' -Dvaadin.testing.replay.step=' + shell(r.e.index));
  }
  const shell = (v) => /^[A-Za-z0-9_.,:/=@%+-]+$/.test(v) ? v : "'" + v.replace(/'/g, "'\\''") + "'";

  /** Copies the line, and shows it in its box, so that it can be copied by hand where the browser refuses. */
  function copyInto(box, line, words, cls = 'replay-line') {
    const snippet = 'https://parttio.github.io/unified-testing-tool/guide/ci-setup/#replaying-a-ci-failure';
    const note = line.startsWith('./gradlew ') ? `<p class="small muted">The Gradle line needs the build.gradle snippet that forwards -D to the tests: <a href="${snippet}">${snippet}</a></p>` : '';
    const show = (copied) => {
      box.hidden = false;
      box.innerHTML = `<p class="small ${copied ? 'ok' : 'muted'}" role="status">${copied ? 'Copied. ' : 'Copy it. '}${words}</p><code class="${cls}">${esc(line)}</code>${note}`;
    };
    copy(line).then(() => show(true), () => show(false));
  }
  function copy(text) {
    return navigator.clipboard && navigator.clipboard.writeText ? navigator.clipboard.writeText(text) : Promise.reject(new Error('no clipboard'));
  }
  main.addEventListener('click', (e) => {
    const button = e.target.closest('.copy[data-copy]');
    if (button) copy(button.dataset.copy).then(() => { button.title = 'Copied'; }, () => {});
  });

  // ---------------------------------------------------------------------------------------------- keys

  addEventListener('keydown', (e) => {
    if (e.altKey || e.ctrlKey || e.metaKey) return;
    if (e.key === 'Escape' && document.fullscreenElement) return; // Esc leaves the full screen, and only that
    // the player's keys, on the scenario page and in the coach, in full screen too: Space even on its own buttons
    const live = PLAYER && PLAYER.el.isConnected && (S.scenario ? PLAYER.sc === S.scenario : S.todo != null || awayPage()) ? PLAYER : null;
    if (live && !e.target.closest('vaadin-text-field, video, input:not([type=checkbox]), textarea, select')) {
      const own = e.target.closest('.player, .g-player');
      if (e.key === ' ' && (own || !e.target.closest('vaadin-button, button, a, input'))) { e.preventDefault(); live.toggle(); return; }
      if (e.key === 'h') { live.toggleTarget(); return; }
      if (e.key === 'f') { live.fullscreen(); return; }
    }
    if (!S.scenario && S.todo != null && e.key === 'Escape' && !e.target.closest('vaadin-text-field, video, input, textarea, select')) { goHome(); return; }
    if (!S.scenario || e.altKey || e.ctrlKey || e.metaKey || e.target.closest('vaadin-text-field, video, input, textarea, select')) return;
    if (e.key === 'Escape') { back(); return; }
    const down = e.key === 'ArrowDown' || e.key === '.', up = e.key === 'ArrowUp' || e.key === ',';
    if (!down && !up) return;
    const all = stepRows(S.scenario), k = all.findIndex((r) => r.e.index === S.step), n = all[k + (down ? 1 : -1)];
    if (n) {
      e.preventDefault();
      selectStep(n.e.index);
    }
  });

  readHash();
  loadOrigin(() => {
    render();
    app.hidden = false;
    connect();
  });
})();
