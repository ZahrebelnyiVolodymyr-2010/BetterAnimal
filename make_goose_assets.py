import os
import json
import random
import zlib
import struct

BASE = "src/main/resources/assets/betteranimal"
for sub in ("geo", "animations", "textures/entity", "textures/item", "textures/block", "models/item", "models/block", "blockstates", "lang"):
    os.makedirs(f"{BASE}/{sub}", exist_ok=True)

def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)

def save_png(path, w, h, grid):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    raw = bytearray()
    for row in grid:
        raw.append(0)
        for r, g, b, a in row:
            raw.extend((r, g, b, a))
    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(bytes(raw), 9)) + chunk(b"IEND", b"")
    with open(path, "wb") as f:
        f.write(png)

def fill_rect(grid, x0, y0, w, h, cols, rng):
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            if 0 <= y < len(grid) and 0 <= x < len(grid[0]):
                grid[y][x] = (*rng.choice(cols), 255)

def make_goose_tex(name, body_cols, belly_cols, wing_stripe, bill_col, foot_col, knob_col=None):
    rng = random.Random(hash(name) & 0xFFFFFFFF)
    grid = [[(*rng.choice(body_cols), 255) for _ in range(64)] for _ in range(64)]
    fill_rect(grid, 0, 0, 20, 14, body_cols, rng)
    grid[2][4] = (20, 20, 20, 255)
    grid[2][12] = (20, 20, 20, 255)
    grid[2][5] = (235, 235, 235, 255)
    grid[2][13] = (235, 235, 235, 255)
    fill_rect(grid, 18, 0, 14, 8, (bill_col, (max(0, bill_col[0] - 25), max(0, bill_col[1] - 20), bill_col[2])), rng)
    fill_rect(grid, 0, 14, 40, 10, body_cols, rng)
    fill_rect(grid, 0, 24, 40, 10, belly_cols, rng)
    fill_rect(grid, 28, 20, 26, 16, body_cols, rng)
    if wing_stripe:
        for sx in range(30, 52):
            grid[24][sx] = (245, 245, 245, 255)
            grid[25][sx] = (225, 225, 225, 255)
            grid[30][sx] = (245, 245, 245, 255)
            grid[31][sx] = (225, 225, 225, 255)
    fill_rect(grid, 0, 34, 16, 14, body_cols, rng)
    fill_rect(grid, 4, 48, 22, 12, (foot_col, (max(0, foot_col[0] - 20), max(0, foot_col[1] - 15), foot_col[2])), rng)
    if knob_col:
        fill_rect(grid, 48, 0, 14, 14, (knob_col, (max(0, knob_col[0] - 18), max(0, knob_col[1] - 15), knob_col[2])), rng)
    save_png(f"{BASE}/textures/entity/{name}.png", 64, 64, grid)

make_goose_tex("goose_newborn", ((158, 154, 70), (140, 136, 58)), ((196, 190, 98), (182, 176, 86)), False, (74, 70, 48), (74, 70, 48))
make_goose_tex("goose_gosling_white", ((238, 228, 176), (224, 212, 156)), ((248, 242, 204), (240, 232, 190)), False, (226, 136, 78), (226, 136, 78))
make_goose_tex("goose_gosling_gray", ((118, 98, 72), (98, 80, 56)), ((182, 168, 142), (168, 154, 130)), True, (68, 64, 60), (68, 64, 60))
make_goose_tex("goose_juvenile_white", ((234, 232, 224), (220, 218, 208)), ((246, 244, 238), (238, 236, 230)), False, (228, 118, 42), (228, 118, 42))
make_goose_tex("goose_juvenile_gray", ((146, 140, 130), (126, 120, 110)), ((198, 192, 182), (184, 178, 168)), True, (224, 112, 38), (224, 112, 38))
make_goose_tex("goose_adult_gray", ((128, 120, 108), (104, 96, 84)), ((206, 200, 190), (192, 186, 176)), True, (232, 112, 28), (232, 112, 28))
make_goose_tex("goose_adult_white", ((244, 244, 244), (230, 230, 232)), ((252, 252, 252), (242, 242, 244)), False, (236, 116, 28), (236, 116, 28))
make_goose_tex("goose_elder_gray", ((118, 110, 98), (94, 86, 74)), ((194, 188, 178), (180, 174, 164)), True, (222, 102, 24), (222, 102, 24), (58, 46, 38))
make_goose_tex("goose_elder_white", ((238, 236, 232), (222, 220, 216)), ((248, 248, 246), (238, 236, 234)), False, (226, 106, 24), (226, 106, 24), (218, 112, 46))

