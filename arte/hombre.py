"""Diseños de hombre: misma técnica con otra figura base."""
import importlib.util, os, sys
_d = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, _d)


def _copia(nombre, archivo):
    sp = importlib.util.spec_from_file_location(nombre, os.path.join(_d, archivo)); m = importlib.util.module_from_spec(sp); sp.loader.exec_module(m)
    return m


_f = _copia("figura_h", "figura.py")
_f.TORSO = [(120, 62), (128.8, 64), (128.6, 76), (131.2, 83.4), (141, 88.4), (155, 92.2), (162.6, 98.5), (161, 112), (155.8, 124),
            (155.4, 140), (151.4, 158), (148.4, 176), (148.6, 190), (150.8, 206), (151.8, 222), (151.2, 238), (150.4, 250), (120, 250, 1)]
_f.PIERNA = [(120.4, 232, 1), (151.4, 232, 1), (150.8, 250), (148.6, 278), (145, 304), (142.8, 326), (143.8, 347), (142, 373), (137.2, 402), (135.4, 421, 1),
             (127.2, 421, 1), (127.4, 402), (125.8, 373), (125, 346), (126.8, 322), (125.4, 295), (122.6, 262)]
_f.PIE = [(126.8, 418, 1), (125.6, 430), (125.4, 441), (129.6, 449), (135.6, 446.5), (137, 438), (136.4, 428), (135.2, 418, 1)]
_f.CARA = [(120, 20.6), (130, 22.4), (137.6, 30.6), (138.8, 43), (137.8, 54), (134.4, 63.6), (127.2, 71), (120, 72.6)]
_f.BRAZO = [(156.2, 103), (163, 130), (167.8, 160), (170.8, 188), (172.8, 211)]
_f.BRAZO_W = [(0, 6.4), (.06, 8.4), (.14, 9.0), (.3, 8.1), (.5, 6.5), (.62, 6.9), (.8, 5.7), (1, 4.1)]
_f.MANO = [(168.9, 206), (167.8, 215), (167.4, 223), (168.2, 233), (170.2, 241), (172.2, 244.6), (174.4, 241), (175.8, 232), (177.2, 221), (177, 213), (176.6, 206)]
_f.PULGAR = [(169, 211), (166, 217), (164.4, 224), (165.6, 228.5), (167.8, 225), (169.6, 218)]
_f.ARRIBA = [(83.8, 103), (74.6, 128), (64.8, 154)]
_f.ARRIBA_W = [(0, 6.4), (.12, 8.4), (.26, 8.9), (.6, 7.4), (1, 6)]
_f.ABAJO = [(64.8, 153), (74, 174), (91, 193), (106, 200)]
_f.ABAJO_W = [(0, 6), (.3, 6.5), (.7, 5.2), (1, 4.2)]
_f.HOMBRO = ([8.6, 11.2, 21, 35, 40, 42.6], [76, 83.4, 88.4, 92.2, 95, 98.5])
_f.CAP = (155.0, 102.8, 8.4); _f.CODO_C = (65.4, 153.4, 6.1); _f.SISA_X = 26


def rasgos_h(sh, piel, barba, c):
    from trazo import lens, d, CX, mix
    ink = "#3a1a18"; r = ""
    if barba == "barba":
        r += f'<path d="{d([(101.4, 47, 1), (102.4, 56), (105.8, 65), (112.6, 73), (120, 75.4), (127.4, 73), (134.2, 65), (137.6, 56), (138.6, 47, 1), (135.4, 55), (130.6, 58.4), (125, 56.6), (120, 57.6), (115, 56.6), (109.4, 58.4), (104.6, 55)])}" fill="{c}"/>'
    if barba == "sombra":
        r += f'<path d="{d([(102, 50, 1), (103, 57), (106, 65), (112.8, 71), (120, 72.6), (127.2, 71), (134, 65), (137, 57), (138, 50, 1), (134, 57), (127, 59), (120, 58.4), (113, 59), (106, 57)])}" fill="{c}" opacity=".28"/>'
    for m in (1, -1):
        X = lambda x: CX + m * x
        r += f'<path d="{lens([(X(4), 41.4), (X(8.4), 39.6), (X(13.2), 41.6)], 2.1, .6)}" fill="{ink}"/>'
        r += f'<path d="{lens([(X(4.8), 47.4), (X(8.4), 48.8), (X(12.2), 47.2)], 1.3, .6)}" fill="{ink}"/>'
    r += f'<path d="{lens([(121, 48), (122.8, 55), (119.2, 57)], 1.1)}" fill="{sh}"/>'
    if barba in ("barba", "bigote"):
        r += f'<path d="{d([(111.6, 61.6, 1), (116, 58.6), (120, 59.6), (124, 58.6), (128.4, 61.6, 1), (124, 61.4), (120, 61.2), (116, 61.4)])}" fill="{c}"/>'
    return r + f'<path d="{d([(115, 62.8, 1), (118.2, 62), (120, 62.5), (121.8, 62), (125, 62.8, 1), (122.4, 65), (120, 65.4), (117.6, 65)])}" fill="{mix(piel, "#8e2f2f", .5)}"/>'


def pelo_h(kind, c):
    from trazo import d, lens, light, pd, CX
    from shapely.geometry import Point
    from shapely.ops import unary_union
    import math
    l = light(c, .18)
    if kind == "corto":
        f = d([(120, 14), (131, 15), (140, 22), (142, 34), (141, 47, 1), (138.4, 40), (136.6, 32.5), (130, 30), (120, 31.5), (110, 30), (103.4, 32.5), (101.6, 40), (99, 47, 1), (98, 34), (100, 22), (109, 15)])
        return "", f'<path d="{f}" fill="{c}"/><path d="{lens([(107, 20), (120, 17.6), (133, 21)], 1.6)}" fill="{l}" opacity=".7"/>'
    if kind == "lado":
        f = d([(110, 18), (122, 11.6), (136, 14), (143, 24), (142.6, 36), (141, 47, 1), (138.6, 39), (136, 31, 1), (126, 32), (114, 28.6), (107, 24.6, 1), (103, 32), (101.6, 40), (99, 47, 1), (97.8, 35), (100, 25)])
        return "", f'<path d="{f}" fill="{c}"/><path d="{lens([(108, 23.6), (120, 17), (136, 18)], 1.6)}" fill="{l}" opacity=".7"/><path d="{lens([(112, 25.6), (124, 22), (138, 24)], 1.3)}" fill="{l}" opacity=".6"/>'
    if kind == "rizo":
        g = unary_union([Point(120 + 17 * math.cos(math.radians(a)), 30 + 12.6 * math.sin(math.radians(a))).buffer(6.6) for a in range(178, 364, 17)] + [Point(120, 22).buffer(11), Point(108, 24).buffer(7), Point(132, 24).buffer(7)])
        g = g.union(unary_union([Point(x, y).buffer(3.6) for x, y in ((101.4, 38), (138.6, 38))]))
        return "", f'<path d="{pd(g)}" fill="{c}"/>' + "".join(f'<path d="{lens([(x - 3, y + 1), (x, y - 1.8), (x + 3, y + 1)], 1.1)}" fill="{l}" opacity=".7"/>' for x, y in ((107, 20), (117, 15.6), (128, 17), (134, 25), (112, 27), (124, 25)))
    if kind == "rapado":
        f = d([(120, 17.4), (131, 19), (139, 27), (140, 40), (139, 47, 1), (137.4, 39), (134, 31), (127, 28.4), (120, 28), (113, 28.4), (106, 31), (102.6, 39), (101, 47, 1), (100, 40), (101, 27), (109, 19)])
        return "", f'<path d="{f}" fill="{c}"/>'
    if kind == "chongo":
        f = pelo_h("corto", c)[1]
        return f'<path d="{d([(120, 2), (129, 4), (131.4, 11), (127, 17), (120, 18), (113, 17), (108.6, 11), (111, 4)])}" fill="{c}"/>', f
    raise ValueError(kind)


