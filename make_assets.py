import os, json, random, zlib, struct

BASE = "src/main/resources/assets/betteranimal"
for sub in ("geo", "animations", "textures/entity", "textures/item", "textures/block", "models/item", "models/block", "blockstates", "lang"):
    os.makedirs(f"{BASE}/{sub}", exist_ok=True)

def wj(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)

def spng(path, w, h, grid):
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

def btex(name, cols, seed=100):
    rng = random.Random(seed)
    spng(f"{BASE}/textures/block/{name}.png", 16, 16, [[(*rng.choice(cols), 255) for _ in range(16)] for _ in range(16)])

def itex(name, rows, pal):
    g = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c in pal:
                g[y][x] = (*pal[c], 255)
    spng(f"{BASE}/textures/item/{name}.png", 16, 16, g)
    wj(f"{BASE}/models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"betteranimal:item/{name}"}})

def bx(x1, y1, z1, x2, y2, z2, tex):
    return {"from": list((x1, y1, z1)), "to": list((x2, y2, z2)), "faces": {f: {"texture": tex} for f in ("north", "south", "east", "west", "up", "down")}}

def cb(o, s, uv):
    return {"origin": list(o), "size": list(s), "uv": list(uv)}

# --- КРОЛИКИ: ТЕКСТУРЫ, 3D-МОДЕЛЬ И АНИМАЦИИ ---
def rtex(name, main_c, belly_c, spot_c=None):
    rng = random.Random(hash(name) & 0xFFFFFFFF)
    g = [[(*rng.choice(main_c), 255) for _ in range(64)] for _ in range(64)]
    for y in range(20, 32):
        for x in range(32):
            g[y][x] = (*rng.choice(belly_c), 255)
    g[4][4] = g[4][12] = (20, 20, 20, 255)
    g[6][8] = (235, 145, 155, 255)
    if spot_c:
        for _ in range(18):
            sx, sy = rng.randint(2, 56), rng.randint(2, 56)
            for dy in range(4):
                for dx in range(4):
                    if sy + dy < 64 and sx + dx < 64:
                        g[sy + dy][sx + dx] = (*spot_c, 255)
    spng(f"{BASE}/textures/entity/{name}.png", 64, 64, g)

rtex("rabbit_newborn", ((215, 165, 155), (200, 150, 140)), ((230, 185, 175),))
rtex("rabbit_white", ((244, 244, 244), (232, 232, 234)), ((252, 252, 252),))
rtex("rabbit_black", ((38, 38, 42), (28, 28, 32)), ((55, 55, 60),))
rtex("rabbit_gray", ((142, 142, 146), (124, 124, 128)), ((188, 188, 192),))
rtex("rabbit_brown", ((134, 88, 52), (116, 74, 42)), ((186, 146, 108),))
rtex("rabbit_ginger", ((214, 118, 46), (194, 102, 36)), ((242, 178, 118),))
rtex("rabbit_spotted", ((242, 242, 242), (230, 230, 232)), ((250, 250, 250),), (45, 42, 40))
rtex("rabbit_chinchilla", ((176, 178, 182), (154, 156, 160)), ((224, 226, 230),), (95, 97, 102))
rtex("rabbit_silver", ((198, 202, 208), (178, 182, 188)), ((234, 236, 240),))

rbones = list((
    {"name": "root", "pivot": list((0, 0, 0))},
    {"name": "body", "parent": "root", "pivot": list((0, 5, 0)), "cubes": list((cb((-3, 2, -5), (6, 5, 10), (0, 0)), cb((-1.5, 3, 5), (3, 3, 2), (24, 0))))},
    {"name": "head", "parent": "body", "pivot": list((0, 6, -5)), "cubes": list((cb((-2.5, 4, -9), (5, 4.5, 4.5), (0, 16)), cb((-1.2, 4.2, -9.6), (2.4, 1.5, 1), (20, 16))))},
    {"name": "ear_l", "parent": "head", "pivot": list((1.3, 8.5, -6.5)), "cubes": list((cb((0.5, 8.5, -7.2), (1.6, 5.5, 1), (0, 26)),))},
    {"name": "ear_r", "parent": "head", "pivot": list((-1.3, 8.5, -6.5)), "cubes": list((cb((-2.1, 8.5, -7.2), (1.6, 5.5, 1), (6, 26)),))},
    {"name": "leg_fl", "parent": "root", "pivot": list((2, 3, -3.5)), "cubes": list((cb((1.2, 0, -4.5), (1.6, 3, 1.8), (16, 26)),))},
    {"name": "leg_fr", "parent": "root", "pivot": list((-2, 3, -3.5)), "cubes": list((cb((-2.8, 0, -4.5), (1.6, 3, 1.8), (24, 26)),))},
    {"name": "leg_bl", "parent": "root", "pivot": list((2.2, 3.5, 3)), "cubes": list((cb((1.3, 0, 1.5), (1.8, 3.5, 3.5), (0, 34)),))},
    {"name": "leg_br", "parent": "root", "pivot": list((-2.2, 3.5, 3)), "cubes": list((cb((-3.1, 0, 1.5), (1.8, 3.5, 3.5), (12, 34)),))}
))
wj(f"{BASE}/geo/better_rabbit.geo.json", {"format_version": "1.12.0", "minecraft:geometry": list(({"description": {"identifier": "geometry.better_rabbit", "texture_width": 64, "texture_height": 64, "visible_bounds_width": 2, "visible_bounds_height": 1.5, "visible_bounds_offset": list((0, 0.5, 0))}, "bones": rbones},))})

wj(f"{BASE}/animations/better_rabbit.animation.json", {"format_version": "1.8.0", "animations": {
    "animation.better_rabbit.idle": {"loop": True, "animation_length": 2.0, "bones": {"ear_l": {"rotation": {"0.0": list((0, 0, 0)), "1.0": list((4, 0, 3)), "2.0": list((0, 0, 0))}}, "ear_r": {"rotation": {"0.0": list((0, 0, 0)), "1.0": list((4, 0, -3)), "2.0": list((0, 0, 0))}}}},
    "animation.better_rabbit.hop": {"loop": True, "animation_length": 0.5, "bones": {"body": {"position": {"0.0": list((0, 0, 0)), "0.25": list((0, 2.5, 0)), "0.5": list((0, 0, 0))}}, "leg_bl": {"rotation": {"0.0": list((0, 0, 0)), "0.25": list((-35, 0, 0)), "0.5": list((0, 0, 0))}}, "leg_br": {"rotation": {"0.0": list((0, 0, 0)), "0.25": list((-35, 0, 0)), "0.5": list((0, 0, 0))}}}},
    "animation.better_rabbit.eat": {"loop": True, "animation_length": 0.6, "bones": {"head": {"rotation": {"0.0": list((25, 0, 0)), "0.3": list((38, 0, 0)), "0.6": list((25, 0, 0))}}}},
    "animation.better_rabbit.sleep": {"loop": "hold_on_last_frame", "animation_length": 0.5, "bones": {"body": {"position": list((0, -1.5, 0))}, "ear_l": {"rotation": list((-55, 0, 12))}, "ear_r": {"rotation": list((-55, 0, -12))}}}
}})
# --- ГУСИ: ТЕКСТУРЫ ВСЕХ 5 СТАДИЙ И 2 ОКРАСОВ, 3D-МОДЕЛЬ И 10 АНИМАЦИЙ ---
def gtex(name, bcols, fcols, stripe, bill, foot, knob=None):
    rng = random.Random(hash(name) & 0xFFFFFFFF)
    g = [[(*rng.choice(bcols), 255) for _ in range(64)] for _ in range(64)]
    for y in range(24, 34):
        for x in range(40):
            g[y][x] = (*rng.choice(fcols), 255)
    g[2][4] = g[2][12] = (20, 20, 20, 255)
    g[2][5] = g[2][13] = (235, 235, 235, 255)
    for y in range(8):
        for x in range(18, 32):
            g[y][x] = (*bill, 255)
    if stripe:
        for x in range(30, 52):
            g[24][x] = g[30][x] = (245, 245, 245, 255)
    for y in range(48, 60):
        for x in range(4, 26):
            g[y][x] = (*foot, 255)
    if knob:
        for y in range(14):
            for x in range(48, 62):
                g[y][x] = (*knob, 255)
    spng(f"{BASE}/textures/entity/{name}.png", 64, 64, g)

gtex("goose_newborn", ((158, 154, 70), (140, 136, 58)), ((196, 190, 98),), False, (74, 70, 48), (74, 70, 48))
gtex("goose_gosling_white", ((238, 228, 176), (224, 212, 156)), ((248, 242, 204),), False, (226, 136, 78), (226, 136, 78))
gtex("goose_gosling_gray", ((118, 98, 72), (98, 80, 56)), ((182, 168, 142),), True, (68, 64, 60), (68, 64, 60))
gtex("goose_juvenile_white", ((234, 232, 224), (220, 218, 208)), ((246, 244, 238),), False, (228, 118, 42), (228, 118, 42))
gtex("goose_juvenile_gray", ((146, 140, 130), (126, 120, 110)), ((198, 192, 182),), True, (224, 112, 38), (224, 112, 38))
gtex("goose_adult_gray", ((128, 120, 108), (104, 96, 84)), ((206, 200, 190),), True, (232, 112, 28), (232, 112, 28))
gtex("goose_adult_white", ((244, 244, 244), (230, 230, 232)), ((252, 252, 252),), False, (236, 116, 28), (236, 116, 28))
gtex("goose_elder_gray", ((118, 110, 98), (94, 86, 74)), ((194, 188, 178),), True, (222, 102, 24), (222, 102, 24), (58, 46, 38))
gtex("goose_elder_white", ((238, 236, 232), (222, 220, 216)), ((248, 248, 246),), False, (226, 106, 24), (226, 106, 24), (218, 112, 46))

gbones = list((
    {"name": "root", "pivot": list((0, 0, 0))},
    {"name": "body", "parent": "root", "pivot": list((0, 8, 0)), "cubes": list((cb((-4, 5, -6), (8, 7, 12), (0, 14)), cb((-2.5, 8, 6), (5, 3, 4), (28, 14))))},
    {"name": "neck", "parent": "body", "pivot": list((0, 10, -5)), "cubes": list((cb((-1.6, 10, -7), (3.2, 11, 3.2), (0, 34)),))},
    {"name": "head", "parent": "neck", "pivot": list((0, 20, -5.5)), "cubes": list((cb((-2, 20, -8), (4, 4, 4.5), (0, 0)), cb((-1.5, 20, -11.5), (3, 2, 3.5), (18, 0))))},
    {"name": "elder_parts", "parent": "head", "pivot": list((0, 20, -8)), "cubes": list((cb((-1.4, 22.2, -9.2), (2.8, 2.5, 2.6), (50, 2)), cb((-1.2, 17.4, -7.8), (2.4, 2.8, 3.6), (50, 5))))},
    {"name": "wing_l", "parent": "body", "pivot": list((4.2, 11, -2)), "cubes": list((cb((4, 5.5, -4), (1.5, 6, 10), (28, 20)),))},
    {"name": "wing_r", "parent": "body", "pivot": list((-4.2, 11, -2)), "cubes": list((cb((-5.5, 5.5, -4), (1.5, 6, 10), (28, 20)),))},
    {"name": "leg_l", "parent": "root", "pivot": list((2.2, 5, 0)), "cubes": list((cb((1.5, 0, -0.5), (1.4, 5, 1.4), (4, 48)), cb((1.0, 0, -2.5), (2.4, 0.6, 3.2), (10, 48))))},
    {"name": "leg_r", "parent": "root", "pivot": list((-2.2, 5, 0)), "cubes": list((cb((-2.9, 0, -0.5), (1.4, 5, 1.4), (4, 48)), cb((-3.4, 0, -2.5), (2.4, 0.6, 3.2), (10, 48))))}
))
wj(f"{BASE}/geo/farm_goose.geo.json", {"format_version": "1.12.0", "minecraft:geometry": list(({"description": {"identifier": "geometry.farm_goose", "texture_width": 64, "texture_height": 64, "visible_bounds_width": 2, "visible_bounds_height": 2, "visible_bounds_offset": list((0, 0.8, 0))}, "bones": gbones},))})

wj(f"{BASE}/animations/farm_goose.animation.json", {"format_version": "1.8.0", "animations": {
    "animation.farm_goose.idle": {"loop": True, "animation_length": 2.0, "bones": {"neck": {"rotation": {"0.0": list((0, 0, 0)), "1.0": list((4, 0, 0)), "2.0": list((0, 0, 0))}}}},
    "animation.farm_goose.walk": {"loop": True, "animation_length": 0.7, "bones": {"leg_l": {"rotation": {"0.0": list((-28, 0, 0)), "0.35": list((28, 0, 0)), "0.7": list((-28, 0, 0))}}, "leg_r": {"rotation": {"0.0": list((28, 0, 0)), "0.35": list((-28, 0, 0)), "0.7": list((28, 0, 0))}}, "body": {"rotation": {"0.0": list((0, 0, -4)), "0.35": list((0, 0, 4)), "0.7": list((0, 0, -4))}}}},
    "animation.farm_goose.stretch_wings": {"animation_length": 2.2, "bones": {"body": {"rotation": {"0.0": list((0, 0, 0)), "0.5": list((-48, 0, 0)), "1.7": list((-48, 0, 0)), "2.2": list((0, 0, 0))}}, "wing_l": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((0, 0, -75)), "2.2": list((0, 0, 0))}}, "wing_r": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((0, 0, 75)), "2.2": list((0, 0, 0))}}}},
    "animation.farm_goose.attack_hiss": {"loop": True, "animation_length": 0.5, "bones": {"neck": {"rotation": list((68, 0, 0))}, "head": {"rotation": list((-55, 0, 0))}}},
    "animation.farm_goose.victory_call": {"animation_length": 1.6, "bones": {"neck": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((-25, 0, 0)), "1.6": list((0, 0, 0))}}}},
    "animation.farm_goose.dive_fish": {"animation_length": 1.6, "bones": {"body": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((85, 0, 0)), "1.6": list((0, 0, 0))}}}},
    "animation.farm_goose.preen": {"animation_length": 2.0, "bones": {"neck": {"rotation": {"0.0": list((0, 0, 0)), "0.5": list((35, 55, 0)), "2.0": list((0, 0, 0))}}}},
    "animation.farm_goose.sleep_one_leg": {"loop": "hold_on_last_frame", "animation_length": 0.8, "bones": {"leg_r": {"position": list((0, 2.5, 0)), "rotation": list((35, 0, 0))}, "neck": {"rotation": list((25, 65, 0))}}},
    "animation.farm_goose.sit_nest": {"loop": "hold_on_last_frame", "animation_length": 0.6, "bones": {"body": {"position": list((0, -3.5, 0))}, "leg_l": {"position": list((0, 3.5, 0))}, "leg_r": {"position": list((0, 3.5, 0))}}},
    "animation.farm_goose.eat_drink": {"loop": True, "animation_length": 0.6, "bones": {"neck": {"rotation": {"0.0": list((55, 0, 0)), "0.3": list((72, 0, 0)), "0.6": list((55, 0, 0))}}}}
}})

