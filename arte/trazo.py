"""Utilidades de dibujo: curvas suaves, espejo, pliegues y sombras. Todo termina en SVG."""
import math
import numpy as np
from shapely.geometry import Polygon, MultiPolygon, LineString, Point
from shapely.ops import unary_union
from shapely import affinity

CX = 120.0


def _segments(pts, closed):
    """Parte la lista en tramos entre esquinas. Un punto (x, y, 1) es esquina."""
    P = [(float(p[0]), float(p[1])) for p in pts]
    C = [len(p) > 2 and bool(p[2]) for p in pts]
    n = len(P)
    if closed:
        if not any(C):
            return P, None
        k = C.index(True)
        P = P[k:] + P[:k] + [P[k]]
        C = C[k:] + C[:k] + [True]
    else:
        C[0] = C[-1] = True
    idx = [i for i, c in enumerate(C) if c]
    return P, [(a, b) for a, b in zip(idx, idx[1:])]


def _cr(P, i, closed, n):
    """Puntos de control (Catmull-Rom centrípeta) del tramo i → i+1."""
    if closed:
        p0, p1, p2, p3 = (np.array(P[(i + k) % n]) for k in (-1, 0, 1, 2))
    else:
        p1, p2 = np.array(P[i]), np.array(P[i + 1])
        p0 = np.array(P[i - 1]) if i > 0 else p1 * 2 - p2
        p3 = np.array(P[i + 2]) if i + 2 < n else p2 * 2 - p1
        if i == 0 and n > 2:
            p0 = p1 + (p1 - p2) * 0.6 + (p1 - p2 + p3 - p2) * 0.2
        if i + 2 == n and n > 2:
            p3 = p2 + (p2 - p1) * 0.6 + (p2 - p1 + p0 - p1) * 0.2
    d1 = max(np.linalg.norm(p1 - p0), 1e-6) ** 0.5
    d2 = max(np.linalg.norm(p2 - p1), 1e-6) ** 0.5
    d3 = max(np.linalg.norm(p3 - p2), 1e-6) ** 0.5
    b1 = (d1 * d1 * p2 - d2 * d2 * p0 + (2 * d1 * d1 + 3 * d1 * d2 + d2 * d2) * p1) / (3 * d1 * (d1 + d2))
    b2 = (d3 * d3 * p1 - d2 * d2 * p3 + (2 * d3 * d3 + 3 * d3 * d2 + d2 * d2) * p2) / (3 * d3 * (d3 + d2))
    return p1, b1, b2, p2


def beziers(pts, closed=True):
    P, seg = _segments(pts, closed)
    out = []
    if seg is None:
        n = len(P)
        for i in range(n):
            out.append(_cr(P, i, True, n))
    else:
        for a, b in seg:
            S = P[a:b + 1]
            if len(S) == 2:
                p, q = np.array(S[0]), np.array(S[1])
                out.append((p, p + (q - p) / 3, p + (q - p) * 2 / 3, q))
            else:
                for i in range(len(S) - 1):
                    out.append(_cr(S, i, False, len(S)))
    return out


def d(pts, closed=True):
    b = beziers(pts, closed)
    s = [f"M{b[0][0][0]:.2f},{b[0][0][1]:.2f}"]
    for p, c1, c2, q in b:
        s.append(f"C{c1[0]:.2f},{c1[1]:.2f} {c2[0]:.2f},{c2[1]:.2f} {q[0]:.2f},{q[1]:.2f}")
    return "".join(s) + ("Z" if closed else "")


def dense(pts, closed=True, steps=14):
    out = []
    for p, c1, c2, q in beziers(pts, closed):
        for t in np.linspace(0, 1, steps, endpoint=False):
            u = 1 - t
            out.append(u ** 3 * p + 3 * u * u * t * c1 + 3 * u * t * t * c2 + t ** 3 * q)
    if not closed:
        out.append(beziers(pts, closed)[-1][3])
    return np.array(out)


