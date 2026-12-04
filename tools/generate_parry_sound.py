"""Synthesizes the parry chime from scratch: a bright glassy bell with a short metal clink.

Run: python tools/generate_parry_sound.py
"""
from pathlib import Path
import numpy as np
import soundfile as sf

SR = 44100
OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/defenders/sounds/parry.ogg'
BASE = 2502.0                       # the pitch players know from the old note-block chime
# (frequency ratio, loudness, seconds until it has faded to a third)
BELL = [(1.0, .62, .20), (1.004, .28, .24), (2.69, .80, .125), (2.71, .25, .10), (5.02, .20, .05)]
CLINK = [(1.49, .22, .022), (3.31, .16, .014), (4.42, .10, .010)]


def main():
    t = np.arange(int(.75 * SR)) / SR
    x = np.zeros_like(t)
    for ratio, gain, fade in BELL + CLINK:
        x += gain * np.sin(2 * np.pi * BASE * ratio * t) * np.exp(-t / fade)
    tick = np.random.default_rng(3).standard_normal(len(t)) * np.exp(-t / .0025)
    x += .10 * np.diff(tick, prepend=0)                  # the moment of contact
    x *= np.clip(t / .0012, 0, 1) * np.clip((t[-1] - t) / .08, 0, 1)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    sf.write(OUT, (x / np.abs(x).max() * .8).astype('float32'), SR, format='OGG', subtype='VORBIS')


main()
