#!/usr/bin/env python3
"""Fetch the user-approved Azkar icon and generate Android launcher resources."""
from pathlib import Path
from urllib.request import Request, urlopen
from PIL import Image, ImageChops, ImageDraw
import io

URL = "https://www.dropbox.com/scl/fi/7pgqkvk52zmg53nt8hhr8/file_00000000d218820aac6fbf79fcfcc029.png?rlkey=91211ntb4w1ib9eo5met1q9e9&dl=1"
ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "brand" / "icon" / "azkar-launcher-original.png"
RES = ROOT / "androidApp" / "src" / "main" / "res"

req = Request(URL, headers={"User-Agent": "Azkar-Android-Build/1.0"})
with urlopen(req, timeout=60) as response:
    payload = response.read()
if not payload.startswith(b"\x89PNG\r\n\x1a\n"):
    raise SystemExit("Dropbox did not return the expected original PNG bytes.")
SOURCE.parent.mkdir(parents=True, exist_ok=True)
SOURCE.write_bytes(payload)

image = Image.open(io.BytesIO(payload)).convert("RGBA")
# Remove only the external white canvas; preserve the gold rounded-square artwork.
rgb = image.convert("RGB")
diff = ImageChops.difference(rgb, Image.new("RGB", rgb.size, (255, 255, 255))).convert("L")
bbox = diff.point(lambda p: 255 if p > 28 else 0).getbbox()
if not bbox:
    raise SystemExit("Icon artwork could not be detected in the source image.")
image = image.crop(bbox)
side = min(image.size)
left = (image.width - side) // 2
top = (image.height - side) // 2
image = image.crop((left, top, left + side, top + side))

# The original already contains its gold rounded-square frame. Alpha outside that
# frame keeps legacy launcher icons clean on different launcher backgrounds.
mask = Image.new("L", (side, side), 0)
draw = ImageDraw.Draw(mask)
draw.rounded_rectangle((0, 0, side - 1, side - 1), radius=int(side * 0.105), fill=255)
image.putalpha(mask)

sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
for density, px in sizes.items():
    folder = RES / f"mipmap-{density}"
    folder.mkdir(parents=True, exist_ok=True)
    image.resize((px, px), Image.Resampling.LANCZOS).save(folder / "ic_launcher.png", optimize=True)
    image.resize((px, px), Image.Resampling.LANCZOS).save(folder / "ic_launcher_round.png", optimize=True)

# Adaptive icon foreground is constrained to the Android safe zone (66%).
canvas = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
fg = image.resize((280, 280), Image.Resampling.LANCZOS)
canvas.alpha_composite(fg, ((432 - 280) // 2, (432 - 280) // 2))
for name in ("ic_launcher_foreground.png",):
    folder = RES / "mipmap-xxxhdpi"
    canvas.save(folder / name, optimize=True)

adaptive = RES / "mipmap-anydpi-v26"
adaptive.mkdir(parents=True, exist_ok=True)
xml = '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/azkar_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
</adaptive-icon>
'''
(adaptive / "ic_launcher.xml").write_text(xml, encoding="utf-8")
(adaptive / "ic_launcher_round.xml").write_text(xml, encoding="utf-8")
values = RES / "values"
values.mkdir(parents=True, exist_ok=True)
colors = values / "colors.xml"
existing = colors.read_text(encoding="utf-8") if colors.exists() else '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n</resources>\n'
if "azkar_launcher_background" not in existing:
    existing = existing.replace("</resources>", '    <color name="azkar_launcher_background">#063B2D</color>\n</resources>')
colors.write_text(existing, encoding="utf-8")
print(f"Generated launcher assets from original PNG ({len(payload)} bytes).")
