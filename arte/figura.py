"""Figura base de mujer (lienzo 240 × 460, centro x = 120). La prenda se dibuja encima."""
from trazo import *

PIEL = {"clara": "#f0c19c", "canela": "#d79a6b", "morena": "#b5764a", "oscura": "#7e4b30"}
PELO = {"negro": "#231418", "cafe": "#4a2a20", "cobre": "#8a3f22", "miel": "#9c6233"}

TORSO = [(120, 62), (126.2, 64), (125.9, 75), (128.2, 83.2), (137.5, 88.6), (149.5, 93), (155.6, 99.5), (153.6, 112), (148.6, 122),
         (149.8, 133), (146.8, 146), (142.6, 158.5), (140.6, 172), (143.6, 186), (149.6, 202), (153.4, 218), (153.8, 234), (152.4, 250), (120, 250, 1)]
PIERNA = [(120.4, 230, 1), (153.9, 230, 1), (152.4, 250), (149.2, 276), (144, 304), (141, 326), (141.8, 347), (139.8, 373), (134.8, 402), (132.8, 421, 1),
          (126.8, 421, 1), (127.4, 402), (126.6, 373), (125.6, 346), (127.6, 322), (126, 295), (122.8, 262)]
PIE = [(127.0, 418, 1), (126.0, 430), (126.6, 441), (129.6, 448.5), (133.2, 446.5), (134.8, 438), (134.2, 428), (132.6, 418, 1)]
CARA = [(120, 21.2), (129.4, 23), (136.4, 31), (137.8, 43), (135.6, 54.5), (130.4, 63), (124.6, 69), (120, 70.6)]
# Brazos: línea central y anchos. El derecho cuelga; el izquierdo se apoya en la cintura, por detrás.
BRAZO = [(149.8, 101), (155.6, 127), (160.2, 157), (163.8, 184), (166.4, 207)]
BRAZO_W = [(0, 5.2), (.06, 6.9), (.14, 7.3), (.3, 6.3), (.5, 5.2), (.62, 5.5), (.8, 4.5), (1, 3.2)]
MANO = [(163.3, 202), (162.5, 211), (162.0, 218), (162.7, 227), (164.5, 235), (166.2, 238.8), (167.7, 236), (168.8, 227), (170.0, 217), (169.7, 209), (169.3, 202)]
ARRIBA = [(90.2, 101), (79.5, 124), (66.8, 148)]
ARRIBA_W = [(0, 5.2), (.12, 6.9), (.26, 7.2), (.6, 6), (1, 4.9)]
ABAJO_W = [(0, 4.9), (.3, 5.2), (.7, 4.2), (1, 3.4)]
PULGAR = [(163.4, 207), (160.9, 212.5), (159.5, 219), (160.4, 223), (162.2, 219.5), (163.8, 213)]
ABAJO = [(66.8, 147), (75, 166), (91, 184), (106, 191)]


def suave(g, r=2.0):
    return g.buffer(r).buffer(-2 * r).buffer(r)


def brazo_der():
    b = unary_union([tube(BRAZO, BRAZO_W), poly(MANO), Point(*CAP[:2]).buffer(CAP[2])])
    pulgar = poly(PULGAR)
    return unary_union([suave(b, .8), pulgar]).buffer(.5).buffer(-.5)


def brazo_izq():
    up = tube(ARRIBA, ARRIBA_W)
    low = tube(ABAJO, ABAJO_W)
    return unary_union([up, low, Point(*CODO_C[:2]).buffer(CODO_C[2]), Point(240 - CAP[0], CAP[1]).buffer(CAP[2])]).buffer(2).buffer(-2)


def cuerpo_geo(piernas=True):
    t = poly(sym(TORSO)); r = poly(PIERNA); l = affinity.scale(r, -1, 1, origin=(CX, 0))
    hombros = [tube(BRAZO[:2], [(0, BRAZO_W[0][1]), (.25, BRAZO_W[1][1]), (.6, BRAZO_W[2][1]), (1, BRAZO_W[3][1])]), Point(*CAP[:2]).buffer(CAP[2])]
    hombros = unary_union(hombros).intersection(Polygon([(120, 60), (200, 60), (200, 116), (120, 116)]))
    partes = [t, hombros, affinity.scale(hombros, -1, 1, origin=(CX, 0))] + ([r, l] if piernas else [])
    g = unary_union(partes).buffer(1.6).buffer(-1.6)
    return g if piernas else g.intersection(Polygon([(0, 0), (240, 0), (240, 216), (0, 216)]))


