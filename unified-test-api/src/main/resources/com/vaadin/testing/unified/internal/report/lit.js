// Lit for the Unified Report's live mode (#1036), as the modules of a Replay's console import it: `lit`, and the two
// directives they use, through the page's import map. live-components.js defines it, the one Lit the Vaadin
// components render with, so nothing is loaded twice.
const lit = window.UnifiedLit;
export const { LitElement, html, nothing, render, repeat, styleMap } = lit;
