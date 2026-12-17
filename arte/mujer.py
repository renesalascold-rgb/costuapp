"""Diseños de mujer. Cada función devuelve el dibujo y su recorte."""
from prendas import *

ENTERO = (14, 0, 212, 460)
ARRIBA_BOX = (32, -4, 176, 256)
ABAJO_BOX = (24, 58, 192, 402)
D = {}


def diseno(id, fondo, box=ENTERO):
    def w(f):
        D[id] = (f, fondo, box)
        return f
    return w


BLANCO = Tela("#f8f4ee"); NEGRO = Tela("#2b2430"); MEZCLILLA = Tela("#3f5b86"); CRUDO = Tela("#efe2cf"); MARINO = Tela("#33407a")


TOP = [None]


def top_liso(L, T=BLANCO, tipo="redondo", y=97, x=13, hasta=176):
    g = poly(sym(escote(tipo, y, x) + hombro_linea(x, 25) + sisa(25) + lados([134, 146, 158, 170, hasta], lambda y: .7) + [(CX, hasta + 2)]))
    TOP[0] = g
    ex = doblez([(CX - 27, 152), (CX - 16, 156), (CX - 5, 152)], T, 2.4, .35) + doblez([(CX + 22, 166), (CX + 11, 170), (CX + 1, 167)], T, 2.4, .35)
    return prenda(L, g, T, 5, extra=ex)


def cuerpo_base(half):
    return poly(sym(half))


def hebilla(x, y, c="#d8b25a"):
    return f'<rect x="{x - 3.4}" y="{y - 3.1}" width="6.8" height="6.2" rx="1.2" fill="none" stroke="{c}" stroke-width="1.3"/>'


def botones(x, ys, c="#fff8ee", r=1.5):
    return "".join(f'<circle cx="{x}" cy="{y}" r="{r}" fill="{c}"/><circle cx="{x}" cy="{y}" r="{r * .35}" fill="#241314" opacity=".45"/>' for y in ys)


# ==================== VESTIDOS ====================

@diseno("vestido_linea_a", "#ffcfb3")
def _(L):
    F = Figura("canela", "negro", "chongo", "#8e1f2b"); T = Tela("#1f6f74")
    g = cuerpo_base(escote("redondo", 101, 14) + hombro_linea(14, 26) + sisa(26) + [(CX + 33.5, 150), (CX + 41, 200), (CX + 50, 262), (CX + 59, 322, 1)] + bajo(322, 59, 8)[1:])
    ex = ""
    for a, b, c, w, o, cl in [(-18, -24, -32, 6, .55, 0), (17, 23, 31, 6, .6, 0), (1, 0, 3, 4, .4, 0), (-30, -39, -47, 5, .4, 1), (9, 12, 17, 4, .28, 1)]:
        ex += doblez([(CX + a, 160), (CX + b, 232), (CX + c, 330)], T, w, o, .82, cl)
    ex += doblez([(CX + 31, 133), (CX + 24, 132.4), (CX + 15, 130.5)], T, 1.5, .95) + doblez([(CX - 31, 133), (CX - 24, 132.4), (CX - 15, 130.5)], T, 1.5, .95)
    ex += linea([(CX - 59, 317.6), (CX, 325.6), (CX + 59, 317.6)], T.lt, .7, .9, "2.2 1.7") + linea([(CX - 16, 88), (CX - 12, 99.4), (CX, 103.6), (CX + 12, 99.4), (CX + 16, 88)], T.lt, .7, .9, "2.2 1.7")
    return F.atras() + F.cuerpo() + F.sombra(g) + prenda(L, g, T, 7, extra=ex) + F.brazo(g, 300) + F.cabeza()


@diseno("vestido_entallado", "#ffd32e")
def _(L):
    F = Figura("morena", "negro", "largo", TINTA); T = Tela("#c8282f")
    half = escote("redondo", 100, 15) + hombro_linea(15, 27) + sisa(27) + lados([134, 146, 158, 172, 186, 202, 218, 234], lambda y: 1.2) + [(CX + 32.8, 262), (CX + 29.8, 300), (CX + 28, 332, 1), (CX, 334)]
    g = cuerpo_base(half)
    ex = "".join(doblez([(CX + m * 13, 140), (CX + m * 11, 172), (CX + m * 15, 208)], T, 1.7, .95) for m in (1, -1))
    ex += doblez([(CX - 30, 150), (CX - 19, 154), (CX - 6, 150)], T, 3.4, .4) + doblez([(CX + 24, 169), (CX + 12, 175), (CX - 1, 173)], T, 3.4, .42) + doblez([(CX - 25, 178), (CX - 13, 184), (CX, 182)], T, 3, .4)
    ex += doblez([(CX + 2, 238), (CX + 1, 270), (CX - 5, 306)], T, 5, .42) + doblez([(CX - 27, 214), (CX - 26.5, 258), (CX - 23, 316)], T, 4.6, .5, .5, True) + doblez([(CX - 22, 126), (CX - 22, 138), (CX - 19, 148)], T, 4, .4, .5, True)
    ex += linea([(CX - 29, 328), (CX, 330), (CX + 29, 328)], T.lt, .7, .9, "2.2 1.7")
    return F.atras() + F.cuerpo() + F.sombra(g) + prenda(L, g, T, extra=ex) + F.brazo(g) + F.cabeza()


@diseno("vestido_cruzado", "#fbc0d2")
def _(L):
    F = Figura("canela", "cafe", "coleta", "#c8282f"); T = Tela("#24574f", "flores", "#f28a7a")
    # falda cruzada línea A
    w1, y1 = 55, 344
    f = cuerpo_base([(CX, 170), (CX + 21.6, 169.5, 1), (CX + 30.5, 190), (CX + 36.5, 212), (CX + 46, 278), (CX + w1, y1, 1)] + bajo(y1, w1, 8)[1:])
    cruz = poly([(CX - 20, 168, 1), (CX - 14, 220), (CX - 5, 290), (CX + 8, y1 + 9, 1), (CX + 70, y1 + 14, 1), (CX + 60, 168, 1)])
    ex = f'<path d="{pd(affinity.translate(f.difference(cruz), 0, 0))}" fill="{T.dk}" opacity=".35"/>'
    ex += doblez([(CX - 20, 168), (CX - 13, 220), (CX - 4, 290), (CX + 9, y1 + 9)], T, 4.5, .85, .7)
    for a, b, c, w, o, cl in [(-17, 4, 22, 6, .5, 0), (-16, 16, 40, 6, .5, 0), (-18, -2, 14, 4, .4, 1), (-25, -32, -38, 5, .45, 0)]:
        ex += doblez([(CX + a, 176), (CX + b, 250), (CX + c, y1 + 6)], T, w, o, .8, cl)
    # corpiño
    c = cuerpo_base(escote("v", 127, 12) + hombro_linea(12, 34) + sisa_manga() + lados([134, 146, 158, 171], lambda y: 1.1) + [(CX, 172)])
    ex2 = doblez([(CX + 12, 88), (CX + 1, 127), (CX - 20, 168)], T, 2.6, .95, .6) + doblez([(CX + 22, 120), (CX + 6, 142), (CX - 17, 167)], T, 3, .5) + doblez([(CX + 30, 138), (CX + 12, 155), (CX - 16, 169)], T, 3, .5) + doblez([(CX - 26, 128), (CX - 22, 146), (CX - 19, 164)], T, 3, .45)
    mg = "".join(prenda(L, manga(m, .27, [(0, 9), (.5, 10), (1, 10.5)], 8.6), T, 4) for m in "id")
    Tp = T; T = Tela("#f28a7a")
    cinta = prenda(L, poly([(CX - 22.4, 166, 1), (CX, 168.4), (CX + 22.4, 166, 1), (CX + 22.8, 172.4, 1), (CX, 175), (CX - 22.8, 172.4, 1)]), T, 3)
    cinta += linea([(CX + 12, 87), (CX + 5.6, 106), (CX - 4, 139), (CX - 18, 166)], T.c, 1.5) + linea([(CX - 12, 87), (CX - 5.6, 106), (CX, 125)], T.c, 1.5)
    nudo = prenda(L, poly([(CX - 24, 171, 1), (CX - 31, 192), (CX - 35, 224, 1), (CX - 29, 226, 1), (CX - 24, 196), (CX - 19, 174, 1)]), T, 2) + prenda(L, poly([(CX - 21, 171, 1), (CX - 20, 196), (CX - 17, 214, 1), (CX - 11.6, 212, 1), (CX - 14, 192), (CX - 16, 172, 1)]), T, 2) + prenda(L, poly([(CX - 23.5, 166), (CX - 16, 165.4), (CX - 14.6, 171), (CX - 17, 176), (CX - 23, 175.4)]), T, 2)
    T = Tp
    return F.atras() + F.cuerpo() + F.sombra(f) + prenda(L, f, T, 7, extra=ex) + F.brazo() + mg + prenda(L, c, T, 5, extra=ex2) + cinta + nudo + F.cabeza()


@diseno("vestido_vuelo", "#bcd3f2")
def _(L):
    F = Figura("clara", "cobre", "bob", "#f8f4ee"); T = Tela("#e0454c", "puntos", "#fff3ea")
    g, rev, ex = falda(L, T, 170, 21.4, 318, 78, 5, 4.6, 9, .46)
    c = cuerpo_base(escote("barco", 94, 20) + hombro_linea(20, 29) + sisa(29) + lados([134, 146, 158, 171], lambda y: .9) + [(CX, 172)])
    ex2 = "".join(doblez([(CX + m * 14, 138), (CX + m * 11.5, 156), (CX + m * 10.5, 173)], T, 1.7, .95) for m in (1, -1)) + doblez([(CX - 27, 150), (CX - 18, 153), (CX - 8, 150)], T, 2.4, .4)
    return F.atras() + F.cuerpo() + F.sombra(g) + rev + prenda(L, g, T, 6, extra=ex) + F.brazo(c) + prenda(L, c, T, 5, extra=ex2) + linea([(CX - 21.4, 170.4), (CX, 172.2), (CX + 21.4, 170.4)], T.dk2, 1.1) + F.cabeza()


