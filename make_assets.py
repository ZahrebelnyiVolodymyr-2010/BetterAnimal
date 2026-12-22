import os
import json
import zlib
import struct
import random

BASE = "src/main/resources/assets/betteranimal"
ENTITY_TEX = f"{BASE}/textures/entity"
ITEM_TEX = f"{BASE}/textures/item"
BLOCK_TEX = f"{BASE}/textures/block"
ITEM_MODELS = f"{BASE}/models/item"
BLOCK_MODELS = f"{BASE}/models/block"
BLOCKSTATES = f"{BASE}/blockstates"

for d in [ENTITY_TEX, ITEM_TEX, BLOCK_TEX, ITEM_MODELS, BLOCK_MODELS, BLOCKSTATES]:
    os.makedirs(d, exist_ok=True)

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

def write_json(filepath, data):
    with open(filepath, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2)

def make_noise_tex(name, rgb, seed=1, size=16, alpha=255):
    rng = random.Random(seed)
    pixels = []
    for y in range(size):
        row = []
        for x in range(size):
            d = rng.randint(-14, 14)
            r = max(0, min(255, rgb[0] + d))
            g = max(0, min(255, rgb[1] + d))
            b = max(0, min(255, rgb[2] + d))
            row.append((r, g, b, alpha))
        pixels.append(row)
    write_png(f"{BLOCK_TEX}/{name}.png", size, size, pixels)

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
    write_png(f"{ENTITY_TEX}/{filename}", w, h, pixels)

def make_magnifying_glass():
    w, h = 16, 16
    pixels = [[(0, 0, 0, 0) for _ in range(w)] for _ in range(h)]
    for i in range(5):
        pixels[14 - i][1 + i] = (120, 75, 40, 255)
        pixels[13 - i][1 + i] = (145, 95, 52, 255)
    for y in range(2, 10):
        for x in range(6, 14):
            dx = x - 9.5
            dy = y - 5.5
            dist = (dx * dx + dy * dy) ** 0.5
            if 2.8 <= dist <= 4.1:
                pixels[y][x] = (210, 175, 75, 255)
            elif dist < 2.8:
                pixels[y][x] = (175, 225, 245, 190)
    pixels[4][8] = (255, 255, 255, 240)
    write_png(f"{ITEM_TEX}/magnifying_glass.png", w, h, pixels)
    write_json(f"{ITEM_MODELS}/magnifying_glass.json", {
        "parent": "item/handheld",
        "textures": {"layer0": "betteranimal:item/magnifying_glass"}
    })

def make_block_item(name, model_name=None):
    target = model_name if model_name else name
    write_json(f"{ITEM_MODELS}/{name}.json", {
        "parent": f"betteranimal:block/{target}"
    })

make_coat("rabbit_white.png", (245, 245, 248), ear_rgb=(215, 65, 75), nose_rgb=(235, 120, 130), seed=10)
make_coat("rabbit_black.png", (32, 32, 36), ear_rgb=(55, 45, 48), nose_rgb=(70, 60, 62), seed=20)
make_coat("rabbit_gray.png", (135, 135, 140), ear_rgb=(165, 125, 125), nose_rgb=(195, 135, 135), seed=30)
make_coat("rabbit_brown.png", (138, 96, 62), ear_rgb=(160, 115, 95), nose_rgb=(195, 135, 135), seed=40)

make_coat("hare_gray.png", (128, 124, 115), ear_rgb=(95, 90, 82), nose_rgb=(160, 115, 110), seed=50)
make_coat("hare_brown.png", (145, 102, 58), ear_rgb=(110, 78, 48), nose_rgb=(165, 115, 110), seed=60)
make_coat("hare_white.png", (242, 244, 248), ear_rgb=(215, 210, 215), nose_rgb=(215, 145, 150), seed=70)

make_magnifying_glass()

# Текстуры материалов
make_noise_tex("hay_0", (215, 185, 65), seed=101)
make_noise_tex("hay_1", (190, 160, 58), seed=102)
make_noise_tex("hay_2", (150, 120, 48), seed=103)
make_noise_tex("hay_3", (105, 78, 36), seed=104)
make_noise_tex("wood_light", (175, 135, 85), seed=105)
make_noise_tex("wood_dark", (95, 65, 40), seed=106)
make_noise_tex("stone_bowl", (130, 130, 135), seed=107)
make_noise_tex("water_fill", (55, 135, 225), seed=108)
make_noise_tex("feed_fill", (195, 145, 50), seed=109)
make_noise_tex("wire_mesh", (165, 175, 180), seed=110)
make_noise_tex("dead_fur", (130, 120, 115), seed=111)

