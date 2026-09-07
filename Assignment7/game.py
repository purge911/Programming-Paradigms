# CSCE 31903 Programming Paradigms
# Fall 2025
# Assignment 7 - Link's Pygame
# Name: Ibrahim Khan 
# UA ID: 100457042
# Date: 12/02/2025

import pygame
import json
import math
from pygame.locals import *
from time import sleep

# ---------- CONSTANTS ----------
# window size for one room
VIEW_W = 1000
VIEW_H = 500
# total world made of rooms
WORLD_W = 2000
WORLD_H = 1000

# fixed sizes for objects
TREE_SIZE = 75
CHEST_SIZE = 60
LINK_SIZE = 50
BOOM_SIZE = 32
CUCCO_SIZE = 48

# edit box area at top left used to cycle items and show a preview
EDIT_BOX_RECT = pygame.Rect(10, 10, 120, 90)
EDIT_BG_COLOR = (146, 203, 146)   # light green
PLAY_BG_COLOR = (72, 152, 72)     # dark green
UI_TEXT_COLOR = (255, 255, 255)   # white text for rupee count

ASSET_DIR = "images"  # images folder alongside game.py


# ---------- IMAGE HELPERS ----------
# load image or raise if missing
def img(path):
    return pygame.image.load(path)

# this keeps the game running even if an asset is missing
def load_opt(name):
    try:
        return img(ASSET_DIR + "/" + name)
    except:
        return None


# ---------- AABB ----------
def aabb_intersect(a, b):
    # simple rectangle overlap test for collisions
    if a.x + a.w <= b.x: return False
    if a.x >= b.x + b.w: return False
    if a.y + a.h <= b.y: return False
    if a.y >= b.y + b.h: return False
    return True


# ---------- SPRITE BASE ----------
class Sprite(object):
    def __init__(self, x, y, w, h, surf):
        self.x = float(x)
        self.y = float(y)
        self.w = int(w)
        self.h = int(h)
        self.valid = True
        self.image = surf  # pygame.Surface or None

    # default update keeps the object
    def update(self, model):
        return self.valid

    def draw(self, screen, sx, sy):
        if self.image:
            screen.blit(pygame.transform.scale(self.image, (self.w, self.h)), (self.x - sx, self.y - sy))
        else:
            pygame.draw.rect(screen, (0,0,0), pygame.Rect(self.x - sx, self.y - sy, self.w, self.h), 2)

    # save x and y only since sizes and images are fixed in code
    def marshal(self):
        return {"x": int(self.x), "y": int(self.y)}

    def is_tree(self):   return False
    def is_chest(self):  return False
    def is_link(self):   return False
    def is_boom(self):   return False
    def is_cucco(self):  return False


# ---------- TREE ----------
class Tree(Sprite):
    def __init__(self, x, y):
        super(Tree, self).__init__(x, y, TREE_SIZE, TREE_SIZE, load_opt("tree.png"))
    def is_tree(self): return True


# ---------- TREASURE CHEST ----------
class TreasureChest(Sprite):
    # state 0 closed
    # state 1 rupee phase for a short time
    RUPEE_DELAY_FRAMES = 25
    RUPEE_LIFETIME = 120

    closed_img = load_opt("treasurechest.png")
    rupee_img  = load_opt("rupee.png")

    def __init__(self, x, y):
        super(TreasureChest, self).__init__(x, y, CHEST_SIZE, CHEST_SIZE, TreasureChest.closed_img)
        self.state = 0      # 0=closed, 1=rupee phase
        self.frames = 0
        self.collected = False

    def is_chest(self): return True
    def is_closed(self): return self.state == 0
    # rupee can be collected after a small delay
    def can_collect(self): return self.state == 1 and self.frames >= TreasureChest.RUPEE_DELAY_FRAMES
    def blocks_player(self): return self.state == 1 and not self.can_collect()

    # switch from closed to rupee
    def open(self):
        if self.state == 0:
            self.state = 1
            self.frames = 0
            self.collected = False

    def collect(self):
        if self.state == 1:
            self.collected = True

    def update(self, model):
        if self.state == 0:
            return True
        if self.collected:
            return False
        self.frames += 1
        if self.frames >= TreasureChest.RUPEE_LIFETIME:
            return False
        return True
    # draw closed or rupee image
    def draw(self, screen, sx, sy):
        if self.state == 0:
            screen.blit(pygame.transform.scale(TreasureChest.closed_img, (self.w, self.h)), (self.x - sx, self.y - sy))
        else:
            screen.blit(pygame.transform.scale(TreasureChest.rupee_img,  (self.w, self.h)), (self.x - sx, self.y - sy))


