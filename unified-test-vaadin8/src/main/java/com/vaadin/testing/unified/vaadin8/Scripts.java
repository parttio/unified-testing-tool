package com.vaadin.testing.unified.vaadin8;

/** The scripts the Vaadin 8 Testing Tool runs in the page, each one round trip. */
final class Scripts {

    private Scripts() {}

    /** Whitespace runs as one space, stripped; and the text of a node without Vaadin 8's assistive-only parts. */
    private static final String TEXT = """
            const clean = s => s == null ? null : s.replace(/\\s+/g, ' ').trim();
            const textOf = n => {
              if (!n) return null;
              const c = n.cloneNode(true);
              c.querySelectorAll('.v-assistive-device-only, .v-assistive-device-only-label,'
                + ' .v-required-field-indicator, .v-menubar-submenu-indicator').forEach(x => x.remove());
              return clean(c.textContent);
            };
            """;

    /**
     * What the filters compare, of each element in {@code arguments[0]}, in one round trip. A field's label is the
     * caption its {@code aria-labelledby} points at (Vaadin 8 binds captions that way: on the input of a date field
     * or a combo box), a checkbox's the label beside it, a button's text its caption, a notification's its caption
     * and description without the assistive prefix ("Info: "). {@code name} is what Vaadin 8 renders as the
     * accessible name; {@code alt} the alt of the image icon, the first stand-in name (ADR 0034). {@code id} the
     * id the application gave it, not one GWT generated to bind a caption. {@code inside} whether it is inside
     * {@code arguments[1]}, when given.
     */
    static final String FACTS = TEXT + """
            const scope = arguments[1];
            return arguments[0].map(e => {
              const field = e.matches('.v-datefield, .v-filterselect') ? (e.querySelector('input') || e) : e;
              let label = null;
              const ids = field.getAttribute('aria-labelledby');
              if (ids) {
                label = ids.split(/\\s+/).map(id => document.getElementById(id)).filter(Boolean)
                  .map(n => textOf(n.querySelector('.v-captiontext') || n)).join(' ') || null;
              }
              if (label == null && e.classList.contains('v-checkbox')) {
                label = textOf(e.querySelector('label')) || null;
              }
              let text;
              if (e.classList.contains('v-Notification')) {
                text = [...e.querySelectorAll('.v-Notification-caption, .v-Notification-description')]
                  .map(textOf).filter(t => t).join(' ');
              } else if (e.classList.contains('v-button')) {
                text = textOf(e.querySelector('.v-button-caption')) || '';
              } else if (e.tagName === 'INPUT' || e.tagName === 'TEXTAREA') {
                text = '';
              } else {
                text = textOf(e) || '';
              }
              const icon = e.querySelector('img.v-icon');
              const aria = clean(field.getAttribute('aria-label') || e.getAttribute('aria-label'));
              return {label: label, text: text, name: aria || label || text || '',
                alt: icon ? clean(icon.getAttribute('alt')) : null,
                placeholder: field.getAttribute('placeholder'),
                id: e.id && !/^gwt-uid-\\d+$/.test(e.id) ? e.id : null, cls: e.getAttribute('class') || '',
                inside: !scope || (scope !== e && scope.contains(e))};
            });
            """;

    /**
     * The Name Map's names (ADR 0034) of the elements {@code arguments[2]}: {@code arguments[0]} are every
     * candidate of their kind in the page, {@code arguments[1]} the entries, each {@code [name, "css", selector]}
     * or {@code [name, "in", container id, position]}. A selector names the candidate it matches or is inside, or
     * the only candidate inside what it matches; a container and a position the candidate at that position, from
     * 1, among the candidates inside the component with that id, in the page's order. The first entry that names a
     * candidate wins. Returns a name or null for each element.
     */
    static final String NAME_MAP = """
            const all = arguments[0], entries = arguments[1], targets = arguments[2];
            const order = (a, b) => a === b ? 0 : (a.compareDocumentPosition(b) & 4 ? -1 : 1);
            const names = new Map();
            for (const entry of entries) {
              let named = [];
              if (entry[1] === 'css') {
                let matched = [];
                try { matched = [...document.querySelectorAll(entry[2])]; } catch (e) { matched = []; }
                for (const m of matched) {
                  const own = all.filter(c => c === m || c.contains(m));
                  if (own.length) {
                    named.push(own[own.length - 1]);
                  } else {
                    const inside = all.filter(c => m.contains(c));
                    if (inside.length === 1) named.push(inside[0]);
                  }
                }
              } else {
                const container = document.getElementById(entry[2]);
                const inside = container ? all.filter(c => container !== c && container.contains(c)).sort(order) : [];
                const at = inside[entry[3] - 1];
                if (at) named.push(at);
              }
              for (const c of named) {
                if (!names.has(c)) names.set(c, entry[0]);
              }
            }
            return targets.map(t => names.has(t) ? names.get(t) : null);
            """;