class FiguraH(_f.Figura):
    def __init__(self, piel="canela", pelo="negro", peinado="corto", zapatos="#241314", tipo="zapato", barba=None):
        super().__init__(piel, pelo, peinado, zapatos, tipo); self.barba = barba

    def rasgos(self):
        return rasgos_h(self.sh, self.s, self.barba, self.h)

    def calzado(self):
        from trazo import d, light, dark, CX
        c = self.zapatos; z = ""
        for m in (1, -1):
            f = lambda P: d([(CX + m * (p[0] - CX), *p[1:]) for p in P])
            alto = 423 if self.tipo != "zapato" else 429
            z += f'<path d="{f([(125.8, alto, 1), (130.8, alto + 2), (136, alto, 1), (138.8, 437), (138.6, 448, 1), (124.6, 448, 1), (124.4, 437)])}" fill="{c}"/>'
            z += f'<path d="{f([(124.2, 446.8, 1), (139, 446.8, 1), (139, 451.4, 1), (124.2, 451.4, 1)])}" fill="{"#f6f1ea" if self.tipo == "tenis" else dark(c, .55)}"/>'
            if self.tipo == "tenis":
                z += "".join(f'<path d="{f([(128, y, 1), (134.4, y + .6, 1), (134.4, y + 1.8, 1), (128, y + 1.2, 1)])}" fill="#f6f1ea"/>' for y in (430, 434, 438))
        return z


_f.pelo = pelo_h
_ant = sys.modules.get("figura"); sys.modules["figura"] = _f
_p = _copia("prendas_h", "prendas.py")
if _ant is not None:
    sys.modules["figura"] = _ant
else:
    del sys.modules["figura"]
_p.SISA = dict(x=42.0, y=97.4, mx=40.0, my=111.0, ax=36.4, ay=126.5); _p.COPA = (155.4, 103.0); _p.CODO = (65.4, 153.2)
globals().update({k: v for k, v in vars(_p).items() if not k.startswith("__")})
Figura = FiguraH

ENTERO = (14, 0, 212, 460); ARRIBA_BOX = (32, -4, 176, 256); ABAJO_BOX = (24, 58, 192, 402)
D = {}
BLANCO = Tela("#f8f4ee"); NEGRO = Tela("#2b2430"); MEZCLILLA = Tela("#3f5b86"); MARINO = Tela("#33407a")
TOP = [None]


def diseno(id, fondo, box):
    def w(f):
        D[id] = (f, fondo, box); return f
    return w


def base(half):
    return poly(sym(half))


def playera(L, T=BLANCO, hasta=176):
    g = base(escote("redondo", 93, 12.5) + hombro_linea(12.5, 41) + sisa_manga() + lados([140, 158, hasta], lambda y: 2.2 - max(0, y - 150) * .09 if hasta < 190 else 2.2) + [(CX, hasta + 2)])
    TOP[0] = g
    ex = doblez([(CX - 32, 156), (CX - 18, 161), (CX - 6, 157)], T, 2.8, .4) + doblez([(CX + 28, 168), (CX + 14, 172), (CX + 1, 169)], T, 2.6, .4) + linea([(CX - 14.6, 86), (CX - 11.4, 93.6), (CX, 97), (CX + 11.4, 93.6), (CX + 14.6, 86)], T.dk, .8, .8)
    ms = [manga(m, .30, [(0, 11), (.5, 11.6), (1, 12)], 10.2) for m in "id"]
    TOP[0] = unary_union([g, *ms])
    return "".join(prenda(L, x, T, 4) for x in ms) + prenda(L, g, T, 5, extra=ex)


def cinturon(y=166.4, w=28.6, c="#6b4226"):
    T = Tela(c)
    return f'<path d="{d([(CX - w, y, 1), (CX, y + 2), (CX + w, y, 1), (CX + w + .6, y + 6.4, 1), (CX, y + 8.4), (CX - w - .6, y + 6.4, 1)])}" fill="{c}"/><rect x="{CX - 4}" y="{y + 1}" width="8" height="7.2" rx="1.2" fill="none" stroke="#e0bd6b" stroke-width="1.5"/>'


def pretina_h(L, T, y=165, w=28.4, alto=7.4):
    g = poly([(CX - w, y, 1), (CX, y + 2), (CX + w, y, 1), (CX + w + .5, y + alto, 1), (CX, y + alto + 2), (CX - w - .5, y + alto, 1)])
    return prenda(L, g, T, 3) + linea([(CX - w - .5, y + alto), (CX, y + alto + 2), (CX + w + .5, y + alto)], T.dk2, .8, .8)


def pantalon_h(L, T, r, extra="", bolsillo=True, bragueta=True, yc=240):
    g = poly(r + [mir(p) for p in reversed(r[1:-1])])
    ex = linea([(CX, 172), (CX, yc)], T.dk2, 1, .9) + doblez([(CX, yc), (CX - 9, yc - 5), (CX - 21, yc - 12)], T, 3, .55) + doblez([(CX, yc), (CX + 9, yc - 5), (CX + 21, yc - 12)], T, 3, .55)
    if bragueta:
        ex += linea([(CX + 5.4, 175), (CX + 5.4, 208), (CX, 219)], T.dk, .8, .9)
    if bolsillo:
        ex += "".join(linea([(CX + m * 22.4, 174), (CX + m * 28.6, 199)], T.dk2, 1, .9) for m in (1, -1))
    return g, prenda(L, g, T, 5.4, extra=ex + extra)


def contorno(fuera, dentro, y1, rod=None, cad=1.4, yc=240):
    r = [(CX, 174), (CX + 28.6, 172, 1)] + [(CX + media(y) + cad, y) for y in (188, 204, 220)]
    if rod:
        r += [(CX + rod[1], rod[0])]
    r += [(CX + fuera, y1, 1), (CX + (fuera + dentro) / 2, y1 + 2.4), (CX + dentro, y1, 1)]
    if rod:
        r += [(CX + rod[2], rod[0])]
    return r + [(CX + 1, yc + 14), (CX, yc, 1)]


@diseno("pantalon_dos_pinzas", "#ffd32e", ABAJO_BOX)
def _(L):
    F = Figura("canela", "negro", "lado", "#4a2a20"); T = Tela("#3a3944")
    ex = "".join(doblez([(CX + m * x, 173), (CX + m * (x + 1.4), 186), (CX + m * (x + 3), 204)], T, 2.4, 1) for m in (1, -1) for x in (11, 18)) + "".join(linea([(CX + m * 12, 176), (CX + m * 19, 250), (CX + m * 21, 330), (CX + m * 20, 432)], T.lt, .8, .5) + doblez([(CX + m * 28, 220), (CX + m * 31, 320), (CX + m * 30, 430)], T, 4.6, .6) for m in (1, -1)) + doblez([(CX - 30, 212), (CX - 31, 300), (CX - 33, 420)], T, 4, .4, .5, True)
    g, p = pantalon_h(L, T, contorno(37, 4.4, 434, (326, 37, 3.4), 2.6), ex)
    return F.atras() + F.cuerpo(False) + F.calzado() + playera(L, BLANCO) + p + pretina_h(L, T) + cinturon() + F.brazo(TOP[0]) + F.cabeza()