# ---------- LINK ----------
class Link(Sprite):
    def __init__(self, x, y):
        super(Link, self).__init__(x, y, LINK_SIZE, LINK_SIZE, None)
        # previous and current float positions help resolve collisions correctly
        self.fx = float(x); self.fy = float(y)
        self.px = float(x); self.py = float(y)
        self.speed = 6.0
        self.facing = "down"
        # frames
        self.imgDown  = load_opt("link1.png")
        self.imgLeft  = load_opt("link12.png")
        self.imgRight = load_opt("link23.png")
        self.imgUp    = load_opt("link34.png")
        self.imgDown2  = load_opt("link2.png")
        self.imgLeft2  = load_opt("link13.png")
        self.imgRight2 = load_opt("link24.png")
        self.imgUp2    = load_opt("link35.png")
        self.walk_tick = 0
        self.walk_idx = 0
        self.moving = False

    def is_link(self): return True

    def set_move(self, L, R, U, D):
        self.mvL = L; self.mvR = R; self.mvU = U; self.mvD = D
    # push Link out of a solid using his prior position to detect the side
    def resolve_against_box(self, L, T, R, B):
        if self.px + self.w <= L:
            self.x = L - self.w; self.fx = self.x; return
        if self.px >= R:
            self.x = R; self.fx = self.x; return
        if self.py + self.h <= T:
            self.y = T - self.h; self.fy = self.y; return
        if self.py >= B:
            self.y = B; self.fy = self.y; return
    # handle movement, animation, and clamp to world bounds
    def update(self, model):
        self.px = self.x; self.py = self.y
        dx = 0.0; dy = 0.0
        if hasattr(self, "mvL") and self.mvL: dx -= self.speed; self.facing = "left"
        if hasattr(self, "mvR") and self.mvR: dx += self.speed; self.facing = "right"
        if hasattr(self, "mvU") and self.mvU: dy -= self.speed; self.facing = "up"
        if hasattr(self, "mvD") and self.mvD: dy += self.speed; self.facing = "down"
        self.moving = (dx != 0.0 or dy != 0.0)

        self.fx += dx; self.fy += dy
        if self.fx < 0: self.fx = 0
        if self.fy < 0: self.fy = 0
        if self.fx > WORLD_W - self.w: self.fx = WORLD_W - self.w
        if self.fy > WORLD_H - self.h: self.fy = WORLD_H - self.h
        self.x = float(int(self.fx)); self.y = float(int(self.fy))

        if self.moving:
            self.walk_tick += 1
            if self.walk_tick >= 6:
                self.walk_tick = 0
                self.walk_idx = 1 - self.walk_idx
        else:
            self.walk_tick = 0
            self.walk_idx = 0
        return True
    # pick a frame based on facing and walking
    def draw(self, screen, sx, sy):
        base = self.imgDown; step = self.imgDown2
        if self.facing == "left": base = self.imgLeft; step = self.imgLeft2
        elif self.facing == "right": base = self.imgRight; step = self.imgRight2
        elif self.facing == "up": base = self.imgUp; step = self.imgUp2
        use_step = self.moving and self.walk_idx == 1 and (step is not None)
        pic = step if use_step else base
        if pic:
            screen.blit(pygame.transform.scale(pic, (self.w, self.h)), (self.x - sx, self.y - sy))
        else:
            pygame.draw.rect(screen, (0,0,0), pygame.Rect(self.x - sx, self.y - sy, self.w, self.h), 2)