def write_goose_geo(filename, elder=False, gosling=False):
    neck_h = 6 if gosling else 11
    head_y = 14 if gosling else 20
    head_cubes = list((
        {"origin": list((-2, head_y, -8)), "size": list((4, 4, 4.5)), "uv": list((0, 0))},
        {"origin": list((-1.5, head_y, -11.5)), "size": list((3, 2, 3.5)), "uv": list((18, 0))}
    ))
    if elder:
        head_cubes.append({"origin": list((-1.4, head_y + 2.2, -9.2)), "size": list((2.8, 2.5, 2.6)), "uv": list((50, 2))})
        head_cubes.append({"origin": list((-1.2, head_y - 2.6, -7.8)), "size": list((2.4, 2.8, 3.6)), "uv": list((50, 5))})
    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": list(({
            "description": {
                "identifier": "geometry.farm_goose",
                "texture_width": 64,
                "texture_height": 64,
                "visible_bounds_width": 2,
                "visible_bounds_height": 2,
                "visible_bounds_offset": list((0, 0.8, 0))
            },
            "bones": list((
                {"name": "root", "pivot": list((0, 0, 0))},
                {"name": "body", "parent": "root", "pivot": list((0, 8, 0)), "cubes": list((
                    {"origin": list((-4, 5, -6)), "size": list((8, 7, 12)), "uv": list((0, 14))},
                    {"origin": list((-2.5, 8, 6)), "size": list((5, 3, 4)), "uv": list((28, 14))}
                ))},
                {"name": "neck", "parent": "body", "pivot": list((0, 10, -5)), "cubes": list((
                    {"origin": list((-1.6, 10, -7)), "size": list((3.2, neck_h, 3.2)), "uv": list((0, 34))}
                ))},
                {"name": "head", "parent": "neck", "pivot": list((0, head_y, -5.5)), "cubes": head_cubes},
                {"name": "wing_l", "parent": "body", "pivot": list((4.2, 11, -2)), "cubes": list((
                    {"origin": list((4, 5.5, -4)), "size": list((1.5, 6, 10)), "uv": list((28, 20))}
                ))},
                {"name": "wing_r", "parent": "body", "pivot": list((-4.2, 11, -2)), "cubes": list((
                    {"origin": list((-5.5, 5.5, -4)), "size": list((1.5, 6, 10)), "uv": list((28, 20))}
                ))},
                {"name": "leg_l", "parent": "root", "pivot": list((2.2, 5, 0)), "cubes": list((
                    {"origin": list((1.5, 0, -0.5)), "size": list((1.4, 5, 1.4)), "uv": list((4, 48))},
                    {"origin": list((1.0, 0, -2.5)), "size": list((2.4, 0.6, 3.2)), "uv": list((10, 48))}
                ))},
                {"name": "leg_r", "parent": "root", "pivot": list((-2.2, 5, 0)), "cubes": list((
                    {"origin": list((-2.9, 0, -0.5)), "size": list((1.4, 5, 1.4)), "uv": list((4, 48))},
                    {"origin": list((-3.4, 0, -2.5)), "size": list((2.4, 0.6, 3.2)), "uv": list((10, 48))}
                ))}
            ))
        },))
    }
    write_json(f"{BASE}/geo/{filename}", geo)

