"""Piezas de ropa que se combinan en cada diseño."""
from figura import *

TINTA = "#241314"
# Puntos del cuerpo que cambian entre la figura de mujer y la de hombre.
SISA = dict(x=35.0, y=98.2, mx=34.0, my=110.0, ax=30.6, ay=124.5)
COPA = (149.0, 101.6)
CODO = (67.4, 147.4)


class Lienzo:
    """Acumula dibujo y definiciones (degradados, estampados, recortes)."""
    def __init__(self):
        self.n = 0; self.defs = ""; self.out = ""

    def id(self):
        self.n += 1
        return f"i{self.n}"

    def add(self, s):
        self.out += s

    def clip(self, g, body):
        i = self.id()
        self.defs += f'<clipPath id="{i}"><path d="{pd(g)}"/></clipPath>'
        return f'<g clip-path="url(#{i})">{body}</g>'

    def vert(self, c, y0, y1, a0, a1):
        i = self.id()
        self.defs += f'<linearGradient id="{i}" gradientUnits="userSpaceOnUse" x1="0" x2="0" y1="{y0}" y2="{y1}"><stop offset="0" stop-color="{c}" stop-opacity="{a0}"/><stop offset="1" stop-color="{c}" stop-opacity="{a1}"/></linearGradient>'
        return f"url(#{i})"

    def patron(self, w, h, body, rot=0):
        i = self.id()
        self.defs += f'<pattern id="{i}" patternUnits="userSpaceOnUse" width="{w}" height="{h}" patternTransform="rotate({rot})">{body}</pattern>'
        return f"url(#{i})"


class Tela:
    """Color de la tela, su estampado y los tonos que salen de él."""
    def __init__(self, base, estampa=None, tinta=None, brillo=.0):
        self.c = base; self.dk = dark(base, .30); self.dk2 = dark(base, .52); self.lt = light(base, .35)
        self.estampa = estampa; self.t = tinta or self.dk; self.brillo = brillo

    def fondo(self, L, g):
        s = f'<path d="{pd(g)}" fill="{self.c}"/>'
        e = self.estampa
        if not e:
            return s
        t = self.t
        if e == "puntos":
            f = L.patron(11, 11, f'<circle cx="2.8" cy="2.8" r="1.25" fill="{t}"/><circle cx="8.3" cy="8.3" r="1.25" fill="{t}"/>')
        elif e == "rayas":
            f = L.patron(7, 10, f'<rect width="2" height="10" fill="{t}"/>')
        elif e == "rayitas":
            f = L.patron(4, 10, f'<rect width=".8" height="10" fill="{t}"/>')
        elif e == "vichy":
            f = L.patron(9, 9, f'<rect width="4.5" height="9" fill="{t}" opacity=".5"/><rect width="9" height="4.5" fill="{t}" opacity=".5"/>')
        elif e == "cuadros":
            f = L.patron(16, 16, f'<rect x="0" width="5" height="16" fill="{t}" opacity=".4"/><rect y="0" width="16" height="5" fill="{t}" opacity=".4"/><rect x="10" width="1" height="16" fill="{self.lt}" opacity=".7"/><rect y="10" width="16" height="1" fill="{self.lt}" opacity=".7"/>')
        elif e == "flores":
            def fl(x, y, r, c, m):
                return "".join(f'<circle cx="{x + r * .95 * math.cos(a):.2f}" cy="{y + r * .95 * math.sin(a):.2f}" r="{r * .62:.2f}" fill="{c}"/>' for a in [k * 2 * math.pi / 5 + m for k in range(5)]) + f'<circle cx="{x}" cy="{y}" r="{r * .5:.2f}" fill="#ffd98a"/>'
            hoja = lambda x, y, a: f'<ellipse cx="{x}" cy="{y}" rx="2.1" ry=".9" transform="rotate({a} {x} {y})" fill="{self.dk}" opacity=".75"/>'
            f = L.patron(24, 26, fl(6, 6, 2.6, t, .2) + fl(18, 19, 2.6, t, .9) + fl(18.5, 5.5, 1.5, self.lt, .4) + fl(5.5, 19.5, 1.5, self.lt, 1.4) + hoja(11, 9, 35) + hoja(13.4, 15.5, -40) + hoja(1.6, 12.4, 80) + hoja(22.4, 12.4, -60))
        elif e == "bordado":
            f = None
        else:
            raise ValueError(e)
        return s + (f'<path d="{pd(g)}" fill="{f}"/>' if f else "")