# 1. Подстилка из сена (4 уровня загрязнения)
bs_hay = {"variants": {}}
for d in range(4):
    mname = f"hay_bedding_{d}"
    write_json(f"{BLOCK_MODELS}/{mname}.json", {
        "textures": {"all": f"betteranimal:block/hay_{d}", "particle": f"betteranimal:block/hay_{d}"},
        "elements": [{
            "from":, "to":,
            "faces": {f: {"texture": "#all"} for f in ["north", "south", "east", "west", "up", "down"]}
        }]
    })
    bs_hay["variants"][f"dirtiness={d}"] = {"model": f"betteranimal:block/{mname}"}
write_json(f"{BLOCKSTATES}/hay_bedding.json", bs_hay)
make_block_item("hay_bedding", "hay_bedding_0")
# 2. Кормушка и Поилка
for bname, fill_tex, base_tex in [("feeder", "feed_fill", "wood_light"), ("waterer", "water_fill", "stone_bowl")]:
    bs = {"variants": {}}
    for lvl in range(9):
        mname = f"{bname}_{lvl}"
        elems = [
            {"from":, "to":, "faces": {f: {"texture": "#base"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from":, "to":, "faces": {f: {"texture": "#base"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from":, "to":, "faces": {f: {"texture": "#base"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from":, "to":, "faces": {f: {"texture": "#base"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from":, "to":, "faces": {f: {"texture": "#base"} for f in ["north", "south", "east", "west", "up", "down"]}}
        ]
        if lvl > 0:
            h_fill = 1 + int((lvl / 8.0) * 3.5)
            elems.append({
                "from":, "to": [13, max(2, h_fill), 13],
                "faces": {f: {"texture": "#fill"} for f in ["north", "south", "east", "west", "up", "down"]}
            })
        write_json(f"{BLOCK_MODELS}/{mname}.json", {
            "textures": {"base": f"betteranimal:block/{base_tex}", "fill": f"betteranimal:block/{fill_tex}", "particle": f"betteranimal:block/{base_tex}"},
            "elements": elems
        })
        bs["variants"][f"level={lvl}"] = {"model": f"betteranimal:block/{mname}"}
    write_json(f"{BLOCKSTATES}/{bname}.json", bs)
    make_block_item(bname, f"{bname}_4")

# 3. 10 разных моделей домиков для кроликов
house_styles = [
    ((180, 140, 90), (130, 80, 50), 12),   # 1. Классический светлый с коричневой крышей
    ((110, 75, 45), (75, 50, 30), 12),     # 2. Тёмный дубовый
    ((195, 165, 120), (165, 75, 65), 13),  # 3. Берёзовый с терракотовой крышей
    ((135, 105, 75), (85, 125, 65), 11),   # 4. Лесной с мшистой крышей
    ((155, 115, 80), (155, 115, 80), 10),  # 5. Низкий тоннель
    ((120, 90, 65), (95, 70, 50), 14),     # 6. Высокий теремок
    ((185, 150, 105), (95, 115, 140), 12), # 7. С голубой крышей
    ((140, 95, 60), (195, 170, 80), 12),   # 8. С соломенной крышей
    ((100, 85, 75), (70, 60, 55), 11),     # 9. Домик-пенёк
    ((170, 130, 95), (145, 95, 60), 12)    # 10. Уютная будка
]

for idx, (wall_rgb, roof_rgb, h_top) in enumerate(house_styles, start=1):
    make_noise_tex(f"house_wall_{idx}", wall_rgb, seed=200 + idx)
    make_noise_tex(f"house_roof_{idx}", roof_rgb, seed=300 + idx)
    hname = f"rabbit_house_{idx}"
    write_json(f"{BLOCK_MODELS}/{hname}.json", {
        "textures": {
            "wall": f"betteranimal:block/house_wall_{idx}",
            "roof": f"betteranimal:block/house_roof_{idx}",
            "particle": f"betteranimal:block/house_wall_{idx}"
        },
        "elements": [
            {"from":, "to":, "faces": {f: {"texture": "#wall"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from":, "to": [15, h_top - 2, 15], "faces": {f: {"texture": "#wall"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from":, "to": [3, h_top - 2, 13], "faces": {f: {"texture": "#wall"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from":, "to": [15, h_top - 2, 13], "faces": {f: {"texture": "#wall"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [0, h_top - 2, 0], "to": [16, h_top, 16], "faces": {f: {"texture": "#roof"} for f in ["north", "south", "east", "west", "up", "down"]}}
        ]
    })
    write_json(f"{BLOCKSTATES}/{hname}.json", {
        "variants": {
            "facing=north": {"model": f"betteranimal:block/{hname}"},
            "facing=east": {"model": f"betteranimal:block/{hname}", "y": 90},
            "facing=south": {"model": f"betteranimal:block/{hname}", "y": 180},
            "facing=west": {"model": f"betteranimal:block/{hname}", "y": 270}
        }
    })
    make_block_item(hname)

# 4. Гнездо / Кубло в 1 блок
bs_nest = {"variants": {}}
for k in range(5):
    mname = f"rabbit_nest_{k}"
    elems = [
        {"from":, "to":, "faces": {f: {"texture": "#hay"} for f in ["north", "south", "east", "west", "up", "down"]}},
        {"from":, "to":, "faces": {f: {"texture": "#hay"} for f in ["north", "south", "east", "west", "up", "down"]}},
        {"from":, "to":, "faces": {f: {"texture": "#hay"} for f in ["north", "south", "east", "west", "up", "down"]}},
        {"from":, "to":, "faces": {f: {"texture": "#hay"} for f in ["north", "south", "east", "west", "up", "down"]}},
        {"from":, "to":, "faces": {f: {"texture": "#hay"} for f in ["north", "south", "east", "west", "up", "down"]}}
    ]
    kit_coords = [([4, 3, 4], [7, 5, 7]), ([9, 3, 4], [12, 5, 7]), ([4, 3, 9], [7, 5, 12]), ([9, 3, 9], [12, 5, 12])]
    for i in range(k):
        elems.append({
            "from": kit_coords[i][0], "to": kit_coords[i][1],
            "faces": {f: {"texture": "#kit"} for f in ["north", "south", "east", "west", "up", "down"]}
        })
    write_json(f"{BLOCK_MODELS}/{mname}.json", {
        "textures": {"hay": "betteranimal:block/hay_0", "kit": "betteranimal:block/dead_fur", "particle": "betteranimal:block/hay_0"},
        "elements": elems
    })
    bs_nest["variants"][f"kits={k}"] = {"model": f"betteranimal:block/{mname}"}
write_json(f"{BLOCKSTATES}/rabbit_nest.json", bs_nest)
make_block_item("rabbit_nest", "rabbit_nest_2")

# 5. Три вида клеток (с поддержкой вложенной подстилки из сена)
for cname, x_min, x_max in [("small_cage", 2, 14), ("medium_cage", 0, 16), ("large_cage", 0, 16)]:
    bs_cage = {"variants": {}}
    for has_bed in ["false", "true"]:
        for dirt in range(4):
            mname = f"{cname}_{has_bed}_{dirt}"
            elems = [
                {"from": [x_min, 0, 0], "to": [x_max, 1, 16], "faces": {f: {"texture": "#wood"} for f in ["north", "south", "east", "west", "up", "down"]}},
                {"from": [x_min, 15, 0], "to": [x_max, 16, 16], "faces": {f: {"texture": "#wood"} for f in ["north", "south", "east", "west", "up", "down"]}},
                {"from": [x_min, 1, 15], "to": [x_max, 15, 16], "faces": {f: {"texture": "#wood"} for f in ["north", "south", "east", "west", "up", "down"]}},
                {"from": [x_min, 1, 0], "to": [x_min + 1, 15, 15], "faces": {f: {"texture": "#wire"} for f in ["north", "south", "east", "west", "up", "down"]}},
                {"from": [x_max - 1, 1, 0], "to": [x_max, 15, 15], "faces": {f: {"texture": "#wire"} for f in ["north", "south", "east", "west", "up", "down"]}}
            ]
            if has_bed == "true":
                elems.append({
                    "from": [x_min + 1, 1, 1], "to": [x_max - 1, 3, 15],
                    "faces": {f: {"texture": "#hay"} for f in ["north", "south", "east", "west", "up", "down"]}
                })
            write_json(f"{BLOCK_MODELS}/{mname}.json", {
                "textures": {
                    "wood": "betteranimal:block/wood_dark",
                    "wire": "betteranimal:block/wire_mesh",
                    "hay": f"betteranimal:block/hay_{dirt}",
                    "particle": "betteranimal:block/wood_dark"
                },
                "elements": elems
            })
            for facing, rot in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
                entry = {"model": f"betteranimal:block/{mname}"}
                if rot > 0:
                    entry["y"] = rot
                bs_cage["variants"][f"dirtiness={dirt},facing={facing},has_bedding={has_bed}"] = entry
    write_json(f"{BLOCKSTATES}/{cname}.json", bs_cage)
    make_block_item(cname, f"{cname}_true_0")

# 6. Мёртвая тушка
write_json(f"{BLOCK_MODELS}/dead_rabbit.json", {
    "textures": {"fur": "betteranimal:block/dead_fur", "particle": "betteranimal:block/dead_fur"},
    "elements": [
        {"from":, "to":, "faces": {f: {"texture": "#fur"} for f in ["north", "south", "east", "west", "up", "down"]}},
        {"from":, "to":, "faces": {f: {"texture": "#fur"} for f in ["north", "south", "east", "west", "up", "down"]}}
    ]
})
write_json(f"{BLOCKSTATES}/dead_rabbit.json", {
    "variants": {"": {"model": "betteranimal:block/dead_rabbit"}}
})

print("All BetterAnimal textures, models & blockstates generated successfully!")
