import os
import json
import zlib
import struct
import random

ENTITY_TEX_DIR = "src/main/resources/assets/betteranimal/textures/entity"
ITEM_TEX_DIR = "src/main/resources/assets/betteranimal/textures/item"
BLOCK_TEX_DIR = "src/main/resources/assets/betteranimal/textures/block"
ITEM_MODEL_DIR = "src/main/resources/assets/betteranimal/models/item"

os.makedirs(ENTITY_TEX_DIR, exist_ok=True)
os.makedirs(ITEM_TEX_DIR, exist_ok=True)
os.makedirs(BLOCK_TEX_DIR, exist_ok=True)
os.makedirs(ITEM_MODEL_DIR, exist_ok=True)

def write_png(filepath, width, height, pixels):
    raw = bytearray()
    for row in pixels:
        raw.append(0)
        for r, g, b, a in row:
            raw.extend((r, g, b, a))

    def chunk(tag, data):
        return struct.pack("!I", len(data)) + tag + data + struct.pack("!I", zlib.crc32(tag + data) & 0xffffffff)

    ihdr = struct.pack("!IIBBBBB", width, height, 8, 6, 0, 0, 0)
    idat = zlib.compress(bytes(raw), 9)
    with open(filepath, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", idat) + chunk(b"IEND", b""))

def make_coat(filename, base_rgb, ear_rgb=None, nose_rgb=(210, 140, 140), seed=1):
    rng = random.Random(seed)
    w, h = 64, 64
    pixels = []
    for y in range(h):
        row = []
        for x in range(w):
            delta = rng.randint(-10, 10)
            r = max(0, min(255, base_rgb[0] + delta))
            g = max(0, min(255, base_rgb[1] + delta))
            b = max(0, min(255, base_rgb[2] + delta))

            if ear_rgb and 20 <= x <= 36 and 16 <= y <= 28:
                r = max(0, min(255, ear_rgb[0] + delta))
                g = max(0, min(255, ear_rgb[1] + delta))
                b = max(0, min(255, ear_rgb[2] + delta))

            if 0 <= x <= 6 and 16 <= y <= 22:
                r, g, b = nose_rgb

            row.append((r, g, b, 255))
        pixels.append(row)
    write_png(os.path.join(ENTITY_TEX_DIR, filename), w, h, pixels)

def make_magnifying_glass():
    w, h = 16, 16
    pixels = [[(0, 0, 0, 0) for _ in range(w)] for _ in range(h)]
    # Деревянная ручка (левый нижний угол)
    for i in range(5):
        pixels[14 - i][1 + i] = (120, 75, 40, 255)
        pixels[13 - i][1 + i] = (145, 95, 52, 255)
    # Ободок и линза (правый верхний угол)
    for y in range(2, 10):
        for x in range(6, 14):
            dx = x - 9.5
            dy = y - 5.5
            dist = (dx * dx + dy * dy) ** 0.5
            if 2.8 <= dist <= 4.1:
                pixels[y][x] = (210, 175, 75, 255) # Золотистая оправа
            elif dist < 2.8:
                pixels[y][x] = (175, 225, 245, 190) # Стекло линзы
    pixels[4][8] = (255, 255, 255, 240) # Блик на стекле
    write_png(os.path.join(ITEM_TEX_DIR, "magnifying_glass.png"), w, h, pixels)

    model = {
        "parent": "item/handheld",
        "textures": {
            "layer0": "betteranimal:item/magnifying_glass"
        }
    }
    with open(os.path.join(ITEM_MODEL_DIR, "magnifying_glass.json"), "w", encoding="utf-8") as f:
        json.dump(model, f, indent=2)

# Генерация текстур кроликов и зайцев
make_coat("rabbit_white.png", (245, 245, 248), ear_rgb=(215, 65, 75), nose_rgb=(235, 120, 130), seed=10)
make_coat("rabbit_black.png", (32, 32, 36), ear_rgb=(55, 45, 48), nose_rgb=(70, 60, 62), seed=20)
make_coat("rabbit_gray.png", (135, 135, 140), ear_rgb=(165, 125, 125), nose_rgb=(195, 135, 135), seed=30)
make_coat("rabbit_brown.png", (138, 96, 62), ear_rgb=(160, 115, 95), nose_rgb=(195, 135, 135), seed=40)

make_coat("hare_gray.png", (128, 124, 115), ear_rgb=(95, 90, 82), nose_rgb=(160, 115, 110), seed=50)
make_coat("hare_brown.png", (145, 102, 58), ear_rgb=(110, 78, 48), nose_rgb=(165, 115, 110), seed=60)
make_coat("hare_white.png", (242, 244, 248), ear_rgb=(215, 210, 215), nose_rgb=(215, 145, 150), seed=70)

# Генерация лупы
make_magnifying_glass()

print("All BetterAnimal textures & models generated successfully!")