@diseno("vestido_globo", "#bfe3d3")
def _(L):
    F = Figura("morena", "negro", "trenza", "#f8f4ee"); T = Tela("#f2a7bd", "vichy", "#fffaf4")
    g, rev, ex = falda(L, T, 170, 21.8, 356, 62, 4, 3.0, 8, .72, cadera=(188, 35), arriba=.12, pliegue=.42)
    ex += frunces(T, 171, 20, 13, 30, 3, .75, 1.6, 1.4)
    c = cuerpo_base(escote("cuadrado", 108, 19) + hombro_linea(19, 34) + sisa_manga() + lados([134, 146, 158, 171], lambda y: 1.0) + [(CX, 172)])
    ex2 = "".join(doblez([(CX + m * 14, 138), (CX + m * 11.5, 156), (CX + m * 10.5, 173)], T, 1.7, .95) for m in (1, -1)) + linea([(CX - 16.6, 92), (CX - 14.4, 110.4), (CX + 14.4, 110.4), (CX + 16.6, 92)], T.dk, .7, .9, "2 1.5")
    mg = ""
    for m in "id":
        s = manga(m, .30, [(0, 9.5), (.22, 13.6), (.55, 15), (.86, 12.4), (1, 8.8)], 9.8)
        x, y = eje(m, .04); x2, y2 = eje(m, .29)
        e = ""
        for k in range(-3, 4):
            e += doblez([(x + k * 2.4, y - 9 + abs(k) * 1.2), (x + k * 3.4 + (x2 - x) * .2, y + 3), (x + k * 3.9 + (x2 - x) * .4, y + 11)], T, 1.5, .7, .3)
            e += doblez([(x2 + k * 2.3, y2 + 1), (x2 + k * 3.2 - (x2 - x) * .2, y2 - 7), (x2 + k * 3.5 - (x2 - x) * .4, y2 - 13)], T, 1.5, .7, .3)
        mg += prenda(L, s, T, 4, extra=e) + prenda(L, punta(m, .325, 8.4, .034), T, 2)
    return F.atras() + F.cuerpo() + F.sombra(g) + rev + prenda(L, g, T, 6, extra=ex) + F.brazo(c) + mg + prenda(L, c, T, 5, extra=ex2) + linea([(CX - 21.8, 170.4), (CX, 172.2), (CX + 21.8, 170.4)], T.dk2, 1) + F.cabeza()


@diseno("vestido_camisero", "#f2635a")
def _(L):
    F = Figura("clara", "cafe", "chongo", "#8a5a34"); T = Tela("#cfe0f1", "rayitas", "#5d86b8")
    g = cuerpo_base([(CX, 168), (CX + 21.6, 168, 1), (CX + 31, 190), (CX + 37.5, 214), (CX + 43.5, 272), (CX + 48, 334, 1)] + bajo(334, 48, 6)[1:])
    ex = ""
    for a, b, c, w, o, cl in [(-14, -22, -28, 5.4, .5, 0), (13, 20, 27, 5.4, .55, 0), (-20, -31, -37, 4, .5, 1), (7, 9, 13, 3.4, .35, 0)]:
        ex += doblez([(CX + a, 174), (CX + b, 246), (CX + c, 340)], T, w, o, .82, cl)
    ex += f'<path d="M{CX - 4},160H{CX + 4}V344H{CX - 4}Z" fill="{T.lt}" opacity=".55"/>' + linea([(CX - 4, 166), (CX - 4, 341)], T.dk, .8) + linea([(CX + 4, 166), (CX + 4, 341)], T.dk, .8)
    ex += linea([(CX - 48, 329.6), (CX, 335.6), (CX + 48, 329.6)], T.dk, .7, .9, "2.2 1.7")
    c = cuerpo_base(escote("v", 100, 9) + hombro_linea(9, 34) + sisa_manga() + lados([134, 146, 158, 168], lambda y: 2.4) + [(CX, 170)])
    ex2 = doblez([(CX - 25, 148), (CX - 22, 158), (CX - 18, 168)], T, 3, .5) + doblez([(CX + 12, 150), (CX + 14, 160), (CX + 13, 170)], T, 3, .5) + doblez([(CX - 10, 152), (CX - 12, 162), (CX - 11, 170)], T, 2.4, .4)
    ex2 += f'<path d="M{CX - 4},96H{CX + 4}V172H{CX - 4}Z" fill="{T.lt}" opacity=".55"/>' + linea([(CX - 4, 98), (CX - 4, 171)], T.dk, .8) + linea([(CX + 4, 98), (CX + 4, 171)], T.dk, .8)
    for m in (1, -1):
        ex2 += linea([(CX + m * 11, 122), (CX + m * 24, 122)], T.dk, .9) + linea([(CX + m * 11, 122), (CX + m * 11, 137), (CX + m * 17.5, 140.5), (CX + m * 24, 137), (CX + m * 24, 122)], T.dk, .8)
    mg = "".join(prenda(L, manga(m, .30, [(0, 9.2), (.5, 10), (1, 10.6)], 8.8), T, 4) + prenda(L, punta(m, .315, 11.2, .045), T, 3) for m in "id")
    Tc = Tela("#a8683a")
    cinto = prenda(L, poly([(CX - 22.6, 164.6, 1), (CX, 166.4), (CX + 22.6, 164.6, 1), (CX + 23, 171.4, 1), (CX, 173.6), (CX - 23, 171.4, 1)]), Tc, 3) + hebilla(CX, 170)
    cuello = "".join(f'<path d="{d([(CX + m * 1, 99, 1), (CX + m * 8.6, 80.6, 1), (CX + m * 17, 88.4, 1), (CX + m * 13.6, 103.5, 1)])}" fill="{T.lt}"/>' + linea([(CX + m * 1, 99, 1), (CX + m * 13.6, 103.5, 1), (CX + m * 17, 88.4, 1)], T.dk, .8) for m in (1, -1))
    return F.atras() + F.cuerpo() + F.sombra(g) + prenda(L, g, T, 6, extra=ex) + botones(CX, [186, 206, 226, 246, 266, 286, 306]) + F.brazo() + mg + prenda(L, c, T, 5, extra=ex2) + botones(CX, [112, 126, 140, 154]) + cinto + cuello + F.cabeza()


@diseno("vestido_lencero", "#33407a")
def _(L):
    F = Figura("oscura", "negro", "chino", "#d8b25a", "sandalia"); T = Tela("#e9c79a")
    half = [(CX, 119, 1), (CX + 9, 113.4), (CX + 18.5, 104.5, 1), (CX + 23, 114), (CX + 30.6, 125.5, 1)] + lados([136, 148, 160, 172, 186, 202, 218], lambda y: 2.2) + [(CX + 38.5, 250), (CX + 41, 300), (CX + 45, 366, 1)] + bajo(366, 45, 6)[1:]
    g = cuerpo_base(half)
    ex = ""
    for pts, w, o, cl in [([(-20, 120), (-10, 134), (4, 137)], 3.4, .45, 0), ([(22, 124), (12, 140), (-2, 145)], 3.4, .45, 0), ([(-26, 168), (-8, 184), (16, 188)], 4, .4, 0), ([(22, 176), (10, 212), (-10, 262)], 6, .45, 0),
                          ([(-28, 200), (-27, 270), (-34, 366)], 8, .55, 1), ([(-14, 190), (-10, 270), (-16, 370)], 6, .42, 0), ([(10, 240), (13, 300), (12, 372)], 6, .5, 0), ([(2, 190), (3, 270), (-2, 366)], 6, .55, 1), ([(24, 250), (27, 310), (28, 372)], 6, .5, 0), ([(-24, 128), (-23, 144), (-18, 160)], 5, .6, 1)]:
        ex += doblez([(CX + a, b) for a, b in pts], T, w, o, .6, cl)
    tir = "".join(linea([(CX + m * 18.5, 105), (CX + m * 21, hombro(21) - .6)], T.c, 1.5) for m in (1, -1))
    return F.atras() + F.cuerpo() + F.sombra(g) + tir + prenda(L, g, T, 7, extra=ex) + F.brazo(g) + F.cabeza()


