---
section: Fixed
---
- **UTF-8 output** ([#789](https://github.com/parttio/unified-testing-tool/issues/789)): the User Steps, the run's
  and the Replay's lines and `CompareRuns` print UTF-8 whatever the test JVM's `stdout.encoding`, so a test JVM in a
  POSIX locale no longer turns `“ ”`, `✔` and `✘` into `?`. Maven writes a Surefire or Failsafe fork's output in its
  own shell's encoding: in a POSIX shell, run it with `LANG=C.UTF-8` or `MAVEN_OPTS=-Dstdout.encoding=UTF-8`
  ([The CI log](../guide/reports-and-failures.md#the-ci-log)).
