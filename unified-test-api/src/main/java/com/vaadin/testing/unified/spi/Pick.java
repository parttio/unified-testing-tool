package com.vaadin.testing.unified.spi;

/**
 * Pick in browser (#903): the Unified Console page's way from a component a person sees on the replayed page to its
 * row in the Page now grid. Shipped by the core and run unchanged by every browser adapter in
 * {@link AdapterSession#startPick}, {@link AdapterSession#picked} and {@link AdapterSession#stopPick}.
 * <p>
 * While it picks, a transparent layer covers the page in the top layer (a manual popover), so it is over a dialog
 * too. Hovering outlines the listed component under the pointer, with its kind and name; a click picks it, and Esc
 * cancels. The layer takes every pointer event, and a listener on the window stops it in its capture phase, so
 * neither the application's components nor its document-level listeners (an overlay's outside click) see the
 * click: picking is not a hand action (ADR 0026). Only listeners the application put on the window itself, in
 * capture, before the pick started, run before it. Only the components it is given can be
 * picked: a click on anything else picks the nearest of them around it, or nothing.
 */
public final class Pick {
    private Pick() {
    }

    /** The layer's id, which nothing of the application's uses. */
    public static final String ID = "unified-replay-pick";

    /** {@link #STATE} while the person hasn't picked yet. */
    public static final int PICKING = -1;

    /** {@link #STATE} once the person pressed Esc, or when nothing picks any more: the page navigated or was reloaded. */
    public static final int CANCELLED = -2;

