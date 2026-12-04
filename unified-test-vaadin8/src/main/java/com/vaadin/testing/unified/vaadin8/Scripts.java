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
                + ' .v-required-field-indicator').forEach(x => x.remove());
              return clean(c.textContent);
            };
            """;

    /**
     * What the filters compare, of each element in {@code arguments[0]}, in one round trip. A field's label is the
     * caption its {@code aria-labelledby} points at (Vaadin 8 binds captions that way), a button's text its caption,
     * a notification's its caption and description without the assistive prefix ("Info: "). {@code name} is what
     * Vaadin 8 renders as the accessible name; {@code alt} the alt of the image icon, the first stand-in name
     * (ADR 0034). {@code inside} whether it is inside {@code arguments[1]}, when given.
     */
    static final String FACTS = TEXT + """
            const scope = arguments[1];
            return arguments[0].map(e => {
              let label = null;
              const ids = e.getAttribute('aria-labelledby');
              if (ids) {
                label = ids.split(/\\s+/).map(id => document.getElementById(id)).filter(Boolean)
                  .map(n => textOf(n.querySelector('.v-captiontext') || n)).join(' ') || null;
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
              const aria = clean(e.getAttribute('aria-label'));
              return {label: label, text: text, name: aria || label || text || '',
                alt: icon ? clean(icon.getAttribute('alt')) : null,
                placeholder: e.getAttribute('placeholder'), id: e.id || null, cls: e.getAttribute('class') || '',
                inside: !scope || (scope !== e && scope.contains(e))};
            });
            """;

    /**
     * The tooltip Vaadin 8 shows now, as {@code {text, error}}, or null while none is shown: a closed tooltip is
     * moved off the page and emptied.
     */
    static final String TOOLTIP = TEXT + """
            const t = document.querySelector('.v-tooltip');
            if (!t || parseFloat(t.style.left) < -1000 || parseFloat(t.style.top) < -1000) return null;
            const text = t.querySelector('.v-tooltip-text');
            const error = t.querySelector('.v-errormessage');
            const shown = error && getComputedStyle(error).display !== 'none';
            const result = {text: text ? textOf(text) || '' : '', error: shown ? textOf(error) || '' : ''};
            return result.text || result.error ? result : null;
            """;

    /**
     * One page of a Vaadin 8 Grid's rows in one round trip (ADR 0031): {@code arguments[0]} the grid,
     * {@code arguments[1]} the row wanted first, {@code arguments[2]} whether to read ahead. Returns
     * {@code {total, rows, scrolled}}: the rows drawn with their data, each {@code [index, [cell texts], selected]},
     * without a multi-select grid's checkbox column. When the row wanted is not among them, or, reading ahead, the
     * first row after it that isn't, it then scrolls the grid to that row, with {@code scrolled}: the grid loads its
     * rows, which waiting for Vaadin, before the next command, waits for. So reading every row takes one round trip
     * per page. A row's index is its position in the grid's body, which Vaadin 8's escalator gives each row it draws.
     */
    static final String GRID_PAGE = TEXT + """
            const g = arguments[0], start = arguments[1], ahead = arguments[2];
            const table = g.querySelector('table');
            const headers = g.querySelectorAll('thead tr').length, footers = g.querySelectorAll('tfoot tr').length;
            const total = Math.max(0, Number(table.getAttribute('aria-rowcount')) - headers - footers);
            const firstHeader = g.querySelector('thead tr th');
            const multi = !!(firstHeader && firstHeader.querySelector('input[type=checkbox]'));
            const body = [...g.querySelectorAll('tbody tr.v-grid-row')];
            const height = body.length ? body[0].getBoundingClientRect().height : 0;
            const rows = [];
            body.forEach((r, n) => {
              if (!r.classList.contains('v-grid-row-has-data')) return;
              const m = /translate3d\\([^,]+,\\s*([-\\d.]+)px/.exec(r.style.transform || '');
              const index = height > 0 ? Math.round((m ? parseFloat(m[1]) : r.offsetTop) / height) : n;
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
    static final String GRID_ALL = TEXT + """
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
              for (const r of body) {
                if (!r.classList.contains('v-grid-row-has-data')) continue;
                const m = /translate3d\\([^,]+,\\s*([-\\d.]+)px/.exec(r.style.transform || '');
                const index = Math.round((m ? parseFloat(m[1]) : r.offsetTop) / height);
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
     */
    static final String GRID_ROW = """
            const g = arguments[0], index = arguments[1];
            const body = [...g.querySelectorAll('tbody tr.v-grid-row')];
            const height = body.length ? body[0].getBoundingClientRect().height : 0;
            const firstHeader = g.querySelector('thead tr th');
            const multi = !!(firstHeader && firstHeader.querySelector('input[type=checkbox]'));
            for (let n = 0; n < body.length; n++) {
              const r = body[n];
              if (!r.classList.contains('v-grid-row-has-data')) continue;
              const m = /translate3d\\([^,]+,\\s*([-\\d.]+)px/.exec(r.style.transform || '');
              const i = height > 0 ? Math.round((m ? parseFloat(m[1]) : r.offsetTop) / height) : n;
              if (i === index) {
                const cells = [...r.cells];
                return {row: r, checkbox: multi ? cells[0].querySelector('input[type=checkbox]') : null,
                  cells: cells.slice(multi ? 1 : 0)};
              }
            }
            return null;
            """;

    /**
     * The header cells of a Vaadin 8 Grid's first header row, without a multi-select grid's checkbox column: their
     * texts and elements, and the select-all checkbox.
     */
    static final String GRID_HEADERS = TEXT + """
            const g = arguments[0];
            const row = g.querySelector('thead tr');
            if (!row) return {texts: [], cells: [], selectAll: null};
            const cells = [...row.querySelectorAll('th')];
            const selectAll = cells.length ? cells[0].querySelector('input[type=checkbox]') : null;
            const own = selectAll ? cells.slice(1) : cells;
            return {texts: own.map(th => textOf(th) || ''), cells: own, selectAll: selectAll};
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
}
