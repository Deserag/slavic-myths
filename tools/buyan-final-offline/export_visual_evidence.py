"""Package native Minecraft frames for review; no generated or reconstructed scene imagery."""
import base64
from pathlib import Path
from PIL import Image, ImageDraw

root = Path('build/buyan-final-audit')
frames = sorted(root.glob('visual-*/screenshots/buyan-*.png'))
assert len(frames) == 7, frames
sheet = Image.new('RGB', (1600, 4 * 530), '#202020')
draw = ImageDraw.Draw(sheet)
for index, path in enumerate(frames):
    with Image.open(path) as source:
        source.verify()
    with Image.open(path) as source:
        thumbnail = source.convert('RGB')
        thumbnail.thumbnail((800, 500))
        x, y = index % 2 * 800, index // 2 * 530
        sheet.paste(thumbnail, (x, y + 24))
        draw.text((x + 8, y + 6), path.name, fill='white')
out = frames[0].parent / 'native-review-contact-sheet.png'
sheet.save(out)
encoded = base64.b64encode(out.read_bytes()).decode('ascii')
print('BUYAN_NATIVE_CONTACT_BEGIN')
for i in range(0, len(encoded), 2048):
    print('BUYAN_NATIVE_CONTACT_DATA ' + encoded[i:i + 2048])
print('BUYAN_NATIVE_CONTACT_END')
