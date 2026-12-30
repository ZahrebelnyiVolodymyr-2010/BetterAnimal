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
GEO_DIR = f"{BASE}/geo"
ANIM_DIR = f"{BASE}/animations"
LANG_DIR = f"{BASE}/lang"

for d in (ENTITY_TEX, ITEM_TEX, BLOCK_TEX, ITEM_MODELS, BLOCK_MODELS, BLOCKSTATES, GEO_DIR, ANIM_DIR, LANG_DIR):
    os.makedirs(d, exist_ok=True)

def v(*args):
    return list(args)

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
        json.dump(data, f, indent=2, ensure_ascii=False)

def box_elem(x1, y1, z1, x2, y2, z2, tex_key):
    return {
        "from": v(x1, y1, z1),
        "to": v(x2, y2, z2),
        "faces": {f: {"texture": tex_key} for f in ("north", "south", "east", "west", "up", "down")}
    }

def fill_rect(pixels, x0, y0, w, h, rgb, rng, variance=8):
    for y in range(y0, min(len(pixels), y0 + h)):
        for x in range(x0, min(len(pixels[0]), x0 + w)):
            d = rng.randint(-variance, variance) if variance > 0 else 0
            r = max(0, min(255, rgb[0] + d))
            g = max(0, min(255, rgb[1] + d))
            b = max(0, min(255, rgb[2] + d))
            pixels[y][x] = (r, g, b, 255)

def make_coat(filename, base_rgb, belly_rgb, ear_inner_rgb, nose_rgb, eye_rgb, ear_tip_rgb=None, seed=1):
    rng = random.Random(seed)
    w, h = 64, 64
    pixels = [[(base_rgb[0], base_rgb[1], base_rgb[2], 255) for _ in range(w)] for _ in range(h)]

    fill_rect(pixels, 0, 0, 64, 64, base_rgb, rng, variance=9)
    fill_rect(pixels, 32, 0, 32, 18, belly_rgb, rng, variance=6)

    fill_rect(pixels, 32, 18, 24, 18, base_rgb, rng, variance=6)
    fill_rect(pixels, 35, 21, 6, 13, ear_inner_rgb, rng, variance=4)
    fill_rect(pixels, 45, 21, 6, 13, ear_inner_rgb, rng, variance=4)
    if ear_tip_rgb:
        fill_rect(pixels, 32, 18, 24, 4, ear_tip_rgb, rng, variance=3)

    pixels[24][2] = (eye_rgb[0], eye_rgb[1], eye_rgb[2], 255)
    pixels[25][2] = (eye_rgb[0], eye_rgb[1], eye_rgb[2], 255)
    pixels[24][3] = (240, 240, 240, 255)

    pixels[24][11] = (eye_rgb[0], eye_rgb[1], eye_rgb[2], 255)
    pixels[25][11] = (eye_rgb[0], eye_rgb[1], eye_rgb[2], 255)
    pixels[24][10] = (240, 240, 240, 255)

    fill_rect(pixels, 24, 18, 6, 6, nose_rgb, rng, variance=2)

    write_png(f"{ENTITY_TEX}/{filename}", w, h, pixels)

def make_mc_block_tex(name, palette, seed=1):
    rng = random.Random(seed)
    pixels = []
    for y in range(16):
        row = []
        for x in range(16):
            c = list(palette[rng.randint(0, len(palette) - 1)])
            if x == 0 or y == 0:
                c = [min(255, int(val * 1.15)) for val in c]
            elif x == 15 or y == 15:
                c = [max(0, int(val * 0.78)) for val in c]
            row.append((c[0], c[1], c[2], 255))
        pixels.append(row)
    write_png(f"{BLOCK_TEX}/{name}.png", 16, 16, pixels)

def make_plank_tex(name, base_rgb, seed=1):
    rng = random.Random(seed)
    pixels = []
    for y in range(16):
        row = []
        is_seam = (y % 4 == 0)
        for x in range(16):
            d = rng.randint(-10, 10)
            mult = 0.68 if is_seam else (1.08 if y % 4 == 1 else 1.0)
            r = max(0, min(255, int((base_rgb[0] + d) * mult)))
            g = max(0, min(255, int((base_rgb[1] + d) * mult)))
            b = max(0, min(255, int((base_rgb[2] + d) * mult)))
            row.append((r, g, b, 255))
        pixels.append(row)
    write_png(f"{BLOCK_TEX}/{name}.png", 16, 16, pixels)

def make_log_tex(name, bark_rgb, seed=1):
    rng = random.Random(seed)
    pixels = []
    for y in range(16):
        row = []
        for x in range(16):
            stripe = 0.82 if x % 3 == 0 else 1.05
            d = rng.randint(-8, 8)
            r = max(0, min(255, int((bark_rgb[0] + d) * stripe)))
            g = max(0, min(255, int((bark_rgb[1] + d) * stripe)))
            b = max(0, min(255, int((bark_rgb[2] + d) * stripe)))
            row.append((r, g, b, 255))
        pixels.append(row)
    write_png(f"{BLOCK_TEX}/{name}.png", 16, 16, pixels)

def make_magnifying_glass():
    grid = (
        "................",
        ".......OOOO.....",
        "......OLLLLOO...",
        ".....OLWLLLLLO..",
        ".....OLWLLLLLO..",
        ".....OLLLLLLLO..",
        "......OLLLLLO...",
        ".....HHOOOOO....",
        "....HWH.........",
        "...HWH..........",
        "..HWH...........",
        ".HWH............",
        ".HH.............",
        "................",
        "................",
        "................"
    )
    cmap = {
        ".": (0, 0, 0, 0),
        "O": (198, 152, 48, 255),
        "L": (155, 215, 245, 220),
        "W": (245, 252, 255, 255),
        "H": (115, 68, 34, 255)
    }
    pixels = [[cmap[ch] for ch in row] for row in grid]
    write_png(f"{ITEM_TEX}/magnifying_glass.png", 16, 16, pixels)
    write_json(f"{ITEM_MODELS}/magnifying_glass.json", {
        "parent": "item/handheld",
        "textures": {"layer0": "betteranimal:item/magnifying_glass"}
    })

def make_heart_carrot():
    grid = (
        "................",
        "...........GG...",
        "..........GGGG..",
        ".........GGGG...",
        "........OOOG....",
        ".......OOOO.....",
        "......OOOO......",
        "..RR.RR.O.......",
        ".RRRRRRR........",
        ".RRRRRRR........",
        "..RRRRR.........",
        "...RRR..........",
        "....R...........",
        "................",
        "................",
        "................"
    )
    cmap = {
        ".": (0, 0, 0, 0),
        "G": (62, 168, 52, 255),
        "O": (236, 128, 34, 255),
        "R": (232, 36, 56, 255)
    }
    pixels = [[cmap[ch] for ch in row] for row in grid]
    write_png(f"{ITEM_TEX}/heart_carrot.png", 16, 16, pixels)
    write_json(f"{ITEM_MODELS}/heart_carrot.json", {
        "parent": "item/generated",
        "textures": {"layer0": "betteranimal:item/heart_carrot"}
    })

def make_block_item(name, model_name=None):
    target = model_name if model_name else name
    write_json(f"{ITEM_MODELS}/{name}.json", {
        "parent": f"betteranimal:block/{target}",
        "display": {
            "gui": {"rotation": v(30, 225, 0), "translation": v(0, 0, 0), "scale": v(0.625, 0.625, 0.625)},
            "ground": {"rotation": v(0, 0, 0), "translation": v(0, 3, 0), "scale": v(0.25, 0.25, 0.25)},
            "fixed": {"rotation": v(0, 0, 0), "translation": v(0, 0, 0), "scale": v(0.5, 0.5, 0.5)},
            "thirdperson_righthand": {"rotation": v(75, 45, 0), "translation": v(0, 2.5, 0), "scale": v(0.375, 0.375, 0.375)},
            "firstperson_righthand": {"rotation": v(0, 45, 0), "translation": v(0, 0, 0), "scale": v(0.4, 0.4, 0.4)}
        }
    })

for egg in ("giant_rabbit_spawn_egg", "european_rabbit_spawn_egg", "hare_spawn_egg"):
    write_json(f"{ITEM_MODELS}/{egg}.json", {"parent": "item/template_spawn_egg"})

make_coat("rabbit_white.png", (245, 245, 248), (252, 252, 255), (225, 85, 95), (235, 130, 140), (205, 30, 40), seed=10)
make_coat("rabbit_black.png", (30, 30, 34), (46, 46, 52), (75, 55, 58), (65, 55, 58), (15, 15, 18), seed=20)
make_coat("rabbit_gray.png", (136, 136, 142), (178, 178, 184), (185, 135, 138), (195, 135, 135), (20, 20, 24), seed=30)
make_coat("rabbit_brown.png", (148, 102, 62), (192, 152, 112), (188, 135, 118), (195, 135, 135), (20, 20, 24), seed=40)

make_coat("hare_gray.png", (130, 124, 114), (218, 214, 205), (165, 142, 128), (155, 112, 105), (22, 20, 18), ear_tip_rgb=(28, 26, 24), seed=50)
make_coat("hare_brown.png", (152, 108, 64), (226, 218, 202), (175, 142, 115), (160, 115, 108), (22, 20, 18), ear_tip_rgb=(28, 26, 24), seed=60)
make_coat("hare_white.png", (244, 246, 250), (252, 253, 255), (220, 205, 210), (215, 145, 150), (25, 25, 28), ear_tip_rgb=(35, 35, 40), seed=70)

make_magnifying_glass()
make_heart_carrot()