    /**
     * A function expression that starts picking, taking {@code {targets, labels}}: the elements that can be picked
     * (null for a row with none), and what the outline names each. Playwright: {@code page.evaluate(START,
     * Map.of("targets", handles, "labels", labels))}; Selenium: {@code executeScript("(" + START + ")({targets:
     * arguments[0], labels: arguments[1]})", elements, labels)}. A pick already going on is stopped first.
     */
    public static final String START = """
            (arg) => {
              const ID = '%1$s';
              if (window.__unifiedPick) { window.__unifiedPick.stop(); }
              const index = new Map();
              (arg.targets || []).forEach((t, i) => { if (t && !index.has(t)) { index.set(t, i); } });
              const labels = arg.labels || [];
              const layer = document.createElement('div');
              layer.id = ID;
              layer.setAttribute('aria-hidden', 'true');
              layer.style.cssText = 'position:fixed;inset:0;margin:0;padding:0;border:0;width:auto;height:auto;'
                + 'max-width:none;max-height:none;overflow:visible;background:transparent;cursor:crosshair;'
                + 'pointer-events:auto;z-index:2147483647;color:#fff;font:600 12px/18px system-ui,sans-serif';
              const box = document.createElement('div');
              box.style.cssText = 'position:fixed;box-sizing:border-box;pointer-events:none;display:none;'
                + 'border:2px solid #1f5fbf;border-radius:3px;background:rgba(31,95,191,.12);box-shadow:0 0 0 1px #fff';
              const tag = document.createElement('span');
              tag.style.cssText = 'position:absolute;left:-2px;bottom:100%%;margin-bottom:4px;padding:1px 6px;'
                + 'border-radius:3px;background:#1f5fbf;white-space:nowrap';
              box.appendChild(tag);
              const hint = document.createElement('div');
              hint.textContent = 'Pick a component · Esc cancels';
              hint.style.cssText = 'position:fixed;top:8px;left:50%%;transform:translateX(-50%%);padding:4px 10px;'
                + 'border-radius:4px;background:rgba(20,30,50,.88);pointer-events:none;white-space:nowrap';
              layer.append(box, hint);
              (document.body || document.documentElement).appendChild(layer);
              if (layer.showPopover) { layer.popover = 'manual'; try { layer.showPopover(); } catch (e) {} }
              // the deepest element under the point, through open shadow roots, the layer aside
              const under = (x, y) => {
                let root = document, hit = null;
                for (let depth = 0; depth < 32; depth++) {
                  const next = Array.from(root.elementsFromPoint(x, y)).find(e => e !== layer && !layer.contains(e));
                  if (!next || next === hit) { break; }
                  hit = next;
                  if (!hit.shadowRoot) { break; }
                  root = hit.shadowRoot;
                }
                return hit;
              };
              // the nearest element that can be picked: the element itself, or one it is inside, across shadow roots
              const pickable = (e) => {
                for (let n = e; n; n = n.parentElement || (n.getRootNode && n.getRootNode().host) || null) {
                  if (index.has(n)) { return n; }
                }
                return null;
              };
              let hovered = null, frame = 0, x = -1, y = -1;
              const aim = () => {
                hovered = x < 0 ? null : pickable(under(x, y));
                tag.textContent = hovered ? (labels[index.get(hovered)] || '') : '';
              };
              const place = () => {
                const r = hovered && hovered.isConnected ? hovered.getBoundingClientRect() : null;
                box.style.display = r && (r.width > 0 || r.height > 0) ? 'block' : 'none';
                if (r) {
                  box.style.left = (r.left - 3) + 'px';
                  box.style.top = (r.top - 3) + 'px';
                  box.style.width = (r.width + 6) + 'px';
                  box.style.height = (r.height + 6) + 'px';
                }
                frame = requestAnimationFrame(place);
              };
              const state = { picked: %2$d };
              // on the window, in capture: before the listeners of the document and of its overlays, which close a
              // dialog or a dropdown on a click outside them
              const stopped = (e) => { e.preventDefault(); e.stopPropagation(); e.stopImmediatePropagation(); };
              const onLayer = (e) => e.target === layer || layer.contains(e.target);
              const blocked = ['pointerdown', 'pointerup', 'mousedown', 'mouseup', 'dblclick', 'auxclick',
                'contextmenu', 'touchstart', 'touchend'];
              const onBlocked = (e) => { if (onLayer(e)) { stopped(e); } };
              const onMove = (e) => { x = e.clientX; y = e.clientY; aim(); };
              const onClick = (e) => {
                if (!onLayer(e)) { return; }
                stopped(e);
                x = e.clientX; y = e.clientY; aim();
                if (hovered) { state.picked = index.get(hovered); hide(); }
              };
              const onKey = (e) => {
                if (e.key === 'Escape') { stopped(e); state.picked = %3$d; hide(); }
              };
              const onScroll = () => { if (x >= 0) { aim(); } };
              const hide = () => {
                cancelAnimationFrame(frame);
                layer.removeEventListener('pointermove', onMove, true);
                window.removeEventListener('click', onClick, true);
                blocked.forEach(t => window.removeEventListener(t, onBlocked, true));
                window.removeEventListener('keydown', onKey, true);
                window.removeEventListener('scroll', onScroll, true);
                layer.remove();
              };
              layer.addEventListener('pointermove', onMove, true);
              window.addEventListener('click', onClick, true);
              blocked.forEach(t => window.addEventListener(t, onBlocked, true));
              window.addEventListener('keydown', onKey, true);
              window.addEventListener('scroll', onScroll, true);
              state.stop = () => { hide(); if (window.__unifiedPick === state) { delete window.__unifiedPick; } };
              window.__unifiedPick = state;
              place();
              return true;
            }
            """.formatted(ID, PICKING, CANCELLED);

    /**
     * A function expression, taking nothing, that answers where the pick is: {@link #PICKING}, {@link #CANCELLED},
     * or the index of the target the person picked.
     */
    public static final String STATE = """
            () => window.__unifiedPick ? window.__unifiedPick.picked : %d
            """.formatted(CANCELLED);

    /** A function expression, taking nothing, that stops picking and takes the layer away; nothing when none. */
    public static final String STOP = """
            () => {
              if (window.__unifiedPick) { window.__unifiedPick.stop(); }
              return true;
            }
            """;
}
