package com.vaadin.testing.unified.spi;

/**
 * The live spotlight of a Replay's held step's target (#763, #778), shipped by the core and run unchanged by every
 * browser adapter in {@link AdapterSession#spotlight} and {@link AdapterSession#clearSpotlight}. It looks as the
 * report's spotlight does (ADR 0010): everything outside the target dimmed, an accent outline and a white halo. The
 * report's screenshots are never changed by it: it is drawn only while a Replay holds the page, and taken away
 * before anything runs on the page again.
 * <p>
 * The box lets every event through, follows the element as the page scrolls or changes, and sits in the top layer
 * (a manual popover), so it shows over a dialog too.
 */
public final class Spotlight {
    private Spotlight() {
    }

    /** The element's id, which nothing of the application's uses. */
    public static final String ID = "unified-replay-spotlight";

    /**
     * A function expression that takes the target element and spotlights it. Playwright:
     * {@code locator.evaluate(SHOW)}; Selenium: {@code executeScript("(" + SHOW + ")(arguments[0])", element)}.
     */
    public static final String SHOW = """
            (target) => {
              const old = document.getElementById('%1$s');
              if (old) { old.__unifiedStop && old.__unifiedStop(); old.remove(); }
              const box = document.createElement('div');
              box.id = '%1$s';
              box.setAttribute('aria-hidden', 'true');
              box.style.cssText = 'position:fixed;margin:0;padding:0;inset:auto;overflow:visible;background:none;'
                + 'pointer-events:none;z-index:2147483647;box-sizing:border-box;border:2px solid #1f5fbf;'
                + 'border-radius:3px;box-shadow:0 0 0 1px #fff,0 0 0 9999px rgba(0,0,0,.38);transition:none';
              const tag = document.createElement('span');
              tag.textContent = 'held step';
              tag.style.cssText = 'position:absolute;left:100%%;top:-2px;margin-left:6px;padding:1px 6px;'
                + 'border-radius:3px;background:#1f5fbf;color:#fff;font:600 11px/16px system-ui,sans-serif;'
                + 'white-space:nowrap';
              box.appendChild(tag);
              (document.body || document.documentElement).appendChild(box);
              if (box.showPopover) { box.popover = 'manual'; try { box.showPopover(); } catch (e) {} }
              const r0 = target.getBoundingClientRect();
              if (r0.bottom < 0 || r0.top > innerHeight || r0.right < 0 || r0.left > innerWidth) {
                target.scrollIntoView({ block: 'center', inline: 'nearest' });
              }
              let frame = 0;
              const place = () => {
                const r = target.getBoundingClientRect();
                const shown = target.isConnected && (r.width > 0 || r.height > 0);
                box.style.visibility = shown ? 'visible' : 'hidden';
                box.style.left = (r.left - 3) + 'px';
                box.style.top = (r.top - 3) + 'px';
                box.style.width = (r.width + 6) + 'px';
                box.style.height = (r.height + 6) + 'px';
                frame = requestAnimationFrame(place);
              };
              box.__unifiedStop = () => cancelAnimationFrame(frame);
              place();
              return true;
            }
            """.formatted(ID);

    /** A function expression, taking nothing, that takes the spotlight away; nothing when there is none. */
    public static final String CLEAR = """
            () => {
              const box = document.getElementById('%1$s');
              if (box) { box.__unifiedStop && box.__unifiedStop(); box.remove(); }
              return true;
            }
            """.formatted(ID);
}
