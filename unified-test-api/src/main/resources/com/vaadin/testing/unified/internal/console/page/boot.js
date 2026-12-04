// Before the page's own style, which wins where both style the same thing. The page stays hidden until its components
// are defined, so that nothing is clicked or read before it is one (ADR 0030). Without the CDN, the page says so
// instead of showing components that never render: at once when a file fails, after 20 s when the CDN doesn't answer.
// A classic script, run before the rest of the page is read; the page's own components follow the Vaadin ones.
(function () {
  'use strict';
  var loaded = false, failed = false;
  document.documentElement.classList.add('loading');
  function noCdn(show) {
    function apply() {
      document.documentElement.classList.remove('loading');
      document.body.classList.toggle('no-cdn', show);
      document.getElementById('no-cdn').hidden = !show;
    }
    if (document.body) apply(); else document.addEventListener('DOMContentLoaded', apply);
  }
  function unreachable() { failed = true; noCdn(true); }
  var slow = setTimeout(function () { if (!loaded) noCdn(true); }, 20000);
  // the theme's stylesheet, after this script in the head: its error doesn't bubble, so it is caught on its way down
  document.addEventListener('error', function (e) {
    if (e.target && e.target.id === 'theme') unreachable();
  }, true);
  Promise.all([
    '@vaadin/badge/vaadin-badge.js',
    '@vaadin/button/vaadin-button.js',
    '@vaadin/checkbox/vaadin-checkbox.js',
    '@vaadin/confirm-dialog/vaadin-confirm-dialog.js',
    '@vaadin/details/vaadin-details.js',
    '@vaadin/grid/vaadin-grid.js',
    '@vaadin/icon/vaadin-icon.js',
    '@vaadin/multi-select-combo-box/vaadin-multi-select-combo-box.js',
    '@vaadin/notification/vaadin-notification.js',
    '@vaadin/switch/vaadin-switch.js',
    '@vaadin/tabs/vaadin-tabs.js',
    '@vaadin/tabsheet/vaadin-tabsheet.js',
    '@vaadin/text-area/vaadin-text-area.js',
    '@vaadin/text-field/vaadin-text-field.js'
  ].map(function (module) { return import(module); }))
    .then(function () {
      // a slow CDN that got there after all
      loaded = true;
      clearTimeout(slow);
      // the page's own modules come from the console, not the CDN: their failure is a bug, not the network
      return import('/console/main.js').catch(function (e) { console.error('The console page failed to start', e); });
    }, unreachable)
    .then(function () { if (!failed) noCdn(false); });
}());