@diseno("vestido_olanes", "#d6c8f5")
def _(L):
    F = Figura("canela", "negro", "largo", "#f8f4ee"); T = Tela("#f5b53d")
    out = ""
    niveles = [(250, 45, 326, 64, 5, 5), (196, 35, 262, 52, 4, 6), (150, 28.6, 206, 42, 4, 7)]
    for y0, w0, y1, w1, n, s in niveles:
        g, rev, ex = falda(L, T, y0, w0, y1, w1, n, 3.0, 6, .6, pliegue=.45, arriba=.1)
        ex += frunces(T, y0 + 1, w0, 15, 20, s, .75, 1.5, 1.15)
        out += (rev if y0 == 250 else f'<path d="{pd(affinity.translate(g, 0, 3).difference(g))}" fill="{T.dk2}" opacity=".35"/>') + prenda(L, g, T, 6, extra=ex)
    c = cuerpo_base(escote("redondo", 103, 15) + hombro_linea(15, 34) + sisa_manga() + [(CX + 30.4, 136), (CX + 29, 151, 1), (CX, 153)])
    mg = ""
    for m in "id":
        s = manga(m, .24, [(0, 9.4), (.3, 12.6), (.7, 13.6), (1, 12.8)], 9.4)
        x, y = eje(m, .04); x2, y2 = eje(m, .2)
        e = "".join(doblez([(x + k * 2.6, y - 9 + abs(k) * 1.2), (x + k * 3.6 + (x2 - x) * .4, y + 5), (x + k * 4.2 + (x2 - x) * .9, y + 18)], T, 1.6, .65, .3) for k in range(-3, 4))
        mg += prenda(L, s, T, 4, extra=e)
    return F.atras() + F.cuerpo() + F.sombra(poly(sym([(CX, 250), (CX + 64, 250, 1), (CX + 64, 329, 1), (CX, 334)]))) + out + F.brazo() + mg + prenda(L, c, T, 5, extra=linea([(CX - 17, 90), (CX - 13, 102), (CX, 106), (CX + 13, 102), (CX + 17, 90)], T.dk, .7, .9, "2 1.5")) + linea([(CX - 29, 151), (CX, 153), (CX + 29, 151)], T.dk2, 1) + F.cabeza()


def bordado(L, pts, esc=1.0, semilla=0):
    """Flores bordadas a lo largo de una línea."""
    cols = ["#d8242f", "#f2a41f", "#2f6fb3", "#d94a8c", "#2e8b57"]; s = ""
    c = dense(pts, closed=False, steps=30); seg = np.linalg.norm(np.diff(c, axis=0), axis=1); a = np.concatenate([[0], np.cumsum(seg)]); n = max(int(a[-1] / (5.6 * esc)), 2)
    for i in range(n):
        t = a[-1] * (i + .5) / n; x = float(np.interp(t, a, c[:, 0])); y = float(np.interp(t, a, c[:, 1])); r = (1.9 if i % 2 == 0 else 1.2) * esc
        col = cols[(i + semilla) % 5]
        if i % 2 == 0:
            s += "".join(f'<circle cx="{x + r * .8 * math.cos(q):.2f}" cy="{y + r * .8 * math.sin(q):.2f}" r="{r * .58:.2f}" fill="{col}"/>' for q in [k * 2 * math.pi / 6 for k in range(6)]) + f'<circle cx="{x:.2f}" cy="{y:.2f}" r="{r * .45:.2f}" fill="#ffe08a"/>'
        else:
            s += "".join(f'<ellipse cx="{x:.2f}" cy="{y + q * 1.5 * esc:.2f}" rx="{1.7 * esc:.2f}" ry="{.75 * esc:.2f}" transform="rotate({q * 35} {x:.2f} {y:.2f})" fill="#2e7d4f"/>' for q in (1, -1))
    return s


def campesina(L, T, hasta=None):
    """Blusa campesina: escote con resorte sobre los hombros."""
    top = [(CX, 106), (CX + 16, 104.4), (CX + 30, 101.5), (CX + 35.6, 100, 1), (CX + 33.6, 112), (CX + 31, 125, 1)]
    return top


def manga_campesina(L, T, m, hasta=.36):
    s = manga(m, hasta, [(0, 11), (.3, 14.2), (.68, 15.6), (.9, 13), (1, 9.4)], 8.4)
    corte = Polygon([(0, 0), (240, 0), (240, 94), (170, 96), (155, 99.4), (85, 99.4), (70, 96), (0, 94)])
    s = s.difference(corte)
    x, y = eje(m, .02); x2, y2 = eje(m, hasta - .01); e = ""
    for k in range(-3, 4):
        e += doblez([(x + k * 2.6, y - 2 + abs(k) * .6), (x + k * 3.4 + (x2 - x) * .3, y + 10), (x + k * 3.8 + (x2 - x) * .5, y + 19)], T, 1.6, .6, .3)
        e += doblez([(x2 + k * 2.4, y2 + 1), (x2 + k * 3.4 - (x2 - x) * .2, y2 - 8), (x2 + k * 3.7 - (x2 - x) * .4, y2 - 15)], T, 1.6, .6, .3)
    return prenda(L, s, T, 4, extra=e)


@diseno("vestido_campesino", "#2f7d6b")
def _(L):
    F = Figura("morena", "negro", "trenza", "#8a5a34", "sandalia"); T = Tela("#fbf6ee")
    g, rev, ex = falda(L, T, 172, 22.6, 352, 60, 4, 3.4, 8, .66, cadera=(190, 35.5), pliegue=.42, arriba=.12)
    ex += frunces(T, 173, 21, 13, 26, 9, .6, 1.5, 1.35)
    ex += bordado(L, [(CX - 57, 334), (CX - 30, 341), (CX, 343), (CX + 30, 341), (CX + 57, 334)], 1.5)
    c = cuerpo_base(campesina(L, T) + lados([134, 146, 158, 171], lambda y: 2.8) + [(CX, 173)])
    ex2 = frunces(T, 105, 30, 13, 15, 5, .6, 1.4, 1.02) + frunces(T, 172, 21, 11, 16, 6, .6, 1.4, 1.1, True) + bordado(L, [(CX - 31, 113), (CX - 16, 117), (CX, 118.4), (CX + 16, 117), (CX + 31, 113)], 1.35, 2)
    mg = "".join(manga_campesina(L, T, m) for m in "id")
    cinta = linea([(CX - 23, 172), (CX, 174), (CX + 23, 172)], "#c8282f", 3.2) + doblez([(CX - 8, 174), (CX - 14, 190), (CX - 12, 208)], Tela("#c8282f"), 3, 1) 
    cinta = linea([(CX - 23, 172), (CX, 174), (CX + 23, 172)], "#c8282f", 3.2) + linea([(CX - 6, 174), (CX - 11, 190), (CX - 9, 210)], "#c8282f", 2) + linea([(CX - 5, 174), (CX - 3, 188), (CX - 4, 204)], "#a81f26", 2)
    return F.atras() + F.cuerpo() + F.sombra(g) + rev + prenda(L, g, T, 6, extra=ex) + F.brazo(c) + mg + prenda(L, c, T, 5, extra=ex2) + cinta + F.cabeza()



# ==================== BLUSAS ====================

def pantalon_neutro(L, T, y0=169):
    g = pantalon(y0=y0, fuera=20, dentro=7, rod=(326, 22, 6.5))
    ex = linea([(CX, y0), (CX, 238)], T.dk, 1) + linea([(CX - 22, y0 + 8), (CX, y0 + 9.6), (CX + 22, y0 + 8)], T.dk, .9) + doblez([(CX, 238), (CX - 8, 234), (CX - 18, 228)], T, 2.6, .5) + doblez([(CX, 238), (CX + 8, 234), (CX + 18, 228)], T, 2.6, .5)
    ex += linea([(CX - 19, y0 + 9), (CX - 24, 192), (CX - 33, 198)], T.dk, .9) + linea([(CX + 19, y0 + 9), (CX + 24, 192), (CX + 33, 198)], T.dk, .9)
    return g, prenda(L, g, T, 5, extra=ex)


def falda_neutra(L, T):
    g = cuerpo_base([(CX, 169), (CX + 21.4, 168.4, 1)] + lados([186, 202, 218], lambda y: 1.2) + [(CX + 38, 262), (CX + 40, 330, 1), (CX, 333)])
    return g, prenda(L, g, T, 6, extra=doblez([(CX - 6, 220), (CX - 9, 250), (CX - 10, 300)], T, 4, .4) + doblez([(CX + 12, 200), (CX + 14, 240), (CX + 13, 300)], T, 4, .4))


@diseno("blusa_sin_manga", "#1f6f74", ARRIBA_BOX)
def _(L):
    F = Figura("clara", "miel", "coleta"); T = Tela("#f6b8a6")
    _, p = pantalon_neutro(L, CRUDO)
    g = cuerpo_base(escote("redondo", 99, 15) + hombro_linea(15, 27) + sisa(27) + [(CX + 31.4, 146), (CX + 30.6, 172), (CX + 35.4, 200), (CX + 37, 217, 1), (CX, 219.5)])
    ex = "".join(doblez([(CX + m * 31, 135), (CX + m * 24, 134), (CX + m * 14, 131)], T, 1.7, .95) for m in (1, -1))
    ex += doblez([(CX - 22, 160), (CX - 25, 186), (CX - 23, 216)], T, 4.4, .45) + doblez([(CX + 13, 158), (CX + 16, 186), (CX + 18, 218)], T, 4.6, .5) + doblez([(CX - 4, 178), (CX - 6, 198), (CX - 3, 220)], T, 3.6, .35) + doblez([(CX - 26, 140), (CX - 27, 170), (CX - 30, 210)], T, 4, .6, .5, True)
    ex += linea([(CX - 37, 213), (CX, 215.4), (CX + 37, 213)], T.dk, .7, .9, "2.2 1.7") + linea([(CX - 17, 87), (CX - 13, 98), (CX, 102), (CX + 13, 98), (CX + 17, 87)], T.dk, .7, .9, "2.2 1.7")
    return F.atras() + F.cuerpo(False) + p + prenda(L, g, T, 6, extra=ex) + F.brazo(g, 176) + F.cabeza()