# ---------- BOOMERANG ----------
class Boomerang(Sprite):
    frames = [load_opt("boomerang1.png"),
              load_opt("boomerang2.png"),
              load_opt("boomerang3.png"),
              load_opt("boomerang4.png")]

    def __init__(self, x, y, dir_idx):
        super(Boomerang, self).__init__(x, y, BOOM_SIZE, BOOM_SIZE, None)
        self.fx = float(x); self.fy = float(y)
        self.dir = dir_idx
        self.vx = 0.0; self.vy = 0.0
        self.alive = True
        self.speed = 16.0
        # set initial speed by direction index
        if self.dir == 0:   self.vx = -self.speed
        elif self.dir == 1: self.vy = -self.speed
        elif self.dir == 2: self.vx =  self.speed
        else:               self.vy =  self.speed
        self.anim_tick = 0
        self.anim_index = 0

    def is_boom(self): return True

    # remove boomerang from the world
    def kill(self):
        self.alive = False
        self.valid = False

    def update(self, model):
        if not self.alive: return False

        # move
        self.fx += self.vx; self.fy += self.vy
        self.x = float(int(self.fx)); self.y = float(int(self.fy))

        # animate
        self.anim_tick += 1
        if self.anim_tick >= 3:
            self.anim_tick = 0
            self.anim_index = (self.anim_index + 1) % len(Boomerang.frames)

        # bounds
        if self.x < -64 or self.y < -64 or self.x > WORLD_W + 64 or self.y > WORLD_H + 64:
            return False

        # collisions (immediate stop)
        for s in model.sprites:
            if not s.valid or s is self: continue
            if aabb_intersect(self, s):
                if s.is_tree():
                    self.kill(); break
                elif s.is_chest():
                    c = s
                    if c.is_closed():
                        c.open(); self.kill(); break
                    else:
                        if c.can_collect():
                            c.collect(); model.rupees += 1
                        self.kill(); break
                elif s.is_cucco():
                    Cucco.register_hit()
                    self.kill(); break
        return self.alive

    def draw(self, screen, sx, sy):
        f = Boomerang.frames[self.anim_index]
        if f:
            screen.blit(pygame.transform.scale(f, (self.w, self.h)), (self.x - sx, self.y - sy))
        else:
            pygame.draw.rect(screen, (0,0,0), pygame.Rect(self.x - sx, self.y - sy, self.w, self.h), 2)


