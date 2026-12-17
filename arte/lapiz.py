"""Lápiz para las ilustraciones de los tutoriales: lo mismo sale como SVG (para revisar) y como vector de Android."""
import math, re
import numpy as np
from trazo import d as curva, dense, mix

TINTA, HILO, BLANCO, ACERO, ACERO2 = "#241314", "#FFD32E", "#FFFDF8", "#C9CFDA", "#8E96A8"
# cada tela: derecho, puntos del derecho, revés
CORAL = ("#F2635A", "#FFC2B5", "#FFE4DB")
AZUL = ("#33407A", "#8FA0E0", "#CBD3F2")
MOSTAZA = ("#F5A524", "#FFD891", "#FFEBC7")
PAPEL = "#FFFDF8"


def num(v): return f"{v:.1f}".rstrip("0").rstrip(".") if abs(v) > 1e-9 else "0"


def muestra(p, paso=24):
    """Convierte un path con M L H V C Q A Z absolutos en polilíneas."""
    tok = re.findall(r"[MLHVCQAZ]|-?\d*\.?\d+(?:e-?\d+)?", p); i = 0; out = []; act = []; cur = (0, 0); ini = (0, 0); cmd = None
    def n():
        nonlocal i
        v = float(tok[i]); i += 1; return v
    while i < len(tok):
        if tok[i].isalpha(): cmd = tok[i]; i += 1
        if cmd == "M":
            if len(act) > 1: out.append(np.array(act))
            cur = ini = (n(), n()); act = [cur]; cmd = "L"
        elif cmd == "L": cur = (n(), n()); act.append(cur)
        elif cmd == "H": cur = (n(), cur[1]); act.append(cur)
        elif cmd == "V": cur = (cur[0], n()); act.append(cur)
        elif cmd == "C":
            a, b, c = (n(), n()), (n(), n()), (n(), n())
            for k in range(1, paso + 1):
                t = k / paso; u = 1 - t
                act.append(tuple(u**3*cur[j] + 3*u*u*t*a[j] + 3*u*t*t*b[j] + t**3*c[j] for j in (0, 1)))
            cur = c
        elif cmd == "Q":
            a, c = (n(), n()), (n(), n())
            for k in range(1, paso + 1):
                t = k / paso; u = 1 - t
                act.append(tuple(u*u*cur[j] + 2*u*t*a[j] + t*t*c[j] for j in (0, 1)))
            cur = c
        elif cmd == "Z":
            act.append(ini); cur = ini; cmd = None
        else: raise ValueError(cmd)
    if len(act) > 1: out.append(np.array(act))
    return out


def lon(c): return np.concatenate([[0], np.cumsum(np.linalg.norm(np.diff(c, axis=0), axis=1))])


def en(c, s):
    L = lon(c); s = min(max(s, 0), L[-1])
    return np.array([np.interp(s, L, c[:, 0]), np.interp(s, L, c[:, 1])])


def poli(c, cerrar=False): return "M" + "L".join(f"{num(x)},{num(y)}" for x, y in c) + ("Z" if cerrar else "")


def circ(x, y, r):
    x, y, r = round(float(x), 1), round(float(y), 1), round(float(r), 1)
    return f"M{num(x-r)},{num(y)}A{num(r)},{num(r)} 0 1 0 {num(x+r)},{num(y)}A{num(r)},{num(r)} 0 1 0 {num(x-r)},{num(y)}Z"


def elip(x, y, a, b): return f"M{num(x-a)},{num(y)}A{num(a)},{num(b)} 0 1 0 {num(x+a)},{num(y)}A{num(a)},{num(b)} 0 1 0 {num(x-a)},{num(y)}Z"


def caja(x, y, w, h, r=0):
    if r <= 0: return f"M{num(x)},{num(y)}H{num(x+w)}V{num(y+h)}H{num(x)}Z"
    return (f"M{num(x+r)},{num(y)}H{num(x+w-r)}A{num(r)},{num(r)} 0 0 1 {num(x+w)},{num(y+r)}V{num(y+h-r)}A{num(r)},{num(r)} 0 0 1 {num(x+w-r)},{num(y+h)}"
            f"H{num(x+r)}A{num(r)},{num(r)} 0 0 1 {num(x)},{num(y+h-r)}V{num(y+r)}A{num(r)},{num(r)} 0 0 1 {num(x+r)},{num(y)}Z")


