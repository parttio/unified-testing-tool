# Spike: Vaadin 8 parity (#927)

Throwaway, never merged. Map: #924.

- `app/`: a Vaadin 8.14.5 copy of `unified-test-demo`'s Profile and Users views (same captions), `jetty:run` on 8088.
- `adapter/`: a minimal Unified API adapter on TestBench 5.4.1 (`unified-test-testbench8`).
- `tests/`: remote copies of `ProfileViewTest` and `GridTest` (`@UnifiedUITest`, navigate by path). One classpath per run:
  `-Pv8` (TestBench 5.4, Vaadin 8 copy), `-Pv25` (Playwright, demo on 8080), `-Pv25-selenium` (TestBench 25).
- `.github/workflows/vaadin8-parity-spike.yml` runs both TestBench sides with the licence key.
