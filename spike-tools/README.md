# Spike tooling (throwaway, never merged)

For the map [Generated UI regression tests](https://github.com/parttio/unified-testing-tool/issues/819), spike tickets #859–#863. Run against a checkout of the application fork:

```
python3 spike-tools/inventory.py <app>            # static inventory of the source → <app>/target/spike/inventory.md
python3 spike-tools/draft_spec.py <app> <map.tsv> # walks' user-steps.txt + sweep + inventory → <app>/src/test/spec/*.md
```
