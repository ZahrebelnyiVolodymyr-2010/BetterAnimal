import os, json, math, wave, struct, random, subprocess

SOUNDS_DIR = "src/main/resources/assets/betteranimal/sounds"
os.makedirs(SOUNDS_DIR, exist_ok=True)

def save_ogg(name, samples, sr=22050):
    wav_path = f"/tmp/{name}.wav"
    ogg_path = f"{SOUNDS_DIR}/{name}.ogg"
    with wave.open(wav_path, "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sr)
        data = bytearray()
        for s in samples:
            val = max(-32767, min(32767, int(s * 32767)))
            data.extend(struct.pack("<h", val))
        wf.writeframes(bytes(data))
    subprocess.run(["ffmpeg", "-y", "-i", wav_path, "-c:a", "libvorbis", "-q:a", "4", ogg_path], check=True)

sr = 22050

# 1. Настоящий гусиный гогот "ГА-ГА!" (2 слога с носовыми формантами 540 Гц и 1420 Гц)
honk = []
for syllable in range(2):
    dur = 0.22 if syllable == 0 else 0.28
    n = int(sr * dur)
    for i in range(n):
        t = i / sr
        env = math.sin(math.pi * (i / n)) ** 0.6
        f0 = 185.0 + 35.0 * math.sin(math.pi * (i / n)) - (25.0 * (i / n))
        # Пилообразная гортанная волна + носовой резонанс гуся
        saw = 2.0 * ((t * f0) % 1.0) - 1.0
        formant1 = math.sin(2 * math.pi * 540.0 * t) * 0.65
        formant2 = math.sin(2 * math.pi * 1420.0 * t) * 0.45
        nasal = math.tanh((saw * 0.8 + formant1 + formant2) * 1.8)
        honk.append(nasal * env * 0.85)
    if syllable == 0:
        honk.extend([0.0] * int(sr * 0.08))
save_ogg("goose_honk", honk, sr)

# 2. Злобное шипение гуся "Ш-Ш-Ш!" при атаке
rng = random.Random(42)
hiss = []
n_hiss = int(sr * 0.65)
prev = 0.0
for i in range(n_hiss):
    env = math.sin(math.pi * (i / n_hiss)) ** 0.5
    white = rng.uniform(-1.0, 1.0)
    # Высокочастотный свист воздуха через клюв
    hp = white - prev * 0.75
    prev = white
    hiss.append(hp * env * 0.7)
save_ogg("goose_hiss", hiss, sr)

# 3. Писк гусёнка "Пи-пи!"
peep = []
for syllable in range(2):
    n = int(sr * 0.13)
    for i in range(n):
        t = i / sr
        env = math.sin(math.pi * (i / n))
        freq = 1650.0 + 350.0 * math.sin(math.pi * (i / n))
        s = math.sin(2 * math.pi * freq * t) + 0.3 * math.sin(4 * math.pi * freq * t)
        peep.append(s * env * 0.6)
    if syllable == 0:
        peep.extend([0.0] * int(sr * 0.06))
save_ogg("goose_gosling", peep, sr)

with open("src/main/resources/assets/betteranimal/sounds.json", "w", encoding="utf-8") as f:
    json.dump({
        "goose_honk": {"subtitle": "Гусь гогочет", "sounds": ["betteranimal:goose_honk"]},
        "goose_hiss": {"subtitle": "Гусь шипит", "sounds": ["betteranimal:goose_hiss"]},
        "goose_gosling": {"subtitle": "Гусёнок пищит", "sounds": ["betteranimal:goose_gosling"]}
    }, f, ensure_ascii=False, indent=2)

print("Goose OGG sounds generated!")