write_goose_geo("farm_goose.geo.json", elder=False, gosling=False)
write_goose_geo("farm_goose_elder.geo.json", elder=True, gosling=False)
write_goose_geo("farm_goose_gosling.geo.json", elder=False, gosling=True)
goose_anims = {
    "format_version": "1.8.0",
    "animations": {
        "animation.farm_goose.idle": {"loop": True, "animation_length": 2.0, "bones": {"neck": {"rotation": {"0.0": list((0, 0, 0)), "1.0": list((4, 0, 0)), "2.0": list((0, 0, 0))}}}},
        "animation.farm_goose.walk": {"loop": True, "animation_length": 0.7, "bones": {
            "leg_l": {"rotation": {"0.0": list((-28, 0, 0)), "0.35": list((28, 0, 0)), "0.7": list((-28, 0, 0))}},
            "leg_r": {"rotation": {"0.0": list((28, 0, 0)), "0.35": list((-28, 0, 0)), "0.7": list((28, 0, 0))}},
            "body": {"rotation": {"0.0": list((0, 0, -4)), "0.35": list((0, 0, 4)), "0.7": list((0, 0, -4))}}
        }},
        "animation.farm_goose.stretch_wings": {"animation_length": 2.2, "bones": {
            "body": {"rotation": {"0.0": list((0, 0, 0)), "0.5": list((-48, 0, 0)), "1.7": list((-48, 0, 0)), "2.2": list((0, 0, 0))}},
            "wing_l": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((0, 0, -75)), "0.7": list((0, 0, -35)), "1.0": list((0, 0, -75)), "1.3": list((0, 0, -35)), "1.6": list((0, 0, -75)), "2.2": list((0, 0, 0))}},
            "wing_r": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((0, 0, 75)), "0.7": list((0, 0, 35)), "1.0": list((0, 0, 75)), "1.3": list((0, 0, 35)), "1.6": list((0, 0, 75)), "2.2": list((0, 0, 0))}}
        }},
        "animation.farm_goose.attack_hiss": {"loop": True, "animation_length": 0.5, "bones": {
            "neck": {"rotation": list((68, 0, 0))},
            "head": {"rotation": list((-55, 0, 0))},
            "wing_l": {"rotation": {"0.0": list((0, 0, -45)), "0.25": list((0, 0, -65)), "0.5": list((0, 0, -45))}},
            "wing_r": {"rotation": {"0.0": list((0, 0, 45)), "0.25": list((0, 0, 65)), "0.5": list((0, 0, 45))}}
        }},
        "animation.farm_goose.victory_call": {"animation_length": 1.6, "bones": {
            "neck": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((-25, 0, 0)), "1.2": list((-25, 0, 0)), "1.6": list((0, 0, 0))}},
            "head": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((-35, 0, 0)), "1.2": list((-35, 0, 0)), "1.6": list((0, 0, 0))}}
        }},
        "animation.farm_goose.dive_fish": {"animation_length": 1.6, "bones": {
            "body": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((85, 0, 0)), "1.2": list((85, 0, 0)), "1.6": list((0, 0, 0))}}
        }},
        "animation.farm_goose.preen": {"animation_length": 2.0, "bones": {
            "neck": {"rotation": {"0.0": list((0, 0, 0)), "0.5": list((35, 55, 0)), "1.5": list((35, -55, 0)), "2.0": list((0, 0, 0))}}
        }},
        "animation.farm_goose.sleep_one_leg": {"loop": "hold_on_last_frame", "animation_length": 0.8, "bones": {
            "leg_r": {"position": list((0, 2.5, 0)), "rotation": list((35, 0, 0))},
            "neck": {"rotation": list((25, 65, 0))},
            "head": {"rotation": list((-15, 25, 0))}
        }},
        "animation.farm_goose.sit_nest": {"loop": "hold_on_last_frame", "animation_length": 0.6, "bones": {
            "body": {"position": list((0, -3.5, 0))},
            "leg_l": {"position": list((0, 3.5, 0))},
            "leg_r": {"position": list((0, 3.5, 0))}
        }},
        "animation.farm_goose.eat_drink": {"loop": True, "animation_length": 0.6, "bones": {
            "neck": {"rotation": {"0.0": list((55, 0, 0)), "0.3": list((72, 0, 0)), "0.6": list((55, 0, 0))}}
        }}
    }
}
write_json(f"{BASE}/animations/farm_goose.animation.json", goose_anims)

def draw_pixel_art(name, rows, palette):
    grid = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in palette:
                grid[y][x] = (*palette[ch], 255)
    save_png(f"{BASE}/textures/item/{name}.png", 16, 16, grid)

draw_pixel_art("corn_cob", [
    "................",
    ".......YY.......",
    "......YOOY......",
    ".....YOOOOY.....",
    ".....YOYYOY.....",
    "....YOOYYOOY....",
    "....YOYYYYOY....",
    "...GYOOYYOOYG...",
    "...GGOYYYYOGG...",
    "..GGGOOOOOOGGG..",
    "..GGG.GGGG.GGG..",
    "...GG..GG..GG...",
    ".......GG.......",
    "......GG........",
    "................",
    "................"
], {"Y": (250, 218, 55), "O": (218, 168, 26), "G": (76, 158, 42)})

