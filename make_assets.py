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

def v(x, y, z):
    return list((x, y, z))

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

def make_coat(filename, base_rgb, ear_rgb=None, nose_rgb=(210, 140, 140), eye_rgb=(25, 25, 25), seed=1):
    rng = random.Random(seed)
    w, h = 64, 64
    pixels = []
    for y in range(h):
        row = []
        for x in range(w):
            delta = rng.randint(-9, 9)
            r = max(0, min(255, base_rgb[0] + delta))
            g = max(0, min(255, base_rgb[1] + delta))
            b = max(0, min(255, base_rgb[2] + delta))

            if ear_rgb and 20 <= x <= 38 and 16 <= y <= 32:
                r = max(0, min(255, ear_rgb[0] + delta))
                g = max(0, min(255, ear_rgb[1] + delta))
                b = max(0, min(255, ear_rgb[2] + delta))

            if 0 <= x <= 6 and 16 <= y <= 22:
                r, g, b = nose_rgb

            if 8 <= x <= 14 and 16 <= y <= 22:
                r, g, b = eye_rgb

            row.append((r, g, b, 255))
        pixels.append(row)
    write_png(f"{ENTITY_TEX}/{filename}", w, h, pixels)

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

make_coat("rabbit_white.png", (244, 244, 248), ear_rgb=(215, 65, 75), nose_rgb=(235, 120, 130), eye_rgb=(205, 35, 45), seed=10)
make_coat("rabbit_black.png", (32, 32, 36), ear_rgb=(55, 45, 48), nose_rgb=(70, 60, 62), seed=20)
make_coat("rabbit_gray.png", (135, 135, 140), ear_rgb=(165, 125, 125), nose_rgb=(195, 135, 135), seed=30)
make_coat("rabbit_brown.png", (138, 96, 62), ear_rgb=(160, 115, 95), nose_rgb=(195, 135, 135), seed=40)

make_coat("hare_gray.png", (128, 124, 115), ear_rgb=(95, 90, 82), nose_rgb=(160, 115, 110), seed=50)
make_coat("hare_brown.png", (145, 102, 58), ear_rgb=(110, 78, 48), nose_rgb=(165, 115, 110), seed=60)
make_coat("hare_white.png", (242, 244, 248), ear_rgb=(215, 210, 215), nose_rgb=(215, 145, 150), seed=70)

make_magnifying_glass()