@diseno("pantalon_una_pinza", "#1f6f74", ABAJO_BOX)
def _(L):
    F = Figura("morena", "negro", "corto", "#6b4226", barba="barba"); T = Tela("#efe3d0")
    ex = "".join(doblez([(CX + m * 14, 173), (CX + m * 15.4, 186), (CX + m * 17, 204)], T, 2.4, 1) + linea([(CX + m * 14, 176), (CX + m * 18, 250), (CX + m * 17.4, 330), (CX + m * 15.6, 426)], T.dk, .9, .9) + doblez([(CX + m * 26, 226), (CX + m * 25, 320), (CX + m * 21, 420)], T, 4, .5) for m in (1, -1))
    g, p = pantalon_h(L, T, contorno(24.6, 6.4, 428, (326, 29.4, 4.6), 2), ex)
    return F.atras() + F.cuerpo(False) + F.calzado() + playera(L, MARINO) + p + pretina_h(L, T) + cinturon() + F.brazo(TOP[0]) + F.cabeza()


@diseno("pantalon_barril", "#f2635a", ABAJO_BOX)
def _(L):
    F = Figura("oscura", "negro", "rizo", "#f8f4ee", "tenis"); T = Tela("#8d8f99", "rayitas", "#d9dbe2")
    r = [(CX, 174), (CX + 28.6, 172, 1)] + [(CX + media(y) + 3, y) for y in (188, 204)] + [(CX + 42, 240), (CX + 47.6, 290), (CX + 46, 346), (CX + 37, 400), (CX + 28, 430, 1), (CX + 17, 432.6), (CX + 6, 430, 1), (CX + 5, 390), (CX + 3.6, 326), (CX + 1, 254), (CX, 240, 1)]
    ex = "".join(doblez([(CX + m * 19, 173), (CX + m * 26, 200), (CX + m * 31, 236)], T, 4, .9) + doblez([(CX + m * 37, 240), (CX + m * 41, 300), (CX + m * 34, 380)], T, 5, .6) + doblez([(CX + m * 12, 250), (CX + m * 17, 330), (CX + m * 14, 424)], T, 4, .45) + doblez([(CX + m * 30, 346), (CX + m * 22, 356), (CX + m * 10, 352)], T, 3, .5) for m in (1, -1))
    g, p = pantalon_h(L, T, r, ex)
    return F.atras() + F.cuerpo(False) + F.calzado() + playera(L, NEGRO) + p + pretina_h(L, T) + botones_h(CX, [171]) + F.brazo(TOP[0]) + F.cabeza()


def botones_h(x, ys, c="#fff8ee", r=1.5):
    return "".join(f'<circle cx="{x}" cy="{y}" r="{r}" fill="{c}"/><circle cx="{x}" cy="{y}" r="{r * .35}" fill="#241314" opacity=".45"/>' for y in ys)


@diseno("pantalon_recto", "#bcd3f2", ABAJO_BOX)
def _(L):
    F = Figura("clara", "cafe", "lado", "#6b4226", barba="sombra"); T = Tela("#b3935f")
    ex = "".join(linea([(CX + m * 14, 190), (CX + m * 17, 250), (CX + m * 17, 330), (CX + m * 16, 426)], T.dk, .9, .7) + doblez([(CX + m * 25, 226), (CX + m * 25, 320), (CX + m * 23, 420)], T, 4, .5) + doblez([(CX + m * 24, 324), (CX + m * 16, 330), (CX + m * 7, 326)], T, 2.6, .5) for m in (1, -1))
    g, p = pantalon_h(L, T, contorno(25.6, 6, 430, (326, 26.4, 5), 1.2), ex)
    return F.atras() + F.cuerpo(False) + F.calzado() + playera(L, BLANCO) + p + pretina_h(L, T) + cinturon() + F.brazo(TOP[0]) + F.cabeza()


def resorte_h(L, T):
    g = poly([(CX - 27.8, 163.6, 1), (CX, 165.6), (CX + 27.8, 163.6, 1), (CX + 29, 173.6, 1), (CX, 175.6), (CX - 29, 173.6, 1)])
    c = linea([(CX - 1, 172), (CX - 8, 186), (CX - 7, 202)], "#fff8ee", 1.8) + linea([(CX + 1, 172), (CX + 7, 188), (CX + 5, 206)], "#fff8ee", 1.8) + f'<circle cx="{CX}" cy="172" r="2.1" fill="#fff8ee"/>'
    return prenda(L, g, T, 3, extra="".join(linea([(CX + x, 162), (CX + x * 1.03, 176)], T.dk, .9, .9) for x in range(-26, 27, 4))) + c


@diseno("pantalon_resorte", "#ffcfb3", ABAJO_BOX)
def _(L):
    F = Figura("morena", "negro", "chongo", "#f8f4ee", "tenis", barba="barba"); T = Tela("#6f7a4c")
    ex = "".join(doblez([(CX + m * 14, 178), (CX + m * 20, 230), (CX + m * 20, 300)], T, 4.6, .5) + doblez([(CX + m * 25, 240), (CX + m * 25, 320), (CX + m * 21, 410)], T, 4.4, .55) + doblez([(CX + m * 25, 330), (CX + m * 17, 338), (CX + m * 7, 333)], T, 3.4, .55) + doblez([(CX + m * 22, 396), (CX + m * 14, 403), (CX + m * 7, 399)], T, 3, .5) for m in (1, -1))
    g, p = pantalon_h(L, T, contorno(23, 6.4, 428, (326, 29.6, 4.2), 2.6), ex, bragueta=False)
    return F.atras() + F.cuerpo(False) + F.calzado() + playera(L, Tela("#f0e0c4")) + p + resorte_h(L, T) + F.brazo(TOP[0]) + F.cabeza()


@diseno("bermuda_pinza", "#f5a524", ABAJO_BOX)
def _(L):
    F = Figura("canela", "negro", "rizo", "#f8f4ee", "tenis"); T = Tela("#33407a")
    r = [(CX, 174), (CX + 28.6, 172, 1)] + [(CX + media(y) + 2, y) for y in (188, 204, 220)] + [(CX + 35.4, 262), (CX + 36.4, 308, 1), (CX + 20, 311.4), (CX + 3.6, 308, 1), (CX + 1, 254), (CX, 240, 1)]
    ex = "".join(doblez([(CX + m * 14, 173), (CX + m * 15.4, 186), (CX + m * 17, 206)], T, 2.4, 1) + linea([(CX + m * 14, 176), (CX + m * 18.6, 250), (CX + m * 20, 310)], T.lt, .8, .5) + doblez([(CX + m * 27, 214), (CX + m * 29, 262), (CX + m * 29, 310)], T, 4.4, .6) + linea([(CX + m * 3.6, 303), (CX + m * 20, 306.4), (CX + m * 36, 303)], T.lt, .8, .9, "2.4 1.8") for m in (1, -1))
    g, p = pantalon_h(L, T, r, ex)
    return F.atras() + F.cuerpo() + F.sombra(g, 8) + playera(L, BLANCO) + p + pretina_h(L, T) + cinturon() + F.brazo(TOP[0]) + F.cabeza()


@diseno("short_resorte_hombre", "#bfe3d3", ABAJO_BOX)
def _(L):
    F = Figura("oscura", "negro", "rapado", "#c8282f", "tenis"); T = Tela("#6b6b78")
    r = [(CX, 174), (CX + 28.6, 172, 1)] + [(CX + media(y) + 2.8, y) for y in (188, 204, 220)] + [(CX + 39, 250), (CX + 41.6, 284, 1), (CX + 22, 287.6), (CX + 3.6, 282, 1), (CX + 1, 252), (CX, 240, 1)]
    ex = "".join(doblez([(CX + m * 14, 178), (CX + m * 20, 226), (CX + m * 22, 286)], T, 4.6, .55, .7) + doblez([(CX + m * 25, 206), (CX + m * 31, 246), (CX + m * 34, 284)], T, 4, .55, .7) + linea([(CX + m * 3.6, 277.6), (CX + m * 22, 283), (CX + m * 41, 279.4)], T.lt, .8, .9, "2.4 1.8") for m in (1, -1))
    g, p = pantalon_h(L, T, r, ex, bragueta=False)
    return F.atras() + F.cuerpo() + F.sombra(g, 8) + playera(L, Tela("#f6c443")) + p + resorte_h(L, T) + F.brazo(TOP[0]) + F.cabeza()


