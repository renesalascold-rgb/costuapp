"""Exporta todos los figurines a WebP con fondo transparente y escribe la tabla de colores de fondo.
Uso: python3 exportar.py <carpeta res> [id ...]"""
import io, os, subprocess, sys
from PIL import Image
import mujer
D = dict(mujer.D); sv = mujer.svg; Lm = mujer.Lienzo
import hombre
D.update(hombre.D)

ALTO = {460: 1240, 402: 1180, 260: 980, 256: 980}


def exporta(i, res):
    f, bg, box = D[i]; L = Lm(); body = f(L)
    x, y, w, h = box
    if y + h >= 456:  # se ven los pies: sombra en el piso
        body = f'<ellipse cx="120" cy="450.6" rx="36" ry="4" fill="#1c0d1e" opacity=".17"/>' + body
    W = round(w * ALTO.get(h, 1080) / h)
    s = sv(body, box=box, w=W, defs=L.defs)
    p = subprocess.run(["rsvg-convert"], input=s.encode(), capture_output=True, check=True).stdout
    im = Image.open(io.BytesIO(p)).convert("RGBA")
    out = f"{res}/drawable-nodpi/d_{i}.webp"
    im.save(out, "WEBP", quality=86, alpha_quality=92, method=6)
    return os.path.getsize(out), im.size


if __name__ == "__main__":
    res = sys.argv[1]; os.makedirs(res + "/drawable-nodpi", exist_ok=True); t = 0
    for i in (sys.argv[2:] or D):
        n, z = exporta(i, res); t += n; print(f"{i:24s} {n // 1024:4d} KB  {z[0]}x{z[1]}  {D[i][1]}")
    print("total", t // 1024, "KB")