# --- ПРЕДМЕТЫ И ПИКСЕЛЬ-АРТ ИКОНКИ ---
itex("magnifying_glass", ["................","....GGGG........","...GLLLLG.......","..GLLLLLLG......","..GLLLLLLG......","...GLLLLG.......","....GGGGSS......",".........SS.....","..........SS....","...........SS...","............SS..","................","................","................","................","................"], {"G": (185, 195, 205), "L": (185, 235, 255), "S": (125, 82, 42)})
itex("outdoor_thermometer", ["................",".......GG.......","......GWWG......","......GWRG......","......GWRG......","......GWRG......","......GWRG......","......GWRG......","......GWRG......",".....GWRRWG.....",".....GRRRRG.....","......GGGG......","................","................","................","................"], {"G": (210, 225, 235), "W": (245, 245, 245), "R": (225, 42, 42)})
itex("wall_calendar", ["................","..RRRRRRRRRRRR..","..RRRRRRRRRRRR..","..WWWWWWWWWWWW..","..WBBWBBWBBWBW..","..WWWWWWWWWWWW..","..WBBWBBWBBWBW..","..WWWWWWWWWWWW..","..WBBWBBWRRWBW..","..WWWWWWWWWWWW..","..WBBWBBWBBWBW..","..WWWWWWWWWWWW..","................","................","................","................"], {"R": (205, 48, 48), "W": (245, 242, 235), "B": (75, 80, 90)})