@diseno("blusa_manga_corta", "#ffd32e", ARRIBA_BOX)
def _(L):
    F = Figura("morena", "negro", "chongo"); T = Tela("#fbf3e6", "puntos", "#c8282f")
    _, p = pantalon_neutro(L, MEZCLILLA)
    g = cuerpo_base(escote("redondo", 95, 12) + hombro_linea(12, 34) + sisa_manga() + [(CX + 31.4, 150), (CX + 31.4, 176), (CX + 36, 202), (CX + 37.4, 216, 1), (CX, 218.5)])
    ex = "".join(doblez([(CX + m * 30, 136), (CX + m * 24, 135), (CX + m * 14, 131)], T, 1.7, .95) for m in (1, -1))
    ex += doblez([(CX - 20, 160), (CX - 24, 186), (CX - 21, 216)], T, 4.4, .5) + doblez([(CX + 14, 156), (CX + 18, 186), (CX + 19, 218)], T, 4.8, .55) + doblez([(CX - 2, 178), (CX - 4, 198), (CX, 220)], T, 3.6, .4)
    ex += linea([(CX - 37.4, 212), (CX, 214.4), (CX + 37.4, 212)], T.dk, .7, .9, "2.2 1.7")
    mg = "".join(prenda(L, manga(m, .29, [(0, 9.2), (.5, 10), (1, 10.8)], 8.8), T, 4, extra=linea([(0, 0)] * 2, T.dk)) for m in "id")
    return F.atras() + F.cuerpo(False) + p + F.brazo() + mg + prenda(L, g, T, 5, extra=ex) + F.cabeza()


@diseno("blusa_kimono", "#fbc0d2", ARRIBA_BOX)
def _(L):
    F = Figura("canela", "cobre", "largo"); T = Tela("#6a4a9c")
    _, p = pantalon_neutro(L, BLANCO)
    g = cuerpo_base(escote("barco", 98, 20) + [(CX + 29, 91.5), (CX + 38, 97), (CX + 50, 119), (CX + 57, 139, 1), (CX + 36.5, 151, 1), (CX + 33.4, 150), (CX + 31.8, 160), (CX + 33, 186), (CX + 37, 216, 1), (CX, 219)])
    ex = ""
    for m in (1, -1):
        ex += doblez([(CX + m * 20, 100), (CX + m * 30, 122), (CX + m * 33, 148)], T, 4.6, .6) + doblez([(CX + m * 12, 108), (CX + m * 24, 134), (CX + m * 30, 164)], T, 4, .5) + doblez([(CX + m * 36, 104), (CX + m * 44, 120), (CX + m * 50, 138)], T, 3.6, .4)
        ex += linea([(CX + m * 35, 147.4), (CX + m * 55.4, 135.6)], T.lt, .7, .9, "2.2 1.7")
    ex += doblez([(CX - 8, 150), (CX - 12, 186), (CX - 10, 220)], T, 4.4, .45) + doblez([(CX + 12, 160), (CX + 14, 190), (CX + 18, 220)], T, 4.4, .5) + doblez([(CX - 24, 160), (CX - 25, 190), (CX - 29, 216)], T, 3.6, .5, .5, True)
    ex += linea([(CX - 37, 212), (CX, 215), (CX + 37, 212)], T.lt, .7, .9, "2.2 1.7")
    return F.atras() + F.cuerpo(False) + p + F.brazo() + prenda(L, g, T, 7, extra=ex) + F.cabeza()


def manga_globo(L, T, m, hasta=.52):
    """Globo largo, fruncido arriba y en el puño."""
    if m == "d":
        s = manga("d", hasta, [(0, 9.2), (.18, 11.6), (.5, 14.6), (.8, 15.4), (.94, 12.6), (1, 8)], 9.4)
        b = punta("d", hasta + .028, 7.6, .032); cx = corte_brazo(BRAZO, 0, hasta); 
    else:
        c = corte_brazo(ARRIBA, 0, 1) + [(70, 157.5), (74, 165)]
        s = unary_union([tube(c, [(0, 9.2), (.18, 11.2), (.5, 13.6), (.74, 14.6), (.92, 12.4), (1, 8)]), Point(91.0, 101.6).buffer(9.4)]).buffer(1.5).buffer(-1.5).difference(nucleo())
        b = tube([(73.4, 163.6), (75.6, 167.8)], [(0, 7.8), (1, 7.6)]); cx = c
    c = np.array(dense(cx, closed=False)); n = len(c); e = ""
    for k in range(-3, 4):
        a = c[int(n * .03)]; q = c[int(n * .2)]; r = c[int(n * .34)]
        e += doblez([(a[0] + k * 2.6, a[1] - 9 + abs(k) * 1.3), (q[0] + k * 3.6, q[1] - 4), (r[0] + k * 4, r[1])], T, 1.6, .65, .3)
        a = c[-1]; q = c[int(n * .86)]; r = c[int(n * .68)]
        e += doblez([(a[0] + k * 2, a[1]), (q[0] + k * 3.4, q[1]), (r[0] + k * 4, r[1])], T, 1.7, .7, .3)
    return prenda(L, s, T, 4.6, extra=e) + prenda(L, b, T, 2)


@diseno("blusa_manga_globo", "#bcd3f2", ARRIBA_BOX)
def _(L):
    F = Figura("oscura", "negro", "chino"); T = Tela("#fbf7f0")
    _, p = pantalon_neutro(L, Tela("#b5713f"))
    g = cuerpo_base(escote("redondo", 100, 14) + hombro_linea(14, 34) + sisa_manga() + lados([136, 148, 160, 171], lambda y: 3) + [(CX, 175)])
    ex = "".join(doblez([(CX + m * 30, 134), (CX + m * 23, 133), (CX + m * 13, 130)], T, 1.7, .95) for m in (1, -1))
    ex += frunces(T, 173, 20, 8, 14, 3, .55, 1.8, 1.1, True) + doblez([(CX - 22, 146), (CX - 18, 158), (CX - 14, 172)], T, 3.4, .5) + doblez([(CX + 18, 146), (CX + 14, 160), (CX + 13, 172)], T, 3.4, .5)
    ex += linea([(CX - 16, 88), (CX - 12.4, 98.6), (CX, 103), (CX + 12.4, 98.6), (CX + 16, 88)], T.dk, .7, .9, "2.2 1.7")
    return F.atras() + F.cuerpo(False) + F.brazo() + manga_globo(L, T, "i") + manga_globo(L, T, "d") + prenda(L, g, T, 5, extra=ex) + p + F.cabeza()


@diseno("camisa_mujer", "#ffcfb3", ARRIBA_BOX)
def _(L):
    F = Figura("clara", "cafe", "bob"); T = Tela("#f7fafc", "rayitas", "#6f9bd1")
    _, p = pantalon_neutro(L, MARINO)
    g = cuerpo_base([(CX, 104, 1), (CX + 8.4, 81.5, 1)] + hombro_linea(8, 34) + sisa_manga() + lados([136, 148, 160, 172], lambda y: 4.2) + [(CX + 34.5, 196), (CX + 37.5, 214), (CX + 30, 224), (CX + 12, 229), (CX, 229)])
    ex = f'<path d="M{CX - 4},90H{CX + 4}V232H{CX - 4}Z" fill="{T.lt}" opacity=".6"/>' + linea([(CX - 4, 98), (CX - 4, 230)], T.dk, .8) + linea([(CX + 4, 98), (CX + 4, 230)], T.dk, .8)
    ex += "".join(doblez([(CX + m * 31, 137), (CX + m * 24, 135.6), (CX + m * 14, 131)], T, 1.7, .95) for m in (1, -1))
    ex += doblez([(CX - 22, 152), (CX - 20, 180), (CX - 25, 216)], T, 4.6, .5) + doblez([(CX + 16, 150), (CX + 15, 184), (CX + 22, 222)], T, 4.8, .55) + doblez([(CX + 28, 166), (CX + 18, 174), (CX + 7, 173)], T, 2.6, .4) + doblez([(CX - 27, 168), (CX - 18, 175), (CX - 7, 174)], T, 2.6, .4)
    mg = ""
    for m in "id":
        mg += prenda(L, manga_larga(m), T, 4)
    mg += doblez([(156, 120), (161, 130), (160, 146)], T, 2.6, .5) + doblez([(84, 126), (76, 138), (72, 150)], T, 2.6, .5)
    puno = prenda(L, tube(corte_brazo(BRAZO, .865, .955), [(0, 7.2), (1, 7)]), T, 2)
    cuello = "".join(f'<path d="{d([(CX + m * .6, 101, 1), (CX + m * 8.4, 79.5, 1), (CX + m * 17.6, 88.6, 1), (CX + m * 12.6, 106, 1)])}" fill="{T.lt}"/>' + linea([(CX + m * .6, 101, 1), (CX + m * 12.6, 106, 1), (CX + m * 17.6, 88.6, 1)], T.dk, .9) for m in (1, -1))
    return F.atras() + F.cuerpo(False) + p + F.brazo() + mg + puno + prenda(L, g, T, 5, extra=ex) + botones(CX, [114, 130, 146, 162, 178, 194, 210], "#ffffff") + cuello + F.cabeza()


