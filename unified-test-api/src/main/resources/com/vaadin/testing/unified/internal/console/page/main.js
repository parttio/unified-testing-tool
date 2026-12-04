// The console page's components, rendered from one state (#933), and the polling that keeps it up to date. Loaded once
// the Vaadin components are defined (boot.js).
import './top-bar.js';
import './scenario.js';
import './held-step.js';
import './tabs.js';
import './unsaved.js';
import { start } from './commands.js';

start();