def pantalon_liso(L, T):
    g, p = pantalon_h(L, T, contorno(25, 6, 430, (326, 27, 5), 1.2))
    return p


def camisa_abajo(L, T, larga=True):
    """Camisa de vestir debajo del chaleco."""
    g = base([(CX, 106, 1), (CX + 10.6, 80.6, 1)] + hombro_linea(11, 41) + sisa_manga() + lados([140, 158, 176], lambda y: 2) + [(CX, 178)])
    TOP[0] = g
    mg = "".join(prenda(L, manga_larga(m, 2.4, 2.4, copa=10.2), T, 4) for m in "id") + doblez([(163, 124), (168.6, 134), (167.4, 150)], T, 2.8, .5) + doblez([(76, 130), (68, 142), (63, 156)], T, 2.8, .5)
    cu = "".join(f'<path d="{d([(CX + m * .4, 98, 1), (CX + m * 9.8, 77.6, 1), (CX + m * 19, 87.6, 1), (CX + m * 13.4, 106, 1)])}" fill="{T.lt}"/>' + linea([(CX + m * .4, 98, 1), (CX + m * 13.4, 106, 1), (CX + m * 19, 87.6, 1)], T.dk, .9) for m in (1, -1))
    return mg + prenda(L, g, T, 5, extra=linea([(CX, 100), (CX, 178)], T.dk, .9)), cu


@diseno("chaleco_clasico", "#fbc0d2", ARRIBA_BOX)
def _(L):
    F = Figura("canela", "negro", "lado", barba="bigote"); T = Tela("#2d3a6e")
    cam, cu = camisa_abajo(L, BLANCO)
    g = base([(CX, 138, 1), (CX + 11, 112), (CX + 17, hombro(17) - 1.4, 1)] + hombro_linea(18, 34) + [(CX + 35, hombro(35) - 1.4, 1), (CX + 32.4, 108), (CX + 33.6, 122), (CX + 37.6, 132, 1)] + lados([146, 160, 176], lambda y: 2.8) + [(CX + 32.6, 196, 1), (CX + 15, 210, 1), (CX, 197, 1)])
    ex = "".join(doblez([(CX + m * 17, 146), (CX + m * 16, 170), (CX + m * 17, 196)], T, 1.8, .9) + f'<path d="{d([(CX + m * 13, 180, 1), (CX + m * 27, 177, 1), (CX + m * 27.6, 181.4, 1), (CX + m * 13.4, 184.4, 1)])}" fill="{T.dk2}"/>' for m in (1, -1)) + linea([(CX, 138), (CX, 198)], T.dk2, 1.2) + f'<path d="{d([(CX + 14, 142, 1), (CX + 26, 139, 1), (CX + 26.4, 142.8, 1), (CX + 14.4, 145.8, 1)])}" fill="{T.dk2}"/>'
    ex += doblez([(CX - 30, 132), (CX - 29, 150), (CX - 25, 170)], T, 4, .45, .5, True) + linea([(CX - 18, 88), (CX - 12, 112), (CX, 140), (CX + 12, 112), (CX + 18, 88)], T.lt, .7, .7, "2.2 1.7")
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, Tela("#8d8f99")) + F.brazo() + cam + cu + prenda(L, g, T, 6, extra=ex) + botones_h(CX + 2.8, [144, 156, 168, 180, 191], "#e8d9b8", 1.7) + F.cabeza()


@diseno("chaleco_cruzado", "#ffd32e", ARRIBA_BOX)
def _(L):
    F = Figura("oscura", "negro", "rizo", barba="sombra"); T = Tela("#5a5f6e", "rayitas", "#868c9c")
    cam, cu = camisa_abajo(L, Tela("#d7e4f2"))
    g = base([(CX, 132, 1), (CX + 11, 108), (CX + 17, hombro(17) - 1.4, 1)] + hombro_linea(18, 34) + [(CX + 35, hombro(35) - 1.4, 1), (CX + 32.4, 108), (CX + 33.6, 122), (CX + 37.6, 132, 1)] + lados([146, 160, 176], lambda y: 2.8) + [(CX + 33, 200, 1), (CX, 203)])
    ex = doblez([(CX + 17, 90), (CX + 5, 118), (CX - 13, 146), (CX - 13, 203)], T, 1.6, 1) + linea([(CX + 17, 90), (CX + 6, 116), (CX - 13, 143), (CX - 13, 204)], T.dk2, 1.3) + "".join(doblez([(CX + m * 24, 146), (CX + m * 22, 170), (CX + m * 23, 198)], T, 1.8, .9) for m in (1, -1))
    ex += "".join(f'<path d="{d([(CX + m * 18, 181, 1), (CX + m * 30, 178.6, 1), (CX + m * 30.4, 182.6, 1), (CX + m * 18.4, 185, 1)])}" fill="{T.dk2}"/>' for m in (1, -1))
    b = "".join(botones_h(CX + x, [148, 163, 178], "#241f2a", 2) for x in (-8.6, 9.6))
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, Tela("#5a5f6e")) + F.brazo() + cam + cu + prenda(L, g, T, 6, extra=ex) + b + F.cabeza()


@diseno("chaleco_trabajo", "#ffcfb3", ARRIBA_BOX)
def _(L):
    F = Figura("clara", "cobre", "chongo", barba="barba"); T = Tela("#446a94"); hilo = "#f0b46a"
    g = base([(CX, 116, 1), (CX + 10, 98), (CX + 15, hombro(15) - 1.4, 1)] + hombro_linea(16, 37) + [(CX + 38, hombro(38) - 1.6, 1), (CX + 35.4, 108), (CX + 36, 122), (CX + 39, 134, 1), (CX + 37, 170), (CX + 37.4, 214, 1), (CX, 217)])
    ex = linea([(CX, 116), (CX, 217)], T.dk2, 1.3) + "".join(linea([(CX + m * 3, 120), (CX + m * 3, 217)], hilo, .8, .9, "2.4 1.7") + linea([(CX + m * 10, 174, 1), (CX + m * 31, 173, 1), (CX + m * 31, 204, 1), (CX + m * 10, 205, 1), (CX + m * 10, 174, 1)], T.dk2, 1.1) + linea([(CX + m * 12, 180), (CX + m * 29.4, 179)], hilo, .8, .9, "2.4 1.7") + linea([(CX + m * 14, 128, 1), (CX + m * 29, 127, 1), (CX + m * 29, 145, 1), (CX + m * 21.5, 149, 1), (CX + m * 14, 146, 1), (CX + m * 14, 128, 1)], T.dk2, 1.1) for m in (1, -1)) + linea([(CX - 38, 209), (CX, 212), (CX + 38, 209)], hilo, .8, .9, "2.4 1.7")
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, Tela("#b3935f")) + F.brazo() + playera(L, BLANCO) + prenda(L, g, T, 6, extra=ex) + botones_h(CX + .4, [126, 146, 166, 186, 206], "#e0bd6b", 1.7) + F.cabeza()


