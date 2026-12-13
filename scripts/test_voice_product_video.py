"""Tests of voice_product_video.py (#1107). The last one runs espeak-ng and ffmpeg when they are installed."""
import re
import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import voice_product_video as v  # noqa: E402

VTT = """WEBVTT

1
00:00:04.371 --> 00:00:12.450
Your profile holds your name and your email

2
00:00:12.450 --> 00:00:14.464
Prices &lt;b&gt; &amp; more

3
01:00:00.000 --> 01:00:01.500 align:start
two
lines
"""


class ParseTest(unittest.TestCase):

    def test_each_cue_with_its_times_and_text(self):
        cues = v.parse_vtt(VTT)
        self.assertEqual(v.Cue(4371, 12450, "Your profile holds your name and your email"), cues[0])
        self.assertEqual("Prices <b> & more", cues[1].text, "unescaped")
        self.assertEqual(v.Cue(3_600_000, 3_601_500, "two lines"), cues[2], "settings after the time are left out")

    def test_minutes_and_seconds_only(self):
        self.assertEqual(61_250, v.millis("01:01.250"))

    def test_not_webvtt(self):
        with self.assertRaises(ValueError):
            v.parse_vtt("1\n00:00:01.000 --> 00:00:02.000\nhi\n")


class PlaceTest(unittest.TestCase):

    def test_a_line_that_fits_starts_with_its_cue(self):
        placed = v.place([v.Cue(1000, 3000, "a")], [1500], 1.3)
        self.assertEqual([v.Placed(v.Cue(1000, 3000, "a"), 1000, 1.0, False)], placed)

    def test_a_line_a_little_too_long_is_sped_up_to_fit(self):
        placed = v.place([v.Cue(0, 2000, "a")], [2400], 1.3)
        self.assertEqual(1.2, placed[0].speed)
        self.assertFalse(placed[0].ran_on)

    def test_a_line_far_too_long_runs_on_and_pushes_the_next(self):
        cues = [v.Cue(0, 1000, "a"), v.Cue(1000, 5000, "b")]
        placed = v.place(cues, [2600, 1000], 1.3)
        self.assertEqual(1.3, placed[0].speed)
        self.assertTrue(placed[0].ran_on)
        self.assertEqual(2000, placed[1].start_ms, "after the first, spoken in 2.0 s")
        self.assertTrue(placed[1].ran_on, "it started late")


@unittest.skipUnless(shutil.which("espeak-ng") and shutil.which("ffmpeg") and shutil.which("ffprobe"),
                     "needs espeak-ng and ffmpeg")
class VoiceTest(unittest.TestCase):

    def test_the_voice_is_joined_to_the_video_at_each_cue(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp)
            video = work / "video.webm"
            subprocess.run(["ffmpeg", "-v", "error", "-f", "lavfi", "-i", "testsrc=size=320x180:rate=25:duration=6",
                            "-c:v", "libvpx", "-b:v", "200k", str(video)], check=True)
            (work / "video.vtt").write_text("WEBVTT\n\n1\n00:00:01.000 --> 00:00:03.000\nSave your profile\n\n"
                                            "2\n00:00:04.000 --> 00:00:05.500\nDone\n", encoding="utf-8")

            self.assertEqual(0, v.main([str(video)]))

            out = work / "video.voiced.webm"
            streams = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "stream=codec_name", "-of", "csv=p=0",
                                      str(out)], capture_output=True, text=True, check=True).stdout.split()
            self.assertEqual(["vp8", "opus"], streams)
            self.assertAlmostEqual(6000, v.video_ms(out), delta=100, msg="as long as the video")
            log = subprocess.run(["ffmpeg", "-i", str(out), "-af", "silencedetect=n=-40dB:d=0.3", "-f", "null", "-"],
                                 capture_output=True, text=True).stderr
            starts = [float(t) for t in re.findall(r"silence_end: ([\d.]+)", log)]
            self.assertAlmostEqual(1.0, starts[0], delta=0.1, msg=f"the first line at its cue: {starts}")
            self.assertAlmostEqual(4.0, starts[1], delta=0.1, msg=f"the second at its cue: {starts}")


if __name__ == "__main__":
    unittest.main()