def prenda(L, g, T, sombra=6.0, dy=-1.5, op=.5, extra="", borde=True):
    """Superficie de tela: color, estampado, sombra del lado derecho y dibujo interior recortado."""
    s = T.fondo(L, g)
    s += f'<path d="{pd(g.difference(affinity.translate(g, -sombra, dy)))}" fill="{T.dk}" opacity="{op}"/>'
    if extra:
        s += L.clip(g, extra)
    return s


def linea(pts, c, w=.9, op=1, dash=None, cerrar=False):
    x = f' stroke-dasharray="{dash}"' if dash else ""
    return f'<path d="{d(pts, cerrar)}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round" opacity="{op}"{x}/>'


def doblez(pts, T, w=3, op=.5, at=.5, claro=False):
    return f'<path d="{lens(pts, w, at)}" fill="{T.lt if claro else T.dk}" opacity="{op}"/>'


# ---------- Escotes (mitad derecha, del centro al hombro) ----------

def escote(tipo, y, x):
    """[y] es la altura del escote en el centro y [x] dónde toca el hombro."""
    top = hombro(x) - 1.0
    X = CX + x
    if tipo == "redondo":
        return [(CX, y), (CX + x * .5, y - (y - top) * .10), (CX + x * .9, y - (y - top) * .55), (X, top, 1)]
    if tipo == "v":
        return [(CX, y, 1), (CX + x * .46, y - (y - top) * .49), (X, top, 1)]
    if tipo == "cuadrado":
        return [(CX, y), (CX + x - 2.2, y, 1), (X, top, 1)]
    if tipo == "barco":
        return [(CX, y), (CX + x * .6, y - 1), (X, top, 1)]
    raise ValueError(tipo)


def hombro_linea(x0, x1):
    """Puntos del hombro entre x0 y x1 (sin los extremos)."""
    return [(CX + x, hombro(x) - 1.0) for x in (12, 17.5, 24, 29.5, 33, 37, 40.5) if x0 + 2 < x < x1 - 1.5]


def sisa(x, baja=0):
    """Del hombro a la axila, sin manga."""
    top = hombro(x) - 1.0
    return [(CX + x, top, 1), (CX + x - 2.2, top + 11), (CX + x * .5 + SISA["ax"] - 17, SISA["ay"] - 7.5 + baja), (CX + SISA["ax"], SISA["ay"] + baja, 1)]


def sisa_manga():
    return [(CX + SISA["x"], SISA["y"], 1), (CX + SISA["mx"], SISA["my"]), (CX + SISA["ax"], SISA["ay"], 1)]


def lados(ys, holgura):
    """Costado que sigue al cuerpo con [holgura](y) de aire."""
    return [(CX + media(y) + holgura(y), y) for y in ys]


def bajo(y, w, curva=3.0, ondas=0, amp=2.0, fase=0.0):
    """Orilla de abajo, del costado derecho al centro. Con ondas para faldas con vuelo."""
    n = 18 if ondas else 6
    pts = []
    for i in range(n + 1):
        t = i / n
        x = w * (1 - t)
        yy = y + curva * (1 - (x / w) ** 2)
        if ondas:
            yy += amp * math.sin(t * math.pi * ondas + fase) * (1 - .25 * t)
        pts.append((CX + x, yy))
    return pts


# ---------- Mangas ----------

def corte_brazo(center, t0, t1):
    c = dense(center, closed=False, steps=24)
    seg = np.linalg.norm(np.diff(c, axis=0), axis=1)
    s = np.concatenate([[0], np.cumsum(seg)]); s /= s[-1]
    ts = np.linspace(t0, t1, 14)
    return [(float(np.interp(t, s, c[:, 0])), float(np.interp(t, s, c[:, 1]))) for t in ts]


NUCLEO = None


