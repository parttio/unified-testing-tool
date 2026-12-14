#!/usr/bin/env python3
"""Voices a Product Video from its captions file (#1107, ADR 0042).

A Product Video run writes its narration as WebVTT next to the video (video.webm and video.vtt). This script
speaks each cue at its time with a local speech engine and joins the voice to the video with ffmpeg:

    scripts/voice_product_video.py target/product-videos/profile.webm
    scripts/voice_product_video.py video.webm --engine piper --voice en_US-amy-medium.onnx --output demo.webm

It writes <video>.voiced.webm unless --output says otherwise; the video's own frames are copied as they are.
A line whose speech is longer than its cue is sped up a little (at most --max-speed), and past that it runs on:
the next line starts once it has ended, and the script says so.

Engines, run as programs, never bundled:
- espeak-ng (GPL-3.0-or-later; apt install espeak-ng): small and robotic. --voice is a voice name such as en-us.
- piper (GPL-3.0-or-later since 1.3.0; pip install piper-tts): natural. --voice is a model file (.onnx, its
  .onnx.json beside it); check that the model's MODEL_CARD, and that of any voice it was fine-tuned from, allow
  a published video.

Needs ffmpeg and ffprobe on the PATH. Standard library only.
"""
from __future__ import annotations

import argparse
import re
import shutil
import subprocess
import sys
import tempfile
import wave
from dataclasses import dataclass
from pathlib import Path

RATE = 48000  # one rate for every clip: what Opus encodes natively

@dataclass(frozen=True)
class Cue:
    start_ms: int
    end_ms: int
    text: str


@dataclass(frozen=True)
class Placed:
    """A clip placed on the voice track: where it starts, how much it was sped up, and whether it ran on."""
    cue: Cue
    start_ms: int
    speed: float
    ran_on: bool


TIME = re.compile(r"(?:(\d+):)?(\d{2}):(\d{2})[.,](\d{3})")


def millis(text: str) -> int:
    match = TIME.fullmatch(text.strip())
    if not match:
        raise ValueError(f"not a WebVTT time: {text!r}")
    hours, minutes, seconds, ms = match.groups()
    return ((int(hours or 0) * 60 + int(minutes)) * 60 + int(seconds)) * 1000 + int(ms)


def unescape(text: str) -> str:
    return re.sub(r"<[^>]*>", "", text).replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")


def parse_vtt(source: str) -> list[Cue]:
    """The cues of a WebVTT file, in order: their times and their text on one line, markup removed."""
    lines = source.replace("\r\n", "\n").replace("﻿", "").split("\n")
    if not lines or not lines[0].startswith("WEBVTT"):
        raise ValueError("not a WebVTT file: it doesn't start with WEBVTT")
    cues = []
    i = 0
    while i < len(lines):
        if "-->" in lines[i]:
            start, end = lines[i].split("-->", 1)
            text = []
            i += 1
            while i < len(lines) and lines[i].strip():
                text.append(unescape(lines[i].strip()))
                i += 1
            cues.append(Cue(millis(start), millis(end.split()[0]), " ".join(text)))
        i += 1
    return cues


def place(cues: list[Cue], lengths_ms: list[int], max_speed: float) -> list[Placed]:
    """Where each clip goes: at its cue's start, sped up to fit its cue up to max_speed, after the one before."""
    placed = []
    free_at = 0
    for cue, length in zip(cues, lengths_ms):
        start = max(cue.start_ms, free_at)
        room = cue.end_ms - start
        speed = 1.0
        if room > 0 and length > room:
            speed = min(max_speed, length / room)
        spoken = int(length / speed)
        placed.append(Placed(cue, start, round(speed, 3), start + spoken > cue.end_ms or start > cue.start_ms))
        free_at = start + spoken
    return placed


def run(*command: str) -> str:
    result = subprocess.run(command, capture_output=True, text=True)
    if result.returncode != 0:
        raise RuntimeError(f"{command[0]} failed ({result.returncode}): {result.stderr.strip()[-2000:]}")
    return result.stdout + result.stderr


def speak(engine: str, voice: str | None, text: str, out: Path) -> None:
    """One cue's speech, as a WAV file in the engine's own format."""
    if engine == "espeak-ng":
        run("espeak-ng", *(["-v", voice] if voice else []), "-s", "165", "-w", str(out), text)
    elif engine == "piper":
        if not voice:
            raise ValueError("piper needs --voice, a model file (.onnx)")
        result = subprocess.run(["piper", "--model", voice, "--output_file", str(out)], input=text,
                                capture_output=True, text=True)
        if result.returncode != 0:
            raise RuntimeError(f"piper failed: {result.stderr.strip()[-2000:]}")
    else:
        raise ValueError(f"unknown engine {engine!r}: espeak-ng or piper")