    /**
     * The tooltips of the elements {@code arguments[0]}, each {@code {text, error}}: its description and its
     * component's error message, {@code ""} when it has none. Without hovering and without waiting (#966): Vaadin 8
     * keeps one tooltip in the page, moved off it while closed, and fills it with the tooltip of the component under
     * the pointer as soon as a {@code mouseover} reaches it, before the open delay. So the script empties the tooltip,
     * sends the element a {@code mouseover} and a {@code mousemove}, reads what Vaadin 8 put in, and sends a
     * {@code mouseout}. A last {@code mouseover} on the UI, which has no tooltip, cancels the opening: the tooltip
     * never shows and the pointer doesn't move. Returns null when the page has no Vaadin 8 tooltip.
     */
    static final String TOOLTIPS = TEXT + """
            const tip = document.querySelector('.v-tooltip');
            const text = tip && tip.querySelector('.v-tooltip-text');
            const error = tip && tip.querySelector('.v-errormessage');
            if (!text || !error) return null;
            const fire = (e, type, related) => {
              const r = e.getBoundingClientRect();
              e.dispatchEvent(new MouseEvent(type, {bubbles: true, cancelable: true, view: window,
                clientX: r.left + 1, clientY: r.top + 1, relatedTarget: related || null}));
            };
            const read = arguments[0].map(e => {
              text.textContent = '';
              error.textContent = '';
              error.style.display = 'none';
              fire(e, 'mouseover');
              fire(e, 'mousemove');
              const result = {text: textOf(text) || '',
                error: error.style.display !== 'none' ? textOf(error) || '' : ''};
              fire(e, 'mouseout', document.body);
              return result;
            });
            // the mouseout leaves the last tooltip's opening pending: the UI, which has no tooltip, cancels it
            const ui = document.querySelector('.v-ui');
            if (ui) {
              fire(ui, 'mouseover');
              fire(ui, 'mousemove');
            }
            text.textContent = ' ';
            return read;
            """;

    /**
     * The date format and locale of the Vaadin 8 date field {@code arguments[0]}, {@code {format, locale}}, or null
     * when they can't be read. Vaadin 8 puts neither in the page: its widget, the element's GWT {@code __listener},
     * holds them, under names the GWT compiler chose. So they are found by their shape: the format is the string of
     * only date pattern letters ({@code yMdEaHhkKmsSG}), quoted text and separators, with a day, a month or a year;
     * the locale the string like {@code en_US}.
     */
    static final String DATE_FORMAT = """
            const w = arguments[0].__listener;
            if (!w) return null;
            const pattern = /^(?:[GyMdEaHkKhmsS]|'[^']*'|[\\s.,:\\/\\-])+$/;
            let format = null, locale = null;
            for (const k in w) {
              const v = w[k];
              if (typeof v !== 'string') continue;
              if (format === null && /[dMy]/.test(v) && pattern.test(v)) {
                format = v;
              } else if (locale === null && /^[a-z]{2,3}(?:_[A-Z]{2})?$/.test(v)) {
                locale = v;
              }
            }
            return format === null ? null : {format: format, locale: locale};
            """;

    /**
     * Where a Vaadin 8 Grid's escalator draws a body row, and which row it is. A row's index is its position in the
     * grid's body: the row's offset, less the heights of the open row details (spacers) above it, in row heights.
     */
    private static final String ROWS = """
            const yOf = r => {
              const m = /translate3d\\([^,]+,\\s*([-\\d.]+)px/.exec(r.style.transform || '');
              return m ? parseFloat(m[1]) : r.offsetTop;
            };
            const spacersOf = g => [...g.querySelectorAll('tbody tr.v-grid-spacer')]
              .map(s => ({el: s, y: yOf(s), h: s.getBoundingClientRect().height})).filter(s => s.h > 0);
            const indexAt = (y, height, spacers) => {
              let above = 0;
              for (const s of spacers) if (s.y < y) above += s.h;
              return Math.round((y - above) / height);
            };
            """;