itex("corn_cob", ["................",".......YY.......","......YOOY......",".....YOOOOY.....",".....YOYYOY.....","....YOOYYOOY....","....YOYYYYOY....","...GYOOYYOOYG...","...GGOYYYYOGG...","..GGGOOOOOOGGG..","..GGG.GGGG.GGG..","...GG..GG..GG...",".......GG.......","......GG........","................","................"], {"Y": (250, 218, 55), "O": (218, 168, 26), "G": (76, 158, 42)})
itex("corn_kernels", ["................","................","................",".....YY..YY.....","....YOOYYOOY....","....YOO..OOY....","...YY..YY..YY...", "..YOOYYOOYYOOY..","..YOO.YOOY.OOY..","...YY.YOOY.YY...","....YY.YY.YY....","....YOO..OOY....",".....YY..YY.....","................","................","................"], {"Y": (252, 222, 68), "O": (212, 158, 22)})
itex("heart_grain", ["................",".......YY.......","......YOOY......",".....YY..YY.....","....YOO..OOY....","....YYRRRRYY....","...YOORRRRROOY..","...YYRRRRRRRYY..","....YYRRRRRYY...",".....YYRRRYY....","......YYRYY.....",".......YYY......","......SS.SS.....",".....SS...SS....","................","................"], {"Y": (246, 206, 62), "O": (198, 152, 28), "R": (232, 36, 66), "S": (176, 134, 24)})
itex("goose_egg", ["................",".......WW.......","......WWWW......",".....WWWWWW.....","....WWWWWWWW....","....WWWWWWCC....","...WWWWWWWWCC...","...WWWWWWWWCC...","...WWWWWWWCCC...","...WWWWWWCCCC...","....WWWWCCCC....","....CCCCCCCC....",".....CCCCCC.....","......CCCC......","................","................"], {"W": (248, 245, 236), "C": (222, 214, 198)})
itex("goose_down", ["................",".......WW.......",".....WWWWWW.....","....WWWWWWWW....","...WWWWWWWWWW...","..WWWWWWWWWWWW..","..WWWWWWWWWWGG..","...WWWWWWWWGG...","...WWWWWWWGG....","....WWWWWGG.....",".....WW.WW......","........W.......",".......W........","................","................","................"], {"W": (252, 252, 254), "G": (218, 222, 232)})
itex("raw_goose", ["................","...........BB...","..........BBBB..","........MM.BB...","......MMMMMM....",".....MMMMMMMM...","....MMMMMMMMMM..","...MMMMMPPMMMMM.","...MMMMMPPMMMMM.","....MMMMMMMMMM..",".....MMMMMMMM...","......MMMMMM....","................","................","................","................"], {"M": (212, 108, 102), "P": (244, 212, 204), "B": (242, 238, 226)})
itex("cooked_goose", ["................","...........BB...","..........BBBB..","........CC.BB...","......CCCCCC....",".....CCCCCCCC...","....CCCCCCCCCC..","...CCCCCDDCCCCC.","...CCCCCDDCCCCC.","....CCCCCCCCCC..",".....CCCCCCCC...","......CCCCCC....","................","................","................","................"], {"C": (168, 92, 38), "D": (122, 62, 22), "B": (242, 238, 226)})