def normalize(clip: Path, out: Path, speed: float) -> None:
    """The clip at RATE, mono, 16-bit, sped up by speed (1.0 for none)."""
    filters = [] if speed == 1.0 else ["-filter:a", f"atempo={speed}"]
    run("ffmpeg", "-v", "error", "-y", "-i", str(clip), *filters, "-ar", str(RATE), "-ac", "1",
        "-sample_fmt", "s16", str(out))


def wav_ms(path: Path) -> int:
    with wave.open(str(path), "rb") as w:
        return w.getnframes() * 1000 // w.getframerate()


def video_ms(video: Path) -> int:
    """The video's length. A recording's WebM may not say it in its header: then it is read to its end."""
    out = run("ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "default=nw=1:nk=1", str(video))
    try:
        return int(float(out.strip().splitlines()[0]) * 1000)
    except (ValueError, IndexError):
        pass
    times = re.findall(r"time=(\d+:\d{2}:\d{2}\.\d+)", run("ffmpeg", "-i", str(video), "-map", "0:v", "-f", "null", "-"))
    if not times:
        raise RuntimeError(f"can't tell how long {video} is")
    h, m, s = times[-1].split(":")
    return int((int(h) * 3600 + int(m) * 60 + float(s)) * 1000)


def mix(clips: list[tuple[Path, int]], length_ms: int, out: Path) -> None:
    """One voice track as long as the video: silence, and each clip from its start."""
    frames = bytearray(length_ms * RATE // 1000 * 2)
    for clip, start_ms in clips:
        with wave.open(str(clip), "rb") as w:
            data = w.readframes(w.getnframes())
        at = start_ms * RATE // 1000 * 2
        end = min(len(frames), at + len(data))
        if at < end:
            frames[at:end] = data[: end - at]
    with wave.open(str(out), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(bytes(frames))


def voice(video: Path, captions: Path, output: Path, engine: str, voice_name: str | None,
          max_speed: float) -> list[Placed]:
    cues = [c for c in parse_vtt(captions.read_text(encoding="utf-8")) if c.text.strip()]
    if not cues:
        raise ValueError(f"{captions} has no cue to speak")
    length = video_ms(video)
    with tempfile.TemporaryDirectory(prefix="voice-") as tmp:
        work = Path(tmp)
        raw = []
        for n, cue in enumerate(cues):
            clip = work / f"raw-{n}.wav"
            speak(engine, voice_name, cue.text, clip)
            normalize(clip, work / f"plain-{n}.wav", 1.0)
            raw.append(work / f"plain-{n}.wav")
        placed = place(cues, [wav_ms(c) for c in raw], max_speed)
        clips = []
        for n, p in enumerate(placed):
            clip = raw[n]
            if p.speed != 1.0:
                clip = work / f"fast-{n}.wav"
                normalize(raw[n], clip, p.speed)
            clips.append((clip, p.start_ms))
        track = work / "voice.wav"
        mix(clips, length, track)
        output.parent.mkdir(parents=True, exist_ok=True)
        run("ffmpeg", "-v", "error", "-y", "-i", str(video), "-i", str(track), "-map", "0:v:0", "-map", "1:a:0",
            "-c:v", "copy", "-c:a", "libopus", "-b:a", "64k", "-t", f"{length / 1000:.3f}", str(output))
    return placed


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("video", type=Path, help="the Product Video, a .webm")
    parser.add_argument("--captions", type=Path, help="its WebVTT file; by default the .vtt beside the video")
    parser.add_argument("--output", type=Path, help="where to write the voiced video; by default <video>.voiced.webm")
    parser.add_argument("--engine", choices=["espeak-ng", "piper"], default="espeak-ng")
    parser.add_argument("--voice", help="espeak-ng: a voice name (en-us); piper: a model file (.onnx)")
    parser.add_argument("--max-speed", type=float, default=1.3,
                        help="how much a line may be sped up to fit its cue (default 1.3)")
    args = parser.parse_args(argv)

    captions = args.captions or args.video.with_suffix(".vtt")
    output = args.output or args.video.with_name(args.video.stem + ".voiced.webm")
    for tool in ("ffmpeg", "ffprobe", args.engine):
        if shutil.which(tool) is None:
            print(f"voice_product_video: {tool} isn't on the PATH", file=sys.stderr)
            return 2
    if not captions.is_file():
        print(f"voice_product_video: no captions at {captions}: narrate in the test, or pass --captions",
              file=sys.stderr)
        return 2
    placed = voice(args.video, captions, output, args.engine, args.voice, max(1.0, args.max_speed))
    for p in placed:
        if p.ran_on:
            print(f"voice_product_video: \"{p.cue.text}\" runs past its cue "
                  f"({p.cue.end_ms / 1000:.1f} s): hold it longer in the test", file=sys.stderr)
    print(f"voice_product_video: {output} ({len(placed)} lines, {args.engine})")
    return 0


if __name__ == "__main__":
    sys.exit(main())
