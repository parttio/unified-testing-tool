// The Vaadin web components the Unified Report uses (ADR 0039), and only those: every import grows the jar and
// every evidence directory. The icons are not imported here: build.mjs copies the ones ICONS names.
import '@vaadin/app-layout';
import '@vaadin/app-layout/vaadin-drawer-toggle.js';
import '@vaadin/badge';
import '@vaadin/button';
import '@vaadin/details';
import '@vaadin/grid';
import '@vaadin/icon';
import '@vaadin/side-nav';
import '@vaadin/text-field';