for egg in (
    "rabbit_spawn_egg_newborn", "rabbit_spawn_egg_kit", "rabbit_spawn_egg_juvenile", "rabbit_spawn_egg_adult", "rabbit_spawn_egg_elder",
    "goose_spawn_egg_newborn", "goose_spawn_egg_gosling", "goose_spawn_egg_juvenile", "goose_spawn_egg_adult", "goose_spawn_egg_elder"
):
    wj(f"{BASE}/models/item/{egg}.json", {"parent": "minecraft:item/template_spawn_egg"})

# --- БЛОКИ, ПОСТРОЙКИ И ЯЗЫКОВЫЕ ФАЙЛЫ ---
btex("wood_light", ((182, 146, 98), (168, 134, 88), (196, 158, 108)), 10)
btex("wood_dark", ((104, 72, 42), (88, 60, 34), (118, 84, 50)), 20)
btex("hay_0", ((214, 186, 74), (194, 166, 58), (228, 202, 88)), 30)
btex("feed_fill", ((196, 162, 64), (178, 144, 50), (212, 178, 78)), 40)
btex("water_fill", ((56, 132, 224), (44, 116, 208), (72, 148, 238)), 50)
btex("metal_gray", ((158, 166, 176), (140, 148, 158), (176, 184, 194)), 60)
btex("barrel_hoop", ((58, 62, 68), (46, 50, 56), (72, 76, 84)), 70)
btex("cal_board", ((238, 234, 224), (224, 220, 210), (248, 244, 236)), 80)
btex("down_bed", ((248, 246, 242), (235, 232, 226), (255, 255, 255)), 90)