def media(y):
    """Medio ancho del cuerpo a la altura y."""
    c = dense(sym(TORSO))
    m = [p for p in c if p[0] > CX and p[1] > 84]
    m.sort(key=lambda p: p[1])
    return float(np.interp(y, [p[1] for p in m], [p[0] - CX for p in m]))


HOMBRO = ([5.9, 8.2, 17.5, 29.5, 33.5, 35.6], [75, 83.2, 88.6, 93, 95.8, 99.5])
SISA_X = 21                        # para no sombrear el hombro izquierdo
CAP = (148.6, 101.4, 7.1)          # bola del hombro
CODO_C = (67.2, 147.6, 5)


def hombro(x):
    """Altura de la línea del hombro a la distancia x del centro."""
    return float(np.interp(abs(x), *HOMBRO))


class Figura:
    def __init__(self, piel="canela", pelo="negro", peinado="chongo", zapatos="#241314", tipo="tacon"):
        self.s = PIEL[piel]; self.sh = mix(self.s, "#5a1f1c", .28); self.h = PELO[pelo]
        self.peinado = peinado; self.zapatos = zapatos; self.tipo = tipo

    def forma(self, g, dx=-5, dy=-1.5, op=.5):
        s = f'<path d="{pd(g)}" fill="{self.s}"/>'
        return s + f'<path d="{pd(g.difference(affinity.translate(g, dx, dy)))}" fill="{self.sh}" opacity="{op}"/>'

    def atras(self):
        return pelo(self.peinado, self.h)[0] + self.forma(brazo_izq(), -2.4, -2.6, .45)

    def cuerpo(self, piernas=True):
        """Con pantalón largo se pide sin piernas, para que entre las dos se vea el fondo."""
        g = cuerpo_geo(piernas); b = f'<path d="{pd(g)}" fill="{self.s}"/>'
        sombra = g.difference(affinity.translate(g, -5, -1.5)).difference(Polygon([(40, 90), (CX - SISA_X, 90), (CX - SISA_X, 121), (40, 121)]))
        b += f'<path d="{pd(sombra)}" fill="{self.sh}" opacity=".5"/>'
        b += f'<path d="{pd(poly(PIE))}" fill="{self.s}"/><path d="{pd(affinity.scale(poly(PIE), -1, 1, origin=(CX, 0)))}" fill="{self.s}"/>'
        cuello = poly(sym(TORSO[:3] + [(TORSO[3][0] - .2, 84), (120, 88)]))
        b += f'<path d="{pd(cuello.intersection(affinity.translate(poly(sym(CARA)), 1.5, 8)))}" fill="{self.sh}" opacity=".75"/>'
        b += "".join(f'<path d="{lens([(CX + m * 4, 89.5), (CX + m * 14, 92.8), (CX + m * 26, 94.5)], 1.1)}" fill="{self.sh}" opacity=".7"/>' for m in (1, -1))
        return b + self.calzado()

    def calzado(self):
        c = self.zapatos; z = ""
        for m in (1, -1):
            f = lambda P: d([(CX + m * (p[0] - CX), *p[1:]) for p in P])
            if self.tipo == "tacon":
                z += f'<path d="{f([(126.2, 434, 1), (129.5, 439), (134.4, 434, 1), (135.2, 441), (133.6, 447.6), (129.6, 450.2), (126.4, 445.5)])}" fill="{c}"/>'
            elif self.tipo == "sandalia":
                z += f'<path d="{f([(126, 440.5, 1), (130.4, 438.6), (135, 440, 1), (135, 443.4, 1), (130.4, 442), (126.2, 443.8, 1)])}" fill="{c}"/><path d="{f([(126.6, 424, 1), (129.8, 425.6), (133.2, 424, 1), (133.4, 426.6, 1), (129.8, 428.2), (126.5, 426.6, 1)])}" fill="{c}"/><path d="{f([(126.3, 446, 1), (129.6, 449.6), (133.6, 447, 1), (133.4, 449.6), (129.6, 451.8), (126.4, 449)])}" fill="{c}"/>'
            else:  # tenis o botín
                z += f'<path d="{f([(126, 425, 1), (129.8, 426.5), (133.8, 425, 1), (136.2, 438), (135.6, 448, 1), (125.4, 448, 1), (125.2, 438)])}" fill="{c}"/><path d="{f([(125.2, 447, 1), (135.8, 447, 1), (135.8, 451, 1), (125.2, 451, 1)])}" fill="{light(c, .75) if self.tipo == 'tenis' else dark(c, .5)}"/>'
        return z

    def brazo(self, tapa=None, hasta=168):
        """Brazo que cuelga. [tapa]: corpiño que lo cubre hasta la altura [hasta]; de ahí para abajo queda al frente."""
        g = brazo_der()
        if tapa is not None:
            g = g.difference(tapa.intersection(Polygon([(0, 0), (240, 0), (240, hasta), (0, hasta)])))
        return self.forma(g, -3, -1, .5)

    def sombra(self, g, baja=9):
        """Sombra que la orilla de la prenda deja sobre las piernas."""
        return f'<path d="{pd(affinity.translate(g, -1.5, baja).intersection(cuerpo_geo()))}" fill="{self.sh}" opacity=".75"/>'

    def cabeza(self):
        c = poly(sym(CARA))
        s = f'<path d="{pd(c)}" fill="{self.s}"/><path d="{pd(c.difference(affinity.translate(c, -5, -1)))}" fill="{self.sh}" opacity=".4"/>'
        return s + self.rasgos() + pelo(self.peinado, self.h)[1]

    def rasgos(self):
        return rasgos(self.sh)


