"""Icono de Costup: el hilo forma un gancho de ropa, pasa por la aguja y sigue en puntadas.
Genera los vectores de Android y el PNG de 512 px para la tienda."""
import os, re, subprocess, sys
from trazo import *

ROJO, CINTA, BL = "#C8282F", "#FFD32E", "#FFFDF8"
W = 5.0
GANCHO = "M54,45.5C54,40.6 60.6,39.4 60.6,32.6A6.6,6.6 0 1 0 47.4,32.6"
IZQ = "M54,45.5L32,59.2C26.4,62.7 25.6,66.4 28.8,70"
DER = "M54,45.5L76,59.2C80.6,62.1 81.6,65.2 79.8,69"
COLA = "M79.4,70.4C79.4,76.6 77.4,80.4 71.6,80.4L66,80.4"
PUNT = "M58.6,80.4H52.4M45,80.4H38.8"


def aguja_h(x0, x1, y, w, hueco=True):
    """Aguja acostada: punta en x0, ojo en x1."""
    h = w / 2
    s = f"M{x0},{y}C{x0 + 9},{y - h * .55:.2f} {x0 + 24},{y - h * .86:.2f} {x0 + 36},{y - h:.2f}L{x1 - h},{y - h:.2f}A{h},{h} 0 0 1 {x1 - h},{y + h:.2f}L{x0 + 36},{y + h:.2f}C{x0 + 24},{y + h * .86:.2f} {x0 + 9},{y + h * .55:.2f} {x0},{y}Z"
    if hueco:
        a, b = x1 - 12.4, x1 - 3.2; r = w * .2
        s += f"M{a + r:.2f},{y - r:.2f}A{r:.2f},{r:.2f} 0 0 0 {a + r:.2f},{y + r:.2f}L{b - r:.2f},{y + r:.2f}A{r:.2f},{r:.2f} 0 0 0 {b - r:.2f},{y - r:.2f}Z"
    return s


AGUJA = aguja_h(23.4, 86, 70, 8.6)
ESC, TX, TY = .86, -.6, .9


def trazo_xml(p, w, c=CINTA):
    return f'''        <path
            android:pathData="{p}"
            android:strokeColor="{c}"
            android:strokeWidth="{w}"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
'''


def vector(body, comentario, dp=108, vp=108, esc=ESC, tx=TX, ty=TY):
    return f'''<?xml version="1.0" encoding="utf-8"?>
<!-- {comentario} Se genera con arte/icono_final.py. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="{dp}dp"
    android:height="{dp}dp"
    android:viewportWidth="{vp}"
    android:viewportHeight="{vp}">
    <group
        android:pivotX="54"
        android:pivotY="54"
        android:scaleX="{esc}"
        android:scaleY="{esc}"
        android:translateX="{tx}"
        android:translateY="{ty}">
{body}    </group>
</vector>
'''


def color():
    b = trazo_xml(GANCHO, W) + trazo_xml(IZQ, W) + trazo_xml(COLA, W * .8) + trazo_xml(PUNT, W * .8)
    b += f'''        <path
            android:fillColor="{BL}"
            android:fillType="evenOdd"
            android:pathData="{AGUJA}" />
'''
    return b + trazo_xml(DER, W)


def _muestra(p):
    """Convierte un path con M, L, H, C y A en polilíneas."""
    tok = re.findall(r"[MCLHVAZ]|-?\d+\.?\d*", p); i = 0; out = []; cur = None; act = []
    def num():
        nonlocal i
        v = float(tok[i]); i += 1; return v
    cmd = None
    while i < len(tok):
        if tok[i].isalpha():
            cmd = tok[i]; i += 1
        if cmd == "M":
            if act: out.append(act)
            cur = (num(), num()); act = [cur]; cmd = "L"
        elif cmd == "L":
            cur = (num(), num()); act.append(cur)
        elif cmd == "H":
            cur = (num(), cur[1]); act.append(cur)
        elif cmd == "C":
            a, b, c = (num(), num()), (num(), num()), (num(), num())
            for k in range(1, 25):
                t = k / 24; u = 1 - t
                act.append(tuple(u ** 3 * cur[j] + 3 * u * u * t * a[j] + 3 * u * t * t * b[j] + t ** 3 * c[j] for j in (0, 1)))
            cur = c
        elif cmd == "A":
            rx, ry, rot, la, sw = num(), num(), num(), num(), num(); e = (num(), num())
            x1, y1 = cur; x2, y2 = e; dx, dy = (x1 - x2) / 2, (y1 - y2) / 2
            r = max(rx, math.hypot(dx, dy)); h = math.sqrt(max(r * r - dx * dx - dy * dy, 0)); l = math.hypot(dx, dy)
            s = 1 if la != sw else -1
            cx = (x1 + x2) / 2 + s * h * dy / l; cy = (y1 + y2) / 2 - s * h * dx / l
            a0 = math.atan2(y1 - cy, x1 - cx); a1 = math.atan2(y2 - cy, x2 - cx)
            if sw and a1 < a0: a1 += 2 * math.pi
            if not sw and a1 > a0: a1 -= 2 * math.pi
            for k in range(1, 33):
                q = a0 + (a1 - a0) * k / 32; act.append((cx + r * math.cos(q), cy + r * math.sin(q)))
            cur = e
    if act: out.append(act)
    return out


