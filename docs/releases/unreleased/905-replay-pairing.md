---
section: New
---
- **Replay: pair with an AI Agent** ([#905](https://github.com/parttio/unified-testing-tool/issues/905)): a person and an AI Agent can share one
  Replay, the person on the console page and the AI Agent through `UnifiedConsole.java`. One drives at a time: the
  person, unless `-Dvaadin.testing.replay.driver=agent`; only the Driver steps, runs, simulates or bypasses, and only
  the person changes who drives, with **Drive** and **Let the agent drive**. Both read and talk: the new `note`
  command, and the console page's History tab, now **Conversation**, which shows the AI Agent's commands and notes
  and sends yours. The AI Agent hears the person under `fromPerson` in its next answer. The held page isn't locked:
  hand actions in it warn both sides, mark the step, and make a pass `passed-with-changes`. The conversation is saved
  as `conversation.json` and in the Replay's report; `summary.json` has `driver` and `handActions`
  ([Replay](../guide/replay.md#pairing-with-an-ai-agent)).