@diseno("blusa_cruzada", "#33407a", ARRIBA_BOX)
def _(L):
    F = Figura("canela", "negro", "trenza"); T = Tela("#f2776b")
    _, p = pantalon_neutro(L, BLANCO)
    fa, rev, exf = falda(L, T, 170, 22, 206, 42, 4, 2.4, 4, .62, pliegue=.45, arriba=.05)
    c = cuerpo_base(escote("v", 126, 12) + hombro_linea(12, 34) + sisa_manga() + lados([134, 146, 158, 171], lambda y: 1.1) + [(CX, 172)])
    ex2 = doblez([(CX + 12, 88), (CX + 1, 127), (CX - 20, 168)], T, 2.8, .95, .6) + doblez([(CX + 24, 118), (CX + 6, 142), (CX - 17, 167)], T, 3.4, .55) + doblez([(CX + 30, 138), (CX + 12, 155), (CX - 16, 169)], T, 3.4, .55) + doblez([(CX - 26, 128), (CX - 22, 146), (CX - 19, 164)], T, 3.4, .5) + doblez([(CX + 27, 154), (CX + 10, 164), (CX - 12, 171)], T, 2.6, .5)
    mg = "".join(prenda(L, manga_larga(m, 2.4, 2.2, .60), T, 4) if False else prenda(L, manga(m, .30, [(0, 9), (.5, 9.8), (1, 10.4)], 8.6), T, 4) for m in "id")
    cinta = prenda(L, poly([(CX - 22.4, 165.6, 1), (CX, 168), (CX + 22.4, 165.6, 1), (CX + 22.8, 172.6, 1), (CX, 175.2), (CX - 22.8, 172.6, 1)]), T, 3, op=.8)
    mono = prenda(L, poly([(CX - 24, 171, 1), (CX - 32, 190), (CX - 37, 218, 1), (CX - 30.4, 220.4, 1), (CX - 25, 196), (CX - 19, 174, 1)]), T, 2) + prenda(L, poly([(CX - 21, 171, 1), (CX - 21, 194), (CX - 19, 211, 1), (CX - 13, 209.4, 1), (CX - 14.4, 192), (CX - 16, 172, 1)]), T, 2) + prenda(L, poly([(CX - 22, 169, 1), (CX - 32, 160), (CX - 38, 165), (CX - 33, 172.4), (CX - 22, 171, 1)]), T, 2) + prenda(L, poly([(CX - 19, 169, 1), (CX - 9, 159.4), (CX - 3, 165), (CX - 8.6, 172.6), (CX - 19, 171, 1)]), T, 2) + prenda(L, poly([(CX - 23, 166), (CX - 17.4, 165.6), (CX - 16.4, 171), (CX - 18, 175), (CX - 22.6, 174.8)]), T, 2)
    return F.atras() + F.cuerpo(False) + p + rev + prenda(L, fa, T, 5, extra=exf) + F.brazo() + mg + prenda(L, c, T, 5, extra=ex2) + cinta + mono + F.cabeza()


@diseno("blusa_peplum", "#bfe3d3", ARRIBA_BOX)
def _(L):
    F = Figura("clara", "negro", "bob"); T = Tela("#1f4e8c")
    _, p = falda_neutra(L, NEGRO)
    fa, rev, exf = falda(L, T, 169, 21.4, 208, 49, 5, 3.6, 5, .6, pliegue=.5, arriba=.04)
    c = cuerpo_base(escote("cuadrado", 103, 18) + hombro_linea(18, 29) + sisa(29) + lados([134, 146, 158, 170], lambda y: .9) + [(CX, 171)])
    ex2 = "".join(doblez([(CX + m * 14, 137), (CX + m * 11.5, 155), (CX + m * 10.5, 172)], T, 1.8, 1) for m in (1, -1)) + doblez([(CX - 24, 126), (CX - 24, 140), (CX - 19, 156)], T, 4, .5, .5, True) + linea([(CX - 18, 90), (CX - 16, 105.4), (CX + 16, 105.4), (CX + 18, 90)], T.lt, .7, .9, "2.2 1.7")
    return F.atras() + F.cuerpo() + p + rev + prenda(L, fa, T, 5, extra=exf) + F.brazo(c) + prenda(L, c, T, 5, extra=ex2) + linea([(CX - 21.4, 169.4), (CX, 171.2), (CX + 21.4, 169.4)], T.dk2, 1.1) + F.cabeza()


@diseno("blusa_campesina", "#f5a524", ARRIBA_BOX)
def _(L):
    F = Figura("morena", "negro", "trenza"); T = Tela("#fdf9f1")
    _, p = pantalon_neutro(L, MEZCLILLA)
    c = cuerpo_base(campesina(L, T) + [(CX + 33, 146), (CX + 33.6, 172), (CX + 38, 200), (CX + 40, 214, 1), (CX, 217)])
    ex = frunces(T, 105, 30, 15, 17, 5, .6, 1.5, 1.02) + bordado(L, [(CX - 31, 114), (CX - 16, 118.4), (CX, 120), (CX + 16, 118.4), (CX + 31, 114)], 1.5, 2) + bordado(L, [(CX - 12, 130), (CX, 132), (CX + 12, 130)], 1.4, 0)
    ex += doblez([(CX - 20, 140), (CX - 25, 176), (CX - 25, 214)], T, 5, .5) + doblez([(CX + 16, 140), (CX + 20, 176), (CX + 22, 216)], T, 5, .55) + doblez([(CX - 3, 150), (CX - 5, 184), (CX - 2, 218)], T, 4.4, .4) + doblez([(CX + 6, 144), (CX + 9, 170), (CX + 9, 200)], T, 3, .3)
    ex += bordado(L, [(CX - 38, 206), (CX, 209), (CX + 38, 206)], 1.2, 1)
    mg = "".join(manga_campesina(L, T, m) for m in "id")
    return F.atras() + F.cuerpo(False) + p + F.brazo() + mg + prenda(L, c, T, 5, extra=ex) + F.cabeza()


@diseno("top_tirantes", "#f2635a", ARRIBA_BOX)
def _(L):
    F = Figura("oscura", "negro", "chino"); T = Tela("#bfe0d4")
    _, p = pantalon_neutro(L, NEGRO)
    g = cuerpo_base([(CX, 116, 1), (CX + 9, 111), (CX + 18.5, 102.5, 1), (CX + 23, 113), (CX + 30.8, 125, 1), (CX + 32, 142), (CX + 31, 164), (CX + 35.6, 190), (CX + 38, 208, 1), (CX, 211)])
    ex = ""
    for pts, w, o, cl in [([(-20, 118), (-8, 133), (6, 136)], 3.4, .5, 0), ([(22, 122), (12, 138), (-2, 143)], 3.4, .5, 0), ([(-22, 146), (-24, 176), (-25, 210)], 5, .5, 0), ([(14, 150), (17, 178), (19, 210)], 5, .55, 0), ([(-4, 152), (-6, 182), (-3, 212)], 4.6, .42, 0), ([(-28, 140), (-28, 170), (-32, 204)], 4.6, .7, 1), ([(6, 150), (9, 180), (10, 210)], 4, .6, 1)]:
        ex += doblez([(CX + a, b) for a, b in pts], T, w, o, .6, cl)
    tir = "".join(linea([(CX + m * 18.5, 103), (CX + m * 21, hombro(21) - .6)], T.c, 1.6) for m in (1, -1))
    return F.atras() + F.cuerpo(False) + p + tir + prenda(L, g, T, 6, extra=ex) + F.brazo(g, 180) + F.cabeza()


@diseno("kimono_abierto", "#bfe3d3", (14, 4, 212, 336))
def _(L):
    F = Figura("canela", "negro", "chongo", "#8a5a34", "sandalia"); T = Tela("#c8412f", "flores", "#ffd9a8")
    _, p = pantalon_neutro(L, MEZCLILLA); top = top_liso(L, BLANCO, hasta=174)
    out = ""
    for m in (1, -1):
        q = [(CX + m * 8, 82, 1), (CX + m * 20, 88), (CX + m * 33, 94), (CX + m * 43, 103), (CX + m * 56, 136), (CX + m * 66, 171, 1), (CX + m * 43, 183, 1), (CX + m * 38.5, 168), (CX + m * 37, 200), (CX + m * 45, 262), (CX + m * 50, 306, 1), (CX + m * 34, 311), (CX + m * 18, 310, 1), (CX + m * 14, 240), (CX + m * 12, 160), (CX + m * 10.5, 110)]
        g = poly(q); ex = ""
        for a, b, c, w, o, cl in [(26, 28, 32, 5.6, .55, 0), (34, 37, 42, 4.6, .5, 0), (20, 21, 24, 4, .4, 1)]:
            ex += doblez([(CX + m * a, 150), (CX + m * b, 220), (CX + m * c, 312)], T, w, o, .75, cl)
        ex += doblez([(CX + m * 30, 104), (CX + m * 38, 134), (CX + m * 41, 168)], T, 5, .6) + doblez([(CX + m * 42, 110), (CX + m * 52, 142), (CX + m * 58, 172)], T, 4, .45)
        banda = poly([(CX + m * 6.5, 80, 1), (CX + m * 12.4, 84, 1), (CX + m * 15, 110), (CX + m * 17, 160), (CX + m * 19, 240), (CX + m * 23, 311, 1), (CX + m * 17, 311.6, 1), (CX + m * 13, 240), (CX + m * 11, 160), (CX + m * 9.4, 110)])
        out += prenda(L, g, T, 5, extra=ex) + prenda(L, banda, Tela("#33203a"), 2)
    return F.atras() + F.cuerpo(False) + F.brazo() + p + top + out + F.cabeza()


# ==================== CHALECO ====================