make_mc_block_tex("hay_0", ((218, 188, 62), (198, 168, 48), (232, 204, 78)), seed=101)
make_mc_block_tex("hay_1", ((192, 162, 55), (172, 144, 44), (205, 175, 65)), seed=102)
make_mc_block_tex("hay_2", ((148, 118, 46), (128, 98, 36), (162, 130, 52)), seed=103)
make_mc_block_tex("hay_3", ((98, 72, 32), (82, 58, 24), (112, 84, 38)), seed=104)
make_mc_block_tex("hay_4", ((68, 48, 22), (56, 38, 16), (80, 58, 28)), seed=113)
make_plank_tex("wood_light", (184, 148, 94), seed=105)
make_plank_tex("wood_dark", (102, 70, 42), seed=106)
make_log_tex("bark_dark", (76, 54, 34), seed=112)
make_mc_block_tex("stone_bowl", ((125, 125, 130), (140, 140, 145), (108, 108, 112)), seed=107)
make_mc_block_tex("water_fill", ((52, 128, 224), (68, 144, 238), (44, 115, 208)), seed=108)
make_mc_block_tex("feed_fill", ((204, 156, 52), (186, 138, 42), (218, 172, 64)), seed=109)
make_mc_block_tex("wire_mesh", ((155, 165, 172), (175, 185, 192), (125, 135, 142)), seed=110)
make_mc_block_tex("dead_fur", ((132, 122, 116), (116, 106, 100), (146, 136, 130)), seed=111)

bs_hay = {"variants": {}}
for d in range(4):
    mname = f"hay_bedding_{d}"
    write_json(f"{BLOCK_MODELS}/{mname}.json", {
        "textures": {"all": f"betteranimal:block/hay_{d}", "particle": f"betteranimal:block/hay_{d}"},
        "elements": [
            box_elem(0, 0, 0, 16, 1.5, 16, "#all"),
            box_elem(1, 1.5, 1, 6, 2.2, 7, "#all"),
            box_elem(8, 1.5, 5, 15, 2.3, 14, "#all")
        ]
    })
    bs_hay["variants"][f"dirtiness={d}"] = {"model": f"betteranimal:block/{mname}"}
write_json(f"{BLOCKSTATES}/hay_bedding.json", bs_hay)
make_block_item("hay_bedding", "hay_bedding_0")
for bname, fill_tex, base_tex in (("feeder", "feed_fill", "wood_light"), ("waterer", "water_fill", "stone_bowl")):
    bs = {"variants": {}}
    for lvl in range(11):
        mname = f"{bname}_{lvl}"
        elems = [
            box_elem(2, 0, 2, 14, 1, 14, "#base"),
            box_elem(2, 1, 2, 14, 5, 3, "#base"),
            box_elem(2, 1, 13, 14, 5, 14, "#base"),
            box_elem(2, 1, 3, 3, 5, 13, "#base"),
            box_elem(13, 1, 3, 14, 5, 13, "#base")
        ]
        if lvl > 0:
            h_fill = 1 + int((min(lvl, 10) / 10.0) * 3.5)
            elems.append(box_elem(3, 1, 3, 13, max(2, h_fill), 13, "#fill"))
        write_json(f"{BLOCK_MODELS}/{mname}.json", {
            "textures": {
                "base": f"betteranimal:block/{base_tex}",
                "fill": f"betteranimal:block/{fill_tex}",
                "particle": f"betteranimal:block/{base_tex}"
            },
            "elements": elems
        })
        bs["variants"][f"level={lvl}"] = {"model": f"betteranimal:block/{mname}"}
    write_json(f"{BLOCKSTATES}/{bname}.json", bs)
    make_block_item(bname, f"{bname}_5")

house_configs = (
    ((184, 148, 94), (132, 82, 52), "gable"),
    ((108, 74, 44), (72, 48, 28), "gable"),
    ((212, 196, 158), (168, 76, 62), "terrace"),
    ((138, 108, 76), (82, 136, 58), "moss_hut"),
    ((154, 114, 78), (128, 92, 60), "tunnel"),
    ((124, 92, 66), (96, 70, 50), "tower"),
    ((188, 154, 108), (86, 122, 158), "gable"),
    ((144, 98, 62), (214, 184, 68), "barn"),
    ((96, 82, 72), (68, 58, 52), "stump"),
    ((172, 132, 96), (148, 96, 62), "porch")
)