# Кормушка, поилка, сенник и гнездо кроликов
fv, wv = {}, {}
for lvl in range(9):
    fe = list((bx(1,0,1,15,2,15,"#dark"), bx(1,2,1,15,6,2.5,"#wood"), bx(1,2,13.5,15,6,15,"#wood"), bx(1,2,2.5,2.5,6,13.5,"#wood"), bx(13.5,2,2.5,15,6,13.5,"#wood")))
    we = list((bx(2,0,2,14,2,14,"#metal"), bx(2,2,2,14,5,3.5,"#metal"), bx(2,2,12.5,14,5,14,"#metal"), bx(2,2,3.5,3.5,5,12.5,"#metal"), bx(12.5,2,3.5,14,5,12.5,"#metal")))
    if lvl > 0:
        fe.append(bx(2.5, 2, 2.5, 13.5, 2 + (lvl / 8.0) * 3.5, 13.5, "#feed"))
        we.append(bx(3.5, 2, 3.5, 12.5, 2 + (lvl / 8.0) * 2.6, 12.5, "#water"))
    wj(f"{BASE}/models/block/rabbit_feeder_{lvl}.json", {"textures": {"wood": "betteranimal:block/wood_light", "dark": "betteranimal:block/wood_dark", "feed": "betteranimal:block/feed_fill", "particle": "betteranimal:block/wood_light"}, "elements": fe})
    wj(f"{BASE}/models/block/rabbit_waterer_{lvl}.json", {"textures": {"metal": "betteranimal:block/metal_gray", "water": "betteranimal:block/water_fill", "particle": "betteranimal:block/metal_gray"}, "elements": we})
    fv[f"level={lvl}"] = {"model": f"betteranimal:block/rabbit_feeder_{lvl}"}
    wv[f"level={lvl}"] = {"model": f"betteranimal:block/rabbit_waterer_{lvl}"}
wj(f"{BASE}/blockstates/rabbit_feeder.json", {"variants": fv})
wj(f"{BASE}/blockstates/rabbit_waterer.json", {"variants": wv})
wj(f"{BASE}/models/item/rabbit_feeder.json", {"parent": "betteranimal:block/rabbit_feeder_4"})
wj(f"{BASE}/models/item/rabbit_waterer.json", {"parent": "betteranimal:block/rabbit_waterer_4"})