draw_pixel_art("corn_kernels", [
    "................",
    "................",
    "................",
    ".....YY..YY.....",
    "....YOOYYOOY....",
    "....YOO..OOY....",
    "...YY..YY..YY...",
    "..YOOYYOOYYOOY..",
    "..YOO.YOOY.OOY..",
    "...YY.YOOY.YY...",
    "....YY.YY.YY....",
    "....YOO..OOY....",
    ".....YY..YY.....",
    "................",
    "................",
    "................"
], {"Y": (252, 222, 68), "O": (212, 158, 22)})

draw_pixel_art("heart_grain", [
    "................",
    ".......YY.......",
    "......YOOY......",
    ".....YY..YY.....",
    "....YOO..OOY....",
    "....YYRRRRYY....",
    "...YOORRRRROOY..",
    "...YYRRRRRRRYY..",
    "....YYRRRRRYY...",
    ".....YYRRRYY....",
    "......YYRYY.....",
    ".......YYY......",
    "......SS.SS.....",
    ".....SS...SS....",
    "................",
    "................"
], {"Y": (246, 206, 62), "O": (198, 152, 28), "R": (232, 36, 66), "S": (176, 134, 24)})

draw_pixel_art("goose_egg", [
    "................",
    ".......WW.......",
    "......WWWW......",
    ".....WWWWWW.....",
    "....WWWWWWWW....",
    "....WWWWWWCC....",
    "...WWWWWWWWCC...",
    "...WWWWWWWWCC...",
    "...WWWWWWWCCC...",
    "...WWWWWWCCCC...",
    "....WWWWCCCC....",
    "....CCCCCCCC....",
    ".....CCCCCC.....",
    "......CCCC......",
    "................",
    "................"
], {"W": (248, 245, 236), "C": (222, 214, 198)})

draw_pixel_art("goose_down", [
    "................",
    ".......WW.......",
    ".....WWWWWW.....",
    "....WWWWWWWW....",
    "...WWWWWWWWWW...",
    "..WWWWWWWWWWWW..",
    "..WWWWWWWWWWGG..",
    "...WWWWWWWWGG...",
    "...WWWWWWWGG....",
    "....WWWWWGG.....",
    ".....WW.WW......",
    "........W.......",
    ".......W........",
    "................",
    "................",
    "................"
], {"W": (252, 252, 254), "G": (218, 222, 232)})

draw_pixel_art("raw_goose", [
    "................",
    "...........BB...",
    "..........BBBB..",
    "........MM.BB...",
    "......MMMMMM....",
    ".....MMMMMMMM...",
    "....MMMMMMMMMM..",
    "...MMMMMPPMMMMM.",
    "...MMMMMPPMMMMM.",
    "....MMMMMMMMMM..",
    ".....MMMMMMMM...",
    "......MMMMMM....",
    "................",
    "................",
    "................",
    "................"
], {"M": (212, 108, 102), "P": (244, 212, 204), "B": (242, 238, 226)})

draw_pixel_art("cooked_goose", [
    "................",
    "...........BB...",
    "..........BBBB..",
    "........CC.BB...",
    "......CCCCCC....",
    ".....CCCCCCCC...",
    "....CCCCCCCCCC..",
    "...CCCCCDDCCCCC.",
    "...CCCCCDDCCCCC.",
    "....CCCCCCCCCC..",
    ".....CCCCCCCC...",
    "......CCCCCC....",
    "................",
    "................",
    "................",
    "................"
], {"C": (168, 92, 38), "D": (122, 62, 22), "B": (242, 238, 226)})

for item_id in ("corn_cob", "corn_kernels", "heart_grain", "goose_egg", "goose_down", "raw_goose", "cooked_goose"):
    write_json(f"{BASE}/models/item/{item_id}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"betteranimal:item/{item_id}"}})

for egg_id in ("goose_spawn_egg_newborn", "goose_spawn_egg_gosling", "goose_spawn_egg_juvenile", "goose_spawn_egg_adult", "goose_spawn_egg_elder"):
    write_json(f"{BASE}/models/item/{egg_id}.json", {"parent": "minecraft:item/template_spawn_egg"})

print("Goose assets ready!")