def nucleo():
    """Interior del corpiño: todo lo que queda del centro a la línea de sisa."""
    global NUCLEO
    if NUCLEO is None:
        a = SISA["ax"] - 1
        r = [(CX, 60, 1), (CX + SISA["x"] + .2, 60, 1), (CX + SISA["x"] + .2, SISA["y"] - .2, 1), (CX + SISA["mx"] - .6, SISA["my"]), (CX + a, SISA["ay"] + .5, 1), (CX + a, 300, 1), (CX, 300, 1)]
        NUCLEO = poly(sym(r))
    return NUCLEO


def manga(lado, hasta, anchos, copa=8.2, recorte=True):
    """Manga corta o globo. [hasta] va de 0 a 1 sobre el brazo de arriba al puño; [anchos] en proporción de ese tramo."""
    anchos = [(0, anchos[0][1] * .7), (.12, anchos[0][1])] + list(anchos[1:])
    if lado == "d":
        c = corte_brazo(BRAZO, 0, hasta); hb = Point(*COPA).buffer(copa)
    else:
        c = corte_brazo(ARRIBA, 0, min(hasta * 2.06, 1)); hb = Point(240 - COPA[0], COPA[1]).buffer(copa)
    g = unary_union([tube(c, anchos), hb]).buffer(1.5).buffer(-1.5)
    return g.difference(nucleo()) if recorte else g


def manga_larga(lado, h0=2.2, h1=3.2, hasta=.955, copa=8.4):
    if lado == "d":
        w = [(t, a + (h0 + (h1 - h0) * t) * (1 if t > 0 else .5)) for t, a in BRAZO_W]
        g = unary_union([tube(corte_brazo(BRAZO, 0, hasta), w), Point(*COPA).buffer(copa)])
    else:
        up = tube(ARRIBA, [(0, 5.4 + h0 * .5), (.14, 7 + h0), (.3, 7.2 + h0), (.6, 6 + h0), (1, 5 + h0)])
        low = tube(ABAJO, [(0, 5 + h0), (.3, 5.2 + h1), (.7, 4.2 + h1), (1, 3.4 + h1)])
        g = unary_union([up, low, Point(*CODO).buffer(5 + h0), Point(240 - COPA[0], COPA[1]).buffer(copa)])
    return g.buffer(2).buffer(-2).difference(nucleo())


def punta(lado, t, w, alto=.05):
    """Banda en la boca de la manga, centrada en t."""
    if lado == "d":
        return tube(corte_brazo(BRAZO, t - alto, t), [(0, w), (1, w)])
    return tube(corte_brazo(ARRIBA, min(t * 2.06, 1) - alto * 2.06, min(t * 2.06, 1)), [(0, w), (1, w)])


def eje(lado, t):
    c = corte_brazo(BRAZO, t, t + .01)[0] if lado == "d" else corte_brazo(ARRIBA, min(t * 2.06, .99), min(t * 2.06 + .01, 1))[0]
    return c


# ---------- Faldas ----------

