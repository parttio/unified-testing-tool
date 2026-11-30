import csv, sys, glob, re, statistics as st
from collections import defaultdict

PH = ["EMPTY_QUERY", "FOUND_QUERY", "FACTS", "READS", "CLICKABLE", "LOOKUPS", "REACH", "APART", "TEMPLATES", "HEADER"]
csvfile, reports = sys.argv[1], sys.argv[2]
skip_first = len(sys.argv) > 3

rows = []
with open(csvfile) as f:
    for r in csv.reader(f):
        # tool may contain a comma? "playwright (chromium)" has none
        d = {"tool": r[0], "id": r[1], "step": int(r[2]), "lines": int(r[3]), "els": int(r[4]),
             "full": int(r[5]) / 1e6, "lean": int(r[6]) / 1e6}
        for i, p in enumerate(PH):
            d[p + "_n"] = int(r[7 + 2 * i]); d[p] = int(r[8 + 2 * i]) / 1e6
        d["leanEmpty"] = int(r[27]) / 1e6
        rows.append(d)
if skip_first:
    rows = rows[1:]  # first view in the JVM: class loading
print("tool:", rows[0]["tool"], "views:", len(rows), "tests:", len({r['id'] for r in rows}))

def q(xs, p):
    xs = sorted(xs); return xs[min(len(xs) - 1, int(p * len(xs)))]
def summ(name, xs):
    print(f"  {name:12s} median {st.median(xs):8.2f}  mean {st.mean(xs):8.2f}  p90 {q(xs,.9):8.2f}  max {max(xs):8.2f} ms")

summ("full", [r["full"] for r in rows])
summ("noReach", [r["lean"] for r in rows])
summ("lines", [r["lines"] for r in rows])
summ("elements", [r["els"] for r in rows])
tot = sum(r["full"] for r in rows)
print("  phase shares of full-view time (sum over views), mean per view, mean count per view:")
for p in PH:
    s = sum(r[p] for r in rows)
    n = sum(r[p + "_n"] for r in rows)
    print(f"    {p:12s} {100*s/tot:5.1f}%  {s/len(rows):8.2f} ms/view  {n/len(rows):6.1f} calls/view  {s/max(n,1):7.3f} ms/call")
other = tot - sum(sum(r[p] for r in rows) for p in PH)
print(f"    {'unattributed':12s} {100*other/tot:5.1f}%")
# cheaper view estimate: no Reach, no lookups/apart, empty-type queries replaced by nothing
cheap = [r["lean"] - r["leanEmpty"] - r["LOOKUPS"] - r["APART"] - r["TEMPLATES"] for r in rows]
summ("est. kinds+names+state only, types present", cheap)
summ("noReach minus empty-type queries", [r["lean"] - r["leanEmpty"] for r in rows])

# per test share
times = defaultdict(float)
for x in glob.glob(reports + "/TEST-*.xml"):
    for m in re.finditer(r'<testcase name="([^"(]+)[^"]*" classname="([^"]+)" time="([0-9.,]+)"', open(x).read()):
        times[m.group(2) + "#" + m.group(1)] += float(m.group(3).replace(",", ""))
per = defaultdict(lambda: [0, 0.0, 0.0])
for r in rows:
    p = per[r["id"]]; p[0] += 1; p[1] += r["full"]; p[2] += r["lean"]
shares, sharesLean, steps, bare = [], [], [], []
for k, (n, full, lean) in per.items():
    if k not in times:
        continue
    wall = times[k] * 1000 - full - lean  # the test without the harness's two views
    if wall <= 0:
        continue
    shares.append(100 * full / wall); sharesLean.append(100 * lean / wall); steps.append(n); bare.append(wall)
print("  tests joined:", len(shares))
summ("actions/test", steps)
summ("test ms (no view)", bare)
summ("% added full", shares)
summ("% added noReach", sharesLean)
tb = sum(bare); tf = sum(per[k][1] for k in per if k in times); tl = sum(per[k][2] for k in per if k in times)
print(f"  suite: tests {tb/1000:.1f}s, full views add {tf/1000:.1f}s = {100*tf/tb:.0f}%, noReach views {tl/1000:.1f}s = {100*tl/tb:.0f}%")
print(f"  order check: mean full-REACH {st.mean(r['full']-r['REACH'] for r in rows):.2f} ms vs noReach {st.mean(r['lean'] for r in rows):.2f} ms;"
      f" empty queries full {st.mean(r['EMPTY_QUERY'] for r in rows):.2f} vs second view {st.mean(r['leanEmpty'] for r in rows):.2f} ms")
print(f"  REACH ms/view median {st.median(r['REACH'] for r in rows):.2f} p90 {q([r['REACH'] for r in rows], .9):.2f}")
big = [r for r in rows if r['els'] >= 20]
if big:
    summ("full, >=20 elements", [r['full'] for r in big])
    print("   empty-query share there:", round(100*sum(r['EMPTY_QUERY'] for r in big)/sum(r['full'] for r in big)), "%")
small = [r for r in rows if r['els'] <= 5]
summ("full, <=5 elements", [r['full'] for r in small])
# per element marginal cost: linear fit full ~ a + b*els
n=len(rows); mx=st.mean(r['els'] for r in rows); my=st.mean(r['full'] for r in rows)
b=sum((r['els']-mx)*(r['full']-my) for r in rows)/sum((r['els']-mx)**2 for r in rows)
print(f"  fit: full = {my-b*mx:.1f} ms + {b:.2f} ms per listed component")