@diseno("chaleco_mujer", "#d6c8f5", ARRIBA_BOX)
def _(L):
    F = Figura("morena", "cafe", "coleta"); T = Tela("#c08a4e")
    g0, p = pantalon_neutro(L, BLANCO, 172)
    g = cuerpo_base([(CX, 134, 1), (CX + 8.6, 112), (CX + 14.5, hombro(14.5) - 1, 1)] + hombro_linea(15, 27) + [(CX + 28, hombro(28) - 1, 1), (CX + 26, 108), (CX + 27, 120), (CX + 31.4, 131, 1)] + lados([142, 152, 162, 172], lambda y: 1.8) + [(CX + 32.5, 194), (CX + 36, 205, 1), (CX + 16, 221, 1), (CX, 207, 1)])
    ex = "".join(doblez([(CX + m * 14.5, 140), (CX + m * 13, 168), (CX + m * 15, 204)], T, 1.8, 1) + doblez([(CX + m * 31, 139), (CX + m * 24, 138), (CX + m * 16, 134)], T, 1.6, .9) for m in (1, -1))
    ex += linea([(CX, 134), (CX, 208)], T.dk2, 1.1) + "".join(f'<path d="{d([(CX + m * 12, 185, 1), (CX + m * 26, 181.6, 1), (CX + m * 26.6, 185.6, 1), (CX + m * 12.4, 189, 1)])}" fill="{T.dk}"/>' for m in (1, -1))
    ex += doblez([(CX - 22, 150), (CX - 15, 160), (CX - 4, 163)], T, 2.6, .5) + doblez([(CX - 26, 126), (CX - 25, 140), (CX - 21, 156)], T, 4, .4, .5, True) + linea([(CX - 15.4, 88), (CX - 9.6, 112), (CX, 136), (CX + 9.6, 112), (CX + 15.4, 88)], T.lt, .7, .8, "2.2 1.7")
    return F.atras() + F.cuerpo(False) + p + prenda(L, g, T, 6, extra=ex) + botones(CX + 2.6, [141, 156, 171, 186], "#4a2a20", 1.8) + F.brazo(g, 200) + F.cabeza()



# ==================== FALDAS ====================

def pretina(L, T, y=168, w=21.6, alto=6.4):
    g = poly([(CX - w, y, 1), (CX, y + 1.8), (CX + w, y, 1), (CX + w + 1.2, y + alto, 1), (CX, y + alto + 2), (CX - w - 1.2, y + alto, 1)])
    return prenda(L, g, T, 3) + linea([(CX - w - 1.2, y + alto), (CX, y + alto + 2), (CX + w + 1.2, y + alto)], T.dk2, .8, .8)


@diseno("falda_linea_a", "#d6c8f5", ABAJO_BOX)
def _(L):
    F = Figura("canela", "negro", "largo", TINTA, "botin"); T = Tela("#d8582f")
    g = cuerpo_base([(CX, 173), (CX + 22.4, 172, 1), (CX + 32, 192), (CX + 40, 222), (CX + 49, 270), (CX + 57, 318, 1)] + bajo(318, 57, 8)[1:])
    ex = "".join(doblez([(CX + m * 12, 173), (CX + m * 13.6, 186), (CX + m * 15.6, 198)], T, 1.8, 1) for m in (1, -1))
    for a, b, c, w, o, cl in [(-15, -22, -30, 6, .55, 0), (16, 22, 30, 6, .6, 0), (0, -1, 2, 4.4, .42, 0), (-24, -36, -45, 5, .45, 1), (9, 12, 16, 4, .3, 1)]:
        ex += doblez([(CX + a, 196), (CX + b, 256), (CX + c, 326)], T, w, o, .8, cl)
    ex += linea([(CX - 57, 313.6), (CX, 321.6), (CX + 57, 313.6)], T.lt, .7, .9, "2.2 1.7")
    return F.atras() + F.cuerpo() + F.sombra(g) + top_liso(L, BLANCO) + prenda(L, g, T, 7, extra=ex) + pretina(L, T) + F.brazo(TOP[0]) + F.cabeza()


@diseno("falda_recta", "#f2635a", ABAJO_BOX)
def _(L):
    F = Figura("clara", "negro", "bob", "#f8f4ee"); T = Tela("#2f2b3d")
    g = cuerpo_base([(CX, 173), (CX + 22.4, 172, 1)] + lados([186, 202, 218, 234], lambda y: 1.4) + [(CX + 33.4, 262), (CX + 30.6, 300), (CX + 28.6, 334, 1), (CX, 336)])
    ex = "".join(doblez([(CX + m * x, 173), (CX + m * (x + .8), 184), (CX + m * (x + 1.8), 195)], T, 1.7, 1) for m in (1, -1) for x in (9, 16))
    ex += doblez([(CX - 26, 206), (CX - 26, 258), (CX - 22, 320)], T, 5, .5, .5, True) + doblez([(CX + 3, 236), (CX + 2, 270), (CX - 4, 306)], T, 5, .7) + doblez([(CX - 14, 226), (CX, 232), (CX + 16, 227)], T, 3, .6)
    ex += linea([(CX - 29, 329.6), (CX, 331.6), (CX + 29, 329.6)], T.lt, .7, .8, "2.2 1.7")
    return F.atras() + F.cuerpo() + F.sombra(g) + top_liso(L, Tela("#f7d9c4")) + prenda(L, g, T, 6, extra=ex) + pretina(L, T) + F.brazo(TOP[0]) + F.cabeza()


@diseno("falda_media_campana", "#1f6f74", ABAJO_BOX)
def _(L):
    F = Figura("morena", "negro", "trenza", "#c8282f"); T = Tela("#f6b92b")
    g, rev, ex = falda(L, T, 173, 22.4, 326, 80, 5, 5.2, 10, .46)
    return F.atras() + F.cuerpo() + F.sombra(g) + top_liso(L, BLANCO) + rev + prenda(L, g, T, 7, extra=ex) + pretina(L, T) + F.brazo(TOP[0]) + F.cabeza()


@diseno("falda_campana", "#ffcfb3", ABAJO_BOX)
def _(L):
    F = Figura("oscura", "negro", "chino", "#f8f4ee"); T = Tela("#2f6fb3", "flores", "#ffe3ec")
    g, rev, ex = falda(L, T, 173, 22.4, 306, 92, 7, 6.4, 13, .50, pliegue=.55)
    return F.atras() + F.cuerpo() + F.sombra(g) + top_liso(L, BLANCO, "barco", 95, 20) + rev + prenda(L, g, T, 7, extra=ex) + pretina(L, Tela("#2f6fb3")) + F.brazo(TOP[0]) + F.cabeza()


@diseno("falda_olanes", "#bcd3f2", ABAJO_BOX)
def _(L):
    F = Figura("canela", "cafe", "coleta", "#8a5a34", "sandalia"); T = Tela("#f28fa5")
    out = ""
    for y0, w0, y1, w1, n, s in [(272, 46, 352, 66, 5, 5), (218, 37, 284, 54, 4, 6), (172, 22.4, 229, 43, 4, 7)]:
        g, rev, ex = falda(L, T, y0, w0, y1, w1, n, 3.0, 6, .62, pliegue=.45, arriba=.1)
        ex += frunces(T, y0 + 1, w0, 15, 20, s, .75, 1.6, 1.16)
        out += (rev if y0 == 272 else f'<path d="{pd(affinity.translate(g, 0, 3).difference(g))}" fill="{T.dk2}" opacity=".35"/>') + prenda(L, g, T, 6, extra=ex)
        if y0 == 272: base = g
    cin = prenda(L, poly([(CX - 21.8, 166.6, 1), (CX, 168.4), (CX + 21.8, 166.6, 1), (CX + 22.8, 174, 1), (CX, 176), (CX - 22.8, 174, 1)]), T, 3, extra="".join(linea([(CX + x, 166), (CX + x * 1.03, 176)], T.dk, .9, .8) for x in range(-20, 21, 4)))
    return F.atras() + F.cuerpo() + F.sombra(base) + top_liso(L, BLANCO) + out + cin + F.brazo(TOP[0]) + F.cabeza()


@diseno("falda_cruzada", "#ffd32e", ABAJO_BOX)
def _(L):
    F = Figura("morena", "negro", "largo", "#8a5a34", "sandalia"); T = Tela("#23745e")
    y1 = 350
    g = cuerpo_base([(CX, 173), (CX + 22.4, 172, 1), (CX + 32, 192), (CX + 37.5, 216), (CX + 45, 280), (CX + 52, y1, 1)] + bajo(y1, 52, 7)[1:])
    abre = poly([(CX + 13, 172, 1), (CX + 13.6, 240), (CX + 16, 300), (CX + 21, y1 + 12, 1), (CX + 34, y1 + 12, 1), (CX + 22, 296), (CX + 15, 240)])
    ex = f'<path d="{pd(poly([(CX + 13, 168, 1), (CX + 13.6, 240), (CX + 17, 300), (CX + 25, y1 + 14, 1), (CX + 80, y1 + 14, 1), (CX + 60, 168, 1)]))}" fill="{T.dk}" opacity=".55"/>'
    ex += doblez([(CX + 13, 172), (CX + 13.6, 240), (CX + 17, 300), (CX + 25, y1 + 10)], T, 4.4, 1, .7)
    for a, b, c, w, o, cl in [(8, -4, -18, 6, .55, 0), (10, 4, -2, 5, .5, 0), (-12, -22, -30, 6, .5, 0), (2, -14, -32, 5, .45, 1), (-20, -32, -41, 5, .45, 1), (24, 30, 38, 5, .6, 0)]:
        ex += doblez([(CX + a, 178), (CX + b, 256), (CX + c, y1 + 4)], T, w, o, .78, cl)
    lazo = prenda(L, poly([(CX + 18, 172, 1), (CX + 27, 192), (CX + 31, 226, 1), (CX + 24.4, 228, 1), (CX + 21, 198), (CX + 13, 174, 1)]), T, 2) + prenda(L, poly([(CX + 14, 172, 1), (CX + 15, 194), (CX + 12, 216, 1), (CX + 6, 214, 1), (CX + 8.6, 192), (CX + 10, 173, 1)]), T, 2)
    lazo += prenda(L, poly([(CX + 13, 170, 1), (CX + 3, 161), (CX - 4, 165.6), (CX + 1, 174), (CX + 13, 173, 1)]), T, 2) + prenda(L, poly([(CX + 16, 170, 1), (CX + 27, 160.6), (CX + 34, 165.4), (CX + 29, 174), (CX + 16, 173, 1)]), T, 2) + prenda(L, poly([(CX + 11.4, 167), (CX + 17.4, 166.6), (CX + 18.2, 172), (CX + 17, 176), (CX + 12, 175.8)]), T, 2)
    return F.atras() + F.cuerpo() + F.sombra(g) + top_liso(L, BLANCO) + prenda(L, g, T, 6, extra=ex) + pretina(L, T) + lazo + F.brazo(TOP[0]) + F.cabeza()