make_mc_block_tex("hay_0", ((218, 188, 62), (198, 168, 48), (232, 204, 78)), seed=101)
make_mc_block_tex("hay_1", ((192, 162, 55), (172, 144, 44), (205, 175, 65)), seed=102)
make_mc_block_tex("hay_2", ((148, 118, 46), (128, 98, 36), (162, 130, 52)), seed=103)
make_mc_block_tex("hay_3", ((98, 72, 32), (82, 58, 24), (112, 84, 38)), seed=104)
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
    for lvl in range(9):
        mname = f"{bname}_{lvl}"
        elems = [
            box_elem(2, 0, 2, 14, 1, 14, "#base"),
            box_elem(2, 1, 2, 14, 5, 3, "#base"),
            box_elem(2, 1, 13, 14, 5, 14, "#base"),
            box_elem(2, 1, 3, 3, 5, 13, "#base"),
            box_elem(13, 1, 3, 14, 5, 13, "#base")
        ]
        if lvl > 0:
            h_fill = 1 + int((lvl / 8.0) * 3.5)
            elems.append(box_elem(3, 1, 3, 13, max(2, h_fill), 13, "#fill"))
        write_json(f"{BLOCK_MODELS}/{mname}.json", {
            "textures": {"base": f"betteranimal:block/{base_tex}", "fill": f"betteranimal:block/{fill_tex}", "particle": f"betteranimal:block/{base_tex}"},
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
        box_elem(1, 0, 1, 15, 1, 15, "#wall"),
        box_elem(1, 1, 1, 3, 10, 3, "#post"),
        box_elem(13, 1, 1, 15, 10, 3, "#post"),
        box_elem(1, 1, 13, 3, 10, 15, "#post"),
        box_elem(13, 1, 13, 15, 10, 15, "#post"),
        box_elem(1, 1, 3, 2, 10, 13, "#wall"),
        box_elem(14, 1, 3, 15, 10, 13, "#wall"),
        box_elem(3, 8, 1, 13, 10, 2, "#post")
    ]

    if shape_type == "tunnel":
        elems.extend((
            box_elem(3, 8, 14, 13, 10, 15, "#post"),
            box_elem(0, 10, 0, 16, 11, 16, "#roof"),
            box_elem(2, 11, 0, 14, 12, 16, "#roof")
        ))
    else:
        elems.extend((
            box_elem(3, 1, 14, 13, 5, 15, "#wall"),
            box_elem(3, 5, 14, 6, 8, 15, "#wall"),
            box_elem(10, 5, 14, 13, 8, 15, "#wall"),
            box_elem(3, 8, 14, 13, 10, 15, "#wall")
        ))

    if shape_type == "gable":
        elems.extend((
            box_elem(0, 10, 0, 16, 11, 16, "#roof"),
            box_elem(2, 11, 0, 14, 12.5, 16, "#roof"),
            box_elem(4, 12.5, 0, 12, 14, 16, "#roof"),
            box_elem(6.5, 14, 0, 9.5, 15, 16, "#post")
        ))
    elif shape_type == "terrace":
        elems.extend((
            box_elem(0, 10, 0, 16, 11.5, 16, "#roof"),
            box_elem(0, 11.5, 14, 16, 13, 16, "#post"),
            box_elem(0, 11.5, 0, 2, 13, 14, "#post"),
            box_elem(14, 11.5, 0, 16, 13, 14, "#post")
        ))
    elif shape_type == "moss_hut":
        elems.extend((
            box_elem(0, 10, 0, 16, 12, 16, "#roof"),
            box_elem(2, 12, 2, 14, 13.5, 14, "#roof"),
            box_elem(0, 8.5, 0, 2, 10, 1, "#roof"),
            box_elem(14, 8, 0, 16, 10, 1, "#roof")
        ))
    elif shape_type == "tower":
        elems.extend((
            box_elem(0, 10, 0, 16, 11.5, 16, "#roof"),
            box_elem(2, 11.5, 2, 14, 13.5, 14, "#roof"),
            box_elem(5, 13.5, 5, 11, 15.5, 11, "#roof"),
            box_elem(7, 15.5, 7, 9, 16, 9, "#post")
        ))
    elif shape_type == "barn":
        elems.extend((
            box_elem(0, 10, 0, 16, 11.5, 16, "#roof"),
            box_elem(2, 11.5, 1, 14, 13.5, 15, "#roof"),
            box_elem(5, 13.5, 2, 11, 15, 14, "#roof")
        ))
    elif shape_type == "stump":
        elems.extend((
            box_elem(0, 0, 0, 3, 3, 3, "#post"),
            box_elem(13, 0, 0, 16, 3, 3, "#post"),
            box_elem(0, 0, 13, 3, 3, 16, "#post"),
            box_elem(13, 0, 13, 16, 3, 16, "#post"),
            box_elem(1, 10, 1, 15, 11.5, 15, "#roof"),
            box_elem(3, 11.5, 3, 13, 12.5, 13, "#roof")
        ))
    elif shape_type == "porch":
        elems.extend((
            box_elem(0, 10, 0, 16, 11.5, 16, "#roof"),
            box_elem(1, 11.5, 2, 15, 13, 15, "#roof"),
            box_elem(1, 0, 0, 2, 10, 1, "#post"),
            box_elem(14, 0, 0, 15, 10, 1, "#post")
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

def make_geo(filename, identifier, is_hare=False):
    ear_h = 8.0 if is_hare else 6.5
    leg_h = 4.8 if is_hare else 3.8
    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {
                "identifier": identifier,
                "texture_width": 64,
                "texture_height": 64,
                "visible_bounds_width": 2,
                "visible_bounds_height": 2,
                "visible_bounds_offset": v(0, 0.5, 0)
            },
            "bones": [
                {"name": "root", "pivot": v(0, 0, 0)},
                {"name": "body", "parent": "root", "pivot": v(0, 5.5, 0), "rotation": v(-12, 0, 0), "cubes": [
                    {"origin": v(-3, 3, -3.5), "size": v(6, 5, 8), "uv": v(0, 0)}
                ]},
                {"name": "tail", "parent": "body", "pivot": v(0, 6.5, 4.5), "cubes": [
                    {"origin": v(-1.5, 5.5, 4.2), "size": v(3, 3, 2.5), "uv": v(28, 0)}
                ]},
                {"name": "head", "parent": "body", "pivot": v(0, 7.5, -3), "rotation": v(12, 0, 0), "cubes": [
                    {"origin": v(-2.5, 6.5, -7.5), "size": v(5, 4.5, 5), "uv": v(0, 14)}
                ]},
                {"name": "nose", "parent": "head", "pivot": v(0, 7.8, -7.6), "cubes": [
                    {"origin": v(-0.5, 7.3, -7.8), "size": v(1, 1, 0.5), "uv": v(0, 16)}
                ]},
                {"name": "left_ear", "parent": "head", "pivot": v(1.5, 11, -4.5), "rotation": v(0, -10, 5), "cubes": [
                    {"origin": v(0.5, 11, -5), "size": v(2, ear_h, 1), "uv": v(22, 16)}
                ]},
                {"name": "right_ear", "parent": "head", "pivot": v(-1.5, 11, -4.5), "rotation": v(0, 10, -5), "cubes": [
                    {"origin": v(-2.5, 11, -5), "size": v(2, ear_h, 1), "uv": v(30, 16)}
                ]},
                {"name": "front_left_leg", "parent": "root", "pivot": v(2, 3.5, -2), "cubes": [
                    {"origin": v(1, 0, -3), "size": v(2, leg_h, 2), "uv": v(0, 25)}
                ]},
                {"name": "front_right_leg", "parent": "root", "pivot": v(-2, 3.5, -2), "cubes": [
                    {"origin": v(-3, 0, -3), "size": v(2, leg_h, 2), "uv": v(8, 25)}
                ]},
                {"name": "back_left_leg", "parent": "root", "pivot": v(2.5, 4, 2.5), "cubes": [
                    {"origin": v(1.5, 1.5, 1), "size": v(2, 3.5, 3.5), "uv": v(16, 24)},
                    {"origin": v(1.5, 0, -1), "size": v(2, 1.5, 4.5), "uv": v(16, 32)}
                ]},
                {"name": "back_right_leg", "parent": "root", "pivot": v(-2.5, 4, 2.5), "cubes": [
                    {"origin": v(-3.5, 1.5, 1), "size": v(2, 3.5, 3.5), "uv": v(27, 24)},
                    {"origin": v(-3.5, 0, -1), "size": v(2, 1.5, 4.5), "uv": v(27, 32)}
                ]}
            ]
        }]
    }
    write_json(f"{GEO_DIR}/{filename}", geo)