# ---------- CUCCO ----------
class Cucco(Sprite):
    # Shared state across all cuccos
    num_cucco = 0
    num_hits = 0
    angry = False
    disappeared = 0
    linkx = 0
    linky = 0

    # happy and angry frames facing left and right
    happy_L = [load_opt("cucco1.png"), load_opt("cucco2.png")]
    happy_R = [load_opt("cucco3.png"), load_opt("cucco4.png")]
    angry_L = [load_opt("angrycucco1.png"), load_opt("angrycucco2.png")]
    angry_R = [load_opt("angrycucco3.png"), load_opt("angrycucco4.png")]

    @staticmethod
    def reset_counters():
        Cucco.num_hits = 0
        Cucco.angry = False
        Cucco.disappeared = 0
        if Cucco.num_cucco < 1:
            Cucco.num_cucco = 1

    # record a hit by Link or a boomerang and maybe make them angry
    @staticmethod
    def register_hit():
        Cucco.num_hits += 1
        if Cucco.num_hits >= 5:
            Cucco.angry = True

    def __init__(self, x, y):
        super(Cucco, self).__init__(x, y, CUCCO_SIZE, CUCCO_SIZE, None)
        self.xdir = -1
        self.ydir = 1
        self.speed = 3.0
        self.angry_speed = 5.0
        self.attached = False
        self.attach_timer = 20
        self.facing_right = True
        self.anim_tick = 0
        self.anim_index = 0
        Cucco.num_cucco += 1

    def is_cucco(self): return True
    # update cucco behavior for roaming or angry chase
    def update(self, model):
        # automatic reset windows
        if Cucco.num_cucco <= 1 or Cucco.disappeared >= 3:
            Cucco.reset_counters()

        # flip animation
        self.anim_tick += 1
        if self.anim_tick >= 8:
            self.anim_tick = 0
            self.anim_index = 1 - self.anim_index

        if Cucco.angry:
            # attachment lifecycle
            if self.attached:
                self.attach_timer -= 1
                if self.attach_timer <= 0:
                    self.valid = False
                    Cucco.num_cucco -= 1
                    Cucco.disappeared += 1
                return self.valid

            # fly to Link (no collisions with obstacles)
            dx = Cucco.linkx - self.x
            dy = Cucco.linky - self.y
            L = math.sqrt(dx*dx + dy*dy)
            if L < 0.001: L = 0.001
            ux = dx / L; uy = dy / L
            self.x += ux * self.angry_speed
            self.y += uy * self.angry_speed
            self.facing_right = (ux >= 0)

            # attach on contact
            if aabb_intersect(self, model.link):
                self.attached = True
                self.attach_timer = 20
            return self.valid

        else:
            # happy Roomba: bounce off trees/any chest state/Link
            self.x += self.xdir * self.speed
            self.y += self.ydir * self.speed
            self.facing_right = (self.xdir > 0)

            for s in model.sprites:
                if not s.valid or s is self: continue

                if s.is_tree() or s.is_chest() or s.is_link():
                    if aabb_intersect(self, s):
                        # register hit if it was Link
                        if s.is_link():
                            Cucco.register_hit()

                        # push out and flip toward the collision axis
                        dx = (self.x + self.w/2) - (s.x + s.w/2)
                        dy = (self.y + self.h/2) - (s.y + s.h/2)
                        if abs(dx) > abs(dy):
                            if dx < 0:
                                self.x = s.x - self.w
                                self.xdir = -1
                            else:
                                self.x = s.x + s.w
                                self.xdir = 1
                        else:
                            if dy < 0:
                                self.y = s.y - self.h
                                self.ydir = -1
                            else:
                                self.y = s.y + s.h
                                self.ydir = 1
            return self.valid
    # pick correct happy or angry frame and draw
    def draw(self, screen, sx, sy):
        if Cucco.angry:
            frames = Cucco.angry_R if self.facing_right else Cucco.angry_L
        else:
            frames = Cucco.happy_R if self.facing_right else Cucco.happy_L
        pic = frames[self.anim_index] if frames[0] is not None else None
        if pic:
            screen.blit(pygame.transform.scale(pic, (self.w, self.h)), (self.x - sx, self.y - sy))
        else:
            pygame.draw.rect(screen, (0,0,0), pygame.Rect(self.x - sx, self.y - sy, self.w, self.h), 2)


# ---------- MODEL ----------
class Model(object):
    filename = "map.json"

    def __init__(self):
        self.sprites = []
        self.link = Link(350, 250)
        self.sprites.append(self.link)
        self.rupees = 0
        self.load_map()
    # run all sprite updates and handle link collisions and flock bookkeeping
    def update(self):
        # share Link center for cuccos
        Cucco.linkx = int(self.link.x + self.link.w/2)
        Cucco.linky = int(self.link.y + self.link.h/2)

        # update + prune
        i = 0
        while i < len(self.sprites):
            s = self.sprites[i]
            if not s.update(self):
                self.sprites.pop(i)
            else:
                i += 1

        # Link collisions (trees/chests only). Link passes through cuccos.
        L = self.link
        for s in self.sprites:
            if s is L or not s.valid: continue
            if not (s.is_tree() or s.is_chest()):
                continue
            if aabb_intersect(L, s):
                if s.is_tree():
                    L.resolve_against_box(s.x, s.y, s.x + s.w, s.y + s.h)
                else:
                    c = s
                    if c.is_closed():
                        c.open()
                        L.resolve_against_box(c.x, c.y, c.x + c.w, c.y + c.h)
                    else:
                        if c.blocks_player():
                            L.resolve_against_box(c.x, c.y, c.x + c.w, c.y + c.h)
                        elif c.can_collect():
                            c.collect(); self.rupees += 1

        # always at least one cucco alive
        if Cucco.num_cucco < 1:
            self.sprites.append(Cucco(600, 350))

    # ----- MAP I/O -----
    def load_map(self):
        try:
            with open(Model.filename, "r") as f:
                data = json.load(f)
        except:
            return

        self.sprites = []
        lx = int(data.get("linkx", 350))
        ly = int(data.get("linky", 250))
        self.link = Link(lx, ly)
        self.sprites.append(self.link)
        self.rupees = 0

        for t in data.get("trees", []):
            self.sprites.append(Tree(int(t["x"]), int(t["y"])))

        for c in data.get("chests", []):
            self.sprites.append(TreasureChest(int(c["x"]), int(c["y"])))

        # reset flock counters so anger does not carry across loads
        Cucco.num_cucco = 0
        Cucco.num_hits = 0
        Cucco.angry = False
        Cucco.disappeared = 0
        for q in data.get("cuccos", []):
            self.sprites.append(Cucco(int(q["x"]), int(q["y"])))
        if Cucco.num_cucco < 1:
            self.sprites.append(Cucco(600, 350))
    # write simple map data for trees chests cuccos and Link
    def save_map(self):
        trees = []
        chests = []
        cuccos = []
        for s in self.sprites:
            if s.is_tree():  trees.append(s.marshal())
            elif s.is_chest(): chests.append(s.marshal())
            elif s.is_cucco(): cuccos.append(s.marshal())
        data = {
            "linkx": int(self.link.x),
            "linky": int(self.link.y),
            "trees": trees,
            "chests": chests,
            "cuccos": cuccos
        }
        with open(Model.filename, "w") as f:
            json.dump(data, f)

    # ----- EDIT HELPERS -----
    def add_tree(self, x, y):   self.sprites.append(Tree(x, y))
    def add_chest(self, x, y):  self.sprites.append(TreasureChest(x, y))
    def add_cucco(self, x, y):  self.sprites.append(Cucco(x, y))

    def clear_map(self):
        self.sprites = [self.link]
        self.rupees = 0
        Cucco.num_cucco = 0
        Cucco.reset_counters()


