#!/usr/bin/env python3
"""Spike, throwaway (#862). Seeded defects: plant one defect at a time in a throwaway worktree of the application,
run the generated tests, record which Spec Scenarios fail and the first failure line, then revert.
Usage: defects.py <worktree of the app>  → prints a Markdown table"""
import pathlib, re, subprocess, sys

app = pathlib.Path(sys.argv[1])
J = "src/main/java/org/springframework/samples/petclinic/"
M = "src/main/resources/messages/messages.properties"
DEFECTS = [  # id, what a developer might break, file, old, new, does the spec cover it?
    ("D1", "Last Name is no longer required", J+"ui/view/owner/OwnerFormView.java",
     "binder.forField(lastNameTextField).asRequired()", "binder.forField(lastNameTextField)", "yes"),
    ("D2", "The telephone rule accepts letters", J+"ui/view/owner/OwnerFormView.java",
     '"\\\\d{1,10}"', '".{1,10}"', "yes"),
    ("D3", "Saving an owner no longer writes to the database", J+"ui/view/owner/OwnerFormPresenter.java",
     "ownerRepository.save(model);", "if (model.isNew()) { ownerRepository.save(model); }", "yes (edit)"),
    ("D4", "The owner search ignores the last name", J+"ui/view/owner/OwnersFindPresenter.java",
     "ownerRepository.findByLastName(findOwnersView.getLastName(), pageable)", "ownerRepository.findByLastName(\"\", pageable)", "yes"),
    ("D5", "A visit is not saved", J+"ui/view/visit/VisitCreatePresenter.java",
     "visitRepository.save(visit);", "/* visitRepository.save(visit); */", "yes"),
    ("D6", "A translation key is missing (telephoneError)", M,
     "telephoneError=Telephone must have 1 to 10 digits", "", "yes"),
    ("D7", "The City label is renamed to Town", M, "\ncity=City", "\ncity=Town", "yes (label change)"),
    ("D8", "The owner's page shows the city as the telephone", J+"ui/view/owner/OwnerDetailsView.java",
     "binder.bind(telephoneTextField, Owner::getTelephone, null);", "binder.bind(telephoneTextField, Owner::getCity, null);", "no: telephone isn't checked"),
    ("D9", "Editing a pet no longer saves", J+"ui/view/owner/PetEditPresenter.java",
     "petRepository.save(pet);", "/* petRepository.save(pet); */", "no: editing a pet isn't in the spec"),
    ("D10", "The vets' specialties are not shown", J+"ui/view/vet/VetsView.java",
     "vet.getSpecialties().isEmpty()", "true", "no: specialties aren't checked"),
]

def run():
    subprocess.run(["rm", "-rf", "target/surefire-reports"], cwd=app)
    subprocess.run(["mvn", "-q", "-B", "test", "-Dtest=*SpecTest"], cwd=app, capture_output=True, text=True)
    failed = []
    for p in (app / "target/surefire-reports/unified-evidence").rglob("user-steps.txt"):
        lines = p.read_text().splitlines()
        if lines and lines[0].startswith("✘"):
            name = lines[0][2:].split("   ")[0]
            first = next((l.strip() for l in lines if "UnifiedAssertionError" in l or "Exception" in l), "")
            failed.append((name, first[:160]))
    compiled = (app / "target/surefire-reports").exists()
    return compiled, sorted(failed)

print("| Defect | Covered by the spec? | Caught | Failing scenarios (besides the known defect) | First failure |")
print("|---|---|---|---|---|")
for did, what, f, old, new, cov in DEFECTS:
    path = app / f; src = path.read_text()
    if old not in src:
        print(f"| {did} {what} | {cov} | ? | patch did not apply | |"); continue
    path.write_text(src.replace(old, new, 1))
    try:
        ok, failed = run()
    finally:
        subprocess.run(["git", "checkout", "--", f], cwd=app)
    extra = [x for x in failed if "nobody has shows no owners" not in x[0]]
    caught = "yes" if extra else ("build broke" if not ok else "no")
    names = "; ".join(n for n, _ in extra) or "none"
    first = extra[0][1].replace("|", "\\|") if extra else ""
    print(f"| {did} {what} | {cov} | **{caught}** | {names} | {first} |", flush=True)
