#!/usr/bin/env python3
"""Generate FreeFall's launcher icon: a white parachute carrying a gold arrow on a night-blue tile.

Writes res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png (48..192 px).
Also writes build/icon-512.png for store listings.

Usage:  python3 tools/icon.py          (needs Pillow: pip install pillow)
"""
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}

BG_TOP = (20, 28, 61)
BG_BOTTOM = (50, 68, 180)
CANOPY = (240, 244, 255)
LINES = (225, 232, 255)
ARROW = (255, 200, 80)
ARROW_EDGE = (255, 150, 40)


def lerp(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(len(a)))


def draw_master(S=1024):
    """Draw the icon on an S x S canvas (design units are 0..1 of S)."""
    u = lambda v: v * S

    # background: vertical gradient in a rounded square
    grad = Image.new("RGBA", (S, S))
    gd = ImageDraw.Draw(grad)
    for y in range(S):
        gd.line([(0, y), (S, y)], fill=lerp(BG_TOP, BG_BOTTOM, y / (S - 1)) + (255,))
    mask = Image.new("L", (S, S), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, S - 1, S - 1], radius=u(0.22), fill=255)
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    img.paste(grad, (0, 0), mask)

    d = ImageDraw.Draw(img)
    cx = u(0.5)
    left, right = u(0.235), u(0.765)
    top, rim = u(0.20), u(0.445)          # canopy dome top and scalloped rim
    apex = (cx, u(0.72))                # where the lines meet (top of the arrow)

    # suspension lines (drawn first, canopy covers their tops)
    lobes = 4
    w = (right - left) / lobes
    anchors = [left + i * w for i in range(lobes + 1)]
    lw = max(2, int(u(0.011)))
    for x in anchors:
        d.line([(x, rim + u(0.01)), apex], fill=LINES + (235,), width=lw)

    # canopy: half-ellipse dome
    d.pieslice([left, top, right, rim + (rim - top)], 180, 360, fill=CANOPY + (255,))
    # scallops along the rim (small arcs hanging below each panel)
    sag = u(0.055)
    for i in range(lobes):
        x0, x1 = anchors[i], anchors[i + 1]
        d.pieslice([x0, rim - sag, x1, rim + sag], 0, 180, fill=CANOPY + (255,))
    # gold arrow: a notched chevron pointing down, like something falling fast
    aw, ah = u(0.072), u(0.10)
    ay = apex[1]
    arrow = [(cx, ay), (cx + aw, ay + ah), (cx, ay + ah * 0.72), (cx - aw, ay + ah)]
    d.polygon(arrow, fill=ARROW + (255,))
    d.line(arrow + [arrow[0]], fill=ARROW_EDGE + (255,), width=max(1, int(u(0.004))), joint="curve")

    return img


def main():
    master = draw_master(1024)
    for dpi, px in SIZES.items():
        d = os.path.join(ROOT, "res", "mipmap-" + dpi)
        os.makedirs(d, exist_ok=True)
        master.resize((px, px), Image.LANCZOS).save(os.path.join(d, "ic_launcher.png"))
        print("wrote", os.path.relpath(os.path.join(d, "ic_launcher.png"), ROOT), px)
    os.makedirs(os.path.join(ROOT, "build"), exist_ok=True)
    master.resize((512, 512), Image.LANCZOS).save(os.path.join(ROOT, "build", "icon-512.png"))
    print("wrote build/icon-512.png 512")


if __name__ == "__main__":
    main()
