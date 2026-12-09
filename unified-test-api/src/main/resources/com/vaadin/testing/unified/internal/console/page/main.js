// The console page's components, rendered from one state (#933), and the polling that keeps it up to date. Loaded once
// the page's scripts before it, the Vaadin components and Lit, have run (live.html).
import './top-bar.js';
import './scenario.js';
import './held-step.js';
import './tabs.js';
import './unsaved.js';
import { start } from './commands.js';

start();

// Beside the application's browser, at about 700 px, the report's side panel would close into an overlay and hide the
// steps: below 830 px they leave it and stack above the held step instead (#894).
const narrow = matchMedia('(max-width: 830px)');
function place() {
  const app = document.getElementById('app'), steps = document.getElementById('scenario');
  const stacked = narrow.matches;
  document.body.classList.toggle('stacked', stacked);
  if (stacked) {
    steps.removeAttribute('slot');
    app.insertBefore(steps, document.getElementById('main'));
    app.drawerOpened = false;
  } else {
    steps.setAttribute('slot', 'drawer');
    app.drawerOpened = true;
  }
}
narrow.addEventListener('change', place);
place();