@diseno("playera_basica", "#f2635a", ARRIBA_BOX)
def _(L):
    F = Figura("morena", "negro", "rapado", barba="barba"); T = Tela("#fbf7f0")
    g = base(escote("redondo", 93, 12.5) + hombro_linea(12.5, 41) + sisa_manga() + [(CX + 37, 150), (CX + 35.6, 180), (CX + 37, 214, 1), (CX, 217)])
    ex = linea([(CX - 14.6, 85), (CX - 11.6, 93.6), (CX, 97.4), (CX + 11.6, 93.6), (CX + 14.6, 85)], T.dk, 1, .9) + linea([(CX - 38, 209.4), (CX, 212.4), (CX + 38, 209.4)], T.dk, .8, .9, "2.4 1.8")
    for a, b, c, w, o in [(-26, -24, -28, 5, .5), (20, 22, 24, 5, .55), (-2, -5, -3, 4.4, .4)]:
        ex += doblez([(CX + a, 146), (CX + b, 180), (CX + c, 216)], T, w, o)
    ex += doblez([(CX - 34, 128), (CX - 24, 138), (CX - 10, 140)], T, 3, .45) + doblez([(CX + 34, 128), (CX + 24, 138), (CX + 12, 140)], T, 3, .45)
    mg = "".join(prenda(L, manga(m, .31, [(0, 11.2), (.5, 12), (1, 12.6)], 10.4), T, 4) for m in "id")
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, MEZCLILLA) + F.brazo() + mg + prenda(L, g, T, 6, extra=ex) + F.cabeza()


@diseno("camisa_cubana", "#f5a524", ARRIBA_BOX)
def _(L):
    F = Figura("canela", "negro", "rizo", barba="bigote"); T = Tela("#1f6f74", "rayas", "#2f8a8c")
    g = base([(CX, 112, 1), (CX + 11.6, 80, 1)] + hombro_linea(12, 41) + sisa_manga() + [(CX + 39.4, 152), (CX + 39, 184), (CX + 40, 216, 1), (CX, 219)])
    ex = linea([(CX, 112), (CX, 220)], T.dk2, 1.2) + linea([(CX + 12, 130, 1), (CX + 28, 129, 1), (CX + 28, 146, 1), (CX + 20, 150, 1), (CX + 12, 147, 1), (CX + 12, 130, 1)], T.dk2, 1)
    for a, b, c, w, o in [(-28, -27, -30, 5.4, .55), (24, 25, 27, 5.4, .6), (-10, -12, -11, 4.4, .42)]:
        ex += doblez([(CX + a, 144), (CX + b, 180), (CX + c, 218)], T, w, o)
    mg = "".join(prenda(L, manga(m, .35, [(0, 11.4), (.5, 13), (1, 14)], 10.4), T, 4) for m in "id")
    Tc = Tela("#2f8a8c")
    cu = "".join(f'<path d="{d([(CX + m * .6, 114, 1), (CX + m * 11.4, 77.6, 1), (CX + m * 21.6, 88.6, 1), (CX + m * 22.6, 102, 1), (CX + m * 14, 103.6, 1), (CX + m * 16.4, 109, 1)])}" fill="{Tc.c}"/>' + linea([(CX + m * .6, 114, 1), (CX + m * 16.4, 109, 1), (CX + m * 14, 103.6, 1), (CX + m * 22.6, 102, 1), (CX + m * 21.6, 88.6, 1)], Tc.dk2, .9) for m in (1, -1))
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, Tela("#efe3d0")) + F.brazo() + mg + prenda(L, g, T, 6, extra=ex) + botones_h(CX, [124, 144, 164, 184, 204]) + cu + F.cabeza()


@diseno("camisa_manga_larga", "#d6c8f5", ARRIBA_BOX)
def _(L):
    F = Figura("clara", "cafe", "corto", barba="sombra"); T = Tela("#b9d0ea")
    g = base([(CX, 98, 1), (CX + 10.6, 80, 1)] + hombro_linea(11, 41) + sisa_manga() + [(CX + 36.6, 152), (CX + 34.6, 182), (CX + 35.6, 206), (CX + 27, 218), (CX + 12, 224), (CX, 224)])
    ex = f'<path d="M{CX - 4.4},90H{CX + 4.4}V230H{CX - 4.4}Z" fill="{T.lt}" opacity=".55"/>' + linea([(CX - 4.4, 98), (CX - 4.4, 226)], T.dk, .8) + linea([(CX + 4.4, 98), (CX + 4.4, 226)], T.dk, .8) + linea([(CX + 12, 128, 1), (CX + 28, 127, 1), (CX + 28, 144, 1), (CX + 20, 148, 1), (CX + 12, 145, 1), (CX + 12, 128, 1)], T.dk, 1)
    for a, b, c, w, o in [(-25, -23, -26, 5, .55), (21, 21, 25, 5, .6)]:
        ex += doblez([(CX + a, 146), (CX + b, 180), (CX + c, 216)], T, w, o)
    mg = "".join(prenda(L, manga_larga(m, 2.6, 2.8, copa=10.2), T, 4) for m in "id") + doblez([(163, 124), (168.8, 134), (167.6, 150)], T, 3, .55) + doblez([(76, 130), (68, 142), (63, 156)], T, 3, .55)
    puno = prenda(L, tube(corte_brazo(BRAZO, .865, .955), [(0, 8), (1, 7.8)]), T, 2)
    cu = "".join(f'<path d="{d([(CX + m * .4, 98, 1), (CX + m * 9.8, 77.6, 1), (CX + m * 19.6, 87.6, 1), (CX + m * 14, 107, 1)])}" fill="{T.lt}"/>' + linea([(CX + m * .4, 98, 1), (CX + m * 14, 107, 1), (CX + m * 19.6, 87.6, 1)], T.dk, .9) for m in (1, -1))
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, MARINO) + F.brazo() + mg + puno + prenda(L, g, T, 6, extra=ex) + botones_h(CX, [110, 130, 150, 170, 190, 210], "#ffffff") + cu + F.cabeza()



# ==================== MODELOS NUEVOS ====================

def puno_rib(L, T, m):
    g = tube(corte_brazo(BRAZO, .87, .965), [(0, 7.6), (1, 6.6)]) if m == "d" else tube(corte_brazo(ABAJO, .5, .75), [(0, 8), (1, 7)])
    return prenda(L, g, T, 2, extra="")


def costillas(T, y0, y1, w, paso=3.4, centro=CX):
    return "".join(linea([(centro + x, y0), (centro + x, y1)], T.dk, .8, .7) for x in np.arange(-w, w + .1, paso))


def sudadera_base(L, T, Tr=None, cuello=True, y1=206):
    Tr = Tr or T
    g = base(escote("redondo", 91, 13.5) + hombro_linea(13.5, 41) + sisa_manga() + [(CX + 40, 152), (CX + 40.6, 182), (CX + 38, y1, 1), (CX, y1 + 2.6)])
    ex = ""
    for a, b, c, w, o in [(-29, -29, -31, 5.6, .55), (25, 27, 27, 5.8, .6), (-8, -11, -8, 4.6, .4), (12, 13, 11, 4, .35)]:
        ex += doblez([(CX + a, 142), (CX + b, 174), (CX + c, y1 + 1)], T, w, o)
    ex += doblez([(CX - 37, 186), (CX - 24, 198), (CX - 6, 198)], T, 3.6, .5) + doblez([(CX + 37, 188), (CX + 22, 199), (CX + 6, 199)], T, 3.6, .5)
    mg = "".join(prenda(L, manga_larga(m, 4.2, 3.6, hasta=.93, copa=11), T, 4.6) for m in "id") + doblez([(165, 122), (172, 134), (170.6, 152)], T, 3.6, .6) + doblez([(74, 128), (65, 142), (60, 156)], T, 3.6, .6) + doblez([(176, 176), (170, 182), (164, 180)], T, 3, .5)
    fajo = poly([(CX - 38.4, y1 - .6, 1), (CX, y1 + 2), (CX + 38.4, y1 - .6, 1), (CX + 36.4, y1 + 11, 1), (CX, y1 + 13.6), (CX - 36.4, y1 + 11, 1)])
    s = mg + puno_rib(L, Tr, "d") + prenda(L, g, T, 6, extra=ex) + prenda(L, fajo, Tr, 5, extra=costillas(Tr, y1 - 3, y1 + 15, 38))
    if cuello:
        n = poly([(CX - 15, 83.6, 1), (CX - 12.4, 91), (CX, 95.4), (CX + 12.4, 91), (CX + 15, 83.6, 1), (CX + 10.6, 81.4, 1), (CX + 8.6, 87), (CX, 90), (CX - 8.6, 87), (CX - 10.6, 81.4, 1)])
        s += prenda(L, n, Tr, 2)
    return s