class Lapiz:
    """Lienzo de 200 × 140."""
    def __init__(s): s.e = []; s.n = 0

    # --- base
    def f(s, p, c, a=1.0, eo=False): s.e.append(("p", p, c, None, 0, a, eo, "round")); return s
    def l(s, p, c=TINTA, w=1.4, a=1.0, cap="round"): s.e.append(("p", p, None, c, w, a, False, cap)); return s
    def abre(s, clip): s.e.append(("g", clip))
    def cierra(s): s.e.append(("/g",))
    def gira(s, ang, x, y, dx=0, dy=0, k=1.0): s.e.append(("t", ang, x, y, dx, dy, k))

    # --- tela
    def tela(s, p, t=CORAL, cara="d", borde=True, paso=9.0, sombra=None, puntos=True):
        """cara: d = derecho (con puntitos), r = revés (liso)."""
        s.f(p, t[0] if cara == "d" else t[2])
        if cara == "d" and puntos:
            c = np.concatenate(muestra(p)); x0, y0 = c.min(0); x1, y1 = c.max(0)
            q = ""
            j = 0; y = y0 + paso * .5
            while y < y1:
                x = x0 + (paso * .5 if j % 2 == 0 else paso)
                while x < x1: q += f"M{num(x)},{num(y)}h.1"; x += paso
                y += paso * .5 * 1.0; j += 1
            s.abre(p); s.l(q, t[1], 2); s.cierra()
        if sombra: s.abre(p); s.f(sombra, TINTA, .13); s.cierra()
        if borde: s.l(p, mix(t[0], TINTA, .45), 1.2)
        return s

    def papel(s, p): s.f(p, PAPEL); s.l(p, TINTA, 1.2); return s

    # --- hilo
    def punt(s, p, largo=5.2, hueco=3.2, w=2.2, c=HILO, hasta=1.0, desde=0.0):
        q = ""
        for pl in muestra(p):
            L = lon(pl)[-1]; a = L * desde
            while a < L * hasta - .6:
                b = min(a + largo, L * hasta)
                pts = [en(pl, a), *[en(pl, a + (b - a) * k / 4) for k in (1, 2, 3)], en(pl, b)]
                q += poli(pts); a += largo + hueco
        s.l(q, TINTA, w + 1.5); s.l(q, c, w); return s

    def hilo(s, p, w=2.0, c=HILO): s.l(p, TINTA, w + 1.5); s.l(p, c, w); return s

    def zig(s, a, b, alto=5, paso=5, w=1.9):
        a, b = np.array(a, float), np.array(b, float); L = np.linalg.norm(b - a); t = (b - a) / L; nrm = np.array([-t[1], t[0]])
        n = int(L / paso); pts = [a + t * (L * k / n) + nrm * (alto / 2 if k % 2 else -alto / 2) for k in range(n + 1)]
        return s.hilo(poli(pts), w)

    # --- herramientas
    def flecha(s, p, c=TINTA, w=2.2, punta=6.5):
        pl = muestra(p)[-1]; q = pl[-1]; L = lon(pl)[-1]; r = en(pl, L - punta * .9); t = (q - r) / np.linalg.norm(q - r)
        nrm = np.array([-t[1], t[0]]); base = q - t * punta
        pl2 = np.array([en(pl, k * (L - punta * .8) / 30) for k in range(31)])
        s.l(poli(pl2), c, w); s.f(poli([q, base + nrm * punta * .55, base - nrm * punta * .55], True), c); return s

    def alfiler(s, x, y, ang=0, largo=26, c="#C8282F"):
        a = math.radians(ang); dx, dy = math.sin(a), math.cos(a)
        s.l(f"M{num(x)},{num(y)}L{num(x+dx*largo)},{num(y+dy*largo)}", TINTA, 2.4); s.l(f"M{num(x)},{num(y)}L{num(x+dx*largo)},{num(y+dy*largo)}", ACERO, 1.2)
        s.f(circ(x, y, 3.4), TINTA); s.f(circ(x, y, 2.6), c); return s

    def aguja(s, x, y, ang=0, largo=46):
        """Aguja de mano: (x, y) es la punta; ang = hacia dónde queda el ojo (0 = arriba)."""
        a = math.radians(ang); t = np.array([math.sin(a), -math.cos(a)]); n = np.array([t[1] * -1, t[0]]); P = np.array([x, y], float)
        def q(u, v): return P + t * u + n * v
        g = 1.9
        cuerpo = [q(0, 0), q(largo * .35, g * .75), q(largo - 8, g), q(largo - 2, g), q(largo, 0), q(largo - 2, -g), q(largo - 8, -g), q(largo * .35, -g * .75)]
        s.f(curva([(*cuerpo[0], 1), *map(tuple, cuerpo[1:])]), ACERO); s.l(curva([(*cuerpo[0], 1), *map(tuple, cuerpo[1:])]), TINTA, 1.1)
        s.l(poli([q(largo - 8, 0), q(largo - 3.5, 0)]), TINTA, 1.5)
        return tuple(q(largo - 5.5, 0))

    def pie(s, x, y, ang=0, k=1.25):
        """Prensatelas visto desde arriba; (x, y) es donde entra la aguja y ang, hacia dónde avanza (0 = derecha)."""
        a = math.radians(ang); ca, sa = math.cos(a), math.sin(a)
        def T(v): return re.sub(r"(-?\d+\.?\d*),(-?\d+\.?\d*)", lambda m: f"{num(x+(float(m[1])*ca-float(m[2])*sa)*k)},{num(y+(float(m[1])*sa+float(m[2])*ca)*k)}", v)
        p = T("M-13,-7C-13,-9 -12,-10 -10,-10L12,-10C17,-10 19,-8 19,-6C19,-4 17,-2.6 14,-2.6L-1,-2.6C-3,-2.6 -4,-1.6 -4,0C-4,1.6 -3,2.6 -1,2.6L14,2.6C17,2.6 19,4 19,6C19,8 17,10 12,10L-10,10C-12,10 -13,9 -13,7Z")
        s.f(p, ACERO); s.l(p, TINTA, 1.4); q = T("M-12,-5L-5,-5L-5,5L-12,5Z"); s.f(q, ACERO2); s.l(q, TINTA, 1.1)
        s.l(T("M0,-7.4L12,-7.4"), BLANCO, 1.3, .8); s.f(circ(x, y, 1.9), TINTA); return s

    def plancha(s, x, y, k=1.0, c="#33407A"):
        """(x, y) es la punta de la suela, a la izquierda."""
        def T(v): return re.sub(r"(-?\d+\.?\d*),(-?\d+\.?\d*)", lambda m: f"{num(x+float(m[1])*k)},{num(y+float(m[2])*k)}", v)
        cuerpo = T("M0,0C8,-14 26,-26 46,-27L78,-27C84,-27 86,-24 87,-18L89,-7L89,0Z"); asa = T("M36,-26C38,-42 48,-46 58,-46L78,-46C86,-46 90,-40 88,-27L80,-27C80,-34 78,-37 73,-37L60,-37C52,-37 47,-34 46,-27Z")
        s.f(asa, TINTA); s.f(cuerpo, c); s.l(cuerpo, TINTA, 1.4); s.f(T("M-3,0L90,0L90,5L-1,5Z"), ACERO); s.l(T("M-3,0L90,0L90,5L-1,5Z"), TINTA, 1.2)
        s.f(circ(x + 66 * k, y - 14 * k, 5 * k), HILO); return s

    def vapor(s, x, y):
        for i in range(3): s.l(f"M{x+i*9},{y}C{x+i*9-5},{y-5} {x+i*9+5},{y-9} {x+i*9},{y-15}", BLANCO, 2.2)
        return s

    def tijera(s, x, y, ang=0, k=1.0):
        """(x, y) es la punta; ang gira el mango."""
        a = math.radians(ang); ca, sa = math.cos(a), math.sin(a)
        def T(v): return re.sub(r"(-?\d+\.?\d*),(-?\d+\.?\d*)", lambda m: f"{num(x+(float(m[1])*ca-float(m[2])*sa)*k)},{num(y+(float(m[1])*sa+float(m[2])*ca)*k)}", v)
        h1 = T("M0,-5C16,-9 30,-5 40,0L38,5C26,4 12,0 0,-5Z"); h2 = T("M0,5C16,9 30,5 40,0L38,-5C26,-4 12,0 0,5Z")
        for h, c in ((h1, ACERO), (h2, ACERO2)): s.f(h, c); s.l(h, TINTA, 1.1)
        for sg in (1, -1):
            s.l(T(f"M38,{2*sg}C46,{4*sg} 50,{8*sg} 54,{9*sg}"), TINTA, 6 * k); s.l(T(f"M38,{2*sg}C46,{4*sg} 50,{8*sg} 54,{9*sg}"), "#C8282F", 3.8 * k)
            c = T(f"M54,{9*sg}C56,{2*sg} 72,{1*sg} 74,{9*sg}C76,{18*sg} 58,{19*sg} 54,{9*sg}Z"); s.l(c, TINTA, 6 * k); s.l(c, "#C8282F", 3.8 * k)
        px, py = x + 38 * ca * k, y + 38 * sa * k
        s.f(circ(px, py, 2.1 * k), TINTA); return s

    def gis(s, x, y, ang=-35):
        a = math.radians(ang); ca, sa = math.cos(a), math.sin(a)
        def T(v): return re.sub(r"(-?\d+\.?\d*),(-?\d+\.?\d*)", lambda m: f"{num(x+float(m[1])*ca-float(m[2])*sa)},{num(y+float(m[1])*sa+float(m[2])*ca)}", v)
        p = T("M0,0L8,-9L34,-9L34,9L8,9Z"); s.f(p, BLANCO); s.l(p, TINTA, 1.3); s.l(T("M14,-9L14,9"), TINTA, .8, .4); return s

    def piquete(s, x, y, ang=0, n=1, largo=7):
        a = math.radians(ang); t = np.array([math.sin(a), -math.cos(a)]); m = np.array([-t[1], t[0]])
        for i in range(n):
            q = np.array([x, y], float) + m * (i - (n - 1) / 2) * 4; s.l(poli([q, q + t * largo]), TINTA, 2)
        return s

    def boton(s, x, y, r=5, c=BLANCO):
        s.f(circ(x, y, r), c); s.l(circ(x, y, r), TINTA, 1.2)
        for dx in (-1, 1):
            for dy in (-1, 1): s.f(circ(x + dx * r * .28, y + dy * r * .28, max(r * .13, .7)), TINTA)
        return s

    # --- salida
    def svg(s, fondo=None, w=200, h=140):
        o = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}">']
        if fondo: o.append(f'<rect width="{w}" height="{h}" fill="{fondo}"/>')
        k = 0
        for e in s.e:
            if e[0] == "p":
                _, p, fc, sc, sw, a, eo, cap = e
                o.append(f'<path d="{p}" fill="{fc or "none"}"' + (f' stroke="{sc}" stroke-width="{sw}" stroke-linecap="{cap}" stroke-linejoin="round"' if sc else "") + (f' opacity="{a}"' if a < 1 else "") + (' fill-rule="evenodd"' if eo else "") + "/>")
            elif e[0] == "g":
                k += 1; o.append(f'<clipPath id="c{id(s)}_{k}"><path d="{e[1]}"/></clipPath><g clip-path="url(#c{id(s)}_{k})">')
            elif e[0] == "t": o.append(f'<g transform="translate({e[4]} {e[5]}) rotate({e[1]} {e[2]} {e[3]}) translate({e[2]} {e[3]}) scale({e[6]}) translate({-e[2]} {-e[3]})">')
            else: o.append("</g>")
        return "\n".join(o) + "</svg>"

    def xml(s, w=200, h=140):
        o = ['<?xml version="1.0" encoding="utf-8"?>', '<!-- Se genera con arte/pasos.py. -->',
             f'<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="{w}dp" android:height="{h}dp" android:viewportWidth="{w}" android:viewportHeight="{h}">']
        def c(v): return v.upper()
        for e in s.e:
            if e[0] == "p":
                _, p, fc, sc, sw, a, eo, cap = e
                t = f'<path android:pathData="{p}"'
                if fc: t += f' android:fillColor="{c(fc)}"' + (f' android:fillAlpha="{a}"' if a < 1 else "") + (' android:fillType="evenOdd"' if eo else "")
                if sc: t += f' android:strokeColor="{c(sc)}" android:strokeWidth="{num(sw)}"' + ("" if cap == "butt" else ' android:strokeLineCap="round"') + ' android:strokeLineJoin="round"' + (f' android:strokeAlpha="{a}"' if a < 1 else "")
                o.append(t + "/>")
            elif e[0] == "g": o.append(f'<group><clip-path android:pathData="{e[1]}"/>')
            elif e[0] == "t": o.append(f'<group android:rotation="{e[1]}" android:pivotX="{e[2]}" android:pivotY="{e[3]}" android:translateX="{e[4]}" android:translateY="{e[5]}" android:scaleX="{e[6]}" android:scaleY="{e[6]}">')
            else: o.append("</group>")
        return "\n".join(o) + "\n</vector>\n"
