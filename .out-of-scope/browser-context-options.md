# A hook for Playwright browser context options

The Unified API has no hook to pass Playwright `Browser.NewContextOptions` (user agent, `acceptDownloads`, a default timeout and the like) to the context a Unified UI Test opens.

## Why this is out of scope

Adapters take their settings only through `AdapterContext.configuration()` ([ADR 0008](../docs/adr/0008-adapter-spi-is-test-runner-neutral.md)), as `vaadin.testing.*` settings that mean the same on every Testing Tool. A `NewContextOptions` customiser would be the first Playwright-typed extension point in the API, outside the Escape Hatch, and it would mean nothing on Selenium or Browserless.

What the options are for is mostly covered already:

- The **timeout** and the **viewport** are Unified settings (`vaadin.testing.timeout`, `@Viewport`).
- Listeners on the context or the page (downloads, requests, console) can be added after the context is open, through the Escape Hatch: `page.unwrap(BrowserContext.class)` / `page.unwrap(Page.class)`, under `@RequiresTestingTool(PLAYWRIGHT)`.

The reporter of #679 rated the impact minor.

## What to do instead

Use the Escape Hatch for listeners. A test that needs an option fixed at context creation (a custom user agent, `acceptDownloads`) keeps that part in raw Playwright behind `@RequiresTestingTool(PLAYWRIGHT)`. If one option turns out to matter on every Testing Tool, propose it as a neutral `vaadin.testing.*` setting in a new issue.

## Prior requests

- #679: "Playwright: no hook to set the browser context options (user agent, downloads, timeout)"