@diseno("sudadera", "#ffd32e", ARRIBA_BOX)
def _(L):
    F = Figura("clara", "miel", "lado", barba="barba"); T = Tela("#4b7f6a")
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, Tela("#efe3d0")) + F.brazo() + sudadera_base(L, T) + F.cabeza()


@diseno("sudadera_capucha", "#bcd3f2", ARRIBA_BOX)
def _(L):
    F = Figura("oscura", "negro", "rapado", barba="sombra"); T = Tela("#e0454c")
    atras = prenda(L, poly([(CX, 70), (CX + 14, 71), (CX + 25, 79), (CX + 27, 90), (CX + 18, 98), (CX, 101), (CX - 18, 98), (CX - 27, 90), (CX - 25, 79), (CX - 14, 71)]), Tela(dark(T.c, .25)), 4)
    cuerpo = sudadera_base(L, T, cuello=False)
    cap = "".join(prenda(L, poly([(CX + m * 1, 106, 1), (CX + m * 8, 94), (CX + m * 13, 80), (CX + m * 15, 70, 1), (CX + m * 24, 74), (CX + m * 29, 86), (CX + m * 22, 98), (CX + m * 11, 107), (CX + m * 2.4, 111, 1)]), T, 3) for m in (1, -1))
    cordon = linea([(CX - 7, 103), (CX - 9, 120), (CX - 8, 136)], "#fff8ee", 1.8) + linea([(CX + 7, 103), (CX + 8, 122), (CX + 6, 141)], "#fff8ee", 1.8)
    bolsa = linea([(CX - 17, 172, 1), (CX + 17, 172, 1), (CX + 27, 190, 1), (CX + 27, 205, 1), (CX - 27, 205, 1), (CX - 27, 190, 1), (CX - 17, 172, 1)], T.dk2, 1.2, .95)
    return F.atras() + atras + F.cuerpo(False) + pantalon_liso(L, Tela("#33353f")) + F.brazo() + cuerpo + bolsa + cap + cordon + F.cabeza()


@diseno("chamarra_bomber", "#f2635a", ARRIBA_BOX)
def _(L):
    F = Figura("canela", "negro", "corto", barba="bigote"); T = Tela("#59613f"); Tr = Tela("#3d4330")
    s = playera(L, BLANCO, 214)
    g = base([(CX, 98, 1), (CX + 11, 80, 1)] + hombro_linea(12, 41) + sisa_manga() + [(CX + 41.4, 152), (CX + 42, 180), (CX + 39, 200, 1), (CX, 202.6)])
    g = g.difference(poly([(CX - 9, 70, 1), (CX + 9, 70, 1), (CX + 4.6, 110), (CX + 6, 160), (CX + 7, 215, 1), (CX - 7, 215, 1), (CX - 6, 160), (CX - 4.6, 110)]))
    ex = "".join(linea([(CX + m * 8, 76), (CX + m * 4.4, 110), (CX + m * 5.8, 160), (CX + m * 6.8, 214)], "#e0bd6b", 1.8) + doblez([(CX + m * 30, 142), (CX + m * 31, 170), (CX + m * 31, 202)], T, 5.4, .6) + linea([(CX + m * 16, 182, 1), (CX + m * 28, 170, 1)], T.dk2, 2.4) for m in (1, -1)) + doblez([(CX - 18, 128), (CX - 20, 160), (CX - 17, 198)], T, 4.6, .45) + doblez([(CX + 17, 130), (CX + 19, 160), (CX + 16, 198)], T, 4.6, .5)
    mg = "".join(prenda(L, manga_larga(m, 5, 4.4, hasta=.93, copa=11.6), T, 5) for m in "id") + doblez([(165, 120), (173, 134), (171.6, 152)], T, 4, .65) + doblez([(74, 126), (64, 142), (59, 156)], T, 4, .65) + doblez([(178, 174), (171, 182), (164, 180)], T, 3.4, .55)
    fajo = poly([(CX + 6.4, 200.6, 1), (CX + 39.6, 199, 1), (CX + 37, 212, 1), (CX + 7, 214.4, 1)])
    f2 = affinity.scale(fajo, -1, 1, origin=(CX, 0))
    cu = "".join(prenda(L, poly([(CX + m * 5.4, 106, 1), (CX + m * 9.4, 92), (CX + m * 11.4, 78, 1), (CX + m * 19, 84, 1), (CX + m * 15.6, 97), (CX + m * 7.6, 110, 1)]), Tr, 2) for m in (1, -1))
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, NEGRO) + s + F.brazo() + mg + puno_rib(L, Tr, "d") + prenda(L, g, T, 6, extra=ex) + prenda(L, fajo, Tr, 4, extra=costillas(Tr, 196, 216, 40)) + prenda(L, f2, Tr, 4, extra=costillas(Tr, 196, 216, 40)) + cu + F.cabeza()


@diseno("guayabera", "#1f6f74", ARRIBA_BOX)
def _(L):
    F = Figura("morena", "negro", "lado", barba="bigote"); T = Tela("#fbf7ee")
    g = base([(CX, 102, 1), (CX + 11, 80, 1)] + hombro_linea(11, 41) + sisa_manga() + [(CX + 39, 152), (CX + 38.6, 184), (CX + 40, 221, 1), (CX, 224)])
    ex = linea([(CX, 102), (CX, 225)], T.dk2, 1)
    for m in (1, -1):
        for k in range(5):
            ex += linea([(CX + m * (14.6 + k * 2.5), 88), (CX + m * (14.8 + k * 2.5), 222)], T.dk, .8, .85)
        for y0, y1, a, b in [(124, 141, 10.5, 29.5), (178, 200, 10.5, 31.5)]:
            ex += f'<path d="{d([(CX + m * a, y0, 1), (CX + m * b, y0 - .8, 1), (CX + m * b, y1, 1), (CX + m * (a + b) / 2, y1 + 3, 1), (CX + m * a, y1, 1)])}" fill="{T.c}" stroke="{T.dk2}" stroke-width="1"/>' .replace("CX + m * (a + b) / 2", "") + f'<circle cx="{CX + m * (a + b) / 2}" cy="{y0 + 3.2}" r="1.2" fill="{T.dk2}"/>'
            for k in range(1, 4):
                ex += linea([(CX + m * (a + (b - a) * k / 4), y0 + 6), (CX + m * (a + (b - a) * k / 4), y1 - 1)], T.dk, .7, .7)
    ex += doblez([(CX - 35, 140), (CX - 34, 176), (CX - 36, 220)], T, 4.6, .55) + doblez([(CX + 33, 140), (CX + 33.6, 176), (CX + 34, 220)], T, 4.6, .6)
    mg = "".join(prenda(L, manga(m, .35, [(0, 11.4), (.5, 12.6), (1, 13.4)], 10.4), T, 4) for m in "id")
    cu = "".join(f'<path d="{d([(CX + m * .4, 102, 1), (CX + m * 10.2, 77.6, 1), (CX + m * 20, 87.8, 1), (CX + m * 14.6, 108, 1)])}" fill="{T.lt}"/>' + linea([(CX + m * .4, 102, 1), (CX + m * 14.6, 108, 1), (CX + m * 20, 87.8, 1)], T.dk2, .9) for m in (1, -1))
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, Tela("#6b4a34")) + F.brazo() + mg + prenda(L, g, T, 6, extra=ex) + botones_h(CX, [114, 134, 154, 174, 194, 212], "#e6d6ba", 1.6) + cu + F.cabeza()