for idx, (wall_rgb, roof_rgb, shape_type) in enumerate(house_configs, start=1):
    make_plank_tex(f"house_wall_{idx}", wall_rgb, seed=200 + idx)
    make_plank_tex(f"house_roof_{idx}", roof_rgb, seed=300 + idx)
    hname = f"rabbit_house_{idx}"

    elems = [
        box_elem(-4, 0, -4, 20, 1, 20, "#wall"),
        box_elem(-4, 1, -4, -2, 13, -2, "#post"),
        box_elem(18, 1, -4, 20, 13, -2, "#post"),
        box_elem(-4, 1, 18, -2, 13, 20, "#post"),
        box_elem(18, 1, 18, 20, 13, 20, "#post"),
        box_elem(-4, 1, -2, -3, 13, 18, "#wall"),
        box_elem(19, 1, -2, 20, 13, 18, "#wall"),
        box_elem(-2, 11, -4, 18, 13, -3, "#post")
    ]

    if shape_type == "tunnel":
        elems.extend((
            box_elem(-2, 11, 19, 18, 13, 20, "#post"),
            box_elem(-5, 13, -5, 21, 14.5, 21, "#roof"),
            box_elem(-2, 14.5, -5, 18, 16, 21, "#roof")
        ))
    else:
        elems.extend((
            box_elem(-2, 1, 19, 18, 6, 20, "#wall"),
            box_elem(-2, 6, 19, 4, 10, 20, "#wall"),
            box_elem(12, 6, 19, 18, 10, 20, "#wall"),
            box_elem(-2, 10, 19, 18, 13, 20, "#wall")
        ))

    if shape_type == "gable":
        elems.extend((
            box_elem(-5, 13, -5, 21, 14.5, 21, "#roof"),
            box_elem(-2, 14.5, -5, 18, 16, 21, "#roof"),
            box_elem(1, 16, -5, 15, 17.5, 21, "#roof"),
            box_elem(5, 17.5, -5, 11, 18.5, 21, "#post")
        ))
    elif shape_type == "terrace":
        elems.extend((
            box_elem(-5, 13, -5, 21, 14.5, 21, "#roof"),
            box_elem(-5, 14.5, 19, 21, 16, 21, "#post"),
            box_elem(-5, 14.5, -5, -3, 16, 19, "#post"),
            box_elem(19, 14.5, -5, 21, 16, 19, "#post")
        ))
    elif shape_type == "moss_hut":
        elems.extend((
            box_elem(-5, 13, -5, 21, 15, 21, "#roof"),
            box_elem(-2, 15, -2, 18, 16.5, 18, "#roof"),
            box_elem(-5, 11, -5, -3, 13, -4, "#roof"),
            box_elem(19, 10.5, -5, 21, 13, -4, "#roof")
        ))
    elif shape_type == "tower":
        elems.extend((
            box_elem(-5, 13, -5, 21, 14.5, 21, "#roof"),
            box_elem(-2, 14.5, -2, 18, 16.5, 18, "#roof"),
            box_elem(2, 16.5, 2, 14, 18.5, 14, "#roof"),
            box_elem(6, 18.5, 6, 10, 19.5, 10, "#post")
        ))
    elif shape_type == "barn":
        elems.extend((
            box_elem(-5, 13, -5, 21, 14.5, 21, "#roof"),
            box_elem(-2, 14.5, -4, 18, 16.5, 20, "#roof"),
            box_elem(2, 16.5, -3, 14, 18, 19, "#roof")
        ))
    elif shape_type == "stump":
        elems.extend((
            box_elem(-5, 0, -5, -2, 3, -2, "#post"),
            box_elem(18, 0, -5, 21, 3, -2, "#post"),
            box_elem(-5, 0, 18, -2, 3, 21, "#post"),
            box_elem(18, 0, 18, 21, 3, 21, "#post"),
            box_elem(-4, 13, -4, 20, 14.5, 20, "#roof"),
            box_elem(-1, 14.5, -1, 17, 16, 17, "#roof")
        ))
    elif shape_type == "porch":
        elems.extend((
            box_elem(-5, 13, -5, 21, 14.5, 21, "#roof"),
            box_elem(-3, 14.5, -3, 19, 16, 19, "#roof"),
            box_elem(-4, 0, -5, -3, 13, -4, "#post"),
            box_elem(19, 0, -5, 20, 13, -4, "#post")
        ))

    write_json(f"{BLOCK_MODELS}/{hname}.json", {
        "textures": {
            "wall": f"betteranimal:block/house_wall_{idx}",
            "roof": f"betteranimal:block/house_roof_{idx}",
            "post": "betteranimal:block/bark_dark",
            "particle": f"betteranimal:block/house_wall_{idx}"
        },
        "elements": elems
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

bs_nest = {"variants": {}}
for k in range(5):
    mname = f"rabbit_nest_{k}"
    elems = [
        box_elem(1, 0, 1, 15, 2, 15, "#hay"),
        box_elem(1, 2, 1, 15, 6, 3, "#hay"),
        box_elem(1, 2, 13, 15, 6, 15, "#hay"),
        box_elem(1, 2, 3, 3, 6, 13, "#hay"),
        box_elem(13, 2, 3, 15, 6, 13, "#hay")
    ]
    kit_coords = ((4, 3, 4, 7, 5, 7), (9, 3, 4, 12, 5, 7), (4, 3, 9, 7, 5, 12), (9, 3, 9, 12, 5, 12))
    for i in range(k):
        c = kit_coords[i]
        elems.append(box_elem(c[0], c[1], c[2], c[3], c[4], c[5], "#kit"))
    write_json(f"{BLOCK_MODELS}/{mname}.json", {
        "textures": {"hay": "betteranimal:block/hay_0", "kit": "betteranimal:block/dead_fur", "particle": "betteranimal:block/hay_0"},
        "elements": elems
    })
    bs_nest["variants"][f"kits={k}"] = {"model": f"betteranimal:block/{mname}"}
write_json(f"{BLOCKSTATES}/rabbit_nest.json", bs_nest)
make_block_item("rabbit_nest", "rabbit_nest_2")

for cname, x_min, x_max in (("small_cage", 2, 14), ("medium_cage", 0, 16), ("large_cage", 0, 16)):
    bs_cage = {"variants": {}}
    for has_bed in ("false", "true"):
        for dirt in range(4):
            mname = f"{cname}_{has_bed}_{dirt}"
            elems = [
                box_elem(x_min, 0, 0, x_max, 1.5, 16, "#wood"),
                box_elem(x_min, 14.5, 0, x_max, 16, 16, "#wood"),
                box_elem(x_min, 1.5, 14.5, x_max, 14.5, 16, "#wood"),
                box_elem(x_min, 1.5, 0, x_min + 1, 14.5, 1.5, "#wood"),
                box_elem(x_max - 1, 1.5, 0, x_max, 14.5, 1.5, "#wood"),
                box_elem(x_min, 1.5, 1.5, x_min + 0.5, 14.5, 14.5, "#wire"),
                box_elem(x_max - 0.5, 1.5, 1.5, x_max, 14.5, 14.5, "#wire"),
                box_elem(x_min + 1.5, 1.5, 11, x_min + 4.5, 3.5, 14, "#feed"),
                box_elem(x_max - 4.5, 1.5, 11, x_max - 1.5, 3.5, 14, "#water")
            ]
            if has_bed == "true":
                elems.append(box_elem(x_min + 1, 1.5, 1, x_max - 1, 2.8, 10.5, "#hay"))
            write_json(f"{BLOCK_MODELS}/{mname}.json", {
                "textures": {
                    "wood": "betteranimal:block/wood_dark",
                    "wire": "betteranimal:block/wire_mesh",
                    "hay": f"betteranimal:block/hay_{dirt}",
                    "feed": "betteranimal:block/feed_fill",
                    "water": "betteranimal:block/water_fill",
                    "particle": "betteranimal:block/wood_dark"
                },
                "elements": elems
            })
            for facing, rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
                entry = {"model": f"betteranimal:block/{mname}"}
                if rot > 0:
                    entry["y"] = rot
                bs_cage["variants"][f"dirtiness={dirt},facing={facing},has_bedding={has_bed}"] = entry
    write_json(f"{BLOCKSTATES}/{cname}.json", bs_cage)
    make_block_item(cname, f"{cname}_true_0")

write_json(f"{BLOCK_MODELS}/dead_rabbit.json", {
    "textures": {"fur": "betteranimal:block/dead_fur", "particle": "betteranimal:block/dead_fur"},
    "elements": [
        box_elem(4, 0, 4, 12, 3, 12, "#fur"),
        box_elem(5, 1, 2, 11, 4, 5, "#fur")
    ]
})
write_json(f"{BLOCKSTATES}/dead_rabbit.json", {
    "variants": {"": {"model": "betteranimal:block/dead_rabbit"}}
})

rabbit_geo = {
    "format_version": "1.12.0",
    "minecraft:geometry": [{
        "description": {
            "identifier": "geometry.better_rabbit",
            "texture_width": 64,
            "texture_height": 64,
            "visible_bounds_width": 2,
            "visible_bounds_height": 2,
            "visible_bounds_offset": v(0, 0.5, 0)
        },
        "bones": [
            {"name": "root", "pivot": v(0, 0, 0)},
            {"name": "body", "parent": "root", "pivot": v(0, 4.5, 0.5), "rotation": v(-8, 0, 0), "cubes": [
                {"origin": v(-3.5, 2.2, -3.5), "size": v(7, 5.5, 8.5), "uv": v(0, 0)},
                {"origin": v(-3.0, 2.0, -4.5), "size": v(6, 4.2, 2.5), "uv": v(32, 0)}
            ]},
            {"name": "tail", "parent": "body", "pivot": v(0, 5.2, 5.0), "cubes": [
                {"origin": v(-1.6, 4.2, 4.8), "size": v(3.2, 3.0, 2.6), "uv": v(34, 8)}
            ]},
            {"name": "head", "parent": "body", "pivot": v(0, 6.5, -3.8), "rotation": v(8, 0, 0), "cubes": [
                {"origin": v(-2.6, 5.2, -8.2), "size": v(5.2, 4.6, 4.8), "uv": v(0, 18)},
                {"origin": v(-1.8, 5.2, -9.2), "size": v(3.6, 3.0, 1.5), "uv": v(18, 28)}
            ]},
            {"name": "nose", "parent": "head", "pivot": v(0, 6.8, -9.3), "cubes": [
                {"origin": v(-0.6, 6.3, -9.5), "size": v(1.2, 1.0, 0.5), "uv": v(24, 18)}
            ]},
            {"name": "left_ear", "parent": "head", "pivot": v(1.6, 9.5, -5.2), "rotation": v(-48, -14, 12), "cubes": [
                {"origin": v(0.5, 9.5, -5.8), "size": v(2.2, 6.2, 1.0), "uv": v(33, 19)}
            ]},
            {"name": "right_ear", "parent": "head", "pivot": v(-1.6, 9.5, -5.2), "rotation": v(-48, 14, -12), "cubes": [
                {"origin": v(-2.7, 9.5, -5.8), "size": v(2.2, 6.2, 1.0), "uv": v(43, 19)}
            ]},
            {"name": "front_left_leg", "parent": "root", "pivot": v(2.2, 3.0, -3.2), "cubes": [
                {"origin": v(1.2, 0, -4.8), "size": v(2.0, 3.0, 2.8), "uv": v(0, 34)}
            ]},
            {"name": "front_right_leg", "parent": "root", "pivot": v(-2.2, 3.0, -3.2), "cubes": [
{"origin": v(-3.2, 0, -4.8), "size": v(2.0, 3.0, 2.8), "uv": v(10, 34)}
]},
{"name": "back_left_leg", "parent": "root", "pivot": v(2.8, 3.8, 2.8), "cubes": [
{"origin": v(1.8, 1.5, 1.0), "size": v(2.2, 3.6, 3.8), "uv": v(20, 34)},
{"origin": v(1.8, 0, -1.2), "size": v(2.2, 1.5, 4.8), "uv": v(20, 42)}
]},
{"name": "back_right_leg", "parent": "root", "pivot": v(-2.8, 3.8, 2.8), "cubes": [
{"origin": v(-4.0, 1.5, 1.0), "size": v(2.2, 3.6, 3.8), "uv": v(34, 34)},
{"origin": v(-4.0, 0, -1.2), "size": v(2.2, 1.5, 4.8), "uv": v(34, 42)}
]}
]
}]
}
write_json(f"{GEO_DIR}/better_rabbit.geo.json", rabbit_geo)
giant_geo = {
"format_version": "1.12.0",
"minecraft:geometry": [{
"description": {
"identifier": "geometry.giant_rabbit",
"texture_width": 64,
"texture_height": 64,
"visible_bounds_width": 2,
"visible_bounds_height": 2,
"visible_bounds_offset": v(0, 0.5, 0)
},
"bones": [
{"name": "root", "pivot": v(0, 0, 0)},
{"name": "body", "parent": "root", "pivot": v(0, 4.5, 0.5), "rotation": v(-6, 0, 0), "cubes": [
{"origin": v(-3.2, 2.2, -5.0), "size": v(6.4, 4.8, 11.4), "uv": v(0, 0)},
{"origin": v(-2.8, 2.0, -6.0), "size": v(5.6, 3.8, 2.6), "uv": v(32, 0)}
]},
{"name": "tail", "parent": "body", "pivot": v(0, 5.0, 6.4), "cubes": [
{"origin": v(-1.6, 4.0, 6.2), "size": v(3.2, 3.0, 2.6), "uv": v(34, 8)}
]},
{"name": "head", "parent": "body", "pivot": v(0, 6.2, -5.2), "rotation": v(6, 0, 0), "cubes": [
{"origin": v(-2.6, 5.0, -9.6), "size": v(5.2, 4.5, 4.8), "uv": v(0, 18)},
{"origin": v(-1.8, 5.0, -10.6), "size": v(3.6, 2.9, 1.5), "uv": v(18, 28)}
]},
{"name": "nose", "parent": "head", "pivot": v(0, 6.6, -10.7), "cubes": [
{"origin": v(-0.6, 6.1, -10.9), "size": v(1.2, 1.0, 0.5), "uv": v(24, 18)}
]},
{"name": "left_ear", "parent": "head", "pivot": v(1.6, 9.3, -6.6), "rotation": v(-45, -14, 12), "cubes": [
{"origin": v(0.5, 9.3, -7.2), "size": v(2.2, 6.8, 1.0), "uv": v(33, 19)}
]},
{"name": "right_ear", "parent": "head", "pivot": v(-1.6, 9.3, -6.6), "rotation": v(-45, 14, -12), "cubes": [
{"origin": v(-2.7, 9.3, -7.2), "size": v(2.2, 6.8, 1.0), "uv": v(43, 19)}
]},
{"name": "front_left_leg", "parent": "root", "pivot": v(2.1, 3.0, -4.6), "cubes": [
{"origin": v(1.1, 0, -6.2), "size": v(2.0, 3.0, 2.8), "uv": v(0, 34)}
]},
{"name": "front_right_leg", "parent": "root", "pivot": v(-2.1, 3.0, -4.6), "cubes": [
{"origin": v(-3.1, 0, -6.2), "size": v(2.0, 3.0, 2.8), "uv": v(10, 34)}
]},
{"name": "back_left_leg", "parent": "root", "pivot": v(2.6, 3.8, 4.2), "cubes": [
{"origin": v(1.6, 1.5, 2.4), "size": v(2.2, 3.6, 3.8), "uv": v(20, 34)},
{"origin": v(1.6, 0, 0.2), "size": v(2.2, 1.5, 4.8), "uv": v(20, 42)}
]},
{"name": "back_right_leg", "parent": "root", "pivot": v(-2.6, 3.8, 4.2), "cubes": [
{"origin": v(-3.8, 1.5, 2.4), "size": v(2.2, 3.6, 3.8), "uv": v(34, 34)},
{"origin": v(-3.8, 0, 0.2), "size": v(2.2, 1.5, 4.8), "uv": v(34, 42)}
]}
]
}]
}
write_json(f"{GEO_DIR}/giant_rabbit.geo.json", giant_geo)
hare_geo = {
"format_version": "1.12.0",
"minecraft:geometry": [{
"description": {
"identifier": "geometry.hare",
"texture_width": 64,
"texture_height": 64,
"visible_bounds_width": 2,
"visible_bounds_height": 2,
"visible_bounds_offset": v(0, 0.5, 0)
},
"bones": [
{"name": "root", "pivot": v(0, 0, 0)},
{"name": "body", "parent": "root", "pivot": v(0, 6.2, 0.5), "rotation": v(-18, 0, 0), "cubes": [
{"origin": v(-2.5, 4.2, -4.2), "size": v(5, 4.6, 9.2), "uv": v(0, 0)},
{"origin": v(-2.0, 3.8, -3.5), "size": v(4, 1.2, 7.5), "uv": v(32, 0)}
]},
{"name": "tail", "parent": "body", "pivot": v(0, 7.0, 5.2), "cubes": [
{"origin": v(-1.2, 6.0, 5.0), "size": v(2.4, 2.4, 2.5), "uv": v(34, 8)}
]},
{"name": "head", "parent": "body", "pivot": v(0, 8.8, -3.8), "rotation": v(18, 0, 0), "cubes": [
{"origin": v(-2.2, 7.6, -8.2), "size": v(4.4, 4.2, 4.8), "uv": v(0, 18)},
{"origin": v(-1.5, 7.6, -9.4), "size": v(3.0, 2.8, 1.6), "uv": v(18, 28)}
]},
{"name": "nose", "parent": "head", "pivot": v(0, 9.0, -9.5), "cubes": [
{"origin": v(-0.5, 8.5, -9.7), "size": v(1.0, 1.0, 0.5), "uv": v(24, 18)}
]},
{"name": "left_ear", "parent": "head", "pivot": v(1.3, 11.8, -5.2), "rotation": v(-6, -12, 8), "cubes": [
{"origin": v(0.4, 11.8, -5.7), "size": v(1.9, 8.4, 1.0), "uv": v(33, 19)}
]},
{"name": "right_ear", "parent": "head", "pivot": v(-1.3, 11.8, -5.2), "rotation": v(-6, 12, -8), "cubes": [
{"origin": v(-2.3, 11.8, -5.7), "size": v(1.9, 8.4, 1.0), "uv": v(43, 19)}
]},
{"name": "front_left_leg", "parent": "root", "pivot": v(1.8, 5.2, -2.8), "cubes": [
{"origin": v(1.0, 0, -3.6), "size": v(1.6, 5.4, 1.8), "uv": v(0, 34)}
]},
{"name": "front_right_leg", "parent": "root", "pivot": v(-1.8, 5.2, -2.8), "cubes": [
{"origin": v(-2.6, 0, -3.6), "size": v(1.6, 5.4, 1.8), "uv": v(10, 34)}
]},
{"name": "back_left_leg", "parent": "root", "pivot": v(2.2, 5.0, 3.2), "cubes": [
{"origin": v(1.3, 1.8, 1.2), "size": v(1.8, 4.2, 4.0), "uv": v(20, 34)},
{"origin": v(1.3, 0, -1.5), "size": v(1.8, 1.8, 5.5), "uv": v(20, 42)}
]},
{"name": "back_right_leg", "parent": "root", "pivot": v(-2.2, 5.0, 3.2), "cubes": [
{"origin": v(-3.1, 1.8, 1.2), "size": v(1.8, 4.2, 4.0), "uv": v(34, 34)},
{"origin": v(-3.1, 0, -1.5), "size": v(1.8, 1.8, 5.5), "uv": v(34, 42)}
]}
]
}]
}
write_json(f"{GEO_DIR}/hare.geo.json", hare_geo)
anims = {
"format_version": "1.8.0",
"animations": {
"animation.better_rabbit.idle": {
"loop": True,
"animation_length": 4.0,
"bones": {
"nose": {
"position": {
"0.0": v(0, 0, 0),
"0.4": v(0, 0.2, 0),
"0.8": v(0, 0, 0),
"2.5": v(0, 0.2, 0),
"2.9": v(0, 0, 0)
}
},
"left_ear": {
"rotation": {
"0.0": v(0, 0, 0),
"2.0": v(-3, 0, 3),
"4.0": v(0, 0, 0)
}
},
"right_ear": {
"rotation": {
"0.0": v(0, 0, 0),
"2.0": v(3, 0, -3),
"4.0": v(0, 0, 0)
}
}
}
},
"animation.better_rabbit.walk": {
"loop": True,
"animation_length": 0.55,
"bones": {
"body": {
"position": {
"0.0": v(0, 0, 0),
"0.27": v(0, 2.0, 0),
"0.55": v(0, 0, 0)
},
"rotation": {
"0.0": v(0, 0, 0),
"0.22": v(-14, 0, 0),
"0.44": v(8, 0, 0),
"0.55": v(0, 0, 0)
}
},
"front_left_leg": {
"rotation": {
"0.0": v(0, 0, 0),
"0.22": v(-40, 0, 0),
"0.44": v(25, 0, 0),
"0.55": v(0, 0, 0)
}
},
"front_right_leg": {
"rotation": {
"0.0": v(0, 0, 0),
"0.22": v(-40, 0, 0),
"0.44": v(25, 0, 0),
"0.55": v(0, 0, 0)
}
},
"back_left_leg": {
"rotation": {
"0.0": v(0, 0, 0),
"0.27": v(38, 0, 0),
"0.48": v(-24, 0, 0),
"0.55": v(0, 0, 0)
}
},
"back_right_leg": {
"rotation": {
"0.0": v(0, 0, 0),
"0.27": v(38, 0, 0),
"0.48": v(-24, 0, 0),
"0.55": v(0, 0, 0)
}
}
}
},
"animation.better_rabbit.scratch_ear": {
"animation_length": 2.6,
"bones": {
"head": {
"rotation": {
"0.0": v(0, 0, 0),
"0.45": v(15, 10, -25),
"2.15": v(15, 10, -25),
"2.6": v(0, 0, 0)
}
},
"left_ear": {
"rotation": {
"0.0": v(0, 0, 0),
"0.45": v(25, 0, 35),
"2.15": v(25, 0, 35),
"2.6": v(0, 0, 0)
}
},
"back_left_leg": {
"position": {
"0.0": v(0, 0, 0),
"0.4": v(0.5, 4.5, -3.5),
"2.2": v(0.5, 4.5, -3.5),
"2.6": v(0, 0, 0)
},
"rotation": {
"0.0": v(0, 0, 0),
"0.4": v(-75, 0, -10),
"0.75": v(-55, 0, -10),
"1.1": v(-75, 0, -10),
"1.45": v(-55, 0, -10),
"1.8": v(-75, 0, -10),
"2.2": v(-55, 0, -10),
"2.6": v(0, 0, 0)
}
}
}
},
"animation.better_rabbit.wash_face": {
"animation_length": 2.6,
"bones": {
"body": {
"rotation": {
"0.0": v(0, 0, 0),
"0.45": v(-25, 0, 0),
"2.15": v(-25, 0, 0),
"2.6": v(0, 0, 0)
}
},
"head": {
"rotation": {
"0.0": v(0, 0, 0),
"0.45": v(20, 0, 0),
"2.15": v(20, 0, 0),
"2.6": v(0, 0, 0)
}
},
"front_left_leg": {
"position": {
"0.0": v(0, 0, 0),
"0.45": v(-0.8, 4.2, -2.5),
"2.15": v(-0.8, 4.2, -2.5),
"2.6": v(0, 0, 0)
},
"rotation": {
"0.0": v(0, 0, 0),
"0.45": v(-95, 15, 0),
"0.85": v(-70, 15, 0),
"1.25": v(-95, 15, 0),
"1.65": v(-70, 15, 0),
"2.15": v(-95, 15, 0),
"2.6": v(0, 0, 0)
}
},
"front_right_leg": {
"position": {
"0.0": v(0, 0, 0),
"0.45": v(0.8, 4.2, -2.5),
"2.15": v(0.8, 4.2, -2.5),
"2.6": v(0, 0, 0)
},
"rotation": {
"0.0": v(0, 0, 0),
"0.45": v(-70, -15, 0),
"0.85": v(-95, -15, 0),
"1.25": v(-70, -15, 0),
"1.65": v(-95, -15, 0),
"2.15": v(-70, -15, 0),
"2.6": v(0, 0, 0)
}
}
}
},
"animation.better_rabbit.wag_tail": {
"animation_length": 1.8,
"bones": {
"tail": {
"rotation": {
"0.0": v(0, 0, 0),
"0.3": v(0, 28, 0),
"0.6": v(0, -28, 0),
"0.9": v(0, 28, 0),
"1.2": v(0, -28, 0),
"1.5": v(0, 28, 0),
"1.8": v(0, 0, 0)
}
}
}
},
"animation.better_rabbit.rest_side": {
"loop": "hold_on_last_frame",
"animation_length": 1.2,
"bones": {
"body": {
"position": {"0.0": v(0, 0, 0), "1.2": v(0, -1.3, 0)},
"rotation": {"0.0": v(0, 0, 0), "1.2": v(0, 0, 48)}
},
"head": {
"rotation": {"0.0": v(0, 0, 0), "1.2": v(6, 0, -20)}
},
"front_left_leg": {
"rotation": {"0.0": v(0, 0, 0), "1.2": v(-30, 0, 35)}
},
"back_left_leg": {
"rotation": {"0.0": v(0, 0, 0), "1.2": v(25, 0, 45)}
}
}
},
"animation.better_rabbit.stand_up": {
"animation_length": 3.2,
"bones": {
"body": {
"position": {"0.0": v(0, 0, 0), "0.5": v(0, 2.2, 1.5), "2.7": v(0, 2.2, 1.5), "3.2": v(0, 0, 0)},
"rotation": {"0.0": v(0, 0, 0), "0.5": v(-48, 0, 0), "2.7": v(-48, 0, 0), "3.2": v(0, 0, 0)}
},
"head": {
"rotation": {"0.0": v(0, 0, 0), "0.5": v(42, -18, 0), "1.6": v(42, 18, 0), "2.7": v(42, 0, 0), "3.2": v(0, 0, 0)}
},
"front_left_leg": {
"position": {"0.0": v(0, 0, 0), "0.5": v(0, 3.8, -1.0), "2.7": v(0, 3.8, -1.0), "3.2": v(0, 0, 0)},
"rotation": {"0.0": v(0, 0, 0), "0.5": v(-35, 0, 0), "2.7": v(-35, 0, 0), "3.2": v(0, 0, 0)}
},
"front_right_leg": {
"position": {"0.0": v(0, 0, 0), "0.5": v(0, 3.8, -1.0), "2.7": v(0, 3.8, -1.0), "3.2": v(0, 0, 0)},
"rotation": {"0.0": v(0, 0, 0), "0.5": v(-35, 0, 0), "2.7": v(-35, 0, 0), "3.2": v(0, 0, 0)}
}
}
},
"animation.better_rabbit.graze": {
"loop": True,
"animation_length": 0.9,
"bones": {
"body": {"rotation": {"0.0": v(10, 0, 0), "0.45": v(12, 0, 0), "0.9": v(10, 0, 0)}},
"head": {"rotation": {"0.0": v(28, 0, 0), "0.3": v(34, -4, 0), "0.6": v(34, 4, 0), "0.9": v(28, 0, 0)}},
"nose": {"position": {"0.0": v(0, 0, 0), "0.2": v(0, 0.25, 0), "0.4": v(0, 0, 0), "0.6": v(0, 0.25, 0), "0.9": v(0, 0, 0)}}
}
},
"animation.better_rabbit.binky": {
"animation_length": 1.1,
"bones": {
"body": {
"position": {"0.0": v(0, 0, 0), "0.45": v(0, 4.5, 0), "1.1": v(0, 0, 0)},
"rotation": {"0.0": v(0, 0, 0), "0.35": v(-25, 35, 18), "0.7": v(15, -35, -18), "1.1": v(0, 0, 0)}
},
"head": {"rotation": {"0.0": v(0, 0, 0), "0.45": v(-20, -30, 0), "1.1": v(0, 0, 0)}}
}
},
"animation.better_rabbit.thump": {
"animation_length": 0.9,
"bones": {
"body": {"rotation": {"0.0": v(0, 0, 0), "0.25": v(-18, 0, 0), "0.55": v(5, 0, 0), "0.9": v(0, 0, 0)}},
"back_left_leg": {
"position": {"0.0": v(0, 0, 0), "0.25": v(0, 3.0, 0), "0.45": v(0, 0, 0), "0.9": v(0, 0, 0)},
"rotation": {"0.0": v(0, 0, 0), "0.25": v(-45, 0, 0), "0.45": v(15, 0, 0), "0.9": v(0, 0, 0)}
}
}
},
"animation.better_rabbit.freeze": {
"loop": "hold_on_last_frame",
"animation_length": 0.3,
"bones": {
"body": {"position": {"0.0": v(0, 0, 0), "0.3": v(0, -0.6, 0)}},
"left_ear": {"rotation": {"0.0": v(0, 0, 0), "0.3": v(-35, 0, 0)}},
"right_ear": {"rotation": {"0.0": v(0, 0, 0), "0.3": v(-35, 0, 0)}}
}
}
}
}
write_json(f"{ANIM_DIR}/better_rabbit.animation.json", anims)
lang_ru = {
"entity.betteranimal.giant_rabbit": "Кролик-великан",
"entity.betteranimal.european_rabbit": "Европейский кролик",
"entity.betteranimal.hare": "Дикий заяц",
"item.betteranimal.giant_rabbit_spawn_egg": "Яйцо призыва кролика-великана",
"item.betteranimal.european_rabbit_spawn_egg": "Яйцо призыва европейского кролика",
"item.betteranimal.hare_spawn_egg": "Яйцо призыва дикого зайца",
"item.betteranimal.magnifying_glass": "Лупа заводчика",
"item.betteranimal.heart_carrot": "Любовная морковка",
"block.betteranimal.hay_bedding": "Подстилка из сена",
"block.betteranimal.feeder": "Кормушка для кроликов",
"block.betteranimal.waterer": "Поилка для кроликов",
"block.betteranimal.rabbit_nest": "Гнездо (кубло) кроликов",
"block.betteranimal.small_cage": "Маленькая клетка (на 1 кролика)",
"block.betteranimal.medium_cage": "Средняя клетка (на 2 кроликов)",
"block.betteranimal.large_cage": "Большая клетка (на 3 кроликов)",
"block.betteranimal.dead_rabbit": "Тушка умершего кролика",
"block.betteranimal.rabbit_house_1": "Домик для кроликов (Вариант 1)",
"block.betteranimal.rabbit_house_2": "Домик для кроликов (Вариант 2)",
"block.betteranimal.rabbit_house_3": "Домик для кроликов (Вариант 3)",
"block.betteranimal.rabbit_house_4": "Домик для кроликов (Вариант 4)",
"block.betteranimal.rabbit_house_5": "Домик для кроликов (Вариант 5)",
"block.betteranimal.rabbit_house_6": "Домик для кроликов (Вариант 6)",
"block.betteranimal.rabbit_house_7": "Домик для кроликов (Вариант 7)",
"block.betteranimal.rabbit_house_8": "Домик для кроликов (Вариант 8)",
"block.betteranimal.rabbit_house_9": "Домик для кроликов (Вариант 9)",
"block.betteranimal.rabbit_house_10": "Домик для кроликов (Вариант 10)"
}
lang_en = {
"entity.betteranimal.giant_rabbit": "Giant Rabbit",
"entity.betteranimal.european_rabbit": "European Rabbit",
"entity.betteranimal.hare": "Wild Hare",
"item.betteranimal.giant_rabbit_spawn_egg": "Giant Rabbit Spawn Egg",
"item.betteranimal.european_rabbit_spawn_egg": "European Rabbit Spawn Egg",
"item.betteranimal.hare_spawn_egg": "Wild Hare Spawn Egg",
"item.betteranimal.magnifying_glass": "Breeder's Magnifying Glass",
"item.betteranimal.heart_carrot": "Love Carrot",
"block.betteranimal.hay_bedding": "Hay Bedding",
"block.betteranimal.feeder": "Rabbit Feeder",
"block.betteranimal.waterer": "Rabbit Waterer",
"block.betteranimal.rabbit_nest": "Rabbit Nest",
"block.betteranimal.small_cage": "Small Cage (1 Rabbit)",
"block.betteranimal.medium_cage": "Medium Cage (2 Rabbits)",
"block.betteranimal.large_cage": "Large Cage (3 Rabbits)",
"block.betteranimal.dead_rabbit": "Dead Rabbit Carcass",
"block.betteranimal.rabbit_house_1": "Rabbit House (Style 1)",
"block.betteranimal.rabbit_house_2": "Rabbit House (Style 2)",
"block.betteranimal.rabbit_house_3": "Rabbit House (Style 3)",
"block.betteranimal.rabbit_house_4": "Rabbit House (Style 4)",
"block.betteranimal.rabbit_house_5": "Rabbit House (Style 5)",
"block.betteranimal.rabbit_house_6": "Rabbit House (Style 6)",
"block.betteranimal.rabbit_house_7": "Rabbit House (Style 7)",
"block.betteranimal.rabbit_house_8": "Rabbit House (Style 8)",
"block.betteranimal.rabbit_house_9": "Rabbit House (Style 9)",
"block.betteranimal.rabbit_house_10": "Rabbit House (Style 10)"
}
make_mc_block_tex("cal_board", ((242, 236, 222), (232, 224, 206), (250, 245, 235)), seed=401)
make_mc_block_tex("cal_header", ((214, 48, 48), (192, 36, 36), (232, 62, 62)), seed=402)
make_mc_block_tex("therm_glass", ((215, 238, 248), (195, 225, 238), (232, 246, 252)), seed=403)
make_mc_block_tex("clock_face", ((246, 240, 226), (236, 228, 212), (252, 248, 238)), seed=404)

write_json(f"{BLOCK_MODELS}/calendar.json", {
    "textures": {"board": "betteranimal:block/cal_board", "head": "betteranimal:block/cal_header", "particle": "betteranimal:block/cal_board"},
    "elements": [
        box_elem(2, 2, 14.5, 14, 12, 16, "#board"),
        box_elem(2, 12, 14.5, 14, 15, 16, "#head")
    ]
})
write_json(f"{BLOCKSTATES}/calendar.json", {
    "variants": {
        "facing=north": {"model": "betteranimal:block/calendar"},
        "facing=east": {"model": "betteranimal:block/calendar", "y": 90},
        "facing=south": {"model": "betteranimal:block/calendar", "y": 180},
        "facing=west": {"model": "betteranimal:block/calendar", "y": 270}
    }
})
make_block_item("calendar")

write_json(f"{BLOCK_MODELS}/thermometer.json", {
    "textures": {"wood": "betteranimal:block/wood_light", "glass": "betteranimal:block/therm_glass", "mercury": "betteranimal:block/cal_header", "particle": "betteranimal:block/wood_light"},
    "elements": [
        box_elem(6, 2, 14.5, 10, 15, 16, "#wood"),
        box_elem(7.2, 4, 14, 8.8, 14, 14.5, "#glass"),
        box_elem(7.4, 3, 13.8, 8.6, 9, 14.5, "#mercury")
    ]
})
write_json(f"{BLOCKSTATES}/thermometer.json", {
    "variants": {
        "facing=north": {"model": "betteranimal:block/thermometer"},
        "facing=east": {"model": "betteranimal:block/thermometer", "y": 90},
        "facing=south": {"model": "betteranimal:block/thermometer", "y": 180},
        "facing=west": {"model": "betteranimal:block/thermometer", "y": 270}
    }
})
make_block_item("thermometer")

write_json(f"{BLOCK_MODELS}/wall_clock.json", {
    "textures": {"rim": "betteranimal:block/wood_dark", "face": "betteranimal:block/clock_face", "hand": "betteranimal:block/cal_header", "particle": "betteranimal:block/wood_dark"},
    "elements": [
        box_elem(3, 3, 14.5, 13, 13, 16, "#rim"),
        box_elem(4, 4, 14.1, 12, 12, 14.6, "#face"),
        box_elem(7.6, 7.6, 13.8, 8.4, 11.2, 14.2, "#hand"),
        box_elem(7.6, 7.6, 13.8, 10.6, 8.4, 14.2, "#hand")
    ]
})
write_json(f"{BLOCKSTATES}/wall_clock.json", {
    "variants": {
        "facing=north": {"model": "betteranimal:block/wall_clock"},
        "facing=east": {"model": "betteranimal:block/wall_clock", "y": 90},
        "facing=south": {"model": "betteranimal:block/wall_clock", "y": 180},
        "facing=west": {"model": "betteranimal:block/wall_clock", "y": 270}
    }
})
make_block_item("wall_clock")

lang_ru.update({
    "block.betteranimal.calendar": "Настенный календарь",
    "block.betteranimal.thermometer": "Уличный градусник",
    "block.betteranimal.wall_clock": "Настенные часы"
})
lang_en.update({
    "block.betteranimal.calendar": "Wall Calendar",
    "block.betteranimal.thermometer": "Outdoor Thermometer",
    "block.betteranimal.wall_clock": "Wall Clock"
})
# --- ГУСИ, КУКУРУЗА, БОЧКА ВОЖАКА, ГНЕЗДО, КОРЫТО И ПОДСТИЛКА ---
def make_goose_tex(name, body_cols, belly_cols, wing_stripe, bill_col, foot_col, knob_col=None):
    rng = random.Random(hash(name) & 0xFFFFFFFF)
    pixels = [[(*rng.choice(body_cols), 255) for _ in range(64)] for _ in range(64)]
    for y in range(24, 34):
        for x in range(40):
            pixels[y][x] = (*rng.choice(belly_cols), 255)
    pixels[5][1] = pixels[6][1] = (18, 18, 22, 255)
    pixels[5][2] = (245, 245, 245, 255)
    pixels[5][10] = pixels[6][10] = (18, 18, 22, 255)
    pixels[5][9] = (245, 245, 245, 255)
    for y in range(8):
        for x in range(18, 32):
            pixels[y][x] = (*bill_col, 255)
    pixels[2][22] = pixels[2][25] = (90, 35, 10, 255)
    if wing_stripe:
        for x in range(30, 52):
            pixels[24][x] = pixels[30][x] = (245, 245, 245, 255)
    for y in range(48, 60):
        for x in range(4, 26):
            pixels[y][x] = (*foot_col, 255)
    if knob_col:
        for y in range(14):
            for x in range(48, 62):
                pixels[y][x] = (*knob_col, 255)
    write_png(f"{ENTITY_TEX}/{name}.png", 64, 64, pixels)
make_goose_tex("goose_newborn", ((158, 154, 70), (140, 136, 58)), ((196, 190, 98),), False, (74, 70, 48), (74, 70, 48))
make_goose_tex("goose_gosling_white", ((238, 228, 176), (224, 212, 156)), ((248, 242, 204),), False, (226, 136, 78), (226, 136, 78))
make_goose_tex("goose_gosling_gray", ((118, 98, 72), (98, 80, 56)), ((182, 168, 142),), True, (68, 64, 60), (68, 64, 60))
make_goose_tex("goose_juvenile_white", ((234, 232, 224), (220, 218, 208)), ((246, 244, 238),), False, (228, 118, 42), (228, 118, 42))
make_goose_tex("goose_juvenile_gray", ((146, 140, 130), (126, 120, 110)), ((198, 192, 182),), True, (224, 112, 38), (224, 112, 38))
make_goose_tex("goose_adult_gray", ((128, 120, 108), (104, 96, 84)), ((206, 200, 190),), True, (232, 112, 28), (232, 112, 28))
make_goose_tex("goose_adult_white", ((244, 244, 244), (230, 230, 232)), ((252, 252, 252),), False, (236, 116, 28), (236, 116, 28))
make_goose_tex("goose_elder_gray", ((118, 110, 98), (94, 86, 74)), ((194, 188, 178),), True, (222, 102, 24), (222, 102, 24), (58, 46, 38))
make_goose_tex("goose_elder_white", ((238, 236, 232), (222, 220, 216)), ((248, 248, 246),), False, (226, 106, 24), (226, 106, 24), (218, 112, 46))

def make_pixel_item(name, grid, cmap):
    pixels = [[cmap[ch] for ch in row] for row in grid]
    write_png(f"{ITEM_TEX}/{name}.png", 16, 16, pixels)
    write_json(f"{ITEM_MODELS}/{name}.json", {"parent": "item/generated", "textures": {"layer0": f"betteranimal:item/{name}"}})

make_pixel_item("corn_cob", ("................",".......YY.......","......YOOY......",".....YOOOOY.....",".....YOYYOY.....","....YOOYYOOY....","....YOYYYYOY....","...GYOOYYOOYG...","...GGOYYYYOGG...","..GGGOOOOOOGGG..","..GGG.GGGG.GGG..","...GG..GG..GG...",".......GG.......","......GG........","................","................"), {".": (0,0,0,0), "Y": (250,218,55,255), "O": (218,168,26,255), "G": (76,158,42,255)})
make_pixel_item("corn_kernels", ("................","................","................",".....YY..YY.....","....YOOYYOOY....","....YOO..OOY....","...YY..YY..YY...","..YOOYYOOYYOOY..","..YOO.YOOY.OOY..","...YY.YOOY.YY...","....YY.YY.YY....","....YOO..OOY....",".....YY..YY.....","................","................","................"), {".": (0,0,0,0), "Y": (252,222,68,255), "O": (212,158,22,255)})
make_pixel_item("heart_grain", ("................",".......YY.......","......YOOY......",".....YY..YY.....","....YOO..OOY....","....YYRRRRYY....","...YOORRRRROOY..","...YYRRRRRRRYY..","....YYRRRRRYY...",".....YYRRRYY....","......YYRYY.....",".......YYY......","......SS.SS.....",".....SS...SS....","................","................"), {".": (0,0,0,0), "Y": (246,206,62,255), "O": (198,152,28,255), "R": (232,36,66,255), "S": (176,134,24,255)})
make_pixel_item("goose_egg", ("................",".......WW.......","......WWWW......",".....WWWWWW.....","....WWWWWWWW....","....WWWWWWCC....","...WWWWWWWWCC...","...WWWWWWWWCC...","...WWWWWWWCCC...","...WWWWWWCCCC...","....WWWWCCCC....","....CCCCCCCC....",".....CCCCCC.....","......CCCC......","................","................"), {".": (0,0,0,0), "W": (248,245,236,255), "C": (222,214,198,255)})
make_pixel_item("goose_down", ("................",".......WW.......",".....WWWWWW.....","....WWWWWWWW....","...WWWWWWWWWW...","..WWWWWWWWWWWW..","..WWWWWWWWWWGG..","...WWWWWWWWGG...","...WWWWWWWGG....","....WWWWWGG.....",".....WW.WW......","........W.......",".......W........","................","................","................"), {".": (0,0,0,0), "W": (252,252,254,255), "G": (218,222,232,255)})
make_pixel_item("raw_goose", ("................","...........BB...","..........BBBB..","........MM.BB...","......MMMMMM....",".....MMMMMMMM...","....MMMMMMMMMM..","...MMMMMPPMMMMM.","...MMMMMPPMMMMM.","....MMMMMMMMMM..",".....MMMMMMMM...","......MMMMMM....","................","................","................","................"), {".": (0,0,0,0), "M": (212,108,102,255), "P": (244,212,204,255), "B": (242,238,226,255)})
make_pixel_item("cooked_goose", ("................","...........BB...","..........BBBB..","........CC.BB...","......CCCCCC....",".....CCCCCCCC...","....CCCCCCCCCC..","...CCCCCDDCCCCC.","...CCCCCDDCCCCC.","....CCCCCCCCCC..",".....CCCCCCCC...","......CCCCCC....","................","................","................","................"), {".": (0,0,0,0), "C": (168,92,38,255), "D": (122,62,22,255), "B": (242,238,226,255)})

for egg in ("goose_spawn_egg_newborn", "goose_spawn_egg_gosling", "goose_spawn_egg_juvenile", "goose_spawn_egg_adult", "goose_spawn_egg_elder"):
    write_json(f"{ITEM_MODELS}/{egg}.json", {"parent": "item/template_spawn_egg"})

goose_geo = {
    "format_version": "1.12.0",
    "minecraft:geometry": [{
        "description": {"identifier": "geometry.farm_goose", "texture_width": 64, "texture_height": 64, "visible_bounds_width": 2, "visible_bounds_height": 2, "visible_bounds_offset": v(0, 0.8, 0)},
        "bones": [
            {"name": "root", "pivot": v(0, 0, 0)},
            {"name": "body", "parent": "root", "pivot": v(0, 8, 0), "cubes": [{"origin": v(-4, 5, -6), "size": v(8, 7, 12), "uv": v(0, 14)}, {"origin": v(-2.5, 8, 6), "size": v(5, 3, 4), "uv": v(28, 14)}]},
            {"name": "neck", "parent": "body", "pivot": v(0, 10, -5), "cubes": [{"origin": v(-1.6, 10, -7), "size": v(3.2, 11, 3.2), "uv": v(0, 34)}]},
            {"name": "head", "parent": "neck", "pivot": v(0, 20, -5.5), "cubes": [{"origin": v(-2, 20, -8), "size": v(4, 4, 4.5), "uv": v(0, 0)}, {"origin": v(-1.5, 20, -11.5), "size": v(3, 2, 3.5), "uv": v(18, 0)}]},
            {"name": "elder_parts", "parent": "head", "pivot": v(0, 20, -8), "cubes": [{"origin": v(-1.4, 22.2, -9.2), "size": v(2.8, 2.5, 2.6), "uv": v(50, 2)}, {"origin": v(-1.2, 17.4, -7.8), "size": v(2.4, 2.8, 3.6), "uv": v(50, 5)}]},
            {"name": "wing_l", "parent": "body", "pivot": v(4.2, 11, -2), "cubes": [{"origin": v(4, 5.5, -4), "size": v(1.5, 6, 10), "uv": v(28, 20)}]},
            {"name": "wing_r", "parent": "body", "pivot": v(-4.2, 11, -2), "cubes": [{"origin": v(-5.5, 5.5, -4), "size": v(1.5, 6, 10), "uv": v(28, 20)}]},
            {"name": "leg_l", "parent": "root", "pivot": v(2.2, 5, 0), "cubes": [{"origin": v(1.5, 0, -0.5), "size": v(1.4, 5, 1.4), "uv": v(4, 48)}, {"origin": v(1.0, 0, -2.5), "size": v(2.4, 0.6, 3.2), "uv": v(10, 48)}]},
            {"name": "leg_r", "parent": "root", "pivot": v(-2.2, 5, 0), "cubes": [{"origin": v(-2.9, 0, -0.5), "size": v(1.4, 5, 1.4), "uv": v(4, 48)}, {"origin": v(-3.4, 0, -2.5), "size": v(2.4, 0.6, 3.2), "uv": v(10, 48)}]}
        ]
    }]
}
write_json(f"{GEO_DIR}/farm_goose.geo.json", goose_geo)
goose_anims = {
    "format_version": "1.8.0",
    "animations": {
        "animation.farm_goose.idle": {"loop": True, "animation_length": 2.4, "bones": {
            "neck": {"rotation": {"0.0": v(0, 0, 0), "1.2": v(5, 3, 0), "2.4": v(0, 0, 0)}},
            "head": {"rotation": {"0.0": v(0, 0, 0), "1.2": v(-4, -3, 0), "2.4": v(0, 0, 0)}}
        }},
        "animation.farm_goose.walk": {"loop": True, "animation_length": 0.65, "bones": {
            "leg_l": {"rotation": {"0.0": v(-26, 0, 0), "0.32": v(26, 0, 0), "0.65": v(-26, 0, 0)}},
            "leg_r": {"rotation": {"0.0": v(26, 0, 0), "0.32": v(-26, 0, 0), "0.65": v(26, 0, 0)}},
            "body": {"rotation": {"0.0": v(0, 0, -4.5), "0.32": v(0, 0, 4.5), "0.65": v(0, 0, -4.5)}},
            "neck": {"rotation": {"0.0": v(4, 0, 0), "0.32": v(-4, 0, 0), "0.65": v(4, 0, 0)}}
        }},
                "animation.farm_goose.swim": {"loop": True, "animation_length": 0.7, "bones": {
            "body": {"position": {"0.0": v(0, -1.5, 0), "0.35": v(0, -1.0, 0), "0.7": v(0, -1.5, 0)},
                     "rotation": {"0.0": v(-4, 0, -3), "0.35": v(2, 0, 3), "0.7": v(-4, 0, -3)}},
            "neck": {"rotation": {"0.0": v(-6, 0, 0), "0.35": v(-2, 0, 0), "0.7": v(-6, 0, 0)}},
            "leg_l": {"rotation": {"0.0": v(-45, 0, 0), "0.35": v(55, 0, 0), "0.7": v(-45, 0, 0)}},
            "leg_r": {"rotation": {"0.0": v(55, 0, 0), "0.35": v(-45, 0, 0), "0.7": v(55, 0, 0)}}
        }},
        "animation.farm_goose.stretch_wings": {"animation_length": 2.2, "bones": {
            "body": {"rotation": {"0.0": v(0, 0, 0), "0.5": v(-44, 0, 0), "1.7": v(-44, 0, 0), "2.2": v(0, 0, 0)}},
            "wing_l": {"rotation": {"0.0": v(0, 0, 0), "0.4": v(0, 0, -75), "0.8": v(0, 0, -35), "1.2": v(0, 0, -75), "1.6": v(0, 0, -35), "2.2": v(0, 0, 0)}},
            "wing_r": {"rotation": {"0.0": v(0, 0, 0), "0.4": v(0, 0, 75), "0.8": v(0, 0, 35), "1.2": v(0, 0, 75), "1.6": v(0, 0, 35), "2.2": v(0, 0, 0)}}
        }},
        "animation.farm_goose.threat_stance": {"loop": True, "animation_length": 0.8, "bones": {
            "neck": {"rotation": v(74, 0, 0)},
            "head": {"rotation": v(-62, 0, 0)},
            "wing_l": {"rotation": v(0, 0, -28)},
            "wing_r": {"rotation": v(0, 0, 28)}
        }},
        "animation.farm_goose.attack_hiss": {"loop": True, "animation_length": 0.45, "bones": {
            "neck": {"rotation": v(78, 0, 0)},
            "head": {"rotation": v(-65, 0, 0)},
            "wing_l": {"rotation": {"0.0": v(0, 0, -48), "0.22": v(0, 0, -70), "0.45": v(0, 0, -48)}},
            "wing_r": {"rotation": {"0.0": v(0, 0, 48), "0.22": v(0, 0, 70), "0.45": v(0, 0, 48)}}
        }},
        "animation.farm_goose.victory_call": {"animation_length": 1.6, "bones": {
            "neck": {"rotation": {"0.0": v(0, 0, 0), "0.4": v(-22, 0, 0), "1.2": v(-22, 0, 0), "1.6": v(0, 0, 0)}},
            "head": {"rotation": {"0.0": v(0, 0, 0), "0.4": v(-32, 0, 0), "1.2": v(-32, 0, 0), "1.6": v(0, 0, 0)}}
        }},
        "animation.farm_goose.dive_fish": {"animation_length": 1.6, "bones": {
            "body": {"rotation": {"0.0": v(0, 0, 0), "0.4": v(85, 0, 0), "1.2": v(85, 0, 0), "1.6": v(0, 0, 0)}}
        }},
        "animation.farm_goose.preen": {"animation_length": 2.0, "bones": {
            "neck": {"rotation": {"0.0": v(0, 0, 0), "0.4": v(36, 58, 0), "1.0": v(40, -58, 0), "1.6": v(34, 48, 0), "2.0": v(0, 0, 0)}},
            "head": {"rotation": {"0.0": v(0, 0, 0), "0.4": v(25, 20, 0), "1.0": v(25, -20, 0), "2.0": v(0, 0, 0)}}
        }},
        "animation.farm_goose.sleep_one_leg": {"loop": "hold_on_last_frame", "animation_length": 0.9, "bones": {
            "leg_r": {"position": v(0, 2.8, 0), "rotation": v(38, 0, 0)},
            "neck": {"rotation": v(28, 72, 12)},
            "head": {"rotation": v(-18, 35, 10)}
        }},
        "animation.farm_goose.sit_nest": {"loop": "hold_on_last_frame", "animation_length": 0.7, "bones": {
            "body": {"position": v(0, -4.2, 0)},
            "leg_l": {"position": v(0, 4.2, 0), "rotation": v(-65, 0, 0)},
            "leg_r": {"position": v(0, 4.2, 0), "rotation": v(-65, 0, 0)},
            "neck": {"rotation": v(10, 0, 0)}
        }},
        "animation.farm_goose.sleep_tucked": {"loop": "hold_on_last_frame", "animation_length": 0.9, "bones": {
            "body": {"position": v(0, -4.2, 0)},
            "leg_l": {"position": v(0, 4.2, 0), "rotation": v(-65, 0, 0)},
            "leg_r": {"position": v(0, 4.2, 0), "rotation": v(-65, 0, 0)},
            "neck": {"rotation": v(32, 78, 15)},
            "head": {"rotation": v(-22, 42, 12)}
        }},
        "animation.farm_goose.eat_drink": {"loop": True, "animation_length": 0.55, "bones": {
            "neck": {"rotation": {"0.0": v(56, 0, 0), "0.28": v(74, 0, 0), "0.55": v(56, 0, 0)}},
            "head": {"rotation": {"0.0": v(-25, 0, 0), "0.28": v(-35, 0, 0), "0.55": v(-25, 0, 0)}}
        }},
        "animation.farm_goose.shake_dry": {"animation_length": 1.1, "bones": {
            "body": {"rotation": {"0.0": v(0, 0, 0), "0.2": v(0, 0, -16), "0.4": v(0, 0, 16), "0.6": v(0, 0, -14), "0.8": v(0, 0, 14), "1.1": v(0, 0, 0)}},
            "wing_l": {"rotation": {"0.0": v(0, 0, 0), "0.3": v(0, 0, -28), "0.7": v(0, 0, -22), "1.1": v(0, 0, 0)}},
            "wing_r": {"rotation": {"0.0": v(0, 0, 0), "0.3": v(0, 0, 28), "0.7": v(0, 0, 22), "1.1": v(0, 0, 0)}}
        }},
        "animation.farm_goose.swim_splash": {"animation_length": 1.4, "bones": {
            "body": {"rotation": {"0.0": v(0, 0, 0), "0.35": v(-12, 0, -8), "0.7": v(-10, 0, 8), "1.05": v(-12, 0, -8), "1.4": v(0, 0, 0)}},
            "wing_l": {"rotation": {"0.0": v(0, 0, 0), "0.25": v(0, 0, -68), "0.5": v(0, 0, -25), "0.75": v(0, 0, -68), "1.0": v(0, 0, -25), "1.4": v(0, 0, 0)}},
            "wing_r": {"rotation": {"0.0": v(0, 0, 0), "0.25": v(0, 0, 68), "0.5": v(0, 0, 25), "0.75": v(0, 0, 68), "1.0": v(0, 0, 25), "1.4": v(0, 0, 0)}}
        }},
        "animation.farm_goose.look_curious": {"animation_length": 1.8, "bones": {
            "neck": {"rotation": {"0.0": v(0, 0, 0), "0.45": v(14, 24, 8), "1.35": v(14, -24, -8), "1.8": v(0, 0, 0)}},
            "head": {"rotation": {"0.0": v(0, 0, 0), "0.45": v(-10, 18, 16), "1.35": v(-10, -18, -16), "1.8": v(0, 0, 0)}}
        }},
        "animation.farm_goose.rest_one_leg": {"loop": "hold_on_last_frame", "animation_length": 0.9, "bones": {
            "leg_r": {"position": v(0, 3.0, 0), "rotation": v(40, 0, 0)},
            "neck": {"rotation": v(18, 15, 0)},
            "head": {"rotation": v(-12, -10, 0)}
        }},
        "animation.farm_goose.happy_flap": {"animation_length": 1.1, "bones": {
            "body": {"rotation": {"0.0": v(0, 0, 0), "0.3": v(-18, 0, 0), "0.8": v(-18, 0, 0), "1.1": v(0, 0, 0)}},
            "wing_l": {"rotation": {"0.0": v(0, 0, 0), "0.25": v(0, 0, -62), "0.55": v(0, 0, -22), "0.85": v(0, 0, -62), "1.1": v(0, 0, 0)}},
            "wing_r": {"rotation": {"0.0": v(0, 0, 0), "0.25": v(0, 0, 62), "0.55": v(0, 0, 22), "0.85": v(0, 0, 62), "1.1": v(0, 0, 0)}}
        }}
    }
}
write_json(f"{ANIM_DIR}/farm_goose.animation.json", goose_anims)

bs_corn = {"variants": {}}
for stage in range(8):
    cname = f"corn_crop_stage{stage}"
    make_mc_block_tex(cname, ((86, 158, 44), (68, 134, 34), (242, 204, 48) if stage >= 6 else (108, 178, 58)), seed=500 + stage)
    write_json(f"{BLOCK_MODELS}/{cname}.json", {"parent": "minecraft:block/crop", "textures": {"crop": f"betteranimal:block/{cname}"}})
    bs_corn["variants"][f"age={stage}"] = {"model": f"betteranimal:block/{cname}"}
write_json(f"{BLOCKSTATES}/corn_crop.json", bs_corn)

make_mc_block_tex("barrel_hoop", ((74, 78, 84), (60, 64, 70), (88, 92, 98)), seed=560)
write_json(f"{BLOCK_MODELS}/leader_barrel.json", {
    "ambientocclusion": False,
    "textures": {"wood": "betteranimal:block/wood_dark", "hoop": "betteranimal:block/barrel_hoop", "hay": "betteranimal:block/hay_0", "particle": "betteranimal:block/wood_dark"},
    "elements": [
        box_elem(0.5, 0, 0, 15.5, 1.5, 16, "#wood"),
        box_elem(0.5, 14.5, 0, 15.5, 16, 16, "#wood"),
        box_elem(0, 1.5, 0, 1.5, 14.5, 16, "#wood"),
        box_elem(14.5, 1.5, 0, 16, 14.5, 16, "#wood"),
        box_elem(1.5, 1.5, 14.5, 14.5, 14.5, 16, "#wood"),
        box_elem(1.5, 1.5, 0, 14.5, 2.5, 1.2, "#wood"),
        box_elem(1.5, 13.5, 0, 14.5, 14.5, 1.2, "#wood"),
        box_elem(0, 0, 2.0, 16, 16, 3.2, "#hoop"),
        box_elem(0, 0, 12.5, 16, 16, 13.7, "#hoop"),
        box_elem(1.5, 1.5, 1.2, 14.5, 2.8, 14.5, "#hay"),
        box_elem(1.5, 2.8, 1.2, 14.5, 4.2, 2.8, "#hay"),
        box_elem(1.5, 2.8, 12.9, 14.5, 4.2, 14.5, "#hay"),
        box_elem(1.5, 2.8, 2.8, 3.1, 4.2, 12.9, "#hay"),
        box_elem(12.9, 2.8, 2.8, 14.5, 4.2, 12.9, "#hay")
    ]
})
write_json(f"{BLOCKSTATES}/leader_barrel.json", {
    "variants": {
        "facing=north": {"model": "betteranimal:block/leader_barrel"},
        "facing=east": {"model": "betteranimal:block/leader_barrel", "y": 90},
        "facing=south": {"model": "betteranimal:block/leader_barrel", "y": 180},
        "facing=west": {"model": "betteranimal:block/leader_barrel", "y": 270}
    }
})
make_block_item("leader_barrel")

bs_gnest = {"variants": {}}
egg_pos = ((4, 2, 4, 7, 5.2, 7), (9, 2, 4, 12, 5.2, 7), (4, 2, 9, 7, 5.2, 12), (9, 2, 9, 12, 5.2, 12))
for ec in range(5):
    mname = f"goose_nest_{ec}"
    elems = [
        box_elem(0, 0, 0, 16, 2, 16, "#hay"),
        box_elem(0, 2, 0, 16, 5, 2, "#hay"),
        box_elem(0, 2, 14, 16, 5, 16, "#hay"),
        box_elem(0, 2, 2, 2, 5, 14, "#hay"),
        box_elem(14, 2, 2, 16, 5, 14, "#hay")
    ]
    for i in range(ec):
        c = egg_pos[i]
        elems.append(box_elem(c[0], c[1], c[2], c[3], c[4], c[5], "#egg"))
        elems.append(box_elem(c[0] + 0.5, c[4], c[2] + 0.5, c[3] - 0.5, c[4] + 0.8, c[5] - 0.5, "#egg"))
    write_json(f"{BLOCK_MODELS}/{mname}.json", {"textures": {"hay": "betteranimal:block/hay_0", "egg": "betteranimal:block/cal_board", "particle": "betteranimal:block/hay_0"}, "elements": elems})
    bs_gnest["variants"][f"eggs={ec}"] = {"model": f"betteranimal:block/{mname}"}
write_json(f"{BLOCKSTATES}/goose_nest.json", bs_gnest)
make_block_item("goose_nest", "goose_nest_2")

bs_trough = {"variants": {}}
for cont in range(3):
    for lvl in range(9):
        mname = f"wooden_trough_{cont}_{lvl}"
        elems = [
            box_elem(1, 0, 3, 3, 1.5, 13, "#dark"),
            box_elem(13, 0, 3, 15, 1.5, 13, "#dark"),
            box_elem(0, 1.5, 2, 16, 2.8, 14, "#wood"),
            box_elem(0, 2.8, 2, 16, 7.0, 3.5, "#wood"),
            box_elem(0, 2.8, 12.5, 16, 7.0, 14, "#wood"),
            box_elem(0, 2.8, 3.5, 1.5, 7.0, 12.5, "#wood"),
            box_elem(14.5, 2.8, 3.5, 16, 7.0, 12.5, "#wood")
        ]
        if cont > 0 and lvl > 0:
            fh = 2.8 + (lvl / 8.0) * 3.6
            ftex = "#feed" if cont == 1 else "#water"
            elems.append(box_elem(1.5, 2.8, 3.5, 14.5, fh, 12.5, ftex))
        write_json(f"{BLOCK_MODELS}/{mname}.json", {"textures": {"wood": "betteranimal:block/wood_light", "dark": "betteranimal:block/wood_dark", "feed": "betteranimal:block/feed_fill", "water": "betteranimal:block/water_fill", "particle": "betteranimal:block/wood_light"}, "elements": elems})
        for f_name, y_rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            entry = {"model": f"betteranimal:block/{mname}"}
            if y_rot > 0:
                entry["y"] = y_rot
            bs_trough["variants"][f"content={cont},facing={f_name},level={lvl}"] = entry
write_json(f"{BLOCKSTATES}/wooden_trough.json", bs_trough)
make_block_item("wooden_trough", "wooden_trough_1_4")

make_mc_block_tex("down_bed", ((248, 246, 242), (235, 232, 226), (255, 255, 255)), seed=550)
write_json(f"{BLOCK_MODELS}/down_bedding.json", {"textures": {"all": "betteranimal:block/down_bed", "particle": "betteranimal:block/down_bed"}, "elements": [box_elem(0, 0, 0, 16, 2.5, 16, "#all")]})
write_json(f"{BLOCKSTATES}/down_bedding.json", {"variants": {"": {"model": "betteranimal:block/down_bedding"}}})
make_block_item("down_bedding")

lang_ru.update({
    "entity.betteranimal.farm_goose": "Сельскохозяйственный гусь",
    "item.betteranimal.corn_cob": "Початок кукурузы",
    "item.betteranimal.corn_kernels": "Зерно кукурузы",
    "item.betteranimal.heart_grain": "Любовное зерно",
    "item.betteranimal.goose_egg": "Гусиное яйцо",
    "item.betteranimal.goose_down": "Гусиный пух",
    "item.betteranimal.raw_goose": "Сырая гусятина",
    "item.betteranimal.cooked_goose": "Жареная гусятина",
    "item.betteranimal.goose_spawn_egg_newborn": "Яйцо призыва: Гусёнок (0-10 дн.)",
    "item.betteranimal.goose_spawn_egg_gosling": "Яйцо призыва: Гусёнок-подросток (10-30 дн.)",
    "item.betteranimal.goose_spawn_egg_juvenile": "Яйцо призыва: Молодой гусь (30-75 дн.)",
    "item.betteranimal.goose_spawn_egg_adult": "Яйцо призыва: Взрослый гусь (75-550 дн.)",
    "item.betteranimal.goose_spawn_egg_elder": "Яйцо призыва: Старый гусь (550+ дн.)",
    "block.betteranimal.corn_crop": "Кукуруза",
    "block.betteranimal.leader_barrel": "Гнездо вожака стаи",
    "block.betteranimal.goose_nest": "Гусиное гнездо",
    "block.betteranimal.wooden_trough": "Продолговатое корыто",
    "block.betteranimal.down_bedding": "Тёплая пуховая подстилка"
})
lang_en.update({
    "entity.betteranimal.farm_goose": "Farm Goose",
    "item.betteranimal.corn_cob": "Corn Cob",
    "item.betteranimal.corn_kernels": "Corn Kernels",
    "item.betteranimal.heart_grain": "Heart Grain",
    "item.betteranimal.goose_egg": "Goose Egg",
    "item.betteranimal.goose_down": "Goose Down",
    "item.betteranimal.raw_goose": "Raw Goose",
    "item.betteranimal.cooked_goose": "Cooked Goose",
    "item.betteranimal.goose_spawn_egg_newborn": "Spawn Goose (Newborn 0-10d)",
    "item.betteranimal.goose_spawn_egg_gosling": "Spawn Goose (Gosling 10-30d)",
    "item.betteranimal.goose_spawn_egg_juvenile": "Spawn Goose (Juvenile 30-75d)",
    "item.betteranimal.goose_spawn_egg_adult": "Spawn Goose (Adult 75-550d)",
    "item.betteranimal.goose_spawn_egg_elder": "Spawn Goose (Elder 550+d)",
    "block.betteranimal.corn_crop": "Corn Crop",
    "block.betteranimal.leader_barrel": "Flock Leader Barrel",
    "block.betteranimal.goose_nest": "Goose Nest",
    "block.betteranimal.wooden_trough": "Wooden Trough",
    "block.betteranimal.down_bedding": "Warm Down Bedding"
})
write_json(f"{LANG_DIR}/ru_ru.json", lang_ru)
write_json(f"{LANG_DIR}/uk_ua.json", lang_ru)
write_json(f"{LANG_DIR}/en_us.json", lang_en)
print("Done!")