@diseno("falda_tableada", "#fbc0d2", ABAJO_BOX)
def _(L):
    F = Figura("clara", "cobre", "trenza", "#f8f4ee", "tenis"); T = Tela("#2d4a7c", "cuadros", "#d8e3f4")
    y1 = 296; w1 = 58
    n = 8; xs = [(-1 + 2 * i / n) for i in range(n + 1)]
    hem = []
    for i in range(n):
        a = CX + w1 * xs[i]; b = CX + w1 * xs[i + 1]; f = lambda x: y1 + 8 * (1 - ((x - CX) / w1) ** 2)
        hem += [(a + 1.0, f(a) - 3.2), (a + 1.6, f(a)), (b - 1.6, f(b)), (b - 1.0, f(b) - 3.2)]
    g = Polygon([(CX - 22.4, 172), (CX, 173.6), (CX + 22.4, 172), (CX + 33, 192), (CX + 41, 222), (CX + 50, 260), (CX + w1, y1)] + hem[::-1] + [(CX - w1, y1), (CX - 50, 260), (CX - 41, 222), (CX - 33, 192)]).buffer(0)
    ex = ""; gr = L.vert(T.dk, 172, y1, .25, 1)
    for x in xs[1:-1]:
        t = CX + 22.4 * x; m = CX + 40 * x; h = CX + w1 * x
        ex += f'<path d="M{t:.1f},172C{t + (m - t) * .5:.1f},196 {m:.1f},214 {h - 5.4:.1f},{y1 + 12}L{h + 1:.1f},{y1 + 12}C{m + 1:.1f},216 {t + (m - t) * .5 + .6:.1f},196 {t + .6:.1f},172Z" fill="{gr}" opacity=".75"/>' + linea([(t, 172), (m, 222), (h, y1 + 10)], T.dk2, .9, .9)
        ex += doblez([(t + 2.2, 180), (m + 4.4, 226), (h + 6.4, y1 + 6)], T, 2.4, .35, .8, True)
    return F.atras() + F.cuerpo() + F.sombra(g) + top_liso(L, BLANCO) + prenda(L, g, T, 6, extra=ex) + pretina(L, Tela("#2d4a7c")) + F.brazo(TOP[0]) + F.cabeza()


@diseno("falda_sirena", "#bfe3d3", ABAJO_BOX)
def _(L):
    F = Figura("canela", "negro", "chongo", "#8e1f2b"); T = Tela("#8e1f4b")
    y1 = 372
    n = 70; xs = np.linspace(1, -1, n + 1); w1 = 52
    orilla = lambda x: y1 + 8 * (1 - x * x) + 4.2 * math.cos(x * 5 * math.pi) * (1 - .3 * abs(x))
    lado = [(CX + 22.4, 172, 1)] + lados([186, 202, 218, 234], lambda y: 1.6) + [(CX + 33.4, 262), (CX + 29, 292), (CX + 29.4, 312), (CX + 38, 344), (CX + w1, orilla(1), 1)]
    iz = [mir(p) for p in reversed(lado)]
    g = Polygon(np.concatenate([dense(lado, closed=False), [(CX + w1 * x, orilla(x)) for x in xs], dense(iz, closed=False)])).buffer(0)
    rev = f'<path d="{pd(Polygon([(CX - 49, y1 - 6), (CX + 49, y1 - 6)] + [(CX + 49 * x, y1 + 4 * (1 - x * x) + 1) for x in xs]).buffer(0).intersection(g.convex_hull))}" fill="{T.dk2}"/>'
    ex = ""
    for m in (1, -1):
        ex += linea([(CX + m * 7.6, 174), (CX + m * 11.6, 218), (CX + m * 10, 296), (CX + m * 18, y1 + 8)], T.dk2, 1, .9)
    gr = L.vert(T.dk, 290, y1, 0, 1); gl = L.vert(T.lt, 290, y1, 0, .7)
    for x in (-.8, -.4, 0, .4, .8):
        x0 = CX + 29 * x * .9; xx = x + .2 if x < .8 else x
        h = CX + w1 * x
        ex += f'<path d="M{x0:.1f},296C{x0:.1f},326 {h - 1:.1f},340 {h + 4.6:.1f},{y1 + 14}L{h - 5:.1f},{y1 + 14}C{h - 4:.1f},342 {x0 - .6:.1f},326 {x0:.1f},296Z" fill="{gr}" opacity=".7"/>'
        ex += f'<path d="M{x0 - 4:.1f},304C{x0 - 4:.1f},330 {h - 9:.1f},346 {h - 10.6:.1f},{y1 + 14}L{h - 6.6:.1f},{y1 + 14}C{h - 6:.1f},346 {x0 - 3:.1f},330 {x0 - 4:.1f},304Z" fill="{gl}" opacity=".6"/>'
    ex += doblez([(CX - 27, 204), (CX - 27, 250), (CX - 23, 300)], T, 5, .45, .5, True) + doblez([(CX + 3, 236), (CX + 2, 264), (CX - 3, 290)], T, 4, .45)
    return F.atras() + F.cuerpo() + F.sombra(g) + top_liso(L, Tela("#f4e3cf")) + rev + prenda(L, g, T, 6, extra=ex) + pretina(L, T) + F.brazo(TOP[0]) + F.cabeza()


@diseno("falda_satinada", "#33407a", ABAJO_BOX)
def _(L):
    F = Figura("oscura", "negro", "chino", "#f8f4ee", "tenis"); T = Tela("#c7d4c0")
    y1 = 366
    g = cuerpo_base([(CX, 171), (CX + 22, 170, 1), (CX + 30, 188), (CX + 35.4, 210), (CX + 36.4, 236), (CX + 38, 290), (CX + 43, y1, 1)] + bajo(y1, 43, 6)[1:])
    ex = ""
    for pts, w, o, cl in [([(-16, 176), (-4, 190), (16, 196)], 3.6, .4, 0), ([(22, 186), (14, 206), (-4, 226)], 3.4, .4, 0), ([(-26, 196), (-27, 270), (-33, y1)], 8, .75, 1), ([(-14, 192), (-9, 270), (-15, y1 + 4)], 6, .45, 0), ([(10, 236), (13, 300), (12, y1 + 6)], 6, .55, 0), ([(2, 196), (3, 270), (-2, y1)], 7, .8, 1), ([(25, 236), (27, 306), (29, y1 + 6)], 6, .55, 0)]:
        ex += doblez([(CX + a, b) for a, b in pts], T, w, o, .6, cl)
    cin = prenda(L, poly([(CX - 21.4, 166, 1), (CX, 167.8), (CX + 21.4, 166, 1), (CX + 22.4, 172.4, 1), (CX, 174.4), (CX - 22.4, 172.4, 1)]), T, 3, extra="".join(linea([(CX + x, 165), (CX + x * 1.03, 175)], T.dk, .8, .7) for x in range(-20, 21, 4)))
    return F.atras() + F.cuerpo() + F.sombra(g) + top_liso(L, NEGRO) + prenda(L, g, T, 6, extra=ex) + cin + F.brazo(TOP[0]) + F.cabeza()


# ==================== PANTALONES ====================

def pantalon_dibujo(L, T, g, raya=True, bolsillo=True, bragueta=True, bajo_y=418, extra="", sombra=5):
    ex = linea([(CX, 172), (CX, 238)], T.dk2, 1, .9)
    ex += doblez([(CX, 238), (CX - 8, 233), (CX - 20, 226)], T, 3, .55) + doblez([(CX, 238), (CX + 8, 233), (CX + 20, 226)], T, 3, .55)
    if bragueta:
        ex += linea([(CX + 5, 175), (CX + 5, 206), (CX, 216)], T.dk, .8, .9)
    if bolsillo:
        ex += "".join(linea([(CX + m * 19.6, 175), (CX + m * 24.6, 190), (CX + m * 33, 200)], T.dk2, .9, .9) for m in (1, -1))
    return prenda(L, g, T, sombra, extra=ex + extra)


@diseno("pantalon_tiro_alto", "#bcd3f2", ABAJO_BOX)
def _(L):
    F = Figura("clara", "cafe", "chongo", TINTA); T = Tela("#c49a6c")
    g = pantalon(172, 22.4, 238, 21.5, 5.6, 424, (326, 24.5, 5.2))
    ex = "".join(linea([(CX + m * 12, 173), (CX + m * 15, 238), (CX + m * 14.4, 326), (CX + m * 13.4, 424)], T.dk, 1, .9) + doblez([(CX + m * 11, 174), (CX + m * 12.4, 186), (CX + m * 14, 200)], T, 2, .9) for m in (1, -1))
    ex += doblez([(CX - 24, 240), (CX - 22, 320), (CX - 20, 412)], T, 4, .45, .5, True) + doblez([(CX + 8, 250), (CX + 9, 330), (CX + 8, 420)], T, 3.4, .5, .5)
    return F.atras() + F.cuerpo(False) + F.calzado() + top_liso(L, BLANCO) + pantalon_dibujo(L, T, g, extra=ex) + pretina(L, T) + botones(CX, [172.6], T.dk2, 1.4) + F.brazo(TOP[0]) + F.cabeza()