    /**
     * One page of a Vaadin 8 Grid's rows in one round trip (ADR 0031): {@code arguments[0]} the grid,
     * {@code arguments[1]} the row wanted first, {@code arguments[2]} whether to read ahead. Returns
     * {@code {total, rows, scrolled}}: the rows drawn with their data, each {@code [index, [cell texts], selected]},
     * without a multi-select grid's checkbox column. When the row wanted is not among them, or, reading ahead, the
     * first row after it that isn't, it then scrolls the grid to that row, with {@code scrolled}: the grid loads its
     * rows, which waiting for Vaadin, before the next command, waits for. So reading every row takes one round trip
     * per page.
     */
    static final String GRID_PAGE = TEXT + ROWS + """
            const g = arguments[0], start = arguments[1], ahead = arguments[2];
            const table = g.querySelector('table');
            const headers = g.querySelectorAll('thead tr').length, footers = g.querySelectorAll('tfoot tr').length;
            const total = Math.max(0, Number(table.getAttribute('aria-rowcount')) - headers - footers);
            const firstHeader = g.querySelector('thead tr th');
            const multi = !!(firstHeader && firstHeader.querySelector('input[type=checkbox]'));
            const body = [...g.querySelectorAll('tbody tr.v-grid-row')];
            const height = body.length ? body[0].getBoundingClientRect().height : 0;
            const spacers = spacersOf(g);
            const rows = [];
            body.forEach((r, n) => {
              if (!r.classList.contains('v-grid-row-has-data')) return;
              const index = height > 0 ? indexAt(yOf(r), height, spacers) : n;
              if (index < 0 || index >= total) return;
              rows.push([index, [...r.cells].slice(multi ? 1 : 0).map(c => textOf(c) || ''),
                r.getAttribute('aria-selected') === 'true']);
            });
            if (start < 0 || start >= total) {
              return {total: total, rows: rows, scrolled: false};
            }
            const drawn = new Set(rows.map(r => r[0]));
            let next = start;
            if (drawn.has(start)) {
              if (!ahead) return {total: total, rows: rows, scrolled: false};
              while (drawn.has(next)) next++;
              if (next >= total) return {total: total, rows: rows, scrolled: false};
            }
            const scroller = g.querySelector('.v-grid-scroller-vertical');
            if (!scroller || height <= 0) return {total: total, rows: rows, scrolled: false};
            scroller.scrollTop = next * height;
            scroller.dispatchEvent(new Event('scroll'));
            return {total: total, rows: rows, scrolled: true};
            """;

    /**
     * Every row of the grid {@code arguments[0]}, in one asynchronous script: it reads the rows drawn, scrolls to
     * the first row not read yet, and reads again as soon as the grid draws it, until it has them all or
     * {@code arguments[1]} milliseconds have passed. It calls back with {@code {total, rows: [[cells, selected]],
     * complete}}; when not {@code complete}, the caller reads page by page ({@link #GRID_PAGE}) instead. Waiting in
     * the browser for each page, rather than one round trip per page, makes 100 rows about six times faster.
     */
    static final String GRID_ALL = TEXT + ROWS + """
            const g = arguments[0], budget = arguments[1], done = arguments[arguments.length - 1];
            const t0 = Date.now();
            const table = g.querySelector('table');
            const headers = g.querySelectorAll('thead tr').length, footers = g.querySelectorAll('tfoot tr').length;
            const total = Math.max(0, Number(table.getAttribute('aria-rowcount')) - headers - footers);
            const firstHeader = g.querySelector('thead tr th');
            const multi = !!(firstHeader && firstHeader.querySelector('input[type=checkbox]'));
            const scroller = g.querySelector('.v-grid-scroller-vertical');
            const out = new Array(total);
            let height = 0, last = -1;
            const read = () => {
              const body = [...g.querySelectorAll('tbody tr.v-grid-row')];
              height = body.length ? body[0].getBoundingClientRect().height : 0;
              if (height <= 0) return;
              const spacers = spacersOf(g);
              for (const r of body) {
                if (!r.classList.contains('v-grid-row-has-data')) continue;
                const index = indexAt(yOf(r), height, spacers);
                if (index < 0 || index >= total || out[index] !== undefined) continue;
                out[index] = [[...r.cells].slice(multi ? 1 : 0).map(c => textOf(c) || ''),
                  r.getAttribute('aria-selected') === 'true'];
              }
            };
            const finish = complete => done({total: total, rows: complete ? out : [], complete: complete});
            const step = () => {
              try {
                read();
                let next = 0;
                while (next < total && out[next] !== undefined) next++;
                if (next >= total) { finish(true); return; }
                if (!scroller || height <= 0 || Date.now() - t0 > budget) { finish(false); return; }
                if (next === last) { setTimeout(step, 2); return; }
                last = next;
                scroller.scrollTop = next * height;
                scroller.dispatchEvent(new Event('scroll'));
                setTimeout(step, 0);
              } catch (e) {
                finish(false);
              }
            };
            step();
            """;

