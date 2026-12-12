/*
 * The Product Video's overlay (ADR 0042): a caption and callouts drawn into the page, so the recording carries
 * them. One expression: a function that installs the overlay once per document and returns its API.
 *
 * The overlay keeps out of the test's way:
 * - one host element, a child of <html> outside <body>, so a lookup in the view doesn't meet it;
 * - its content in a closed shadow root, which Playwright's locators don't enter;
 * - pointer-events: none, so a click and elementFromPoint (the layout checks' reach) pass through it;
 * - no change to the application's own elements: a callout reads its component's box, it doesn't touch it.
 */
(function install() {
  const KEY = Symbol.for('vaadin.unified.productVideo');
  if (window[KEY] && window[KEY].host.isConnected) return window[KEY];

  const host = document.createElement('unified-product-video');
  host.setAttribute('aria-hidden', 'true');
  host.style.cssText = 'position:fixed;inset:0;z-index:2147483647;pointer-events:none;display:block;'
    + 'margin:0;padding:0;border:0;background:none;contain:strict';
  const root = host.attachShadow({ mode: 'closed' });
  root.innerHTML = `<style>
      :host { all: initial; }
      * { box-sizing: border-box; }
      .caption {
        position: absolute; left: 50%; bottom: 6%; transform: translateX(-50%);
        max-width: min(86%, 60em); padding: .55em 1em; border-radius: .5em;
        background: rgba(17, 20, 28, .82); color: #fff;
        font: 600 clamp(15px, 2.3vw, 30px)/1.35 system-ui, -apple-system, "Segoe UI", Roboto, sans-serif;
        text-align: center; box-shadow: 0 .3em 1.2em rgba(0, 0, 0, .25);
        opacity: 0; transition: opacity .25s ease;
      }
      .caption.on { opacity: 1; }
      .box {
        position: absolute; border: 3px solid #ff7a00; border-radius: 8px;
        box-shadow: 0 0 0 4px rgba(255, 122, 0, .25), 0 0 1.4em rgba(255, 122, 0, .45);
        transition: opacity .2s ease;
      }
      .label {
        position: absolute; padding: .35em .7em; border-radius: .4em; background: #ff7a00; color: #fff;
        font: 600 clamp(13px, 1.6vw, 22px)/1.3 system-ui, -apple-system, "Segoe UI", Roboto, sans-serif;
        white-space: nowrap; max-width: 90vw; overflow: hidden; text-overflow: ellipsis;
        box-shadow: 0 .2em .8em rgba(0, 0, 0, .25);
      }
      [hidden] { display: none !important; }
    </style><div class="caption" role="presentation"></div>`;
  document.documentElement.appendChild(host);
  const caption = root.querySelector('.caption');

  /** The callouts shown, by id: each follows its component on every frame while it is shown. */
  const callouts = new Map();
  const GAP = 10;

  /** Puts a callout's box around its component and its label above it, or below it near the top. */
  function place(c) {
    const r = c.element.isConnected ? c.element.getBoundingClientRect() : null;
    const shown = r && r.width > 0 && r.height > 0;
    c.box.hidden = c.label.hidden = !shown;
    if (!shown) return;
    const pad = 6;
    Object.assign(c.box.style, { left: `${r.left - pad}px`, top: `${r.top - pad}px`,
      width: `${r.width + 2 * pad}px`, height: `${r.height + 2 * pad}px` });
    const lw = c.label.offsetWidth, lh = c.label.offsetHeight;
    const vw = document.documentElement.clientWidth;
    const above = r.top - pad - GAP - lh >= 0;
    const left = Math.max(4, Math.min(vw - lw - 4, r.left + r.width / 2 - lw / 2));
    Object.assign(c.label.style, { left: `${left}px`,
      top: `${above ? r.top - pad - GAP - lh : r.bottom + pad + GAP}px` });
  }

  let frame = 0;
  function follow() {
    callouts.forEach(place);
    frame = callouts.size ? requestAnimationFrame(follow) : 0;
  }

  const api = {
    host,
    /** Shows the caption, replacing the one shown; an empty text takes it away. */
    narrate(text) {
      if (text) caption.textContent = text;
      caption.classList.toggle('on', !!text);
    },
    /** Shows a callout on the element, under the id given, until it is removed. */
    annotate(element, id, text) {
      api.remove(id);
      const box = document.createElement('div');
      box.className = 'box';
      const label = document.createElement('div');
      label.className = 'label';
      label.textContent = text;
      if (!text) label.style.display = 'none';
      root.append(box, label);
      const c = { element, box, label, text };
      callouts.set(id, c);
      place(c);
      if (!frame) frame = requestAnimationFrame(follow);
    },
    /** Takes the callout with the id away; nothing if it is not shown. */
    remove(id) {
      const c = callouts.get(id);
      if (!c) return;
      c.box.remove();
      c.label.remove();
      callouts.delete(id);
    },
    /** Takes every callout away. */
    clear() {
      [...callouts.keys()].forEach(api.remove);
    },
    /** What is shown, for the module's own tests. */
    state() {
      return {
        caption: caption.classList.contains('on') ? caption.textContent : null,
        callouts: [...callouts.values()].map((c) => ({ text: c.text, shown: !c.box.hidden,
          box: c.box.hidden ? null : (({ left, top, width, height }) => ({ left, top, width, height }))(c.box.getBoundingClientRect()) })),
      };
    },
  };
  Object.defineProperty(window, KEY, { value: api, configurable: true });
  return api;
})
