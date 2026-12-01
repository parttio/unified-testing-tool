# Which parts of test generation can run without a cloud model?

Research for [#821](https://github.com/parttio/unified-testing-tool/issues/821), on the map
[Generated UI regression tests (#819)](https://github.com/parttio/unified-testing-tool/issues/819).

**Question.** Many teams can't send source code to a cloud AI model: they need an on-premises or private model,
sometimes without Docker. Which parts of discovery, spec writing, generation, coverage, keeping tests current and
parity can run with **no model at all** (deterministic code), which need a model, and how well do the model-dependent
parts work with a **local or private model**? How could the `write-unified-ui-tests` skill and its evaluation run
against a local model, what do open-weight models do on Java test writing, and what hardware does a run need?

Researched 2026-12-01 against `parttio/unified-testing-tool@5198a89e` and its open issues as of that day. External
pages were read on 2026-12-01; each is cited with its own publication or "last updated" date where it shows one.
Nothing was run: no local model was installed and no evaluation was run for this note.

Labels: a **fact** has a source (a file path at the commit above, an issue or a URL). **[opinion]** marks this
note's reasoning.

## Answer in short

1. **Most of the pipeline is, or can be, deterministic.** What exists today needs no model: the Findable View
   (`describe()`), User Steps, Migration Recipes, `ApplyDidYouMean`, `CompareRuns`, and both skill evaluations'
   scoring. The planned pieces are designed without one: the Unified Recorder (#215: "No AI is involved"), the
   Explorer (#726, a seeded walk), coverage in user terms (#292, "with no cloud"), scenarios for a changed view
   (#728). These are prototypes or ideas, not shipped code.
2. **A model is needed for one thing: turning intent into a scenario and a test.** Writing a test from a prose
   scenario (the skill), drafting the readable spec from what discovery found, resolving Migration Markers, and
   repairing a test when the application changed in a way `Did you mean` can't explain. A person can do each of
   these instead, with the deterministic tools as help.
3. **Running these with a local model is technically possible today, and unmeasured.** Ollama serves an
   Anthropic-compatible API and documents pointing Claude Code at it; vLLM serves `/v1/messages` too; OpenCode
   reads `.claude/skills` and discovers Ollama, LM Studio and vLLM servers. But Anthropic "doesn't support routing
   Claude Code to non-Claude models through any gateway". No published evaluation measures open-weight models on
   writing UI tests in Java. The nearest ones show a clear gap to frontier models: Aider's polyglot benchmark
   (includes Java) puts the top open-weight models at 59–74% against 83–88% for the top proprietary ones, and
   gpt-oss-120b at 41.8%; a 2024 study of 7B–34B open code models writing JUnit tests for Defects4J found 38–49% of
   test classes compiling, mostly through hallucinated symbols.
4. **Hardware is a workstation GPU to a single data-centre GPU, no Docker needed.** gpt-oss-20b "only requires
   16GB" of memory, gpt-oss-120b runs "within 80GB"; Qwen3-Coder 30B (3.3B active) is a 19GB download in Ollama.
   Ollama gives a 4k-token context below 24 GiB of VRAM by default and asks for at least 64k for coding agents, so
   the context, not the weights, sets the memory. Ollama installs from a script or tarball with systemd.
5. **[opinion]** The spike should make discovery, coverage, keeping current and parity model-free, and keep the
   model to writing the test from an approved scenario, behind a compiler, the style rules and two Testing Tools,
   which catch the hallucinations the studies report. Evaluate a local model by making the writing evaluation's agent
   command a parameter and running it unchanged.

## What the project has, and whether it needs a model

| Piece | State on 2026-12-01 | Model? | Source |
|---|---|---|---|
| Findable View, `describe()` | shipped | no: a text view of the component tree | `GLOSSARY.md` "Findable View"; `docs/guide/finding-components.md` |
| User Steps, `user-steps.txt/json`, `summary.json` | shipped | no | `docs/guide/for-agents.md` |
| Migration Recipes | shipped | no: OpenRewrite; leaves a Migration Marker where it can't convert | `GLOSSARY.md` "Migration Recipe", "Migration Marker" |
| `resolve-migration-markers` skill | shipped | yes: an AI Agent resolves the markers | `unified-test-rewrite/src/main/resources/META-INF/unified/skills/resolve-migration-markers/SKILL.md` |
| `ApplyDidYouMean` | shipped | no: an OpenRewrite recipe applying each failure's `Did you mean` | `docs/guide/reports-and-failures.md#applying-it` |
| `CompareRuns` | shipped | no: two runs compared step by step | #819 notes; `docs/spec/12-readable-tests.md` |
| `write-unified-ui-tests` skill | shipped | yes: an AI Agent writes the test | `docs/guide/for-agents.md` ("no network service, no model of ours": the model is the user's agent) |
| Skill evaluations | shipped | the agent run needs a model (`claude -p`); the scoring doesn't | `unified-test-rewrite/skill-eval/README.md`, `.../writing/README.md`, `scripts/eval-writing-skill.sh` L82–85 |
| Unified Recorder | prototype issue | no: "capture, locator choice and code writing are rule-based" | #215 |
| Explorer, Invariants | prototype issue | no: seeded random walk, shrinking; invariants written by people ("agents proposing invariants" is an option) | #726, #733 |
| Live session | prototype issue | the session is deterministic; the agent driving it is a model | #288 |
| Coverage in user terms | idea | no: from `user-steps.json` and the route registry | #292 |
| Scenarios for a changed view, edit hook | ideas | no | #728, #293 |

## Generation steps

Steps as #819 lists them. "Deterministic" means code that gives the same output for the same input, with no model.

| Step | Deterministic today / possible? | Needs a model? | Works with a local model? (evidence) |
|---|---|---|---|
| **Discovery** | Partly today: `describe()` lists what a test can find on a view it navigated to. Possible: routes from Flow's route registry (Browserless already reads routes: `BrowserlessLinks.java`, `BrowserlessSession.java`), the Explorer's walk reaching dialogs and states (#726), the Recorder capturing a person's flow (#215). | No for *what is there*. Yes for *what the behaviour means* (which flows matter, what the user is trying to do), unless a person says it. | Unmeasured. The model's input would be deterministic text (Findable View, routes, view source), which suits a small context. #725 plans to score the Findable View's effect on an agent, for a cloud model. |
| **Spec** (readable, signed off) | Possible as a skeleton: one entry per route and per recorded or explored flow, with the User Steps as text. No spec format exists yet (#819: prototype it). | Yes to write expected outcomes in prose from code; no if a person writes or edits them, or records them (#215). | Unmeasured. Summarising known steps into prose is a short-context task [opinion: the easiest step for a small model]. |
| **Generation** (tests from the spec) | Yes for recorded or explored flows: the Recorder (#215) and the live session's `export` (#288) write the test from steps, rule-based. From prose: no. | Yes from a prose scenario: the `write-unified-ui-tests` skill. | Runtimes exist (Ollama, vLLM, OpenCode, below). Quality on this task is unmeasured; nearest evidence: 38–49% of open-model JUnit classes compiled ([2406.18181](https://arxiv.org/html/2406.18181v2)), and a polyglot gap of 10–30 points to frontier models ([Aider](https://aider.chat/docs/leaderboards/)). The skill's loop (compile, run on two Testing Tools, style rules) catches invalid tests but costs iterations. |
| **Coverage** | Possible, deterministic: routes no scenario opens and components no User Step touched (#292). Not built. | No. | Not needed. |
| **Keeping current** | Partly today: `ApplyDidYouMean` rewrites lookups whose label changed; Base Run comparison shows changed steps. Possible: scenarios for a changed view (#728), edit hook (#293). | Only when a change isn't a rename: a new field, a changed flow, or deciding whether the test or the application is wrong. | Unmeasured; the same writing skill's "fix" mode. |
| **Parity** (legacy vs migrated) | Yes today: `CompareRuns` compares two runs step by step. Migration Recipes convert existing tests. | Only to resolve Migration Markers the recipes leave (the `resolve-migration-markers` skill), and to judge whether a difference is intended. | Unmeasured; the migration evaluation (`scripts/eval-migration-skill.sh`) could measure it the same way. |

## Running the skill and its evaluation on a local model

How the evaluations call a model today (facts):

- `scripts/eval-writing-skill.sh` L82–85 and `scripts/eval-migration-skill.sh` L61–64 run `claude -p` with
  `--permission-mode acceptEdits` and an `--allowedTools` list. Everything else (scratch worktree, build, compile,
  runs on Browserless and Playwright, `scripts/score_intent.py`, baseline comparison) needs no model.
- The skill is a plain `SKILL.md` installed at `.claude/skills/write-unified-ui-tests/SKILL.md`
  (`docs/guide/for-agents.md`).

Agent runtimes that can use a local model (read 2026-12-01):

| Runtime | What it documents | Source |
|---|---|---|
| Claude Code via a gateway | `ANTHROPIC_BASE_URL` points it at any gateway exposing the Anthropic Messages API (`/v1/messages`); Bedrock and Agent Platform formats too. "Anthropic doesn't endorse, maintain, or audit third-party gateway products, and doesn't support routing Claude Code to non-Claude models through any gateway." | [LLM gateways](https://code.claude.com/docs/en/llm-gateway), [gateway compatibility guide](https://code.claude.com/docs/en/llm-gateway-protocol) |
| Ollama | "Ollama connects Claude Code to local and cloud models through its Anthropic-compatible API": `ANTHROPIC_BASE_URL=http://localhost:11434`, `ANTHROPIC_AUTH_TOKEN=ollama`, empty `ANTHROPIC_API_KEY`. For local models "set a 64k+ context window". "Hosted WebSearch and advanced tool controls are not fully supported." | [Ollama: Claude Code](https://docs.ollama.com/integrations/claude-code) |
| vLLM | Serves OpenAI endpoints and Anthropic `/v1/messages`. Tool calling needs `--enable-auto-tool-choice` and a `--tool-call-parser` per model family (e.g. `qwen3_xml` for Qwen3-Coder; parsers for gpt-oss, Llama, Mistral, DeepSeek, GLM, Kimi-K2 and others). | [vLLM online serving](https://docs.vllm.ai/en/latest/serving/online_serving/), [tool calling](https://docs.vllm.ai/en/latest/features/tool_calling/) |
| OpenCode | Discovers Ollama (`:11434`), LM Studio (`:1234/v1`) and vLLM (`:8000/v1`); other OpenAI-compatible servers as a custom provider. vLLM-discovered models start with tools disabled. Default timeouts (5 min to headers) may need raising on slow hardware. Reads skills from `.claude/skills` as well as `.opencode/skills`. Non-interactive: `opencode run`. | [providers](https://opencode.ai/docs/providers/), [skills](https://opencode.ai/docs/skills/), [CLI](https://opencode.ai/docs/cli/) |

So the skill file works unchanged in both runtimes (a fact for its location; [opinion] its wording names Claude
Code nowhere in its steps, so nothing needs translating). Two routes for the evaluation:

1. **Same script, Claude Code pointed at a local server** (`ANTHROPIC_BASE_URL` to Ollama or vLLM). No script
   change, but outside what Anthropic supports, so a failure may be the bridge rather than the model.
2. **Another agent runtime** (e.g. `opencode run`), by making the agent command a parameter of the script. Its
   model-selection and permission flags were not on the CLI page read; they need checking with `--help`.

## What open-weight models are reported to do

No published evaluation was found of any model, open or not, writing UI tests for a Vaadin or other server-side Java
UI. The nearest evidence:

| Evaluation | What it shows | Source |
|---|---|---|
| Unit test generation, 17 Defects4J Java projects; CodeLlama 7B/13B, Phind-CodeLlama 34B, DeepSeekCoder 6.7B/33B vs GPT-4 and EvoSuite | 38–49% of test classes compiled (GPT-4 ~53%); line coverage 22–37% (GPT-4 40%, EvoSuite 79%). Invalid tests mostly hallucination: unresolved symbols ~31%, parameter mismatch ~17%, abstract instantiation ~10%. These models are from 2023–24 and the setup is not agentic (no compile-and-fix loop). | [arXiv 2406.18181 v2](https://arxiv.org/html/2406.18181v2), revised 2024-09-25 |
| Aider polyglot: 225 Exercism exercises in C++, Go, Java, JavaScript, Python, Rust | Top open-weight: DeepSeek-V3.2-Exp reasoner 74.2%, DeepSeek R1 71.4%, Qwen3 235B 59.6%, Kimi K2 59.1%; gpt-oss-120b 41.8%, Qwen3 32B 40.0%. Top proprietary: 83–88%. Not split by language; the large open models need a server, not a workstation. | [Aider leaderboards](https://aider.chat/docs/leaderboards/), last updated 2025-11-20 |
| Multi-SWE-bench, issue resolving in 7 languages incl. Java, 1,632 instances | IBM reports its open-model agent at 31% on the Java track against 33% for its Claude Sonnet 4.5 agent, and the earlier best open submission at 22.7% (DeepSeek-R1). Self-reported, with inference scaling; the open models are not named. | [arXiv 2504.02605](https://arxiv.org/abs/2504.02605) (2025-04-03); [IBM Research blog](https://research.ibm.com/blog/ibm-software-engineering-agent-tops-the-multi-swe-bench-leaderboard-for-java) (2025-12-08) |
| Model makers' own claims | gpt-oss: "perform strongly on tool use, few-shot function calling"; Qwen3-Coder: "excels in tool calling capabilities", agentic coding. Vendor claims, not measurements on this task. | [gpt-oss](https://openai.com/index/introducing-gpt-oss/), [Qwen3-Coder-30B-A3B](https://huggingface.co/Qwen/Qwen3-Coder-30B-A3B-Instruct) |

[opinion] Three things in this project lower the risk the studies show. The skill's loop compiles and runs the test,
so a hallucinated symbol is caught and fed back, which the 2024 study's single-shot setup lacked. The Unified API is
small and listed in one file (`META-INF/unified/api-reference.md`), so the model has less to guess. And
`Did you mean` names the right lookup on a miss. None of this is measured for a local model.

## Hardware

| Model (examples from the sources, not a recommendation) | Memory | Context | Source |
|---|---|---|---|
| gpt-oss-20b | "only requires 16GB"; 14GB Ollama download | 128K | [OpenAI](https://openai.com/index/introducing-gpt-oss/), [Ollama](https://ollama.com/library/gpt-oss) |
| gpt-oss-120b | "within 80GB", "a single 80 GB GPU"; 65GB download | 128K | same |
| Qwen3-Coder 30B-A3B (3.3B active) | 19GB download; model card suggests lowering context to 32,768 on out-of-memory | 256K | [Ollama](https://ollama.com/library/qwen3-coder), [model card](https://huggingface.co/Qwen/Qwen3-Coder-30B-A3B-Instruct) |
| Qwen3-Coder 480B | 290GB download | 256K | [Ollama](https://ollama.com/library/qwen3-coder) |

- Ollama's default context depends on VRAM: 4k below 24 GiB, 32k for 24–48 GiB, 256k at 48 GiB or more; "agents,
  and coding tools should be set to at least 64000 tokens", via `OLLAMA_CONTEXT_LENGTH`
  ([context length](https://docs.ollama.com/context-length)). A default install on a 16 GB GPU therefore gives a
  coding agent a 4k context unless it is raised.
- No Docker: Ollama on Linux installs by script or tarball and runs under systemd; CUDA or ROCm are optional for GPUs
  ([Linux](https://docs.ollama.com/linux)). vLLM and Qwen3-Coder's card also document non-container installs; the
  card lists Docker Model Runner as one option among several.
- [opinion] The evaluation itself also runs Maven, Spring Boot and Playwright per fixture, so the machine needs the
  model's memory on top of a normal Java build machine's.

## Recommendation [opinion]

**What the spike should make model-free.** Everything except turning intent into a test:

1. **Discovery:** routes from the route registry, the Findable View of each, and flows from the Recorder (#215) or a
   person driving the live session (#288). The Explorer (#726) adds states, but it is a separate prototype and need
   not block the spike.
2. **The spec skeleton:** generated from discovery as routes and recorded flows with their User Steps, and completed
   by a person. A model's prose is an optional help, never the only way to get a spec.
3. **Generation from recorded flows:** rule-based, as #215 decides. That gives a team with no model at all a path to
   the 10 flows the spike asks for, and gives a baseline for what a model adds.
4. **Coverage (#292), keeping current (`ApplyDidYouMean`, #728) and parity (`CompareRuns`):** deterministic as
   designed.

Keep the model to two jobs, each behind deterministic checks: writing a test from an approved prose scenario, and
repairing a test when `Did you mean` has nothing to offer. Both already run inside the skill's compile, two-tool and
style-rule loop.

**How to evaluate a local model with the existing skill eval.**

1. Make the agent command in `scripts/eval-writing-skill.sh` (and `eval-migration-skill.sh`) a parameter, with
   `claude -p` as the default, and record the runtime and model in `result.json`. Keep the scoring unchanged, so a
   local run is comparable fixture by fixture with `skill-eval/writing/baseline.json` (6 fixtures, all compiling and
   passing, intent share 39%).
2. Run the 6 writing fixtures with at least one model from each size class the hardware table shows (a 16–24 GB
   one and an 80 GB one), through both routes above, several runs per fixture since the README already notes that
   one run per fixture varies.
3. Add two metrics the local case needs: the number of agent turns or compile-and-run iterations to green (#725 already
   plans "iterations to green"), and wall-clock time per fixture.
4. Run it with and without the Findable View in the prompt, as #725 plans: if the deterministic text helps a small
   model more than a frontier one, that argues for the model-free discovery above.
5. Report it against the baseline, not as acceptable or not: the baseline is the bar a cloud model sets.

## Not verified

- No local model was run, and neither route (Claude Code through Ollama or vLLM; OpenCode) was tried with the skill.
- OpenCode's `run` flags for model choice and permissions were not on the page read.
- The Multi-SWE-bench figures are IBM's own announcement, not read from the leaderboard; the per-model Java results
  in the Multi-SWE-bench paper were not read.
- Aider's polyglot scores are not split by language, so the Java share of each score is unknown.
- No evaluation of open-weight models on UI tests, on Vaadin, or with an agentic compile-and-fix loop on Java tests
  was found; that gap is itself the finding.
- Hardware figures are the vendors' and Ollama's; no throughput (tokens per second) on given hardware was looked up.
- Private deployments of cloud models (a provider's model in a team's own cloud account) were out of this
  question's scope and not assessed.