def poly(pts):
    g = Polygon(dense(pts))
    return g if g.is_valid else g.buffer(0)


def pd(g, nd=2):
    """Geometría de shapely a path."""
    if g.is_empty:
        return ""
    gs = g.geoms if hasattr(g, "geoms") else [g]
    s = ""
    for k in gs:
        if k.geom_type != "Polygon" or k.area < 0.15:
            continue
        for r in [k.exterior, *k.interiors]:
            c = list(r.simplify(0.04).coords)[:-1]
            s += "M" + "L".join(f"{x:.{nd}f},{y:.{nd}f}" for x, y in c) + "Z"
    return s


def mir(p, cx=CX):
    return (2 * cx - p[0], *p[1:])


def sym(right, cx=CX):
    """Contorno completo a partir de la mitad derecha, de arriba al centro hasta abajo al centro."""
    left = [mir(p, cx) for p in reversed(right) if abs(p[0] - cx) > 1e-6]
    return list(right) + left


def tube(center, widths, steps=60, cap=True):
    """Tubo alrededor de una línea: widths = [(t, izquierda, derecha)] con t de 0 a 1."""
    c = dense(center, closed=False, steps=24)
    seg = np.linalg.norm(np.diff(c, axis=0), axis=1)
    s = np.concatenate([[0], np.cumsum(seg)]); s /= s[-1]
    ts = np.linspace(0, 1, steps)
    x = np.interp(ts, s, c[:, 0]); y = np.interp(ts, s, c[:, 1])
    tx = np.gradient(x); ty = np.gradient(y)
    k = np.ones(5) / 5
    tx = np.convolve(np.pad(tx, 2, mode="edge"), k, "valid"); ty = np.convolve(np.pad(ty, 2, mode="edge"), k, "valid")
    l = np.hypot(tx, ty); nx, ny = -ty / l, tx / l
    from scipy.interpolate import PchipInterpolator
    w = np.array(widths, float)
    a = PchipInterpolator(w[:, 0], w[:, 1])(ts); b = PchipInterpolator(w[:, 0], w[:, 2] if w.shape[1] > 2 else w[:, 1])(ts)
    L = np.stack([x + nx * a, y + ny * a], 1); R = np.stack([x - nx * b, y - ny * b], 1)
    g = Polygon(np.concatenate([L, R[::-1]]))
    return g if g.is_valid else g.buffer(0)


def lens(pts, w, at=0.5, steps=40):
    """Trazo que empieza y termina en punta; [at] es dónde es más ancho."""
    c = dense(pts, closed=False, steps=steps)
    seg = np.linalg.norm(np.diff(c, axis=0), axis=1)
    s = np.concatenate([[0], np.cumsum(seg)]); s = s / max(s[-1], 1e-6)
    p = math.log(0.5) / math.log(at)
    prof = np.sin(np.pi * np.clip(s, 0, 1) ** p) ** 0.8 * w / 2
    tx = np.gradient(c[:, 0]); ty = np.gradient(c[:, 1]); l = np.maximum(np.hypot(tx, ty), 1e-6)
    nx, ny = -ty / l, tx / l
    L = np.stack([c[:, 0] + nx * prof, c[:, 1] + ny * prof], 1); R = np.stack([c[:, 0] - nx * prof, c[:, 1] - ny * prof], 1)
    q = np.concatenate([L, R[::-1]])
    return "M" + "L".join(f"{x:.2f},{y:.2f}" for x, y in q) + "Z"


def mix(a, b, t):
    A = [int(a[i:i + 2], 16) for i in (1, 3, 5)]; B = [int(b[i:i + 2], 16) for i in (1, 3, 5)]
    return "#" + "".join(f"{round(x + (y - x) * t):02x}" for x, y in zip(A, B))


def dark(c, t=0.2):
    return mix(c, "#1c0d1e", t)


def light(c, t=0.25):
    return mix(c, "#fffdf8", t)
