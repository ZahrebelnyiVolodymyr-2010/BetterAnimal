import os
import json
import random
import zlib
import struct

BASE = "src/main/resources/assets/betteranimal"
for sub in ("textures/entity", "textures/item", "models/item"):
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

print("Goose textures ready!")