# ---------- VIEW ----------
class View(object):
    def __init__(self, model):
        self.model = model
        self.screen = pygame.display.set_mode((VIEW_W, VIEW_H), 32)
        self.scrollX = 0; self.scrollY = 0
        self.font = pygame.font.SysFont(None, 24)
        self.font2 = pygame.font.SysFont(None, 32)
        self.preview_tree  = load_opt("tree.png")
        self.preview_chest = load_opt("treasurechest.png")
        self.preview_cucco = load_opt("cucco1.png")

    def update(self):
        # bg by mode
        self.screen.fill(EDIT_BG_COLOR if Controller.edit_mode else PLAY_BG_COLOR)

        # camera snaps to room
        L = self.model.link
        self.scrollX = (int(L.x) // VIEW_W) * VIEW_W
        self.scrollY = (int(L.y) // VIEW_H) * VIEW_H
        if self.scrollX < 0: self.scrollX = 0
        if self.scrollY < 0: self.scrollY = 0
        if self.scrollX > WORLD_W - VIEW_W: self.scrollX = WORLD_W - VIEW_W
        if self.scrollY > WORLD_H - VIEW_H: self.scrollY = WORLD_H - VIEW_H

        # draw sprites
        for s in self.model.sprites:
            s.draw(self.screen, self.scrollX, self.scrollY)

        # rupee counter
        surf = self.font2.render("Rupees: " + str(self.model.rupees), True, UI_TEXT_COLOR)
        self.screen.blit(surf, (VIEW_W - 15 - surf.get_width(), 10))

        # edit UI
        if Controller.edit_mode:
            pygame.draw.rect(self.screen, (0,100,0), EDIT_BOX_RECT, border_radius=8)
            pygame.draw.rect(self.screen, (255,255,255), EDIT_BOX_RECT, 2, border_radius=8)
            if Controller.add_index == 0: p = self.preview_tree
            elif Controller.add_index == 1: p = self.preview_chest
            else: p = self.preview_cucco
            if p:
                pw, ph = 64, 64
                img_scaled = pygame.transform.scale(p, (pw, ph))
                cx = EDIT_BOX_RECT.x + EDIT_BOX_RECT.w//2
                cy = EDIT_BOX_RECT.y + EDIT_BOX_RECT.h//2
                self.screen.blit(img_scaled, (cx - pw//2, cy - ph//2))
            tip = self.font.render("Click box to cycle", True, (230,230,230))
            self.screen.blit(tip, (EDIT_BOX_RECT.x, EDIT_BOX_RECT.bottom + 6))

        pygame.display.flip()


# ---------- CONTROLLER ----------
class Controller(object):
    edit_mode = False
    add_index = 0  # 0=Tree, 1=Chest, 2=Cucco

    def __init__(self, model, view):
        self.model = model
        self.view = view
        self.keep_going = True
        self.space_cooldown = 0

    def update(self):
        # Link movement (off in edit mode)
        keys = pygame.key.get_pressed()
        L = self.model.link
        L.set_move(
            keys[K_LEFT]  and not Controller.edit_mode,
            keys[K_RIGHT] and not Controller.edit_mode,
            keys[K_UP]    and not Controller.edit_mode,
            keys[K_DOWN]  and not Controller.edit_mode
        )

        if self.space_cooldown > 0:
            self.space_cooldown -= 1
        # handle quit keys toggle edit map load save and boomerang
        for event in pygame.event.get():
            if event.type == QUIT:
                self.keep_going = False
            elif event.type == KEYDOWN:
                if event.key in (K_ESCAPE, K_q): self.keep_going = False
                elif event.key == K_e: Controller.edit_mode = not Controller.edit_mode
                elif event.key == K_c and Controller.edit_mode:
                    self.model.clear_map(); print("Map cleared and game reset")
                elif event.key == K_l:
                    self.model.load_map(); print("Map loaded")
                elif event.key == K_s:
                    self.model.save_map(); print("Map saved")
                elif event.key == K_SPACE and not Controller.edit_mode:
                    if self.space_cooldown == 0:
                        self.throw_boomerang()
                        self.space_cooldown = 10
            elif event.type == MOUSEBUTTONUP and Controller.edit_mode:
                mx, my = pygame.mouse.get_pos()
                # click inside the edit box to cycle the item
                if EDIT_BOX_RECT.collidepoint(mx, my):
                    Controller.add_index = (Controller.add_index + 1) % 3
                else:
                    # convert screen click to world position using camera scroll
                    wx = mx + self.view.scrollX
                    wy = my + self.view.scrollY
                    self.place_selected(wx, wy)

    def throw_boomerang(self):
        L = self.model.link
        dir_idx = 3
        if L.facing == "left": dir_idx = 0
        elif L.facing == "up": dir_idx = 1
        elif L.facing == "right": dir_idx = 2
        bx = int(L.x + L.w//2 - BOOM_SIZE//2)
        by = int(L.y + L.h//2 - BOOM_SIZE//2)
        self.model.sprites.append(Boomerang(bx, by, dir_idx))

    def snap(self, val, size):
        # Snap to the containing grid cell (floor), not nearest
        return int(val // float(size)) * size

    def spot_free(self, rect):
        # avoid adding on top of existing sprites
        rx, ry, rw, rh = rect
        temp = Sprite(rx, ry, rw, rh, None)
        for s in self.model.sprites:
            if aabb_intersect(temp, s):
                return False
        return True

    def place_selected(self, wx, wy):
        #snap grid detection
        idx = Controller.add_index
        if idx == 0:
            x = self.snap(wx, TREE_SIZE); y = self.snap(wy, TREE_SIZE)
            if self.spot_free((x, y, TREE_SIZE, TREE_SIZE)):
                self.model.add_tree(x, y)
        elif idx == 1:
            x = self.snap(wx, 25); y = self.snap(wy, 25)
            if self.spot_free((x, y, CHEST_SIZE, CHEST_SIZE)):
                self.model.add_chest(x, y)
        else:
            x = self.snap(wx, 25); y = self.snap(wy, 25)
            if self.spot_free((x, y, CUCCO_SIZE, CUCCO_SIZE)):
                self.model.add_cucco(x, y)


# ---------- MAIN ----------
# simple fixed step loop
print("Arrows = Move, Space = Boomerang, E = Edit, C = Clear (edit), L = Load, S = Save, Q/Esc = Quit")
pygame.init()
pygame.font.init()
m = Model()
v = View(m)
c = Controller(m, v)

while c.keep_going:
    c.update()
    m.update()
    v.update()
    sleep(0.04)

print("Goodbye!")