def mono():
    """Una sola tinta: donde la aguja pasa por encima del hilo se deja un hueco."""
    hilo = [LineString(s).buffer(w / 2, 24) for p, w in ((GANCHO, W), (IZQ, W), (COLA, W * .8), (PUNT, W * .8)) for s in _muestra(p)]
    ag = unary_union([Polygon(s) for s in _muestra(aguja_h(23.4, 86, 70, 8.6, False).replace("Z", ""))]).buffer(0)
    der = unary_union([LineString(s).buffer(W / 2, 24) for s in _muestra(DER)])
    ojo = LineString([(86 - 12.4 + 1.72, 70), (86 - 3.2 - 1.72, 70)]).buffer(1.72)
    atras = unary_union(hilo).difference(ag.buffer(1.7))
    cuerpo = ag.difference(ojo).difference(der.buffer(1.7))
    g = unary_union([atras, der, cuerpo])
    return f'''        <path
            android:fillColor="#FF000000"
            android:pathData="{pd(g)}" />
'''


def svg_icono(bg=True, esc=ESC, tx=TX, ty=TY):
    L = lambda p, w: f'<path d="{p}" fill="none" stroke="{CINTA}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"/>'
    b = L(GANCHO, W) + L(IZQ, W) + L(COLA, W * .8) + L(PUNT, W * .8) + f'<path d="{AGUJA}" fill="{BL}" fill-rule="evenodd"/>' + L(DER, W)
    return (f'<rect width="108" height="108" fill="{ROJO}"/>' if bg else "") + f'<g transform="translate({54 + tx} {54 + ty}) scale({esc}) translate(-54 -54)">{b}</g>'


if __name__ == "__main__":
    res = sys.argv[1]
    os.makedirs(f"{res}/drawable", exist_ok=True)
    open(f"{res}/drawable/ic_launcher_foreground.xml", "w").write(vector(color(), "Icono de Costup: el hilo forma un gancho, pasa por la aguja y sigue en puntadas."))
    open(f"{res}/drawable/ic_launcher_monochrome.xml", "w").write(vector(mono(), "Icono de una sola tinta, para los iconos con el color del tema (Android 13 o más)."))
    s = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="18 18 72 72" width="512" height="512">{svg_icono()}</svg>'
    open("/tmp/icono512.svg", "w").write(s)
    subprocess.run(["rsvg-convert", "/tmp/icono512.svg", "-o", os.path.join(os.path.dirname(os.path.abspath(__file__)), "icono-512.png")], check=True)
    # vista previa: círculo, cuadrado redondeado, monocromo
    md = re.search(r'pathData="([^"]+)"', mono()).group(1)
    v = ['<clipPath id="c"><circle cx="54" cy="54" r="36"/></clipPath>', '<clipPath id="c"><rect x="18" y="18" width="72" height="72" rx="17"/></clipPath>']
    fs = []
    for n, (clip, body) in enumerate([(v[0], svg_icono()), (v[1], svg_icono()), (v[0], f'<rect width="108" height="108" fill="#dfe4f7"/><g transform="translate({54 + TX} {54 + TY}) scale({ESC}) translate(-54 -54)"><path d="{md}" fill="#33407a"/></g>')]):
        open(f"/tmp/icp{n}.svg", "w").write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="18 18 72 72" width="420" height="420">{clip}<g clip-path="url(#c)">{body}</g></svg>')
        for w in (420, 96, 48):
            subprocess.run(["rsvg-convert", "-w", str(w), f"/tmp/icp{n}.svg", "-o", f"/tmp/icp{n}_{w}.png"]); fs.append(f"/tmp/icp{n}_{w}.png")
    subprocess.run(["montage", *fs, "-tile", "9x1", "-geometry", "+10+10", "-background", "#f2f2f5", "/tmp/icono_final.png"])