@diseno("camisa_cuello_mao", "#ffcfb3", ARRIBA_BOX)
def _(L):
    F = Figura("clara", "cobre", "rizo", barba="sombra"); T = Tela("#8fb3a5")
    g = base([(CX, 100, 1), (CX + 10.4, 81, 1)] + hombro_linea(11, 41) + sisa_manga() + [(CX + 37.6, 152), (CX + 36, 184), (CX + 37, 208), (CX + 28, 219), (CX + 12, 225), (CX, 225)])
    ex = f'<path d="M{CX - 4.4},88H{CX + 4.4}V230H{CX - 4.4}Z" fill="{T.lt}" opacity=".45"/>' + linea([(CX - 4.4, 96), (CX - 4.4, 226)], T.dk, .9) + linea([(CX + 4.4, 96), (CX + 4.4, 226)], T.dk, .9)
    for a, b, c, w, o in [(-26, -24, -28, 5.4, .55), (21, 22, 26, 5.4, .6), (-12, -13, -13, 4, .35)]:
        ex += doblez([(CX + a, 146), (CX + b, 180), (CX + c, 216)], T, w, o)
    mg = "".join(prenda(L, manga(m, .60 if m == "d" else .5, [(0, 11), (.4, 10.8), (1, 10.4)], 10.4), T, 4) for m in "d")
    mi = prenda(L, unary_union([tube(ARRIBA, [(0, 7.5), (.14, 10.6), (.6, 10), (1, 8.8)]), tube(corte_brazo(ABAJO, 0, .3), [(0, 8.8), (1, 8.6)]), Point(*CODO).buffer(8.6), Point(240 - COPA[0], COPA[1]).buffer(10.4)]).buffer(2).buffer(-2).difference(nucleo()), T, 4)
    vu = prenda(L, tube(corte_brazo(BRAZO, .55, .62), [(0, 11), (1, 10.8)]), Tela(light(T.c, .2)), 2)
    cu = prenda(L, poly([(CX - 11.6, 78.4, 1), (CX - 5, 89), (CX - .6, 95.6, 1), (CX - .6, 101.6, 1), (CX - 8, 95), (CX - 14.6, 83.6, 1)]), T, 1.4) + prenda(L, poly([(CX + 11.6, 78.4, 1), (CX + 5, 89), (CX + .6, 95.6, 1), (CX + .6, 101.6, 1), (CX + 8, 95), (CX + 14.6, 83.6, 1)]), T, 1.4)
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, Tela("#efe3d0")) + F.brazo() + mi + mg + vu + prenda(L, g, T, 6, extra=ex) + botones_h(CX, [108, 128, 148, 168, 188, 208], "#f8f0e0") + cu + F.cabeza()


@diseno("sobrecamisa", "#d6c8f5", ARRIBA_BOX)
def _(L):
    F = Figura("oscura", "negro", "chongo", barba="barba"); T = Tela("#b5713f", "cuadros", "#5a2f1c")
    s = playera(L, BLANCO, 214)
    g = base([(CX, 98, 1), (CX + 11, 80, 1)] + hombro_linea(12, 41) + sisa_manga() + [(CX + 41, 152), (CX + 41, 184), (CX + 42, 226, 1), (CX, 229)])
    g = g.difference(poly([(CX - 9, 70, 1), (CX + 9, 70, 1), (CX + 7, 110), (CX + 8, 160), (CX + 10, 235, 1), (CX - 10, 235, 1), (CX - 8, 160), (CX - 7, 110)]))
    ex = ""
    for m in (1, -1):
        ex += linea([(CX + m * 14, 90), (CX + m * 13.6, 160), (CX + m * 15.6, 230)], T.dk2, 1, .8) + f'<path d="{d([(CX + m * 18, 126, 1), (CX + m * 34, 125, 1), (CX + m * 34, 147, 1), (CX + m * 26, 151, 1), (CX + m * 18, 148, 1)])}" fill="none" stroke="{T.dk2}" stroke-width="1.1"/><path d="{d([(CX + m * 17.4, 125, 1), (CX + m * 34.6, 124, 1), (CX + m * 34.6, 131, 1), (CX + m * 26, 134.4, 1), (CX + m * 17.4, 132, 1)])}" fill="{T.dk}"/>' + doblez([(CX + m * 32, 156), (CX + m * 32.4, 188), (CX + m * 34, 226)], T, 5, .6)
    mg = "".join(prenda(L, manga_larga(m, 4, 3.6, copa=11), T, 4.6) for m in "id") + doblez([(165, 122), (172, 134), (170.6, 152)], T, 3.4, .6) + doblez([(74, 128), (65, 142), (60, 156)], T, 3.4, .6)
    Tc = Tela("#8a4f2c")
    cu = "".join(f'<path d="{d([(CX + m * 7.4, 104, 1), (CX + m * 10.6, 77.4, 1), (CX + m * 21, 88, 1), (CX + m * 18, 108, 1)])}" fill="{Tc.c}"/>' + linea([(CX + m * 7.4, 104, 1), (CX + m * 18, 108, 1), (CX + m * 21, 88, 1)], Tc.dk2, .9) for m in (1, -1))
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, MEZCLILLA) + s + F.brazo() + mg + prenda(L, g, T, 6, extra=ex) + botones_h(CX + 10.6, [126, 148, 170, 192, 214], "#f0e0c4", 1.6) + cu + F.cabeza()


@diseno("playera_polo", "#bfe3d3", ARRIBA_BOX)
def _(L):
    F = Figura("canela", "cafe", "corto"); T = Tela("#33407a")
    g = base([(CX, 104, 1), (CX + 10.6, 80.6, 1)] + hombro_linea(11, 41) + sisa_manga() + [(CX + 36.4, 152), (CX + 34.6, 182), (CX + 36, 214, 1), (CX, 217)])
    ex = f'<path d="M{CX - 4},88H{CX + 4}V132H{CX - 4}Z" fill="{T.lt}" opacity=".35"/>' + linea([(CX - 4, 100, 1), (CX - 4, 132, 1), (CX + 4, 132, 1), (CX + 4, 100, 1)], T.dk2, 1.1) + linea([(CX - 37, 209.4), (CX, 212.4), (CX + 37, 209.4)], T.lt, .8, .8, "2.4 1.8")
    for a, b, c, w, o in [(-25, -23, -27, 5, .55), (20, 21, 23, 5, .6), (-2, -5, -3, 4.2, .42)]:
        ex += doblez([(CX + a, 146), (CX + b, 180), (CX + c, 216)], T, w, o)
    mg = "".join(prenda(L, manga(m, .30, [(0, 11), (.5, 11.4), (1, 11.6)], 10.2), T, 4) + prenda(L, punta(m, .315, 11.6, .026), Tela("#f2ead8"), 2) for m in "id")
    cu = "".join(f'<path d="{d([(CX + m * .6, 103, 1), (CX + m * 9.8, 77.8, 1), (CX + m * 19.6, 87.4, 1), (CX + m * 14.6, 105.6, 1)])}" fill="#f2ead8"/>' + linea([(CX + m * .6, 103, 1), (CX + m * 14.6, 105.6, 1), (CX + m * 19.6, 87.4, 1)], "#a99f8c", .9) for m in (1, -1))
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, Tela("#c9b48e")) + F.brazo() + mg + prenda(L, g, T, 6, extra=ex) + botones_h(CX, [110, 121], "#f2ead8") + cu + F.cabeza()