hv = {}
for lvl in range(9):
    he = list((bx(1,0,1,15,1.5,15,"#dark"), bx(1,1.5,1,2.5,14,2.5,"#dark"), bx(13.5,1.5,1,15,14,2.5,"#dark"), bx(1,1.5,13.5,2.5,14,15,"#dark"), bx(13.5,1.5,13.5,15,14,15,"#dark")))
    if lvl > 0:
        he.append(bx(2.5, 1.5, 2.5, 13.5, 1.5 + (lvl / 8.0) * 11.5, 13.5, "#hay"))
    wj(f"{BASE}/models/block/hay_rack_{lvl}.json", {"textures": {"dark": "betteranimal:block/wood_dark", "hay": "betteranimal:block/hay_0", "particle": "betteranimal:block/wood_dark"}, "elements": he})
    hv[f"level={lvl}"] = {"model": f"betteranimal:block/hay_rack_{lvl}"}
wj(f"{BASE}/blockstates/hay_rack.json", {"variants": hv})
wj(f"{BASE}/models/item/hay_rack.json", {"parent": "betteranimal:block/hay_rack_6"})

wj(f"{BASE}/models/block/rabbit_nest.json", {"textures": {"hay": "betteranimal:block/hay_0", "particle": "betteranimal:block/hay_0"}, "elements": list((bx(1,0,1,15,2,15,"#hay"), bx(1,2,1,15,5,3,"#hay"), bx(1,2,13,15,5,15,"#hay"), bx(1,2,3,3,5,13,"#hay"), bx(13,2,3,15,5,13,"#hay")))})
wj(f"{BASE}/blockstates/rabbit_nest.json", {"variants": {"": {"model": "betteranimal:block/rabbit_nest"}}})
wj(f"{BASE}/models/item/rabbit_nest.json", {"parent": "betteranimal:block/rabbit_nest"})

# Настенный календарь и уличный термометр
rot_map = {"north": 0, "east": 90, "south": 180, "west": 270}
wj(f"{BASE}/models/block/wall_calendar.json", {"textures": {"board": "betteranimal:block/cal_board", "frame": "betteranimal:block/wood_dark", "particle": "betteranimal:block/cal_board"}, "elements": list((bx(1,1,14.5,15,15,16,"#frame"), bx(2,2,14,14,14,15,"#board")))})
wj(f"{BASE}/blockstates/wall_calendar.json", {"variants": {f"facing={f}": {"model": "betteranimal:block/wall_calendar", **({"y": y} if y else {})} for f, y in rot_map.items()}})

wj(f"{BASE}/models/block/outdoor_thermometer.json", {"textures": {"board": "betteranimal:block/wood_light", "glass": "betteranimal:block/cal_board", "particle": "betteranimal:block/wood_light"}, "elements": list((bx(5,1,14.5,11,15,16,"#board"), bx(7,2.5,14,9,13.5,15,"#glass")))})
wj(f"{BASE}/blockstates/outdoor_thermometer.json", {"variants": {f"facing={f}": {"model": "betteranimal:block/outdoor_thermometer", **({"y": y} if y else {})} for f, y in rot_map.items()}})

# Кукуруза (8 стадий)
for st in range(8):
    cn = f"corn_crop_stage{st}"
       spng(f"{BASE}/textures/block/{cn}.png", 16, 16, [[((242, 204, 48, 255) if (st >= 6 and 6 <= x <= 9 and 4 <= y <= 10) else (76, 158, 42, 255)) for x in range(16)] for y in range(16)])
    wj(f"{BASE}/models/block/{cn}.json", {"parent": "minecraft:block/crop", "textures": {"crop": f"betteranimal:block/{cn}"}})
wj(f"{BASE}/blockstates/corn_crop.json", {"variants": {f"age={s}": {"model": f"betteranimal:block/corn_crop_stage{s}"} for s in range(8)}})

# Бочка вожака гусей с входом по центру спереди и железными обручами
wj(f"{BASE}/models/block/leader_barrel.json", {"textures": {"wood": "betteranimal:block/wood_dark", "hoop": "betteranimal:block/barrel_hoop", "hay": "betteranimal:block/hay_0", "particle": "betteranimal:block/wood_dark"}, "elements": list((bx(1,0,0,15,2,16,"#wood"), bx(1,14,0,15,16,16,"#wood"), bx(0,2,0,2,14,16,"#wood"), bx(14,2,0,16,14,16,"#wood"), bx(2,2,14,14,14,16,"#wood"), bx(2,2,0,14,3.5,1.5,"#wood"), bx(2,11.5,0,14,14,1.5,"#wood"), bx(2,3.5,0,4.5,11.5,1.5,"#wood"), bx(11.5,3.5,0,14,11.5,1.5,"#wood"), bx(0.5,0.5,2.5,15.5,15.5,4.0,"#hoop"), bx(0.5,0.5,11.5,15.5,15.5,13.0,"#hoop"), bx(2,2,1.5,14,4.2,14,"#hay")))})
wj(f"{BASE}/blockstates/leader_barrel.json", {"variants": {f"facing={f}": {"model": "betteranimal:block/leader_barrel", **({"y": y} if y else {})} for f, y in rot_map.items()}})
wj(f"{BASE}/models/item/leader_barrel.json", {"parent": "betteranimal:block/leader_barrel"})