def rasgos(sh):
    ink = "#3a1a18"; r = ""
    for m in (1, -1):
        X = lambda x: CX + m * x
        r += f'<path d="{lens([(X(4.2), 42.2), (X(8), 40.4), (X(12.6), 42.2)], 1.3, .6)}" fill="{ink}"/>'
        r += f'<path d="{lens([(X(4.6), 47.6), (X(8.2), 49.2), (X(12.2), 47.2)], 1.5, .6)}" fill="{ink}"/>'
    r += f'<path d="{lens([(120.8, 50), (122, 55), (119.6, 56.6)], 1)}" fill="{sh}"/>'
    return r + f'<path d="{d([(114.8, 61.2, 1), (118, 60), (120, 60.7), (122, 60), (125.2, 61.2, 1), (122.6, 63.8), (120, 64.5), (117.4, 63.8)])}" fill="#b03a3a"/>'


def pelo(kind, c):
    """Devuelve (atrás, adelante)."""
    l = light(c, .16)
    frente = d([(120, 17.5), (131, 19), (139.6, 28), (140.6, 41), (138, 52, 1), (137, 43), (133.5, 35.5), (126, 31.5), (117, 33), (108, 37.5), (103.4, 44), (102, 52, 1), (99.4, 41), (100.6, 28), (109, 19)])
    raya = lens([(122, 19), (113, 25), (104.5, 37)], 1.2)
    base = f'<path d="{frente}" fill="{c}"/><path d="{raya}" fill="{l}" opacity=".7"/>'
    if kind == "chongo":
        return f'<path d="{d(sym([(120, 3), (130, 5), (133.5, 13), (129, 21), (120, 23)]))}" fill="{c}"/><path d="{lens([(112, 8), (120, 12), (129, 9)], 1.4)}" fill="{l}" opacity=".7"/>', base
    if kind == "largo":
        atras = f'<path d="{d([(120, 16), (134, 18), (143.5, 32), (145, 55), (149, 78), (153, 102), (149, 126), (141, 136), (132, 128), (120, 110), (108, 128), (99, 136), (91, 126), (87, 102), (91, 78), (95, 55), (96.5, 32), (106, 18)])}" fill="{c}"/>'
        ad = f'<path d="{frente}" fill="{c}"/>'
        ad += f'<path d="{d([(101.6, 40, 1), (99, 60), (95.5, 82), (92.5, 104), (96, 126), (103, 131), (106.5, 116), (104.5, 96), (105.5, 76), (104, 58)])}" fill="{c}"/>'
        return atras, ad + f'<path d="{lens([(102, 50), (99, 76), (97.5, 104), (101, 124)], 1.6)}" fill="{l}" opacity=".7"/><path d="{raya}" fill="{l}" opacity=".7"/>'
    if kind == "bob":
        atras = f'<path d="{d(sym([(120, 16), (134, 18), (143.5, 31), (146, 50), (146, 68), (140, 77), (130, 74), (120, 70)]))}" fill="{c}"/>'
        return atras, base + f'<path d="{d([(102, 38, 1), (98, 52), (95.5, 68), (99.5, 76), (106, 71), (104.2, 58), (103.8, 46)])}" fill="{c}"/><path d="{d([(138, 38, 1), (142, 52), (144.5, 68), (140.5, 76), (134, 71), (136, 58), (136.4, 46)])}" fill="{c}"/>'
    if kind == "trenza":
        ad = base + f'<path d="{d([(102, 44, 1), (97.6, 54), (96.6, 66), (101, 70), (106, 64), (104, 54)])}" fill="{c}"/>'
        y = 62; x = 101.5; n = 0
        while y < 128:
            w = 5.4 - n * .22
            ad += f'<path d="{d([(x - w, y), (x - w * .2, y + 2.6), (x + w, y + .6), (x + w * .8, y + 6.4), (x, y + 9.4), (x - w * .9, y + 6)])}" fill="{c if n % 2 else mix(c, l, .5)}"/>'
            y += 6.6; x += .25; n += 1
        return "", ad + f'<rect x="{x - 3.4:.1f}" y="{y:.1f}" width="6.8" height="3" rx="1.2" fill="#c8282f"/><path d="{d([(x - 2.8, y + 2.6, 1), (x - 4, y + 9), (x, y + 14.5), (x + 3.6, y + 9), (x + 2.8, y + 2.6, 1)])}" fill="{c}"/>'
    if kind == "chino":
        import random
        rnd = random.Random(4)
        circ = [Point(120, 36).buffer(24)]
        for k in range(26):
            a = math.radians(160 + k * 220 / 25)
            circ.append(Point(120 + 26 * math.cos(a), 42 + 26 * math.sin(a)).buffer(6.8 + rnd.random() * 2.4))
        fr = [Point(120 + 17.5 * math.cos(math.radians(a)), 42 + 17 * math.sin(math.radians(a))).buffer(5.2) for a in range(190, 352, 13)]
        ad = f'<path d="{pd(unary_union(fr))}" fill="{c}"/>'
        for a in range(200, 345, 24):
            x = 120 + 24 * math.cos(math.radians(a)); y = 40 + 23 * math.sin(math.radians(a))
            ad += f'<path d="{lens([(x - 3, y + 1), (x, y - 2), (x + 3, y + 1)], 1.1)}" fill="{l}" opacity=".7"/>'
        return f'<path d="{pd(unary_union(circ))}" fill="{c}"/>', ad
    if kind == "coleta":
        atras = f'<path d="{d([(132, 12, 1), (146, 10), (157, 22), (160, 44), (156, 70), (149, 92), (147, 74), (148.5, 54), (144, 36), (134, 24, 1)])}" fill="{c}"/><path d="{lens([(142, 16), (153, 34), (153, 62), (150, 84)], 1.6)}" fill="{l}" opacity=".7"/>'
        return atras, base + f'<path d="{d([(130, 12), (136, 14), (137, 21), (131, 21)])}" fill="#c8282f"/>'
    raise ValueError(kind)


def svg(body, box=(0, 0, 240, 460), bg=None, w=600, defs=""):
    x, y, ww, hh = box
    r = f'<rect x="{x}" y="{y}" width="{ww}" height="{hh}" fill="{bg}"/>' if bg else ""
    return f'<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" viewBox="{x} {y} {ww} {hh}" width="{w}" height="{w * hh / ww:.0f}"><defs>{defs}</defs>{r}{body}</svg>'
