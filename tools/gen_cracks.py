"""Generates the crack overlay textures (64x32, vanilla humanoid armor UV layout).
Stage N textures are supersets of stage N-1 (cracks only grow, never move)."""
import random
from PIL import Image

# (x, y, w, h) of every face on the vanilla 64x32 armor texture
FACES = []
def box(u, v, w, h, d):
    FACES.extend([
        (u + d, v, w, d), (u + d + w, v, w, d),            # top, bottom
        (u, v + d, d, h), (u + d, v + d, w, h),            # right, front
        (u + d + w, v + d, d, h), (u + 2 * d + w, v + d, w, h),  # left, back
    ])
box(0, 0, 8, 8, 8)      # head
box(16, 16, 8, 12, 4)   # body
box(40, 16, 4, 12, 4)   # arms
box(0, 16, 4, 12, 4)    # legs / feet

DIRS = [(1,0),(-1,0),(0,1),(0,-1),(1,1),(-1,1),(1,-1),(-1,-1)]
STAGES = {1: (1, 6), 2: (3, 10), 3: (5, 16)}   # (crack count, length)
MAXLEN = 16
COLORS = [(26, 22, 22, 255), (40, 34, 34, 255)]

def paths_for(face_idx, seed):
    x0, y0, w, h = FACES[face_idx]
    rng = random.Random(seed * 1000 + face_idx)
    out = []
    for _ in range(5):
        x, y = rng.randrange(w), rng.randrange(h)
        d = rng.choice(DIRS)
        pts = [(x, y)]
        for _ in range(MAXLEN):
            if rng.random() < 0.35:
                d = rng.choice(DIRS)
            x, y = x + d[0], y + d[1]
            if not (0 <= x < w and 0 <= y < h):
                break
            pts.append((x, y))
        out.append(pts)
    return out

def make(seed, stage):
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    n, length = STAGES[stage]
    for fi, (x0, y0, w, h) in enumerate(FACES):
        for pi, pts in enumerate(paths_for(fi, seed)[:n]):
            for (x, y) in pts[:length]:
                img.putpixel((x0 + x, y0 + y), COLORS[(x + y + pi) % 2])
    return img

for stage in (1, 2, 3):
    make(7, stage).save(f"src/main/resources/assets/crackedarmor/textures/armor/humanoid_stage{stage}.png")
    make(19, stage).save(f"src/main/resources/assets/crackedarmor/textures/armor/humanoid_leggings_stage{stage}.png")
print("ok")