@diseno("palazzo_resorte", "#ffd32e", ABAJO_BOX)
def _(L):
    F = Figura("canela", "negro", "coleta", "#8a5a34", "sandalia"); T = Tela("#a3243a")
    g = pantalon(172, 22, 240, 47, 2.6, 432, (326, 38, 2.0), cad=2.4, curva=1.6)
    ex = ""
    for m in (1, -1):
        for a, b, c, w, o, cl in [(8, 12, 12, 5, .6, 0), (15, 22, 25, 6, .55, 0), (19, 31, 39, 5, .5, 0), (12, 17, 18, 4, .45, 1), (17, 26.6, 32, 4, .4, 1)]:
            ex += doblez([(CX + m * a, 182), (CX + m * b, 300), (CX + m * c, 438)], T, w, o, .75, cl)
    ex += linea([(CX, 240), (CX, 436)], T.dk2, 1.6, .9)
    cin = prenda(L, poly([(CX - 21.6, 165.4, 1), (CX, 167.2), (CX + 21.6, 165.4, 1), (CX + 22.6, 174, 1), (CX, 176), (CX - 22.6, 174, 1)]), T, 3, extra="".join(linea([(CX + x, 164), (CX + x * 1.03, 176)], T.dk, .9, .9) for x in range(-20, 21, 4)))
    return F.atras() + F.cuerpo(False) + F.calzado() + top_liso(L, NEGRO, "barco", 95, 20) + pantalon_dibujo(L, T, g, bolsillo=False, bragueta=False, extra=ex) + cin + F.brazo(TOP[0]) + F.cabeza()


@diseno("short_resorte_mujer", "#fbc0d2", ABAJO_BOX)
def _(L):
    F = Figura("morena", "negro", "bob", "#f8f4ee", "tenis"); T = Tela("#3f8f7c")
    r = [(CX, 173.6), (CX + 22, 172, 1)] + [(CX + media(y) + 2.4, y) for y in (186, 202, 218, 232)] + [(CX + 40.4, 264, 1), (CX + 22, 267.6), (CX + 3.4, 262, 1), (CX, 243, 1)]
    g = poly(r + [mir(p) for p in reversed(r[1:-1])])
    ex = ""
    for m in (1, -1):
        ex += doblez([(CX + m * 12, 180), (CX + m * 18, 220), (CX + m * 21, 268)], T, 4.4, .55, .7) + doblez([(CX + m * 22, 206), (CX + m * 29, 234), (CX + m * 33, 266)], T, 3.6, .5, .7) + linea([(CX + m * 3.6, 258), (CX + m * 22, 263.4), (CX + m * 40, 260)], T.lt, .7, .9, "2.2 1.7")
    cin = prenda(L, poly([(CX - 21.6, 165.4, 1), (CX, 167.2), (CX + 21.6, 165.4, 1), (CX + 22.6, 174, 1), (CX, 176), (CX - 22.6, 174, 1)]), T, 3, extra="".join(linea([(CX + x, 164), (CX + x * 1.03, 176)], T.dk, .9, .9) for x in range(-20, 21, 4)))
    cordon = linea([(CX - 1, 172), (CX - 7, 184), (CX - 6, 199)], "#fff8ee", 1.7) + linea([(CX + 1, 172), (CX + 6, 186), (CX + 4, 203)], "#fff8ee", 1.7) + f'<circle cx="{CX}" cy="172" r="2" fill="#fff8ee"/>'
    return F.atras() + F.cuerpo() + F.sombra(g, 7) + top_liso(L, BLANCO) + pantalon_dibujo(L, T, g, bragueta=False, extra=ex) + cin + cordon + F.brazo(TOP[0]) + F.cabeza()


@diseno("pantalon_basico", "#d6c8f5", ABAJO_BOX)
def _(L):
    F = Figura("oscura", "negro", "chino", "#8e1f2b"); T = Tela("#4a6a8a")
    g = pantalon(172, 22.4, 238, 18.6, 7.2, 422, (326, 21.6, 6.8), cad=.9)
    ex = "".join(doblez([(CX + m * 11, 174), (CX + m * 12, 185), (CX + m * 13.4, 197)], T, 1.9, 1) for m in (1, -1))
    ex += doblez([(CX - 22, 240), (CX - 20, 320), (CX - 17.6, 410)], T, 4, .45, .5, True) + "".join(doblez([(CX + m * 20, 322), (CX + m * 14, 327), (CX + m * 8, 324)], T, 2.4, .5) for m in (1, -1)) + doblez([(CX + 10, 250), (CX + 11, 300), (CX + 9, 330)], T, 3, .4)
    return F.atras() + F.cuerpo(False) + F.calzado() + top_liso(L, Tela("#f7d9c4")) + pantalon_dibujo(L, T, g, extra=ex) + pretina(L, T) + botones(CX, [172.6], "#e8d9b8", 1.4) + F.brazo(TOP[0]) + F.cabeza()


@diseno("pantalon_acampanado", "#f5a524", ABAJO_BOX)
def _(L):
    F = Figura("canela", "cobre", "largo", TINTA, "botin"); T = Tela("#2f4f7f")
    r = [(CX, 173.6), (CX + 22.4, 172, 1)] + [(CX + media(y) + .9, y) for y in (186, 202, 218, 234)] + [(CX + 32.6, 252), (CX + 27, 290), (CX + 22.8, 326), (CX + 23.6, 350), (CX + 30, 390), (CX + 37, 432, 1), (CX + 22, 435.6), (CX + 3.4, 432, 1), (CX + 5.6, 390), (CX + 7, 350), (CX + 6.4, 326), (CX + 4, 290), (CX + .9, 252), (CX, 238, 1)]
    g = poly(r + [mir(p) for p in reversed(r[1:-1])])
    ex = ""
    for m in (1, -1):
        ex += linea([(CX + m * 13, 200), (CX + m * 15.6, 260), (CX + m * 14.6, 326), (CX + m * 18, 380), (CX + m * 21, 434)], T.lt, .7, .55) + doblez([(CX + m * 21, 350), (CX + m * 27, 390), (CX + m * 31, 434)], T, 5, .6, .8) + doblez([(CX + m * 10, 350), (CX + m * 10, 392), (CX + m * 10, 434)], T, 4, .5, .8) + doblez([(CX + m * 21, 322), (CX + m * 15, 327), (CX + m * 8, 324)], T, 2.4, .5)
    ex += doblez([(CX - 27, 236), (CX - 23, 290), (CX - 18, 336)], T, 4, .45, .5, True)
    return F.atras() + F.cuerpo(False) + F.calzado() + top_liso(L, Tela("#f8f4ee", "rayitas", "#c8282f") if False else Tela("#e0454c")) + pantalon_dibujo(L, T, g, extra=ex) + pretina(L, T) + botones(CX, [172.6], "#e8b45a", 1.5) + F.brazo(TOP[0]) + F.cabeza()


@diseno("pantalon_culotte", "#1f6f74", ABAJO_BOX)
def _(L):
    F = Figura("clara", "negro", "trenza", "#c8282f"); T = Tela("#f4e6cf")
    r = [(CX, 173.6), (CX + 22.4, 172, 1)] + [(CX + media(y) + 2, y) for y in (186, 202, 218, 234)] + [(CX + 38.6, 270), (CX + 43, 326), (CX + 46, 362, 1), (CX + 25, 366.4), (CX + 3, 362, 1), (CX + 1.6, 300), (CX, 240, 1)]
    g = poly(r + [mir(p) for p in reversed(r[1:-1])])
    ex = ""
    for m in (1, -1):
        ex += doblez([(CX + m * 10, 174), (CX + m * 12, 186), (CX + m * 14, 200)], T, 2, 1) + linea([(CX + m * 12, 174), (CX + m * 18, 240), (CX + m * 23, 365)], T.dk, 1, .9) + doblez([(CX + m * 22, 206), (CX + m * 31, 280), (CX + m * 36, 366)], T, 5.4, .6, .75) + doblez([(CX + m * 5, 250), (CX + m * 9, 310), (CX + m * 10, 366)], T, 4.6, .5, .75) + linea([(CX + m * 3, 357.6), (CX + m * 25, 362), (CX + m * 45.6, 357.6)], T.dk, .7, .9, "2.2 1.7")
    return F.atras() + F.cuerpo() + F.sombra(g, 8) + top_liso(L, MARINO) + pantalon_dibujo(L, T, g, extra=ex) + pretina(L, T) + botones(CX, [172.6], T.dk2, 1.4) + F.brazo(TOP[0]) + F.cabeza()


def hoja(ids, out, cols=5, w=360):
    import subprocess, os
    fs = []
    for i in ids:
        f, bg, box = D[i]; L = Lienzo(); body = f(L)
        p = f"/tmp/arte_{i}"
        open(p + ".svg", "w").write(svg(body, box=box, bg=bg, w=w, defs=L.defs)); subprocess.run(["rsvg-convert", p + ".svg", "-o", p + ".png"], check=True); fs.append(p + ".png")
    subprocess.run(["montage", *fs, "-tile", f"{cols}x", "-geometry", "+6+6", "-gravity", "south", out], check=True)


if __name__ == "__main__":
    import sys
    ids = [i for i in D if any(i.startswith(a) for a in sys.argv[2:])] if len(sys.argv) > 2 else list(D)
    hoja(ids, sys.argv[1] if len(sys.argv) > 1 else "/tmp/hoja_m.png")