    /**
     * The body row element at {@code arguments[1]} of the grid {@code arguments[0]}, drawn with its data, and its
     * cells but a multi-select grid's checkbox, or null when it isn't drawn: what a click or a cell scope acts on.
     * With them, {@code details}: the cell of the row's open details, or null, and {@code shown}: whether the row is
     * in the grid's visible body. Drawn is not shown (#968): the escalator keeps rows above and below the body in the
     * page, clipped. A row not shown is scrolled to, at the body's top or bottom edge, whichever is nearer. The
     * escalator moves its rows on the next animation frame, so the caller reads the row again until it is shown. The
     * scroll position is worked out from the row's offset in the body, not from where it is drawn now, so reading it
     * again before the escalator has moved scrolls to the same place. A row taller than the body is shown when its
     * top is; one the grid can't scroll any further to is shown as well as it can be once the escalator has drawn it.
     */
    static final String GRID_ROW = ROWS + """
            const g = arguments[0], index = arguments[1];
            const body = [...g.querySelectorAll('tbody tr.v-grid-row')];
            const height = body.length ? body[0].getBoundingClientRect().height : 0;
            const spacers = spacersOf(g);
            // whether the row is in the visible body, between the header and the footer; if not, scrolls to it
            const show = r => {
              const wrapper = g.querySelector('.v-grid-tablewrapper');
              const scroller = g.querySelector('.v-grid-scroller-vertical');
              if (!wrapper) return true;
              const w = wrapper.getBoundingClientRect(), box = r.getBoundingClientRect();
              const head = g.querySelector('thead'), foot = g.querySelector('tfoot');
              const across = g.querySelector('.v-grid-scroller-horizontal');
              let top = w.top, bottom = w.bottom;
              if (head && head.rows.length) top = Math.max(top, head.getBoundingClientRect().bottom);
              if (foot && foot.rows.length) bottom = Math.min(bottom, foot.getBoundingClientRect().top);
              if (across && across.offsetHeight > 0 && getComputedStyle(across).display !== 'none') {
                bottom = Math.min(bottom, across.getBoundingClientRect().top);
              }
              const visible = bottom - top;
              // a pixel's tolerance: the escalator draws at fractions of pixels, and keeps the last row a pixel low
              if (box.top >= top - 1 && (box.bottom <= bottom + 1 || box.height > visible)
                  && box.top <= bottom) return true;
              if (!scroller || visible <= 0) return true;
              const y = yOf(r), at = scroller.scrollTop;
              let target = at;
              if (y < at || box.height > visible) target = y;
              else if (y + box.height > at + visible) target = y + box.height - visible;
              if (Math.abs(target - at) >= 0.5) {
                scroller.scrollTop = target;
                if (Math.abs(scroller.scrollTop - at) >= 0.5) {
                  scroller.dispatchEvent(new Event('scroll'));
                  return false;
                }
              }
              // scrolled as far as it goes: shown as well as it can be, once the escalator has drawn it there
              return Math.abs(box.top - (top + y - scroller.scrollTop)) < 1;
            };
            const firstHeader = g.querySelector('thead tr th');
            const multi = !!(firstHeader && firstHeader.querySelector('input[type=checkbox]'));
            for (let n = 0; n < body.length; n++) {
              const r = body[n];
              if (!r.classList.contains('v-grid-row-has-data')) continue;
              const i = height > 0 ? indexAt(yOf(r), height, spacers) : n;
              if (i === index) {
                const cells = [...r.cells];
                // the row's details are drawn right below it
                const below = spacers.find(s => height > 0 && indexAt(s.y, height, spacers) - 1 === index);
                return {row: r, checkbox: multi ? cells[0].querySelector('input[type=checkbox]') : null,
                  cells: cells.slice(multi ? 1 : 0), details: below ? below.el.cells[0] || below.el : null,
                  shown: show(r)};
              }
            }
            return null;
            """;