def falda(L, T, y0, w0, y1, w1, conos=5, amp=4.0, curva=7.0, perfil=.5, cadera=None, pliegue=.5, arriba=0.25, fase=0.0):
    """Falda con vuelo: orilla ondulada, conos de sombra y revés visible en los valles."""
    n = conos * 14
    xs = np.linspace(1, -1, n + 1)
    def orilla(x):
        return y1 + curva * (1 - x * x) + amp * math.cos((x * conos + fase) * math.pi) * (1 - .35 * abs(x))
    hem = [(CX + w1 * x, orilla(x)) for x in xs]
    m = [(CX + w0, y0, 1)]
    if cadera:
        m += [(CX + cadera[1], cadera[0])]
        ya, wa = cadera
    else:
        ya, wa = y0, w0
    k = (ya + y1) / 2
    m += [(CX + wa + (w1 - wa) * .5 * (2 * perfil), k)]
    izq = [mir(p) for p in reversed(m)]
    g = Polygon(np.concatenate([dense(m + [(CX + w1, orilla(1), 1)], closed=False), np.array(hem), dense([(CX - w1, orilla(-1), 1)] + izq, closed=False)])).buffer(0)
    atras = Polygon([(CX - w1 * .96, y1 - 8), (CX + w1 * .96, y1 - 8)] + [(CX + w1 * .96 * x, y1 + curva * .62 * (1 - x * x) + amp * .25) for x in xs]).buffer(0).intersection(g.convex_hull)
    ex = ""
    grad = L.vert(T.dk, y0, y1, 0.0, .95)
    gl = L.vert(T.lt, y0, y1, 0.0, .7)
    # valles: donde la orilla sube
    for j in range(-conos, conos + 1):
        for s0 in (0,):
            x = (j + 1 - fase) / conos if (j % 2 == 0) else None
            if x is None or abs(x) > .97:
                continue
            hx = CX + w1 * x; top = CX + w0 * x * .9; half = w1 / conos * pliegue
            yy = orilla(x)
            t = arriba
            sx = top + (hx - top) * t; sy = y0 + (yy - y0) * t
            ex += f'<path d="M{sx:.2f},{sy:.2f}C{sx + (hx - sx) * .45:.2f},{sy + (yy - sy) * .4:.2f} {hx + half * .1:.2f},{yy - 40:.2f} {hx + half * .62:.2f},{yy + amp * 2 + 2:.2f}L{hx - half * .7:.2f},{yy + amp * 2 + 2:.2f}C{hx - half * .3:.2f},{yy - 34:.2f} {sx + (hx - sx) * .42:.2f},{sy + (yy - sy) * .4:.2f} {sx:.2f},{sy:.2f}Z" fill="{grad}" opacity=".62"/>'
            lx = hx - half * 1.25
            ex += f'<path d="M{sx - 1:.2f},{sy + 8:.2f}C{sx + (lx - sx) * .4:.2f},{sy + (yy - sy) * .4:.2f} {lx - half * .1:.2f},{yy - 40:.2f} {lx - half * .32:.2f},{yy + amp * 2 + 2:.2f}L{lx + half * .28:.2f},{yy + amp * 2 + 2:.2f}C{lx + half * .1:.2f},{yy - 40:.2f} {sx + (lx - sx) * .46:.2f},{sy + (yy - sy) * .4:.2f} {sx - 1:.2f},{sy + 8:.2f}Z" fill="{gl}" opacity=".55"/>'
    reves = f'<path d="{pd(atras)}" fill="{T.dk2}"/>'
    return g, reves, ex


def frunces(T, y, w, n, largo, semilla=1, op=.6, ancho=1.3, abre=1.0, arriba=False, x0=0.0):
    """Arruguitas que salen de una costura fruncida."""
    import random
    r = random.Random(semilla); s = ""
    for i in range(n):
        x = -1 + 2 * (i + .5) / n + r.uniform(-.4, .4) / n
        l = largo * r.uniform(.55, 1.15) * (-1 if arriba else 1)
        s += doblez([(CX + x0 + x * w, y - .5), (CX + x0 + x * w * (1 + (abre - 1) * .5), y + l * .5), (CX + x0 + x * w * abre, y + l)], T, ancho, op, .22)
    return s


def pantalon(y0=169, w0=21.4, yc=238, fuera=20.5, dentro=7.5, y1=418, rod=None, cad=1.4, curva=1.5):
    """Contorno de un pantalón. [fuera]/[dentro]: orillas de la boca desde el centro; [rod]: lo mismo en la rodilla (y, fuera, dentro)."""
    if fuera > 30:
        hip = [(CX + media(y) + cad, y) for y in (186, 202, 216)] + [(CX + media(218) + cad + (fuera - media(218) - cad) * .28, 262)]
        rod = (rod[0], media(218) + cad + (fuera - media(218) - cad) * .56, rod[2])
    else:
        hip = [(CX + media(y) + cad, y) for y in (186, 202, 218, 234)] + [(CX + 33.6, 250)]
    right = [(CX, y0 + curva), (CX + w0, y0, 1)] + hip
    if rod:
        right += [(CX + rod[1], rod[0])]
    right += [(CX + fuera, y1, 1), (CX + (fuera + dentro) / 2, y1 + 2.2), (CX + dentro, y1, 1)]
    if rod:
        right += [(CX + rod[2], rod[0])]
    right += [(CX + .9, yc + 14), (CX, yc, 1)]
    return poly(sym(right)) if False else poly(right + [mir(p) for p in reversed(right[1:-1])])