@diseno("playera_sin_manga", "#f5a524", ARRIBA_BOX)
def _(L):
    F = Figura("morena", "negro", "rizo"); T = Tela("#f6f1ea")
    half = [(CX, 108), (CX + 8, 104.6), (CX + 14.6, 94), (CX + 18, hombro(18) - 1.2, 1), (CX + 27.4, hombro(27.4) - 1.2, 1), (CX + 26.6, 106), (CX + 30, 121), (CX + 37, 132.4, 1), (CX + 36.4, 156), (CX + 35, 184), (CX + 36.4, 214, 1), (CX, 217)]
    g = base(half)
    ex = linea([(CX - 19.6, 88), (CX - 15.8, 97), (CX - 8.6, 107.6), (CX, 111.4), (CX + 8.6, 107.6), (CX + 15.8, 97), (CX + 19.6, 88)], T.dk, 1, .9) + "".join(linea([(CX + m * 25.6, 91), (CX + m * 24.6, 107), (CX + m * 28.6, 123), (CX + m * 36, 135)], T.dk, 1, .9) for m in (1, -1)) + linea([(CX - 37, 209.4), (CX, 212.4), (CX + 37, 209.4)], T.dk, .8, .9, "2.4 1.8")
    for a, b, c, w, o in [(-25, -23, -27, 5, .5), (20, 21, 23, 5, .55), (-2, -5, -3, 4.2, .4)]:
        ex += doblez([(CX + a, 146), (CX + b, 180), (CX + c, 216)], T, w, o)
    return F.atras() + F.cuerpo(False) + pantalon_liso(L, Tela("#6f7a4c")) + prenda(L, g, T, 6, extra=ex) + F.brazo(g, 180) + F.cabeza()


@diseno("pantalon_cargo", "#d6c8f5", ABAJO_BOX)
def _(L):
    F = Figura("clara", "negro", "corto", "#4a2a20", "tenis"); T = Tela("#8a8a5c")
    r = [(CX, 174), (CX + 28.6, 172, 1)] + [(CX + media(y) + 2.6, y) for y in (188, 204, 220)] + [(CX + 34, 262), (CX + 31.4, 326), (CX + 27.6, 430, 1), (CX + 17, 432.6), (CX + 6, 430, 1), (CX + 4, 326), (CX + 1, 254), (CX, 240, 1)]
    ex = "".join(doblez([(CX + m * 25, 226), (CX + m * 25, 262), (CX + m * 24, 290)], T, 4, .5) + doblez([(CX + m * 28, 342), (CX + m * 18, 350), (CX + m * 7, 345)], T, 3.2, .55) + doblez([(CX + m * 14, 250), (CX + m * 15.4, 320), (CX + m * 13, 420)], T, 4, .45) + doblez([(CX + m * 26, 398), (CX + m * 17, 405), (CX + m * 8, 401)], T, 3, .5) for m in (1, -1))
    g, p = pantalon_h(L, T, r, ex)
    bol = "".join(prenda(L, poly([(CX + m * 19, 274, 1), (CX + m * 36.6, 271, 1), (CX + m * 36.4, 305, 1), (CX + m * 18.6, 307, 1)]), T, 3) + f'<path d="{d([(CX + m * 19, 274, 1), (CX + m * 36.6, 271, 1), (CX + m * 36.4, 305, 1), (CX + m * 18.6, 307, 1)])}" fill="none" stroke="{T.dk2}" stroke-width="1.1"/><path d="{d([(CX + m * 18, 272, 1), (CX + m * 37.4, 268.6, 1), (CX + m * 37.4, 279, 1), (CX + m * 28, 283, 1), (CX + m * 18, 281.6, 1)])}" fill="{T.dk}"/><circle cx="{CX + m * 28}" cy="278" r="1.5" fill="#e8dcc0"/>' for m in (1, -1))
    return F.atras() + F.cuerpo(False) + F.calzado() + playera(L, NEGRO) + p + bol + pretina_h(L, T) + botones_h(CX, [170.6], "#e8dcc0") + F.brazo(TOP[0]) + F.cabeza()


@diseno("jogger", "#fbc0d2", ABAJO_BOX)
def _(L):
    F = Figura("oscura", "negro", "rizo", "#f8f4ee", "tenis"); T = Tela("#4f5b73")
    r = [(CX, 174), (CX + 28.6, 172, 1)] + [(CX + media(y) + 2.8, y) for y in (188, 204, 220)] + [(CX + 34.4, 260), (CX + 31, 326), (CX + 26, 386), (CX + 20.6, 414, 1), (CX + 14, 415.4), (CX + 6.6, 414, 1), (CX + 5, 380), (CX + 3.8, 326), (CX + 1, 254), (CX, 240, 1)]
    ex = "".join(doblez([(CX + m * 14, 178), (CX + m * 20, 230), (CX + m * 20, 300)], T, 4.6, .5) + doblez([(CX + m * 26, 240), (CX + m * 26, 320), (CX + m * 21, 400)], T, 4.6, .6) + doblez([(CX + m * 27, 334), (CX + m * 18, 342), (CX + m * 7, 337)], T, 3.4, .6) + doblez([(CX + m * 23, 388), (CX + m * 15, 396), (CX + m * 7, 391)], T, 3.4, .6) + "".join(doblez([(CX + m * x, 414), (CX + m * (x + .6), 405), (CX + m * (x + 1), 398)], T, 1.5, .7, .3) for x in (9, 12, 15, 18)) for m in (1, -1))
    g, p = pantalon_h(L, T, r, ex, bragueta=False)
    rib = "".join(prenda(L, poly([(CX + m * 6.8, 413.4, 1), (CX + m * 20.4, 413.4, 1), (CX + m * 18.8, 426, 1), (CX + m * 7.6, 426, 1)]), Tela(dark(T.c, .22)), 2, extra="".join(linea([(CX + m * x, 412), (CX + m * x, 428)], T.dk2, .7, .7) for x in np.arange(8.6, 20, 2.2))) for m in (1, -1))
    return F.atras() + F.cuerpo(False) + F.calzado() + playera(L, Tela("#f0e0c4")) + p + rib + resorte_h(L, T) + F.brazo(TOP[0]) + F.cabeza()


@diseno("boxer_tela", "#33407a", ABAJO_BOX)
def _(L):
    F = Figura("canela", "negro", "lado", "#f8f4ee", "tenis"); T = Tela("#f4e9d8", "vichy", "#4b7fb8")
    r = [(CX, 174), (CX + 28.6, 172, 1)] + [(CX + media(y) + 3, y) for y in (188, 204, 220)] + [(CX + 38, 246), (CX + 40, 266, 1), (CX + 22, 269.4), (CX + 3.4, 264, 1), (CX + .8, 250), (CX, 240, 1)]
    ex = "".join(doblez([(CX + m * 14, 178), (CX + m * 20, 222), (CX + m * 22, 268)], T, 4.6, .5, .7) + linea([(CX + m * 3.4, 259.6), (CX + m * 22, 265), (CX + m * 40, 261.6)], T.dk, .8, .9, "2.4 1.8") for m in (1, -1))
    g, p = pantalon_h(L, T, r, ex, bolsillo=False)
    cin = prenda(L, poly([(CX - 27.8, 164.6, 1), (CX, 166.6), (CX + 27.8, 164.6, 1), (CX + 29, 173.6, 1), (CX, 175.6), (CX - 29, 173.6, 1)]), Tela("#4b7fb8"), 3, extra=costillas(Tela("#4b7fb8"), 162, 176, 27, 4))
    return F.atras() + F.cuerpo() + F.sombra(g, 8) + playera(L, BLANCO) + p + cin + botones_h(CX + 2.6, [190, 204], "#ffffff") + F.brazo(TOP[0]) + F.cabeza()


if __name__ == "__main__":
    import mujer
    mujer.D.clear(); mujer.D.update(D); mujer.Lienzo = Lienzo; mujer.svg = svg
    ids = [i for i in D if any(i.startswith(a) for a in sys.argv[2:])] if len(sys.argv) > 2 else list(D)
    mujer.hoja(ids, sys.argv[1] if len(sys.argv) > 1 else "/tmp/hoja_h.png")