# Гусиное гнездо (0..4 яиц), корыто и пуховая подстилка
ep = ((5,2,5,7,4.5,7), (9,2,5,11,4.5,7), (5,2,9,7,4.5,11), (9,2,9,11,4.5,11))
for ec in range(5):
    el = list((bx(0,0,0,16,2,16,"#hay"), bx(0,2,0,16,5,2,"#hay"), bx(0,2,14,16,5,16,"#hay"), bx(0,2,2,2,5,14,"#hay"), bx(14,2,2,16,5,14,"#hay")))
    for i in range(ec):
        el.append(bx(*ep[i], "#egg"))
    wj(f"{BASE}/models/block/goose_nest_{ec}.json", {"textures": {"hay": "betteranimal:block/hay_0", "egg": "betteranimal:block/cal_board", "particle": "betteranimal:block/hay_0"}, "elements": el})
wj(f"{BASE}/blockstates/goose_nest.json", {"variants": {f"eggs={ec}": {"model": f"betteranimal:block/goose_nest_{ec}"} for ec in range(5)}})
wj(f"{BASE}/models/item/goose_nest.json", {"parent": "betteranimal:block/goose_nest_2"})

tv = {}
for c in range(3):
    for l in range(9):
        mn = f"wooden_trough_{c}_{l}"
        el = list((bx(1,0,3,3,1.5,13,"#dark"), bx(13,0,3,15,1.5,13,"#dark"), bx(0,1.5,2,16,2.8,14,"#wood"), bx(0,2.8,2,16,7,3.5,"#wood"), bx(0,2.8,12.5,16,7,14,"#wood"), bx(0,2.8,3.5,1.5,7,12.5,"#wood"), bx(14.5,2.8,3.5,16,7,12.5,"#wood")))
        if c > 0 and l > 0:
            el.append(bx(1.5, 2.8, 3.5, 14.5, 2.8 + (l / 8.0) * 3.6, 12.5, "#feed" if c == 1 else "#water"))
        wj(f"{BASE}/models/block/{mn}.json", {"textures": {"wood": "betteranimal:block/wood_light", "dark": "betteranimal:block/wood_dark", "feed": "betteranimal:block/feed_fill", "water": "betteranimal:block/water_fill", "particle": "betteranimal:block/wood_light"}, "elements": el})
        for fn, yr in rot_map.items():
            tv[f"content={c},facing={fn},level={l}"] = {"model": f"betteranimal:block/{mn}", **({"y": yr} if yr else {})}
wj(f"{BASE}/blockstates/wooden_trough.json", {"variants": tv})
wj(f"{BASE}/models/item/wooden_trough.json", {"parent": "betteranimal:block/wooden_trough_1_4"})

wj(f"{BASE}/models/block/down_bedding.json", {"textures": {"all": "betteranimal:block/down_bed", "particle": "betteranimal:block/down_bed"}, "elements": list((bx(0,0,0,16,2.5,16,"#all"),))})
wj(f"{BASE}/blockstates/down_bedding.json", {"variants": {"": {"model": "betteranimal:block/down_bedding"}}})
wj(f"{BASE}/models/item/down_bedding.json", {"parent": "betteranimal:block/down_bedding"})

