"""Rebuild the missing scalp, sleeves and original synthetic resident voices."""
from pathlib import Path
import json
import numpy as np
import soundfile as sf
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
textures = ROOT / 'src/main/resources/assets/slavicmyths/textures/entity'
for index in range(5):
    path = textures / f'posad_resident_{index}.png'
    im = Image.open(path).convert('RGBA')
    p = im.load()
    hair = p[9, 9]
    cloth = p[20, 22]
    trim = tuple(max(0, int(c * .72)) for c in cloth[:3]) + (255,)
    # Vanilla 64x64 humanoid UV: head crown and all four sides of both arms.
    for y in range(8):
        for x in range(8, 16):
            p[x, y] = trim if y in (0, 7) or x in (8, 15) else hair
    for x0, y0 in ((40, 16), (32, 48)):
        for y in range(y0, y0 + 16):
            for x in range(x0, x0 + 16):
                # Keep the lower hand and put a complete cuff above it.
                if y >= y0 + 5:
                    p[x, y] = trim if y in (y0 + 10, y0 + 11) else cloth
    im.save(path)

sounds = ROOT / 'src/main/resources/assets/slavicmyths/sounds/posad'
sounds.mkdir(parents=True, exist_ok=True)
rate = 22050
for name, duration, base in [('resident_idle', .62, 115), ('resident_hurt', .34, 168), ('resident_death', .83, 92)]:
    t = np.arange(int(rate * duration)) / rate
    rng = np.random.default_rng(731 + len(name))
    phase = 2 * np.pi * (base * t + (14 if name == 'resident_hurt' else -9) * t * t)
    voice = .5 * np.sin(phase) + .24 * np.sin(2 * phase) + .12 * np.sin(3 * phase)
    grit = rng.normal(0, .08, len(t))
    envelope = np.minimum(1, t / .045) * np.minimum(1, (duration - t) / .12)
    sf.write(sounds / f'{name}.ogg', ((voice + grit) * envelope * .35).astype('float32'), rate, format='OGG', subtype='VORBIS')

manifest = ROOT / 'src/main/resources/assets/slavicmyths/sounds.json'
data = json.loads(manifest.read_text(encoding='utf-8'))
for name in ('resident_idle', 'resident_hurt', 'resident_death'):
    data['posad_' + name] = {'subtitle': 'subtitles.slavicmyths.posad_' + name, 'sounds': ['slavicmyths:posad/' + name]}
manifest.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
