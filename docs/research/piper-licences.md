# Piper, its voices and eSpeak NG: what the licences say for the voiced product videos

Background research for the voice used by `.github/workflows/product-videos.yml`. That workflow installs `piper-tts==1.9.1` (line 80) and downloads `en_US-lessac-medium` from `huggingface.co/rhasspy/piper-voices` at revision `v1.0.0` (line 35). Its comment on line 33 says "check its licence allows a published video before changing it". The voiced videos are attached to GitHub releases and published on the docs site of an open-source library from Vaadin, a commercial company. Piper runs as a separate program in CI; nothing is bundled or linked.

**Question.** (1) What licence is `piper-tts` 1.9.1 under, who publishes it, and which release was the last MIT one? (2) What did the original `rhasspy/piper` licence say? (3) What licence does the `en_US-lessac-medium` voice name, and do its dataset's terms allow publishing audio from it, commercially, by Vaadin? (4) If not, which Piper voices clearly do? (5) What licence is eSpeak NG under?

Researched 2026-12-14 against `unified-testing-tool` at `66f1c33`. External pages were read on 2026-12-14 from the URLs given, at `main`/`master` or live, and are **not pinned**.

**This is not legal advice.** It records what the licences and the projects' own pages say, quotes the key lines and flags what is ambiguous.

Labels: a **fact** has a source (a file path or a URL). **[opinion]** marks this note's reasoning.

**Network.** `huggingface.co` (the voices and their `MODEL_CARD`s), `www.cstr.ed.ac.uk` (the Lessac licence), `keithito.com`, `www.openslr.org`, `datashare.ed.ac.uk` and `rhasspy.github.io` were all refused by this session's proxy (HTTP 403 or DNS failure). `gh api repos/rhasspy/...` and `repos/OHF-Voice/...` were refused as well ("GitHub access to this repository is not enabled for this session"). The `MODEL_CARD`s below were read from the copies in the `rhasspy/piper-samples` GitHub repo, which `gh api search/code` found; dataset terms were read from the Piper project's own licensing pages where the dataset's site could not be reached.

## Answer in short

