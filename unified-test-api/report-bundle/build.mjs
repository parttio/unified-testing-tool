// Bundles the Unified Report's components and theme (ADR 0039) into unified-test-api's resources, beside the
// report's own page files, where the commit keeps them: Maven copies them and runs no Node.
//
//   npm ci && npm run build
//
// Classic scripts, not modules: Chromium refuses a module script from a page opened as a file://, which is how a
// downloaded report opens. One script and one stylesheet with the font inlined, so the report loads nothing from
// the network.
import * as esbuild from 'esbuild';
import { createRequire } from 'node:module';
import { readFileSync, writeFileSync } from 'node:fs';

const require = createRequire(import.meta.url);
const outdir = new URL('../src/main/resources/com/vaadin/testing/unified/internal/report/', import.meta.url).pathname;
const version = JSON.parse(readFileSync(require.resolve('@vaadin/grid/package.json'), 'utf8')).version;

// The icons the report shows, by their name in Vaadin's icon set; the rest of its 600 stay out of the bundle.
const ICONS = ['angle-down', 'angle-up', 'arrow-left', 'copy-o', 'folder-open-o', 'lightbulb', 'play', 'search'];

// Opened from a file:// or 127.0.0.1, the components take the page for development mode, where they would send
// usage statistics to vaadin.com: the package's own opt-out instead.
const optOut = require.resolve('@vaadin/vaadin-usage-statistics/vaadin-usage-statistics-optout.js');
const noUsageStatistics = {
  name: 'no-usage-statistics',
  setup(build) {
    build.onResolve({ filter: /^@vaadin\/vaadin-usage-statistics\/vaadin-usage-statistics\.js$/ }, () => ({
      path: optOut,
    }));
  },
};

// A `vaadin` iconset of ICONS only, cut from @vaadin/icons.
const iconset = readFileSync(require.resolve('@vaadin/icons/vaadin-iconset.js'), 'utf8');
const shapes = ICONS.map((name) => {
  const match = iconset.match(new RegExp(`<g id="vaadin:${name}">[\\s\\S]*?</g>`));
  if (!match) {
    throw new Error(`no icon vaadin:${name} in @vaadin/icons ${version}`);
  }
  return match[0];
});
const someIcons = {
  name: 'some-icons',
  setup(build) {
    build.onResolve({ filter: /^report-icons$/ }, () => ({ path: 'report-icons', namespace: 'report-icons' }));
    build.onLoad({ filter: /.*/, namespace: 'report-icons' }, () => ({
      resolveDir: new URL('.', import.meta.url).pathname,
      contents: `import { Iconset } from '@vaadin/icon/vaadin-iconset.js';
const template = document.createElement('template');
template.innerHTML = ${JSON.stringify(`<svg><defs>${shapes.join('')}</defs></svg>`)};
Iconset.register('vaadin', 16, template);`,
    }));
  },
};

const result = await esbuild.build({
  stdin: {
    contents: `import './report-components.js'; import 'report-icons';`,
    resolveDir: new URL('.', import.meta.url).pathname,
    sourcefile: 'report-entry.js',
  },
  outfile: outdir + 'vaadin-components.js',
  bundle: true,
  minify: true,
  format: 'iife',
  target: 'es2022',
  legalComments: 'eof',
  banner: { js: `/* Vaadin web components ${version} for the Unified Report: unified-test-api/report-bundle */` },
  plugins: [noUsageStatistics, someIcons],
  metafile: true,
  logLevel: 'warning',
});
// the live mode's bundle (#1036): the report's components, the held step's, and Lit; served from the jar only
const live = await esbuild.build({
  stdin: {
    contents: `import './live-components.js'; import 'report-icons';`,
    resolveDir: new URL('.', import.meta.url).pathname,
    sourcefile: 'live-entry.js',
  },
  outfile: outdir + 'live-components.js',
  bundle: true,
  minify: true,
  format: 'iife',
  target: 'es2022',
  legalComments: 'eof',
  banner: { js: `/* Vaadin web components ${version} and Lit for the Unified Report's live mode: unified-test-api/report-bundle */` },
  plugins: [noUsageStatistics, someIcons],
  metafile: true,
  logLevel: 'warning',
});
const css = await esbuild.build({
  entryPoints: ['report-components.css'],
  outfile: outdir + 'aura.css',
  bundle: true,
  minify: true,
  legalComments: 'eof',
  banner: { css: `/* Aura ${version} for the Unified Report: unified-test-api/report-bundle */` },
  loader: { '.woff2': 'dataurl' },
  metafile: true,
  logLevel: 'warning',
});
for (const [file, { bytes }] of Object.entries({ ...result.metafile.outputs, ...live.metafile.outputs, ...css.metafile.outputs })) {
  console.log(`${file.replace(/.*\/report\//, '')}  ${(bytes / 1024).toFixed(1)} KiB`);
}
