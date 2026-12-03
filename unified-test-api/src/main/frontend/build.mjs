// Bundles the console page's components and theme into the directory CONSOLE_COMPONENTS_DIR names (Maven gives
// target/classes/…/internal/console, beside console-page.html). One script and one stylesheet, the font inlined,
// so the page loads two files from the console's endpoint and nothing from anywhere else.
import * as esbuild from 'esbuild';
import { createRequire } from 'node:module';

const outdir = process.env.CONSOLE_COMPONENTS_DIR;
if (!outdir) {
  console.error('set CONSOLE_COMPONENTS_DIR to the directory to bundle into');
  process.exit(2);
}

// The console is served from 127.0.0.1, which Vaadin's components take for development mode, where they would send
// usage statistics to vaadin.com. The page must not reach the network: use the package's own opt-out instead.
const optOut = createRequire(import.meta.url).resolve(
  '@vaadin/vaadin-usage-statistics/vaadin-usage-statistics-optout.js');
const noUsageStatistics = {
  name: 'no-usage-statistics',
  setup(build) {
    build.onResolve({ filter: /^@vaadin\/vaadin-usage-statistics\/vaadin-usage-statistics\.js$/ }, () => ({
      path: optOut,
    }));
  },
};

const result = await esbuild.build({
  entryPoints: ['console-components.js', 'console-components.css'],
  outdir,
  bundle: true,
  minify: true,
  format: 'esm',
  target: 'es2022',
  legalComments: 'eof',
  loader: { '.woff2': 'dataurl' },
  plugins: [noUsageStatistics],
  metafile: true,
  logLevel: 'warning',
});
// to standard output, not esbuild's standard error, which Maven would print as errors
for (const [file, { bytes }] of Object.entries(result.metafile.outputs)) {
  console.log(`${file}  ${(bytes / 1024).toFixed(1)} KiB`);
}
