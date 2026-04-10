#!/usr/bin/env python3
"""Generate QR Drop app icons for iOS and Android."""

import math
import os
from PIL import Image, ImageDraw

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SIZE = 1024

# Gradient colors (top-left to bottom-right)
COLOR_TOP = (88, 86, 214)      # Indigo
COLOR_BOTTOM = (52, 199, 189)  # Teal


def lerp_color(c1, c2, t):
    return tuple(int(a + (b - a) * t) for a, b in zip(c1, c2))


def draw_gradient(img):
    draw = ImageDraw.Draw(img)
    for y in range(SIZE):
        for x in range(SIZE):
            t = (x + y) / (2 * SIZE)
            color = lerp_color(COLOR_TOP, COLOR_BOTTOM, t)
            draw.point((x, y), fill=color)


def draw_rounded_rect(draw, bbox, radius, fill):
    x0, y0, x1, y1 = bbox
    draw.rounded_rectangle(bbox, radius=radius, fill=fill)


def draw_qr_pattern(draw, ox, oy, cell, white):
    """Draw a stylized QR code pattern (not real data, just decorative)."""
    pattern = [
        [1,1,1,1,1,1,1,0,1,0,1,0,1,0,1,1,1,1,1,1,1],
        [1,0,0,0,0,0,1,0,0,1,0,1,0,0,1,0,0,0,0,0,1],
        [1,0,1,1,1,0,1,0,1,0,1,0,1,0,1,0,1,1,1,0,1],
        [1,0,1,1,1,0,1,0,0,1,0,0,0,0,1,0,1,1,1,0,1],
        [1,0,1,1,1,0,1,0,1,0,0,1,1,0,1,0,1,1,1,0,1],
        [1,0,0,0,0,0,1,0,0,1,0,0,1,0,1,0,0,0,0,0,1],
        [1,1,1,1,1,1,1,0,1,0,1,0,1,0,1,1,1,1,1,1,1],
        [0,0,0,0,0,0,0,0,0,0,1,1,0,0,0,0,0,0,0,0,0],
        [1,0,1,0,1,1,1,0,1,1,0,0,1,0,1,0,0,1,0,1,0],
        [0,1,0,0,1,0,0,1,0,0,1,0,0,1,0,1,0,0,1,0,1],
        [1,0,0,1,0,1,1,0,0,1,0,1,1,0,1,0,1,0,0,1,0],
        [0,1,0,0,1,0,0,0,1,0,0,0,0,1,0,0,0,1,0,0,1],
        [1,0,1,1,0,0,1,0,1,1,0,1,0,0,1,0,1,0,1,1,0],
        [0,0,0,0,0,0,0,0,1,0,0,1,0,1,0,1,0,0,0,1,1],
        [1,1,1,1,1,1,1,0,0,1,0,0,1,0,1,0,1,1,0,0,0],
        [1,0,0,0,0,0,1,0,1,0,1,0,0,1,0,0,0,1,0,1,1],
        [1,0,1,1,1,0,1,0,0,1,0,1,1,0,1,0,1,0,0,0,0],
        [1,0,1,1,1,0,1,0,1,0,0,0,1,1,0,1,0,0,1,1,1],
        [1,0,1,1,1,0,1,0,1,1,1,0,0,0,1,0,1,0,1,0,0],
        [1,0,0,0,0,0,1,0,0,0,1,1,0,1,0,0,0,1,0,1,1],
        [1,1,1,1,1,1,1,0,1,0,0,1,1,0,1,0,1,0,0,0,1],
    ]

    gap = max(1, cell // 8)
    for row_idx, row in enumerate(pattern):
        for col_idx, val in enumerate(row):
            if val:
                x = ox + col_idx * cell + gap
                y = oy + row_idx * cell + gap
                draw_rounded_rect(
                    draw,
                    (x, y, x + cell - gap * 2, y + cell - gap * 2),
                    radius=max(1, cell // 6),
                    fill=white,
                )


def draw_drop_arrow(draw, cx, cy, arrow_size, white):
    """Draw a small downward-pointing drop/arrow below the QR pattern."""
    half = arrow_size // 2
    points = [
        (cx - half, cy - half // 3),
        (cx + half, cy - half // 3),
        (cx, cy + half),
    ]
    draw.polygon(points, fill=white)


def make_icon():
    img = Image.new("RGB", (SIZE, SIZE))
    draw_gradient(img)
    draw = ImageDraw.Draw(img)

    white = (255, 255, 255, 230)
    img_rgba = img.convert("RGBA")
    overlay = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)

    qr_grid = 21
    margin = 160
    qr_area = SIZE - margin * 2
    cell = qr_area // qr_grid
    actual_qr = cell * qr_grid
    offset = (SIZE - actual_qr) // 2

    # Shift QR pattern up a bit to make room for the arrow
    qr_y_offset = offset - 40
    draw_qr_pattern(od, offset, qr_y_offset, cell, white)

    arrow_cy = qr_y_offset + actual_qr + 65
    draw_drop_arrow(od, SIZE // 2, arrow_cy, 70, white)

    img_rgba = Image.alpha_composite(img_rgba, overlay)
    return img_rgba.convert("RGB")


def save_ios_icon(img):
    icon_dir = os.path.join(
        REPO_ROOT, "ios", "QRDrop", "QRDrop",
        "Assets.xcassets", "AppIcon.appiconset",
    )
    os.makedirs(icon_dir, exist_ok=True)
    path = os.path.join(icon_dir, "AppIcon.png")
    img.save(path, "PNG")
    print(f"  iOS: {path}")


ANDROID_SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}


def save_android_icons(img):
    res_dir = os.path.join(
        REPO_ROOT, "android", "QRDrop", "app", "src", "main", "res",
    )
    for folder, px in ANDROID_SIZES.items():
        out_dir = os.path.join(res_dir, folder)
        os.makedirs(out_dir, exist_ok=True)
        resized = img.resize((px, px), Image.LANCZOS)
        path = os.path.join(out_dir, "ic_launcher.png")
        resized.save(path, "PNG")
        print(f"  Android {folder}: {path}")


if __name__ == "__main__":
    print("Generating QR Drop icon...")
    icon = make_icon()
    save_ios_icon(icon)
    save_android_icons(icon)
    print("Done!")