# Локализация (RU / UK / EN)
lang_ru = {
    "entity.betteranimal.better_rabbit": "Кролик",
    "entity.betteranimal.farm_goose": "Сельскохозяйственный гусь",
    "item.betteranimal.magnifying_glass": "Лупа заводчика",
    "item.betteranimal.outdoor_thermometer": "Уличный термометр",
    "item.betteranimal.wall_calendar": "Настенный календарь",
    "item.betteranimal.corn_cob": "Початок кукурузы",
    "item.betteranimal.corn_kernels": "Зерно кукурузы",
    "item.betteranimal.heart_grain": "Любовное зерно",
    "item.betteranimal.goose_egg": "Гусиное яйцо",
    "item.betteranimal.goose_down": "Гусиный пух",
    "item.betteranimal.raw_goose": "Сырая гусятина",
    "item.betteranimal.cooked_goose": "Жареная гусятина",
    "item.betteranimal.rabbit_spawn_egg_newborn": "Яйцо призыва: Крольчонок (0-7 дн.)",
    "item.betteranimal.rabbit_spawn_egg_kit": "Яйцо призыва: Крольчонок-подросток (7-30 дн.)",
    "item.betteranimal.rabbit_spawn_egg_juvenile": "Яйцо призыва: Молодой кролик (30-100 дн.)",
    "item.betteranimal.rabbit_spawn_egg_adult": "Яйцо призыва: Взрослый кролик (100-730 дн.)",
    "item.betteranimal.rabbit_spawn_egg_elder": "Яйцо призыва: Старый кролик (730+ дн.)",
    "item.betteranimal.goose_spawn_egg_newborn": "Яйцо призыва: Гусёнок (0-10 дн.)",
    "item.betteranimal.goose_spawn_egg_gosling": "Яйцо призыва: Гусёнок-подросток (10-30 дн.)",
    "item.betteranimal.goose_spawn_egg_juvenile": "Яйцо призыва: Молодой гусь (30-75 дн.)",
    "item.betteranimal.goose_spawn_egg_adult": "Яйцо призыва: Взрослый гусь (75-550 дн.)",
    "item.betteranimal.goose_spawn_egg_elder": "Яйцо призыва: Старый гусь (550+ дн.)",
    "block.betteranimal.rabbit_feeder": "Кормушка для кроликов",
"block.betteranimal.rabbit_waterer": "Поилка для кроликов",
"block.betteranimal.hay_rack": "Сенник",
"block.betteranimal.rabbit_nest": "Кроличье гнездо",
"block.betteranimal.wall_calendar": "Настенный календарь",
"block.betteranimal.outdoor_thermometer": "Уличный термометр",
"block.betteranimal.corn_crop": "Кукуруза",
"block.betteranimal.leader_barrel": "Гнездо вожака стаи",
"block.betteranimal.goose_nest": "Гусиное гнездо",
"block.betteranimal.wooden_trough": "Продолговатое корыто",
"block.betteranimal.down_bedding": "Тёплая пуховая подстилка"
}
lang_en = {
"entity.betteranimal.better_rabbit": "Rabbit",
"entity.betteranimal.farm_goose": "Farm Goose",
"item.betteranimal.magnifying_glass": "Breeder's Magnifying Glass",
"item.betteranimal.outdoor_thermometer": "Outdoor Thermometer",
"item.betteranimal.wall_calendar": "Wall Calendar",
"item.betteranimal.corn_cob": "Corn Cob",
"item.betteranimal.corn_kernels": "Corn Kernels",
"item.betteranimal.heart_grain": "Heart Grain",
"item.betteranimal.goose_egg": "Goose Egg",
"item.betteranimal.goose_down": "Goose Down",
"item.betteranimal.raw_goose": "Raw Goose",
"item.betteranimal.cooked_goose": "Cooked Goose",
"item.betteranimal.rabbit_spawn_egg_newborn": "Spawn Rabbit (Newborn 0-7d)",
"item.betteranimal.rabbit_spawn_egg_kit": "Spawn Rabbit (Kit 7-30d)",
"item.betteranimal.rabbit_spawn_egg_juvenile": "Spawn Rabbit (Juvenile 30-100d)",
"item.betteranimal.rabbit_spawn_egg_adult": "Spawn Rabbit (Adult 100-730d)",
"item.betteranimal.rabbit_spawn_egg_elder": "Spawn Rabbit (Elder 730+d)",
"item.betteranimal.goose_spawn_egg_newborn": "Spawn Goose (Newborn 0-10d)",
"item.betteranimal.goose_spawn_egg_gosling": "Spawn Goose (Gosling 10-30d)",
"item.betteranimal.goose_spawn_egg_juvenile": "Spawn Goose (Juvenile 30-75d)",
"item.betteranimal.goose_spawn_egg_adult": "Spawn Goose (Adult 75-550d)",
"item.betteranimal.goose_spawn_egg_elder": "Spawn Goose (Elder 550+d)",
"block.betteranimal.rabbit_feeder": "Rabbit Feeder",
"block.betteranimal.rabbit_waterer": "Rabbit Waterer",
"block.betteranimal.hay_rack": "Hay Rack",
"block.betteranimal.rabbit_nest": "Rabbit Nest",
"block.betteranimal.wall_calendar": "Wall Calendar",
"block.betteranimal.outdoor_thermometer": "Outdoor Thermometer",
"block.betteranimal.corn_crop": "Corn Crop",
"block.betteranimal.leader_barrel": "Flock Leader Barrel",
"block.betteranimal.goose_nest": "Goose Nest",
"block.betteranimal.wooden_trough": "Wooden Trough",
"block.betteranimal.down_bedding": "Warm Down Bedding"
}
wj(f"{BASE}/lang/ru_ru.json", lang_ru)
wj(f"{BASE}/lang/uk_ua.json", lang_ru)
wj(f"{BASE}/lang/en_us.json", lang_en)
print("All BetterAnimal assets generated successfully!")
