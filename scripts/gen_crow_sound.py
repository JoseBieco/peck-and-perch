"""Placeholder rooster crow, synthesized (no third-party audio): four rising/falling harmonic notes.

Run from the repo root (needs numpy and ffmpeg): python scripts/gen_crow_sound.py
"""
import subprocess
import wave

import numpy as np

RATE = 44100
# (duration s, start Hz, end Hz) for "co-co-ri-cóóó"
NOTES = [(0.14, 520, 600), (0.14, 560, 640), (0.22, 640, 820), (0.9, 900, 560)]
GAP = 0.04
rng = np.random.default_rng(7)
out = []
for dur, f0, f1 in NOTES:
    n = int(dur * RATE)
    t = np.arange(n) / RATE
    f = np.linspace(f0, f1, n) * (1 + 0.02 * np.sin(2 * np.pi * 28 * t))  # throat vibrato
    phase = 2 * np.pi * np.cumsum(f) / RATE
    tone = sum(a * np.sin(k * phase) for k, a in [(1, 1.0), (2, 0.6), (3, 0.35), (4, 0.2), (5, 0.12)])
    tone += 0.08 * rng.standard_normal(n)  # breath
    env = np.minimum(1, t / 0.02) * np.minimum(1, (dur - t) / 0.06)
    out += [tone * env, np.zeros(int(GAP * RATE))]
sig = np.concatenate(out)
sig = (sig / np.abs(sig).max() * 0.8 * 32767).astype(np.int16)
with wave.open('build/rooster_crow.wav', 'wb') as w:
    w.setnchannels(1); w.setsampwidth(2); w.setframerate(RATE); w.writeframes(sig.tobytes())
subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', 'build/rooster_crow.wav', '-c:a', 'libvorbis', '-q:a', '5',
                'common/src/main/resources/assets/peckandperch/sounds/rooster_crow.ogg'], check=True)
print('ok', len(sig) / RATE, 's')
