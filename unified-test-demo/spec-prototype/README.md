# PROTOTYPE, throwaway: Behaviour Spec → Unified UI Test

For [Prototype: one code writer from User Steps to a Unified UI Test](https://github.com/parttio/unified-testing-tool/issues/824). Not production code; never merged to `main`.

```
python3 spec_to_test.py            # spec/*.md  → ../src/test/java/demo/specprototype/*SpecTest.java
mvn -q -pl unified-test-demo test -Dtest='demo.specprototype.*'   # from the repo root
python3 drift.py                   # recorded user-steps.txt vs the spec: Spec Drift per scenario
```