make_geo("better_rabbit.geo.json", "geometry.better_rabbit", is_hare=False)
make_geo("hare.geo.json", "geometry.hare", is_hare=True)
anims = {
    "format_version": "1.8.0",
    "animations": {
        "animation.better_rabbit.idle": {
            "loop": True,
            "animation_length": 2.0,
            "bones": {
                "nose": {
                    "position": {
                        "0.0": v(0, 0, 0),
                        "0.25": v(0, 0.25, 0),
                        "0.5": v(0, 0, 0),
                        "1.25": v(0, 0.25, 0),
                        "1.5": v(0, 0, 0)
                    }
                },
                "left_ear": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "1.0": v(-3, 0, 4),
                        "2.0": v(0, 0, 0)
                    }
                },
                "right_ear": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "1.0": v(3, 0, -4),
                        "2.0": v(0, 0, 0)
                    }
                }
            }
        },
        "animation.better_rabbit.walk": {
            "loop": True,
            "animation_length": 0.5,
            "bones": {
                "body": {
                    "position": {
                        "0.0": v(0, 0, 0),
                        "0.25": v(0, 2.2, 0),
                        "0.5": v(0, 0, 0)
                    },
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.2": v(-18, 0, 0),
                        "0.4": v(10, 0, 0),
                        "0.5": v(0, 0, 0)
                    }
                },
                "front_left_leg": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.2": v(-45, 0, 0),
                        "0.4": v(30, 0, 0),
                        "0.5": v(0, 0, 0)
                    }
                },
                "front_right_leg": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.2": v(-45, 0, 0),
                        "0.4": v(30, 0, 0),
                        "0.5": v(0, 0, 0)
                    }
                },
                "back_left_leg": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.25": v(40, 0, 0),
                        "0.45": v(-30, 0, 0),
                        "0.5": v(0, 0, 0)
                    }
                },
                "back_right_leg": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.25": v(40, 0, 0),
                        "0.45": v(-30, 0, 0),
                        "0.5": v(0, 0, 0)
                    }
                }
            }
        },
        "animation.better_rabbit.scratch_ear": {
            "animation_length": 1.8,
            "bones": {
                "head": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.3": v(15, 10, -25),
                        "1.5": v(15, 10, -25),
                        "1.8": v(0, 0, 0)
                    }
                },
                "left_ear": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.3": v(25, 0, 35),
                        "1.5": v(25, 0, 35),
                        "1.8": v(0, 0, 0)
                    }
                },
                "back_left_leg": {
                    "position": {
                        "0.0": v(0, 0, 0),
                        "0.25": v(0.5, 4.5, -3.5),
                        "1.5": v(0.5, 4.5, -3.5),
                        "1.8": v(0, 0, 0)
                    },
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.25": v(-75, 0, -10),
                        "0.45": v(-55, 0, -10),
                        "0.65": v(-75, 0, -10),
                        "0.85": v(-55, 0, -10),
                        "1.05": v(-75, 0, -10),
                        "1.25": v(-55, 0, -10),
                        "1.5": v(-75, 0, -10),
                        "1.8": v(0, 0, 0)
                    }
                }
            }
        },
        "animation.better_rabbit.wash_face": {
            "animation_length": 1.8,
            "bones": {
                "body": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.3": v(-25, 0, 0),
                        "1.5": v(-25, 0, 0),
                        "1.8": v(0, 0, 0)
                    }
                },
                "head": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.3": v(20, 0, 0),
                        "1.5": v(20, 0, 0),
                        "1.8": v(0, 0, 0)
                    }
                },
                "front_left_leg": {
                    "position": {
                        "0.0": v(0, 0, 0),
                        "0.3": v(-0.8, 4.2, -2.5),
                        "1.5": v(-0.8, 4.2, -2.5),
                        "1.8": v(0, 0, 0)
                    },
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.3": v(-95, 15, 0),
                        "0.55": v(-70, 15, 0),
                        "0.8": v(-95, 15, 0),
                        "1.05": v(-70, 15, 0),
                        "1.3": v(-95, 15, 0),
                        "1.5": v(-70, 15, 0),
                        "1.8": v(0, 0, 0)
                    }
                },
                "front_right_leg": {
                    "position": {
                        "0.0": v(0, 0, 0),
                        "0.3": v(0.8, 4.2, -2.5),
                        "1.5": v(0.8, 4.2, -2.5),
                        "1.8": v(0, 0, 0)
                    },
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.3": v(-70, -15, 0),
                        "0.55": v(-95, -15, 0),
                        "0.8": v(-70, -15, 0),
                        "1.05": v(-95, -15, 0),
                        "1.3": v(-70, -15, 0),
                        "1.5": v(-95, -15, 0),
                        "1.8": v(0, 0, 0)
                    }
                }
            }
        },
        "animation.better_rabbit.wag_tail": {
            "animation_length": 1.2,
            "bones": {
                "tail": {
                    "rotation": {
                        "0.0": v(0, 0, 0),
                        "0.15": v(0, 35, 0),
                        "0.3": v(0, -35, 0),
                        "0.45": v(0, 35, 0),
                        "0.6": v(0, -35, 0),
                        "0.75": v(0, 35, 0),
                        "0.9": v(0, -35, 0),
                        "1.05": v(0, 35, 0),
                        "1.2": v(0, 0, 0)
                    }
                }
            }
        }
    }
}
write_json(f"{ANIM_DIR}/better_rabbit.animation.json", anims)

    "entity.betteranimal.giant_rabbit": "Кролик-великан",
    "entity.betteranimal.european_rabbit": "Европейский кролик",
    "entity.betteranimal.hare": "Дикий заяц",
    "item.betteranimal.giant_rabbit_spawn_egg": "Яйцо призыва кролика-великана",
    "item.betteranimal.european_rabbit_spawn_egg": "Яйцо призыва европейского кролика",
    "item.betteranimal.hare_spawn_egg": "Яйцо призыва дикого зайца",
    "item.betteranimal.magnifying_glass": "Лупа заводчика",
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

write_json(f"{LANG_DIR}/ru_ru.json", lang_ru)
write_json(f"{LANG_DIR}/uk_ua.json", lang_ru)
write_json(f"{LANG_DIR}/en_us.json", lang_en)

print("Done!")