1. **`piper-tts` 1.9.1 is GPL-3.0-or-later, published from `OHF-Voice/piper1-gpl`.** The last MIT release on PyPI is **1.2.0** (2023-08-17). Every release from 1.3.0 (2025-07-10) on is GPL-3.0-or-later. Running Piper as a separate CI program to make audio does not, on the GPL's own words, put the audio under the GPL ([P1](#p1)–[P5](#p5)).
2. **`rhasspy/piper` was MIT** ("Copyright (c) 2022 Michael Hansen"). Its README now reads only "Development has moved: https://github.com/OHF-Voice/piper1-gpl" ([P6](#p6), [P7](#p7)).
3. **`en_US-lessac-medium`: No, its terms do not allow published commercial videos.** Its `MODEL_CARD` names the **Lessac Blizzard 2013** corpus (not 2011) and points at CSTR's licence page for it. The Piper project's own licensing page says that licence "limits use to 'research and exploration of speech technologies' and excludes commercial use of the resulting synthesis", and that the project "holds no permission from Lessac Technologies or CSTR". The CSTR page itself could not be read, so the verdict rests on the Piper project's quote of it ([V1](#v1)–[V3](#v3)).
4. **Use `en_US-ljspeech-medium` (public domain) or `en_US-hifi_tts_92-medium` (CC BY 4.0).** Both are trained from scratch, so no lessac in their chain, and both are on Piper's "Commercial use" list. ljspeech asks nothing of you. hifi_tts_92 needs a credit to NVIDIA's Hi-Fi TTS dataset. **Do not keep revision `v1.0.0`** when you switch: Piper retrained many voices in late 2026 under the same names, and "a copy downloaded before the retrain is the old version and does not qualify". Several candidates the brief named do **not** qualify: `hfc_female`/`hfc_male` are CC BY-NC-SA, and `libritts_r` is fine-tuned from lessac ([A1](#a1)–[A7](#a7)).
5. **eSpeak NG is GPL version 3 or later** ([E1](#e1)).

## piper-tts 1.9.1 and the move from rhasspy

<a id="p1"></a>**P1. PyPI metadata of 1.9.1.** [`pypi.org/pypi/piper-tts/1.9.1/json`](https://pypi.org/pypi/piper-tts/1.9.1/json): `info.license` = `GPL-3.0-or-later`; `license_expression` = `null`; no `License ::` classifier; `project_urls` = `{"Homepage": "http://github.com/OHF-voice/piper1-gpl"}`; `home_page` the same; uploaded 2026-12-11.

<a id="p2"></a>**P2. Last MIT release.** The releases on PyPI are 1.1.0, 1.2.0, 1.3.0, 1.4.0, 1.4.1, 1.4.2, 1.5.0, 1.6.0, 1.6.1, 1.7.0, 1.8.0, 1.9.0 and 1.9.1 ([`pypi.org/pypi/piper-tts/json`](https://pypi.org/pypi/piper-tts/json)).

| Version | `info.license` | Licence classifier | Homepage | Uploaded |
|---|---|---|---|---|
| [1.1.0](https://pypi.org/pypi/piper-tts/1.1.0/json) | `MIT` | `License :: OSI Approved :: MIT License` | `github.com/rhasspy/piper` | |
| [1.2.0](https://pypi.org/pypi/piper-tts/1.2.0/json) | `MIT` | `License :: OSI Approved :: MIT License` | `github.com/rhasspy/piper` | 2023-08-17 |
| [1.3.0](https://pypi.org/pypi/piper-tts/1.3.0/json) | `GPL-3.0-or-later` | none | `github.com/OHF-voice/piper1-gpl` | 2025-07-10 |
| 1.4.0 – [1.8.0](https://pypi.org/pypi/piper-tts/1.8.0/json) | `GPL-3.0-or-later` | none | `github.com/OHF-voice/piper1-gpl` | 2026-01-30 – 2026-09-04 |
| [1.9.1](https://pypi.org/pypi/piper-tts/1.9.1/json) | `GPL-3.0-or-later` | none | `github.com/OHF-voice/piper1-gpl` | 2026-12-11 |

(1.4.1, 1.4.2, 1.6.1 and 1.9.0 were not fetched one by one; they sit between GPL releases.)

<a id="p3"></a>**P3. The repo's licence file.** [`OHF-Voice/piper1-gpl/main/COPYING`](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/COPYING) is the unmodified "GNU GENERAL PUBLIC LICENSE Version 3, 29 June 2007". The README describes Piper as "A fast and local neural text-to-speech engine that embeds espeak-ng for phonemization" and links "Voice licensing" and "Commercial use" pages; it is maintained under the Open Home Foundation ("The Open Home Foundation is looking for maintainers for Piper!") ([README](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/README.md)). The README does not itself say why the licence changed.

<a id="p4"></a>**P4. What the GPL grant covers, in Piper's words.** "The Piper **engine** is GPL-3.0-or-later. That is a real license grant from this project, and it covers the code in this repository." and "The Piper project makes **no license grant of its own over voice models**, and adds no restriction of its own either." ([docs/LICENSING.md](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/docs/LICENSING.md))

<a id="p5"></a>**P5. GPL-3.0 on output.** Section 2: "The output from running a covered work is covered by this License only if the output, given its content, constitutes a covered work." Section 5, on aggregates: "Inclusion of a covered work in an aggregate does not cause this License to apply to the other parts of the aggregate." ([COPYING](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/COPYING)) **[opinion]** Synthesised speech of our own script does not contain Piper's code, so the GPL does not reach the videos. CI installs Piper from PyPI and does not convey it, so no GPL source-offer duty arises from the workflow either.

<a id="p6"></a>**P6. rhasspy/piper's licence.** [`rhasspy/piper/master/LICENSE.md`](https://raw.githubusercontent.com/rhasspy/piper/master/LICENSE.md): "MIT License / Copyright (c) 2022 Michael Hansen / Permission is hereby granted, free of charge, to any person obtaining a copy of this software ...".

<a id="p7"></a>**P7. rhasspy/piper's README and archive status.** The whole README is one line: "Development has moved: https://github.com/OHF-Voice/piper1-gpl" ([README.md](https://raw.githubusercontent.com/rhasspy/piper/master/README.md)). Whether the repo is archived could not be checked: `gh api repos/rhasspy/piper` was refused by this session (see Network).

## The voice en_US-lessac-medium

<a id="v1"></a>**V1. Its MODEL_CARD.** Read from the `rhasspy/piper-samples` copy, [`samples/en/en_US/lessac/medium/MODEL_CARD`](https://raw.githubusercontent.com/rhasspy/piper-samples/master/samples/en/en_US/lessac/medium/MODEL_CARD):

```
## Dataset

* URL: https://www.cstr.ed.ac.uk/projects/blizzard/2013/lessac_blizzard2013/
* License: https://www.cstr.ed.ac.uk/projects/blizzard/2013/lessac_blizzard2013/license.html

## Training

Trained from scratch.
```

The card names the **2013** Lessac Blizzard corpus, not 2011. The card on Hugging Face at `v1.0.0`, which CI downloads, could not be read; **[opinion]** for a voice "trained from scratch" on lessac there is no retrain that would change this, so the copy is very likely the same.

<a id="v2"></a>**V2. What the Lessac licence says, as quoted by Piper.** The CSTR licence page could not be reached (see Network). The Piper project's licensing page says: "`en_US-lessac-medium` was trained on the Lessac Blizzard 2013 corpus, whose license limits use to "research and exploration of speech technologies" and excludes commercial use of the resulting synthesis." and "The Piper project holds no permission from Lessac Technologies or CSTR, and makes no representation about rights flowing from those recordings. If you need commercial or redistribution rights for a lessac-derived voice, that is an agreement you would have to reach with them." ([docs/LICENSING.md](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/docs/LICENSING.md)). The voices page adds: "Piper is intended for personal use and text to speech research only; we do not impose any additional restrictions on voice models. Some voices may have restrictive licenses, however, so please review them carefully!" ([docs/VOICES.md](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/docs/VOICES.md)). The "Commercial use" page leaves out "Everything fine-tuned from lessac or ryan" ([docs/COMMERCIAL_USE.md](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/docs/COMMERCIAL_USE.md)).

<a id="v3"></a>**V3. Verdict for published commercial videos: No.** Reasons: (a) the only quoted words of the licence restrict use to "research and exploration of speech technologies"; (b) Piper reads the licence as excluding "commercial use of the resulting synthesis", which is exactly what voiced videos on a commercial company's docs site and releases are; (c) the project disclaims any permission of its own. **Ambiguity:** the licence text itself was not read here, so whether it really addresses synthesised output, or only the recordings, is not confirmed; and Piper notes that "whether a trained model is a derivative work of its training corpus is an unsettled legal question. Piper takes no position on it." **[opinion]** Neither ambiguity makes the use clearly allowed, and "is a free open-source library's demo video commercial?" is not a question worth arguing when public-domain voices exist.

## Voices whose whole chain allows commercial use

<a id="a1"></a>**A1. How Piper says to read a card.** "The `License` line describes the recordings listed directly above it, and nothing else. It is **not** a statement about the weights" and "Most Piper voices are fine-tuned from another voice ... To see the full picture you have to walk the chain ... until you reach one that says 'Trained from scratch.'" ([docs/LICENSING.md](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/docs/LICENSING.md))

<a id="a2"></a>**A2. Retrained voices keep their names; pin a new revision.** "Many voices below were **retrained in late 2026** to remove a lessac base from their chain. The voice name did not change. A copy downloaded before the retrain is the old version and **does not qualify**, even though it has the same file name." ([docs/COMMERCIAL_USE.md](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/docs/COMMERCIAL_USE.md)). **[opinion]** `v1.0.0` is the 2023 revision that Piper's 2023 docs link to ([`rhasspy/piper/master/VOICES.md`](https://raw.githubusercontent.com/rhasspy/piper/master/VOICES.md)), so a fine-tuned voice at `v1.0.0` should be assumed to be the pre-retrain copy. Which Hugging Face revision holds the retrained voices could not be checked (blocked).

Candidates checked (cards from [`rhasspy/piper-samples`](https://raw.githubusercontent.com/rhasspy/piper-samples/master/samples/) as of 2026-12-14, i.e. the current versions):

| Voice | Dataset | Card's `License` line | Training (card) | On Piper's commercial list? |
|---|---|---|---|---|
| <a id="a3"></a>**A3** `en_US-ljspeech-medium` (also `-high`) | LJ Speech, `https://keithito.com/LJ-Speech-Dataset/` | "public domain" | "Trained from scratch for 1000 epochs ... using the LJ Speech dataset" (Bryce Beattie) | Yes, "Voices trained from scratch": Public domain |
| <a id="a4"></a>**A4** `en_US-hifi_tts_92-medium` | Hi-Fi TTS reader 92 (Cori Samuel), `https://www.openslr.org/109/` | "CC BY 4.0 (Hi-Fi Multi-Speaker English TTS Dataset, NVIDIA Corporation)" | "Trained from scratch (MRD and SDP). Base model for finetuning, replacing lessac." "Requires Piper 1.5 or higher." | Yes, base of the hifi_tts_92 group: CC BY 4.0 |
| `en_GB-alba-medium` | `https://datashare.ed.ac.uk/handle/10283/3270` | `https://creativecommons.org/licenses/by/4.0/` | "Finetuned from the U.S. English hifi_tts_92 base model" | Yes, CC BY 4.0; credit both alba's dataset and Hi-Fi TTS. Retrained, so not at `v1.0.0` |
| <a id="a5"></a>**A5** `en_GB-jenny_dioco-medium` | Jenny (Dioco), `https://github.com/dioco-group/jenny-tts-dataset` | "See URL" | "Finetuned from the U.S. English hifi_tts_92 base model" | Yes, "Custom: Commercial use permitted; the voice must be called 'Jenny'". Retrained, so not at `v1.0.0` |
| <a id="a6"></a>**A6** `en_US-hfc_female-medium` | Hi-Fi-CAPTAIN (NICT), `https://ast-astrec.nict.go.jp/en/release/hi-fi-captain/` | `https://creativecommons.org/licenses/by-nc-sa/4.0/deed.en` | fine-tuned from hifi_tts_92 | **No**: "`en_US-hfc_female-medium` is CC BY-NC-SA however it is trained"; hfc_male is listed under "Non-commercial datasets" too |
| <a id="a7"></a>**A7** `en_US-libritts_r-medium` | LibriTTS-R, `http://www.openslr.org/141/` | "CC BY 4.0" | "Fine-tuned from English lessac medium on train-clean-360." | **No**: named under "Everything fine-tuned from lessac or ryan" |

Sources: cards for [ljspeech medium](https://raw.githubusercontent.com/rhasspy/piper-samples/master/samples/en/en_US/ljspeech/medium/MODEL_CARD), [hifi_tts_92 medium](https://raw.githubusercontent.com/rhasspy/piper-samples/master/samples/en/en_US/hifi_tts_92/medium/MODEL_CARD), [alba medium](https://raw.githubusercontent.com/rhasspy/piper-samples/master/samples/en/en_GB/alba/medium/MODEL_CARD), [jenny_dioco medium](https://raw.githubusercontent.com/rhasspy/piper-samples/master/samples/en/en_GB/jenny_dioco/medium/MODEL_CARD), [hfc_female medium](https://raw.githubusercontent.com/rhasspy/piper-samples/master/samples/en/en_US/hfc_female/medium/MODEL_CARD), [libritts_r medium](https://raw.githubusercontent.com/rhasspy/piper-samples/master/samples/en/en_US/libritts_r/medium/MODEL_CARD); list placement from [docs/COMMERCIAL_USE.md](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/docs/COMMERCIAL_USE.md).

**Dataset licences from the datasets' own pages.** Only Jenny's was reachable. Its README: "Attribution is required in software/websites/projects/interfaces (including voice interfaces) that generate audio in response to user action using this dataset. Atribution means: the voice must be referred to as "Jenny", and where at all practical, "Jenny (Dioco)". Attribution is not required when distributing the generated clips (although welcome). Commercial use is permitted." ([jenny-tts-dataset README](https://raw.githubusercontent.com/dioco-group/jenny-tts-dataset/main/README.md)). The LJ Speech page (keithito.com) and Hi-Fi TTS page (openslr.org/109) were blocked; their licences above come from the Piper cards and Piper's "Commercial use" page, not from the dataset owners.

**What each asks of us**, per Piper: "CC0, public domain: Nothing." "CC BY: Credit the dataset (and, for the hifi_tts_92 group, the base's dataset too)." ([docs/COMMERCIAL_USE.md](https://raw.githubusercontent.com/OHF-Voice/piper1-gpl/main/docs/COMMERCIAL_USE.md))

**The voice model's own licence.** Piper says it makes "no license grant of its own over voice models" ([P4](#p4)). The brief's note that `rhasspy/piper-voices` is listed as MIT on Hugging Face could not be checked (huggingface.co blocked). **[opinion]** If Hugging Face does show MIT, it conflicts with Piper's own statement that the weights carry no grant from the project; go by the dataset chain either way.

**Recommendation [opinion].**
1. **`en_US-ljspeech-medium`**: public-domain data, trained from scratch, nothing to credit. US English female, closest in role to lessac. Check the `MODEL_CARD` of the copy actually downloaded says "public domain" and "Trained from scratch".
2. **`en_US-hifi_tts_92-medium`**: CC BY 4.0, trained from scratch; add a credit such as "Voice: Piper hifi_tts_92, trained on the Hi-Fi Multi-Speaker English TTS Dataset (NVIDIA, CC BY 4.0)" to the release notes and the docs page. Needs Piper 1.5+, which 1.9.1 is.

For either, pin a Hugging Face revision that is a commit after the retrain rather than `v1.0.0`, and keep the voice's `MODEL_CARD` next to the workflow's voice URL as the record of why it is allowed.

## eSpeak NG

<a id="e1"></a>**E1.** [`espeak-ng/espeak-ng/master/COPYING`](https://raw.githubusercontent.com/espeak-ng/espeak-ng/master/COPYING) is the GNU GPL Version 3, 29 June 2007, and the [README](https://raw.githubusercontent.com/espeak-ng/espeak-ng/master/README.md) says: "eSpeak NG Text-to-Speech is released under the GPL version 3 or later license." (Its Windows `getopt.c` is 2-clause BSD.) Piper "embeds espeak-ng for phonemization" ([P3](#p3)); this is consistent with Piper 1.3.0+ being GPL-3.0-or-later.

## The revision pinned for #1189

_Added 2026-12-14 in [#1189](https://github.com/parttio/unified-testing-tool/issues/1189)._ The owner chose `en_US-ljspeech-medium` ([A3](#a3)). The Product Videos workflow pins it to `rhasspy/piper-voices` at commit **`8906ee338f2b6ae9049217f711d93875525f4eb6`**. That is the commit Hugging Face returned as `x-repo-commit` for `resolve/main/en/en_US/ljspeech/medium/MODEL_CARD`, read from a GitHub runner on 2026-12-14 ([run 49254084336](https://github.com/parttio/unified-testing-tool/actions/runs/49254084336), "Check the voice's licence"). Its `MODEL_CARD`, as downloaded there, is word for word the `rhasspy/piper-samples` copy in [A3](#a3):

```
## Dataset

* URL: https://keithito.com/LJ-Speech-Dataset/
* License: public domain

## Training

See: https://brycebeattie.com/files/tts/

US English female voice. Single speaker. Trained from scratch for 1000 epochs on medium quality settings using the LJ Speech dataset. I reencoded the recordings to a bit rate of 22500 Hz so it would match other voices released for Piper TTS.
```

The record job reads this card at the pinned commit before it records anything, and fails unless it names `keithito.com/LJ-Speech-Dataset` and "License: public domain".

**[opinion]** The commit was `main` on 2026-12-14, so it is later than the late-2026 retrains [A2](#a2) describes. ljspeech was trained from scratch, so no retrain should have changed its chain anyway. The commit's own date and message could not be read: the Hugging Face API is blocked from this session.

## Not verified

- **huggingface.co** (blocked, HTTP 403): the `MODEL_CARD` of `en_US-lessac-medium` at revision `v1.0.0`, the `rhasspy/piper-voices` repo licence (said to be MIT), and which revision holds the late-2026 retrained voices. The cards above are the current copies in `rhasspy/piper-samples`, not the files CI downloads.
- **The Lessac Blizzard 2013 licence itself** (`www.cstr.ed.ac.uk`, blocked by both curl and WebFetch). Its terms are quoted second-hand from Piper's `docs/LICENSING.md`. The 2011 page the brief named was not reached either; the card names 2013.
- **LJ Speech** (`keithito.com`), **Hi-Fi TTS** (`www.openslr.org/109`) and **alba** (`datashare.ed.ac.uk`) licence pages: blocked; their licences come from the Piper cards and Piper's pages.
- **Whether `rhasspy/piper` is archived**, and its description: `gh api repos/rhasspy/piper` refused by this session. Only its README and LICENSE were read.
- **PyPI 1.4.1, 1.4.2, 1.6.1, 1.9.0** were not fetched individually.
- **`rhasspy.github.io/piper-samples`**: blocked; not needed.
- Nothing was run: no voice was downloaded or synthesised.