    /**
     * The header cells of a Vaadin 8 Grid's first header row, without a multi-select grid's checkbox column: their
     * texts and elements, how each is sorted ({@code asc}, {@code desc}, or {@code ""}) and whether it sorts, and
     * the select-all checkbox.
     */
    static final String GRID_HEADERS = TEXT + """
            const g = arguments[0];
            const row = g.querySelector('thead tr');
            if (!row) return {texts: [], cells: [], sorted: [], sortable: [], selectAll: null};
            const cells = [...row.querySelectorAll('th')];
            const selectAll = cells.length ? cells[0].querySelector('input[type=checkbox]') : null;
            const own = selectAll ? cells.slice(1) : cells;
            return {texts: own.map(th => textOf(th) || ''), cells: own,
              sorted: own.map(th => th.classList.contains('sort-asc') ? 'asc'
                : th.classList.contains('sort-desc') ? 'desc' : ''),
              sortable: own.map(th => th.classList.contains('sortable')), selectAll: selectAll};
            """;

    /**
     * Whether a grid cell's spot is free of interactive content: the first of the cells {@code arguments[0]} whose
     * content has no widget, link, input or focusable element, or null.
     */
    static final String FREE_CELL = """
            return arguments[0].find(c => !c.querySelector('.v-widget, a, input, button, select, textarea,'
              + ' [tabindex]')) || null;
            """;

    /** The element's box in the viewport and the viewport's size, or null when it is gone or not shown. */
    static final String TARGET_BOX = """
            const e = arguments[0];
            if (!e.isConnected || !e.checkVisibility()) return null;
            const r = e.getBoundingClientRect();
            return [r.left, r.top, r.width, r.height, innerWidth, innerHeight];""";

    // ---------------------------------------------------------------- menus, tabs, selections

    /**
     * The items of a Vaadin 8 menu ({@code arguments[0]}: the menu bar, or an open submenu), each
     * {@code {item, name, enabled, popup}}: its element, its Item Name (its caption, or its {@code aria-label}
     * when it shows none), whether a user can click it, and whether it opens a submenu.
     */
    static final String MENU_ITEMS = TEXT + """
            return [...arguments[0].children].filter(i => i.classList.contains('v-menubar-menuitem')
                && !i.classList.contains('v-menubar-separator') && getComputedStyle(i).display !== 'none')
              .map(i => ({item: i, name: textOf(i.querySelector('.v-menubar-menuitem-caption'))
                  || clean(i.getAttribute('aria-label')) || '',
                enabled: !i.classList.contains('v-menubar-menuitem-disabled')
                  && i.getAttribute('aria-disabled') !== 'true',
                popup: i.getAttribute('aria-haspopup') === 'true'}));
            """;

    /** The submenus open now, outermost first: each the menu inside a {@code .v-menubar-popup}. */
    static final String OPEN_SUBMENUS = """
            return [...document.querySelectorAll('.v-menubar-popup')]
              .filter(p => p.style.visibility !== 'hidden')
              .map(p => p.querySelector('.v-menubar-submenu')).filter(Boolean);
            """;

    /**
     * The tabs of the tab sheet {@code arguments[0]}, not of one inside it: each {@code {cell, name, selected,
     * enabled}}, the tab's cell, its caption, and whether it is selected and enabled. Hidden tabs are left out.
     */
    static final String TABS = TEXT + """
            const sheet = arguments[0];
            const container = [...sheet.children].find(c => c.classList.contains('v-tabsheet-tabcontainer'));
            if (!container) return [];
            return [...container.querySelectorAll('td.v-tabsheet-tabitemcell')]
              .filter(c => getComputedStyle(c).display !== 'none')
              .map(c => ({cell: c, name: textOf(c.querySelector('.v-captiontext') || c) || '',
                selected: c.classList.contains('v-tabsheet-tabitemcell-selected'),
                enabled: !c.classList.contains('v-tabsheet-tabitemcell-disabled')
                  && c.getAttribute('aria-disabled') !== 'true'}));
            """;

    /**
     * The items a combo box's open suggestion popup lists on its page, without the empty item, and the links to the
     * next and previous pages, each null when not shown; null when no popup is open.
     */
    static final String COMBO_POPUP = TEXT + """
            const popup = document.getElementById('VAADIN_COMBOBOX_OPTIONLIST');
            if (!popup || popup.style.visibility === 'hidden') return null;
            const shown = e => e && getComputedStyle(e).display !== 'none';
            const items = [...popup.querySelectorAll('.gwt-MenuItem')]
              .map(i => ({item: i, name: textOf(i) || ''})).filter(i => i.name !== '');
            const next = popup.querySelector('.v-filterselect-nextpage');
            const previous = popup.querySelector('.v-filterselect-prevpage');
            return {items: items, next: shown(next) ? next : null, previous: shown(previous) ? previous : null};
            """;
}
