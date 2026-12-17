"""Ilustraciones de los tutoriales, en un lienzo de 200 × 140 y sin fondo: la app pone el color.
Claves del dibujo: con puntitos = derecho de la tela, liso = revés, hilo amarillo = por dónde se cose.
Uso: pasos.py <carpeta drawable>   genera t_<id>.xml;   pasos.py hoja <png> [prefijos]   hace una hoja de revisión."""
import os, subprocess, sys
from lapiz import *

D = {}
ROJO, VINO = "#C8282F", "#6E1218"
CB = lambda t: mix(t[0], TINTA, .45)


def dib(f): D[f.__name__] = f; return f


# ------------------------------------------------------------------ máquina
@dib
def maquina(s):
    c = "M38,40C38,31 44,26 53,26L158,26C168,26 173,31 173,41L173,98L138,98L138,70C138,65 135,62 130,62L80,62L80,78C80,82 78,84 74,84L46,84C41,84 38,82 38,78Z"
    s.l("M127,26V8", TINTA, 3.4); s.f(c, ROJO); s.abre(c); s.f("M38,26H173V34H38Z", "#E04A4C"); s.f("M150,26H173V98H150Z", TINTA, .14); s.cierra(); s.l(c, TINTA, 1.5)
    b = caja(24, 98, 156, 18, 5); s.f(b, ROJO); s.abre(b); s.f(caja(24, 109, 156, 8), TINTA, .16); s.cierra(); s.l(b, TINTA, 1.5)
    s.tela("M18,97H100L92,130H8Z", CORAL)
    s.f(caja(173, 44, 9, 24, 3), ACERO); s.l(caja(173, 44, 9, 24, 3), TINTA, 1.3); s.l("M173,50H182M173,56H182M173,62H182", TINTA, .8)
    s.f(caja(92, 38, 34, 15, 3), BLANCO); s.l(caja(92, 38, 34, 15, 3), TINTA, 1.1); s.l("M97,45.5H105M109,48L112,43L115,48L118,43L121,48", TINTA, 1.3)
    s.f(circ(155, 46, 8.5), BLANCO); s.l(circ(155, 46, 8.5), TINTA, 1.2); s.l("M155,46V40", ROJO, 2)
    s.f(caja(118, 10, 18, 16), HILO); s.l("M118,14H136M118,18H136M118,22H136", mix(HILO, TINTA, .3), .9); s.l(caja(118, 10, 18, 16), TINTA, 1.2)
    for y in (8, 25): s.f(caja(115, y, 24, 3.4, 1.5), BLANCO); s.l(caja(115, y, 24, 3.4, 1.5), TINTA, 1.1)
    s.hilo("M118,15L66,22C60,23 58,26 58,30V82", 1.4)
    s.f(caja(54.5, 84, 7, 5), ACERO); s.l(caja(54.5, 84, 7, 5), TINTA, 1.1); s.l("M58,89V97", TINTA, 2); s.l("M66,84V92H48", ACERO2, 2.6); s.l("M47,95.5H70", TINTA, 2.4)
    s.punt("M20,104H56", 5, 3, 1.9)


@dib
def carrete(s):
    c = "M24,140V94C24,82 32,76 44,76H200V140Z"; s.l("M142,78V14", TINTA, 6); s.l("M142,78V14", ACERO, 3.6)
    s.f(c, ROJO); s.abre(c); s.f("M24,76H200V84H24Z", "#E04A4C"); s.cierra(); s.l("M24,140V94C24,82 32,76 44,76H200", TINTA, 1.6)
    s.f(caja(121, 30, 42, 38), HILO); s.l("M121,35H163M121,40H163M121,45H163M121,50H163M121,55H163M121,60H163", mix(HILO, TINTA, .28), 1); s.l(caja(121, 30, 42, 38), TINTA, 1.4)
    for y in (25, 68): s.f(caja(115, y, 54, 7, 3), BLANCO); s.l(caja(115, y, 54, 7, 3), TINTA, 1.3)
    s.l("M60,76V58C60,50 72,50 72,57", TINTA, 5.4); s.l("M60,76V58C60,50 72,50 72,57", ACERO, 3)
    s.hilo("M121,38C100,40 84,46 66,56C50,64 46,74 46,92V136", 2); s.flecha("M104,28C90,30 80,34 70,40")


@dib
def enhebrado(s):
    s.l("M84,98V118", TINTA, 8, cap="butt"); s.l("M84,98V118", ACERO, 5.4, cap="butt"); s.f("M81.6,118H86.4L84,137Z", ACERO); s.l("M81.6,118H86.4L84,137Z", TINTA, 1)
    c = caja(38, 12, 124, 88, 14); s.f(c, ROJO); s.abre(c); s.f("M38,12H162V22H38Z", "#E04A4C"); s.f("M140,12H162V100H140Z", TINTA, .13); s.cierra(); s.l(c, TINTA, 1.6)
    for x in (84, 116): s.f(caja(x - 4, 24, 8, 64, 4), VINO)
    s.f(circ(116, 84, 8), ACERO); s.l(circ(116, 84, 8), TINTA, 1.3)
    s.f(caja(74, 30, 18, 7, 3.5), ACERO); s.l(caja(74, 30, 18, 7, 3.5), TINTA, 1.2)
    s.hilo("M184,4L122,12C117,13 116,16 116,22V78C116,92 100,94 96,80L84,36V128", 2.2)
    s.flecha("M128,36V62", BLANCO, 2.4); s.flecha("M104,70L98,46", BLANCO, 2.4); s.flecha("M70,56V84", BLANCO, 2.4)


@dib
def aguja_enhebrar(s):
    s.hilo("M100,92C120,86 140,96 176,74", 2.6)
    c = "M91,-4H109V96C109,108 104,120 100,134C96,120 91,108 91,96ZM100,78C96.5,78 95.5,84 95.5,91C95.5,98 96.5,104 100,104C103.5,104 104.5,98 104.5,91C104.5,84 103.5,78 100,78Z"
    s.f(c, ACERO, eo=True); s.f("M104,-4H109V96C109,108 104,120 100,134C103,118 104,108 104,96Z", ACERO2); s.l(c, TINTA, 1.5); s.l("M97,0V70", BLANCO, 2, .9)
    s.hilo("M22,118C52,120 70,96 101,91", 2.6); s.flecha("M36,98C50,96 62,88 78,80")


@dib
def canilla_devanar(s):
    s.l("M50,90V18", TINTA, 5.4); s.l("M50,90V18", ACERO, 3); s.l("M148,90V28", TINTA, 5.4); s.l("M148,90V28", ACERO, 3)
    c = "M0,140V88H200V140Z"; s.f(c, ROJO); s.f("M0,88H200V96H0Z", "#E04A4C"); s.l("M0,88H200", TINTA, 1.6)
    s.f(caja(32, 34, 36, 46), HILO); s.l("M32,40H68M32,46H68M32,52H68M32,58H68M32,64H68M32,70H68M32,75H68", mix(HILO, TINTA, .28), 1); s.l(caja(32, 34, 36, 46), TINTA, 1.4)
    for y in (28, 80): s.f(caja(27, y, 46, 6.5, 3), BLANCO); s.l(caja(27, y, 46, 6.5, 3), TINTA, 1.3)
    s.f(circ(100, 30, 8), ACERO); s.l(circ(100, 30, 8), TINTA, 1.4); s.f(circ(100, 30, 2.6), TINTA)
    s.hilo("M68,44C80,42 88,36 93,33C100,42 108,38 108,30L136,58", 2)
    s.f(caja(138, 50, 20, 26), HILO); s.l("M138,55H158M138,60H158M138,65H158M138,70H158", mix(HILO, TINTA, .28), 1); s.l(caja(138, 50, 20, 26), TINTA, 1.3)
    for y in (44, 76): s.f(caja(127, y, 42, 6.5, 3), ACERO); s.l(caja(127, y, 42, 6.5, 3), TINTA, 1.3)
    s.flecha("M128,36C138,26 160,26 170,36"); s.flecha("M112,112H150", BLANCO, 2.6, 8)


@dib
def canilla_colocar(s):
    c = caja(16, 12, 168, 116, 12); s.f(c, ACERO); s.l(c, TINTA, 1.5); s.f(circ(100, 70, 46), "#3A3F4D"); s.l(circ(100, 70, 46), TINTA, 1.5)
    s.f(circ(100, 70, 36), BLANCO); s.l(circ(100, 70, 36), TINTA, 1.3); s.f(circ(100, 70, 30), HILO)
    for r in (26, 22, 18): s.l(circ(100, 70, r), mix(HILO, TINTA, .28), 1)
    s.l(circ(100, 70, 30), TINTA, 1.1); s.f(circ(100, 70, 13), BLANCO); s.l(circ(100, 70, 13), TINTA, 1.2); s.f(circ(100, 70, 5), "#3A3F4D")
    s.l("M60,94L44,106", TINTA, 5); s.hilo("M74,84C70,92 62,94 52,100C40,108 32,116 28,124", 2.2); s.flecha("M152,94C146,108 134,118 118,121", TINTA, 2.6, 8)


@dib
def subir_hilo_canilla(s):
    s.f(circ(100, 118, 18), BLANCO); s.l(circ(100, 118, 18), TINTA, 1.4)
    for r in (13, 9): s.l(circ(100, 118, r), ACERO2, 1.2)
    s.f(circ(100, 118, 4), TINTA)
    s.hilo("M116,110C122,96 108,94 102,84C96,70 112,62 130,66", 2, BLANCO)
    for x0, x1 in ((12, 93), (107, 188)): s.f(caja(x0, 82, x1 - x0, 10, 2), ACERO); s.l(caja(x0, 82, x1 - x0, 10, 2), TINTA, 1.4)
    s.l("M98,0V24", TINTA, 11, cap="butt"); s.l("M98,0V24", ACERO2, 8, cap="butt")
    c = "M94,24H102V58L98,74L94,58ZM98,50C96.8,50 96.6,52 96.6,55C96.6,58 96.8,60 98,60C99.2,60 99.4,58 99.4,55C99.4,52 99.2,50 98,50Z"; s.f(c, ACERO, eo=True); s.l(c, TINTA, 1.2)
    s.hilo("M98,55C80,58 66,52 34,40", 2); s.flecha("M132,52C144,44 156,40 170,38")


@dib
def tension(s):
    for x0, ok in ((12, True), (108, False)):
        s.tela(caja(x0, 44, 80, 16), CORAL); s.tela(caja(x0, 60, 80, 16), CORAL, "r")
        m = 60 if ok else 46
        arr = f"M{x0+2},42"; ab = f"M{x0+2},78"
        for i in range(4):
            x = x0 + 10 + i * 20
            if ok: arr += f"H{x-3}C{x-1},42 {x-1},{m+2} {x},{m+2}C{x+1},{m+2} {x+1},42 {x+3},42"
            ab += f"H{x-3}C{x-1},78 {x-1},{m-2} {x},{m-2}C{x+1},{m-2} {x+1},78 {x+3},78"
        arr += f"H{x0+78}"; ab += f"H{x0+78}"
        s.hilo(ab, 1.9, BLANCO); s.hilo(arr, 1.9)
        c = "#1F6F74" if ok else ROJO; x = x0 + 40; s.f(circ(x, 108, 13), c); s.l(circ(x, 108, 13), TINTA, 1.4)
        s.l(f"M{x-6},108L{x-1.5},112.5L{x+6.5},103.5" if ok else f"M{x-5},103L{x+5},113M{x+5},103L{x-5},113", BLANCO, 3.2)


# ------------------------------------------------------------------ a mano
@dib
def nudo(s):
    s.hilo("M16,92C44,92 58,84 74,70C92,54 116,56 116,74C116,92 88,94 80,78C74,62 96,50 120,54C150,59 150,40 160,34", 2.8)
    s.aguja(176, 112, -14, 80); s.flecha("M52,110H22"); s.flecha("M126,82C136,78 142,74 148,66")


@dib
def hilvan(s):
    s.tela("M22,36H186V110H22Z", CORAL); s.tela("M14,30H178V104H14Z", CORAL, "r")
    s.punt("M22,74H132", 13, 8, 2.3); x, y = s.aguja(176, 62, -110, 46); s.hilo(f"M134,74C138,74 140,72 {num(x)},{num(y)}", 1.8)
    s.l("M22,86H170", TINTA, 1, .5)


@dib
def punto_atras(s):
    s.tela("M14,30H186V110H14Z", CORAL, "r")
    for i in range(5): s.hilo(f"M{24+i*20},72H{40+i*20}", 2.4)
    s.hilo("M124,72H140", 2.4); s.l("M140,72H162", TINTA, 1.6, .45); s.f(circ(162, 72, 2.2), TINTA)
    s.flecha("M162,62C158,44 144,44 141,62"); s.flecha("M141,82C146,100 158,100 162,82")
    s.f(circ(141, 72, 2.2), TINTA)


@dib
def punto_escondido(s):
    s.tela("M14,20H186V74H14Z", CORAL, "r"); s.tela("M14,72H186V120H14Z", CORAL); s.l("M14,72H186", CB(CORAL), 1.8)
    for i in range(6): s.hilo(f"M{26+i*18},73L{32+i*18},64H{37+i*18}L{43+i*18},73", 1.7)
    x, y = s.aguja(178, 54, -128, 42); s.hilo(f"M133,73L139,66L{num(x)},{num(y)}", 1.7)


@dib
def alfileres(s):
    s.tela("M26,28H186V108H26Z", CORAL); s.tela("M18,22H178V102H18Z", CORAL, "r")
    s.l("M18,86H178", TINTA, 1, .55)
    for i in range(5): s.alfiler(40 + i * 29, 114, 180, 44)


# ------------------------------------------------------------------ costuras
@dib
def costura_recta(s):
    s.tela("M26,34H188V116H26Z", CORAL); s.tela("M18,26H180V108H18Z", CORAL, "r")
    s.punt("M28,86H130"); s.l("M150,86H176", TINTA, 1, .5); s.pie(134, 86); s.flecha("M80,56H44")


@dib
def remate(s):
    s.tela("M26,34H188V116H26Z", CORAL); s.tela("M18,26H180V108H18Z", CORAL, "r")
    s.punt("M34,70H130"); s.punt("M34,74H58", w=1.8); s.pie(134, 70)
    s.flecha("M58,54H36"); s.flecha("M36,92H70")


@dib
def zigzag(s):
    s.tela("M14,28H186V112H14Z", CORAL); s.zig((24, 70), (134, 70), 15, 7.5, 2.1); s.pie(136, 70)


@dib
def sobrehilado(s):
    s.tela("M14,22H186V92H14Z", CORAL, "r"); s.zig((24, 89), (128, 89), 12, 6, 2)
    q = "".join(f"M{142+i*6},92V{100+(i*7)%5}" for i in range(8)); s.l(q, CB(CORAL), 1.1); s.pie(130, 88); s.flecha("M84,58H50")


@dib
def costura_francesa_1(s):
    s.tela("M26,28H188V112H26Z", CORAL, "r"); s.tela("M18,20H180V104H18Z", CORAL); s.punt("M26,94H172"); s.tijera(120, 116, -8, .8)


@dib
def costura_francesa_2(s):
    s.tela("M26,28H188V116H26Z", CORAL); s.tela("M18,20H180V108H18Z", CORAL, "r")
    s.f("M18,97H180V108H18Z", CORAL[0], .45); s.l("M18,97H180", CB(CORAL), 1, .8); s.punt("M26,86H172")


@dib
def planchar(s):
    s.tela("M14,70L186,70L198,128H2Z", CORAL, "r")
    s.tela("M88,70H112L116,128H84Z", CORAL); s.l("M100,70V128", TINTA, 1.5); s.plancha(52, 92, 1.12); s.vapor(34, 64)


@dib
def dobladillo(s):
    s.tela("M18,16H182V84H18Z", CORAL, "r"); s.tela("M18,82H182V118H18Z", CORAL); s.l("M18,82H182", CB(CORAL), 2)
    s.punt("M24,89H132"); s.pie(136, 89, k=1.05); s.flecha("M46,132C30,132 28,112 36,104")


@dib
def fruncir_lineas(s):
    s.tela("M30,34H170V122H30Z", CORAL, "r")
    for y in (44, 53): s.punt(f"M32,{y}H168", 9, 5, 1.9); s.hilo(f"M168,{y}C180,{y} 182,{y+8} 192,{y+14 if y==44 else y+18}", 1.6); s.hilo(f"M32,{y}C20,{y} 18,{y+8} 8,{y+14 if y==44 else y+18}", 1.6)


@dib
def fruncir(s):
    c = "M44,38" + "".join(f"C{48+i*14},{33 if i%2 else 35} {54+i*14},{33 if i%2 else 35} {58+i*14},38" for i in range(8)) + "L184,116" + "".join(f"C{178-i*21},{124 if i%2 else 121} {170-i*21},{124 if i%2 else 121} {163-i*21},116" for i in range(8)) + "Z"
    s.tela(c, CORAL, "r"); s.abre(c)
    for i in range(15):
        x0 = 48 + i * 7.4; x1 = 20 + i * 11.6
        s.l(f"M{num(x0)},36C{num(x0)},60 {num(x1)},80 {num(x1)},{112 if i%3 else 96}", TINTA, 1.5 if i % 2 else 2.4, .28)
    s.cierra(); s.punt("M46,44H154", 4.5, 2.6, 1.8); s.punt("M44,51H156", 4.5, 2.6, 1.8); s.hilo("M154,44C170,42 178,32 194,30", 1.7); s.hilo("M156,51C172,50 180,42 196,40", 1.7)


@dib
def bies(s):
    c = "M14,24C34,24 44,34 52,54C62,82 80,94 100,94C120,94 138,82 148,54C156,34 166,24 186,24V128H14Z"; s.tela(c, CORAL)
    b = "M14,24C34,24 44,34 52,54C62,82 80,94 100,94C120,94 138,82 148,54C156,34 166,24 186,24V39C172,39 166,46 160,60C149,92 127,109 100,109C73,109 51,92 40,60C34,46 28,39 14,39Z"
    s.tela(b, MOSTAZA, "r"); s.punt("M16,32C32,32 39,40 46,57C56,87 76,101.500 100,101.500C124,101.500 144,87 154,57C161,40 168,32 184,32", 5, 3.2, 1.9)


@dib
def bies_unir(s):
    s.tela("M8,36H128V72H8Z", MOSTAZA); s.tela("M92,36H128V136H92Z", MOSTAZA, "r"); s.punt("M91,35L129,73", 5, 3, 2); s.l("M100,36L128,64", TINTA, 1, .5)
    s.tijera(131, 45, -12, .78)


@dib
def piquetes(s):
    c = "M14,24C34,24 44,34 52,54C62,82 80,94 100,94C120,94 138,82 148,54C156,34 166,24 186,24V130H14Z"; s.tela(c, CORAL, "r")
    s.punt("M14,40C28,40 34,48 39,60C50,92 73,109 100,109C127,109 150,92 161,60C166,48 172,40 186,40", 5, 3.2, 2)
    for a, b, p, q in ((50, 50, 43, 54), (58, 69, 50, 75), (70, 83, 64, 91), (85, 91.500, 82, 101), (100, 94, 100, 104), (115, 91.500, 118, 101)): s.l(f"M{a},{b}L{p},{q}", TINTA, 2)
    s.tijera(131, 90, -52, .95)


@dib
def sesgo(s):
    s.tela("M14,10H172V130H14Z", CORAL, "r"); s.f("M14,10H20V130H14Z", CORAL[0], .5); s.l("M26,20V120", TINTA, 1, .35)
    s.gira(45, 100, 70); p = "M78,22C86,26 114,26 122,22L134,120H66Z"; s.papel(p); s.cierra()
    s.flecha("M100,78V30"); s.flecha("M100,64V112"); s.l("M44,124L154,14", ROJO, 1.6, .8)


@dib
def resorte(s):
    s.tela("M14,28H186V120H14Z", CORAL, "r"); s.tela("M14,28H186V62H14Z", CORAL); s.l("M14,62H186", CB(CORAL), 1.8); s.punt("M18,56H150", 5, 3.2, 1.9)
    p = "M-4,36H104V50H-4Z"; s.f(p, BLANCO, .92); s.l("M0,40H102M0,43H102M0,46H102", ACERO2, .9); s.l(p, TINTA, 1.2)
    s.l("M104,43H132C138,43 138,36 132,36H112", TINTA, 4); s.l("M104,43H132C138,43 138,36 132,36H112", ACERO, 2.2); s.f(circ(134, 39.500, 3.4), ACERO2); s.l(circ(134, 39.500, 3.4), TINTA, 1.1)
    s.flecha("M146,42H176", BLANCO, 2.6, 8)


@dib
def resorte_unir(s):
    for p in ("M6,52H122V88H6Z", "M78,52H194V88H78Z"):
        s.f(p, BLANCO); s.l("".join(f"M{p[1:].split(',')[0]},{y}H{122 if p.startswith('M6') else 194}" for y in (59, 66, 73, 80)), ACERO2, 1); s.l(p, TINTA, 1.4)
    s.punt("M84,58H116V82H84Z", 5, 3, 2); s.punt("M84,58L116,82", 5, 3, 2); s.l("M78,40V34H122V40", TINTA, 1.8)


@dib
def rib(s):
    s.tela("M20,60C20,30 60,18 100,18C140,18 180,30 180,60C180,92 140,104 100,104C60,104 20,92 20,60ZM46,58C46,74 70,84 100,84C130,84 154,74 154,58C154,44 130,36 100,36C70,36 46,44 46,58Z", CORAL, puntos=False)
    c = "M46,58C46,74 70,84 100,84C130,84 154,74 154,58C154,44 130,36 100,36C70,36 46,44 46,58ZM60,57C60,48 78,44 100,44C122,44 140,48 140,57C140,67 122,73 100,73C78,73 60,67 60,57Z"
    s.e.append(("p", c, MOSTAZA[0], None, 0, 1, True, "round")); s.l(c, CB(MOSTAZA), 1.3)
    q = ""
    for k in range(40):
        a = 2 * math.pi * k / 40; q += f"M{num(100+41*math.cos(a))},{num(58.5+15.2*math.sin(a))}L{num(100+53*math.cos(a))},{num(60+23*math.sin(a))}"
    s.l(q, CB(MOSTAZA), 1, .8)
    s.alfiler(100, 112, 180, 34); s.alfiler(100, 10, 0, 32); s.alfiler(12, 59, 90, 42); s.alfiler(188, 59, -90, 42)


# ------------------------------------------------------------------ detalles
@dib
def cierre(s):
    s.tela("M14,10H186V132H14Z", CORAL); s.f("M90,10H110V104H90Z", BLANCO); s.l("M90,10V104M110,10V104", CB(CORAL), 1.5)
    for i in range(15): s.f(caja(94 if i % 2 else 100, 34 + i * 4.6, 6, 3), ACERO2)
    s.l("M97,10L99,34M103,10L101,34", ACERO2, 2); s.l("M100,104V132", CB(CORAL), 1.4)
    s.f(caja(94.500, 26, 11, 11, 3), ACERO); s.l(caja(94.500, 26, 11, 11, 3), TINTA, 1.3); s.f(caja(97, 37, 6, 15, 3), ACERO); s.l(caja(97, 37, 6, 15, 3), TINTA, 1.3)
    s.punt("M82,12V110H118V12", 5, 3.2, 2)


@dib
def cierre_separable(s):
    for m in (-1, 1):
        X = lambda v: 100 + m * v
        s.tela(f"M{X(14)},14H{X(88)}V130H{X(14)}Z", AZUL); s.f(f"M{X(4)},14H{X(14)}V130H{X(4)}Z", BLANCO); s.l(f"M{X(4)},14H{X(14)}V130H{X(4)}Z", TINTA, 1.1)
        for i in range(15): s.f(caja(X(4) - (3 if m > 0 else 0), 17 + i * 7.4 + (3.6 if m > 0 else 0), 3, 3.6), ACERO2)
        s.punt(f"M{X(19)},18V126", 5, 3.2, 1.9)
    s.f(caja(93, 112, 14, 14, 3), ACERO); s.l(caja(93, 112, 14, 14, 3), TINTA, 1.3); s.flecha("M100,104V82")


@dib
def boton(s):
    s.tela("M14,22H186V122H14Z", CORAL); s.f(circ(100, 74, 33), TINTA, .16); s.f(circ(98, 71, 33), BLANCO); s.l(circ(98, 71, 33), TINTA, 1.6); s.l(circ(98, 71, 25), ACERO2, 1.3)
    for dx, dy in ((-7, -7), (7, -7), (-7, 7), (7, 7)): s.f(circ(98 + dx, 71 + dy, 3), TINTA)
    s.hilo("M91,64L105,78M105,64L91,78", 2.2); x, y = s.aguja(146, 108, 28, 58); s.hilo(f"M105,64C122,40 150,40 {num(x)},{num(y)}", 1.7)


@dib
def ojal(s):
    s.tela("M14,22H186V122H14Z", CORAL)
    s.zig((34, 64), (110, 64), 8, 3.4, 1.8); s.zig((34, 80), (110, 80), 8, 3.4, 1.8); s.l("M38,72H106", TINTA, 2.4)
    s.hilo("M33,59V85M111,59V85", 3); s.boton(150, 72, 17); s.l("M38,100H106M38,96V104M106,96V104", BLANCO, 2); s.l("M133,100H167M133,96V104M167,96V104", BLANCO, 2)


@dib
def pinza(s):
    p = "M30,22C70,28 130,28 170,22L178,122H22Z"; s.tela(p, CORAL, "r"); s.f("M80,26.600L100,100L120,26.600Z", mix(CORAL[2], TINTA, .15)); s.l("M100,27V100", TINTA, 1.2)
    s.punt("M80,26.600L100,100", w=2.4); s.l("M120,26.600L100,100", TINTA, 1.3, .6); s.f(circ(100, 101, 2.6), TINTA); s.flecha("M140,46C132,58 120,60 110,56")


@dib
def bolsillo_parche(s):
    s.tela("M14,10H186V132H14Z", CORAL, puntos=False, sombra="M64,34H146V104L104,118L64,104Z"); s.tela("M60,30H140V98L100,112L60,98Z", CORAL); s.f("M60,30H140V44H60Z", CORAL[2]); s.l("M60,44H140M60,30H140", CB(CORAL), 1.3)
    s.punt("M65,32V94.500L100,106.500L135,94.500V32", 5, 3.2, 2)


@dib
def tapa(s):
    s.tela("M14,8H186V134H14Z", CORAL, puntos=False); s.tela("M56,58H144V126H56Z", CORAL); s.l("M100,60V126", CB(CORAL), 1.2, .7)
    s.f("M54,40H150V76L104,90L58,76Z", TINTA, .16); s.tela("M52,34H148V68L100,84L52,68Z", CORAL); s.punt("M57,39H143M57,39V64.500L100,78.500L143,64.500V39", 5, 3.2, 1.9); s.boton(100, 64, 6)
    s.flecha("M170,30C176,44 172,58 158,62")


# ------------------------------------------------------------------ moldes, corte y prueba
@dib
def medir(s):
    s.tela("M14,74H186V128H14Z", CORAL)
    p = "M10,34H190V60H10Z"; s.f(p, HILO); s.l("".join(f"M{18+i*8},34V{46 if i%5==0 else 41}" for i in range(22)), TINTA, 1.4); s.l(p, TINTA, 1.4); s.f("M4,32H12V62H4Z", ACERO); s.l("M4,32H12V62H4Z", TINTA, 1.2)
    s.flecha("M92,88H24", BLANCO, 2.6, 8); s.flecha("M108,88H176", BLANCO, 2.6, 8)


@dib
def molde_tela(s):
    s.tela("M20,12H192V130H20Z", CORAL); s.tela("M12,8H184V126H12Z", CORAL, "r"); s.l("M12,8V126", CB(CORAL), 4)
    s.papel("M14,22C30,26 38,22 42,16L64,22C62,40 66,50 76,56V114H14Z"); s.flecha("M36,82V44", w=1.8, punta=6); s.flecha("M36,70V104", w=1.8, punta=6)
    s.papel("M106,18H150C160,50 164,80 162,116H118C118,90 112,72 92,62C100,50 106,36 106,18Z"); s.flecha("M138,74V30", w=1.8, punta=6); s.flecha("M138,62V106", w=1.8, punta=6)


@dib
def corte(s):
    s.tela("M10,12H190V130H10Z", CORAL, "r"); s.papel("M52,26C70,32 88,32 100,24L128,34C124,54 130,66 142,72V112H52Z"); s.flecha("M86,74V48", w=1.8, punta=6); s.flecha("M86,66V98", w=1.8, punta=6)
    s.l("M50,22C70,28 88,28 99,19L133,31", TINTA, 2.4); s.tijera(133, 31, 34, .78)
    for x, y in ((60, 40), (60, 100), (132, 100)): s.alfiler(x, y, 45, 14)


@dib
def marcar(s):
    s.tela("M14,14H186V128H14Z", AZUL); s.l("M60,16L82,96L104,16", BLANCO, 2.6, .95); s.l("M82,20V90", BLANCO, 1.6, .6); s.f(circ(82, 98, 3), BLANCO)
    s.l("M128,30V70", BLANCO, 2.6, .95); s.gis(130, 74, 48)


@dib
def prueba_manta(s):
    s.l("M100,108V132M76,134H124", TINTA, 6); s.l("M100,108V132M76,134H124", ACERO2, 3.4); s.f("M92,6C92,2 108,2 108,6V20H92Z", VINO); s.l("M92,6C92,2 108,2 108,6V20H92Z", TINTA, 1.3)
    c = "M82,20C90,26 110,26 118,20L136,26C138,44 140,52 134,66C128,78 128,84 138,108C118,114 82,114 62,108C72,84 72,78 66,66C60,52 62,44 64,26Z"
    s.f(c, "#FFF4DC"); s.l(c, mix("#E8D5A8", TINTA, .5), 1.4); s.l("M82,20C88,42 112,42 118,20", mix("#E8D5A8", TINTA, .5), 1.4)
    s.punt("M84,108L88,80L84,60M116,108L112,80L116,60", 5, 3.2, 1.6); s.l("M68,62L84,54M132,62L116,54", mix("#E8D5A8", TINTA, .5), 1.3)
    s.alfiler(150, 40, -100, 24); s.alfiler(146, 70, -84, 22); s.alfiler(50, 58, 94, 22); s.gis(148, 104, 10)


@dib
def descosedor(s):
    s.tela("M14,22H186V118H14Z", CORAL, "r"); s.punt("M20,80H74"); s.punt("M108,80H182"); s.l("M78,78L84,70M100,79L96,70M90,84L92,74", HILO, 2.2)
    p = "M86,80C92,77 98,75 104,70L108,74C102,80 98,82 94,88Z"; s.l("M104,72L122,54", TINTA, 6.4); s.l("M104,72L122,54", ACERO, 4); s.f(p, ACERO); s.l(p, TINTA, 1.2); s.f(circ(93, 89, 3), ROJO); s.l(circ(93, 89, 3), TINTA, 1)
    s.l("M122,54L164,12", TINTA, 15); s.l("M122,54L164,12", ROJO, 12); s.l("M124,48L158,14", "#E8686A", 2.4)


# ------------------------------------------------------------------ pantalón
PIERNA_D = "M44,14H92L97,52L88,132H52L40,52C32,50 28,46 26,40C38,38 42,28 44,14Z"
@dib
def pantalon_piezas(s):
    s.tela(PIERNA_D, CORAL); t = "M112,18L160,10L170,56L162,134H120L112,62C102,60 94,56 90,48C104,44 110,32 112,18Z"; s.tela("M118,18L166,10L174,56L164,134H124L116,62C108,60 102,57 100,50C112,44 117,32 118,18Z", CORAL)
    for x in (70, 144): s.l(f"M{x},34V118", BLANCO, 1.8); s.f(f"M{x},28L{x-4},38H{x+4}ZM{x},124L{x-4},114H{x+4}Z", BLANCO)
    s.l("M76,14L80,34M144,13.600L150,34L155,11.800", CB(CORAL), 1.4)


@dib
def pantalon_entrepierna(s):
    c = "M66,10H136L142,56L128,134H84L70,60C58,58 50,52 48,42C60,40 66,28 66,10Z"; s.tela("M72,8H142L148,54L134,132H90Z", CORAL); s.tela(c, CORAL, "r"); s.punt("M89,130L76,62C66,60 58,55 54,47", w=2.3)
    s.flecha("M58,124C50,106 44,90 42,72"); s.l("M106,20V124", TINTA, 1, .4)


@dib
def pretina(s):
    s.tela("M34,62H166L180,136H108L100,104L92,136H20Z", CORAL); s.l("M100,62V104M100,62C112,72 112,90 104,98", CB(CORAL), 1.3); s.l("M60,62L52,92M140,62L148,92", CB(CORAL), 1.3)
    s.tela("M30,16H170V62H30Z", CORAL, "r"); s.l("M30,39H170", TINTA, 1.2, .5); s.punt("M34,56H166", w=2.2); s.flecha("M182,58C194,44 192,28 178,24")


# ------------------------------------------------------------------ armar ropa
CUERPO = "M72,16C80,32 120,32 128,16L156,24C150,40 152,54 164,62V132H36V62C48,54 50,40 44,24Z"
@dib
def hombros(s):
    s.tela("M30,70H78C82,82 92,88 100,88C108,88 118,82 122,70H170C166,84 168,96 180,102V136H20V102C32,96 34,84 30,70Z", CORAL)
    s.tela("M30,70H78C82,62 92,58 100,58C108,58 118,62 122,70H170C166,56 168,44 180,38V4H20V38C32,44 34,56 30,70Z", CORAL, puntos=True)
    s.punt("M32,70H78", w=2.4); s.punt("M122,70H168", w=2.4)


@dib
def manga(s):
    s.tela("M14,10H70C76,24 88,30 100,30C112,30 124,24 130,10H186V132H152C150,104 134,78 100,76C66,78 50,104 48,132H14Z", CORAL); s.l("M100,30V76", CB(CORAL), 1.5)
    s.tela("M50,134C54,106 70,86 100,84C130,86 146,106 150,134Z", CORAL, "r"); s.punt("M57,132C62,108 76,94 100,92C124,94 138,108 143,132", w=2.3)
    s.alfiler(100, 66, 0, 22); s.alfiler(56, 86, 48, 20); s.alfiler(144, 86, -48, 20)


@dib
def costados(s):
    c = "M78,14C86,28 114,28 122,14L148,20L188,66L166,84L146,64V132H54V64L34,84L12,66L52,20Z"; s.tela(c, CORAL, "r"); s.l("M52,20C50,38 52,52 54,64M148,20C150,38 148,52 146,64", TINTA, 1, .35)
    s.punt("M37,79L57,58C60,56 60,60 60,64V130", w=2.3); s.punt("M163,79L143,58C140,56 140,60 140,64V130", w=2.3); s.flecha("M28,92C38,92 46,96 46,122")


@dib
def escote(s):
    s.tela(CUERPO.replace("V132", "V126"), CORAL); s.tela("M66,20L72,16C80,32 120,32 128,16L134,20C130,52 118,62 100,62C82,62 70,52 66,20Z", MOSTAZA, "r")
    s.punt("M69,21C78,40 122,40 131,21", w=2.3); s.l("M80,26L79,32M90,28.600L89.500,35M100,29L100,36M110,28.600L110.500,35M120,26L121,32", TINTA, 1.8)


@dib
def cuello(s):
    s.tela("M14,70C40,64 64,66 78,76C90,86 110,86 122,76C136,66 160,64 186,70V134H14Z", CORAL); s.l("M100,84V134", CB(CORAL), 1.3)
    s.tela("M70,72C82,88 118,88 130,72L136,56C118,66 82,66 64,56Z", CORAL, "r"); s.tela("M64,57C82,67 118,67 136,57L160,28C126,12 74,12 40,28Z", CORAL); s.punt("M47,29C78,17 122,17 153,29", 5, 3.2, 1.7)
    s.punt("M72,69C84,82 116,82 128,69", w=2.2); s.flecha("M96,102C78,102 62,98 52,88"); s.flecha("M104,102C122,102 138,98 148,88")


@dib
def aletilla(s):
    s.tela("M14,10H186V132H14Z", CORAL); s.tela("M84,10H116V132H84Z", CORAL, puntos=False); s.f("M112,10H116V132H112Z", TINTA, .2); s.punt("M88.500,12V130", 5, 3.2, 1.7); s.punt("M111.500,12V130", 5, 3.2, 1.7)
    for y in (28, 58, 88, 118): s.l(f"M100,{y-8}V{y+8}", TINTA, 2.4)
    s.flecha("M146,40C140,28 130,26 122,30"); s.boton(152, 92, 11)


@dib
def alforzas(s):
    s.tela("M14,12H186V130H14Z", CORAL)
    for i in range(5):
        x = 48 + i * 24; s.f(f"M{x+6},12H{x+11}V130H{x+6}Z", TINTA, .18); s.tela(f"M{x-3},12H{x+6}V130H{x-3}Z", CORAL, puntos=False); s.punt(f"M{x},14V128", 4.6, 3, 1.7)


@dib
def cinta(s):
    s.tela("M10,24H160V46H10Z", CORAL, "r"); s.l("M10,24H160", CB(CORAL), 2.6); s.punt("M14,40H156", 5, 3.2, 1.9)
    s.tela("M10,88H92V110H10Z", CORAL, "r"); s.tela("M92,88H192V110H92Z", CORAL); s.l("M60,99H88", TINTA, 4.6); s.l("M60,99H88", ACERO, 2.6); s.f(circ(58, 99, 4), ACERO2); s.l(circ(58, 99, 4), TINTA, 1.2)
    s.flecha("M92,70C120,62 148,64 164,80")


@dib
def cintura(s):
    s.tela("M78,6C86,18 114,18 122,6L138,10C136,22 138,30 144,36L134,64H66L56,36C62,30 64,22 62,10Z", CORAL); s.tela("M66,66H134L176,130C140,140 60,140 24,130Z", CORAL)
    s.l("M84,66C78,92 66,116 58,134M116,66C122,92 134,116 142,134", CB(CORAL), 1.3, .6); s.l("M84,64L86,44M116,64L114,44", CB(CORAL), 1.3); s.punt("M66,65H134", w=2.6)
    s.alfiler(52, 66, 90, 16); s.alfiler(148, 66, -90, 16)


@dib
def cruce(s):
    s.tela("M64,12L84,8C92,50 116,86 144,102V122H56C56,100 54,80 44,60C56,50 62,32 64,12Z", CORAL, puntos=True, sombra="M84,8C92,50 116,86 144,102V122H120C90,90 80,50 84,8Z")
    s.tela("M136,12L116,8C108,50 84,86 52,104V124H148C146,100 146,80 156,60C144,50 138,32 136,12Z", CORAL); s.punt("M118,12C110,52 86,86 54,104", 5, 3.2, 1.9)
    s.tela("M52,106L18,96L14,108L52,120Z", CORAL, puntos=False); s.tela("M52,110L30,134L42,138L58,122Z", CORAL, puntos=False); s.f(circ(54, 113, 7), CORAL[0]); s.l(circ(54, 113, 7), CB(CORAL), 1.3)


@dib
def forro(s):
    s.tela(CUERPO, AZUL); s.gira(0, 0, 0, 6, 6); s.cierra(); s.tela("M66,24C76,44 124,44 134,24L158,30C154,44 156,58 168,66V136H32V66C44,58 46,44 42,30Z", CORAL, "r")
    s.punt("M72,26C82,50 118,50 128,26", w=2.2); s.punt("M49,32C51,48 47,62 38,69", w=2.2); s.punt("M151,32C149,48 153,62 162,69", w=2.2)


@dib
def gajos(s):
    for x in (44, 100, 156): s.tela(f"M{x-16},10H{x+16}C{x+20},40 {x+18},66 {x+18},80C{x+20},104 {x+26},118 {x+28},128C{x+12},134 {x-12},134 {x-28},128C{x-26},118 {x-20},104 {x-18},80C{x-18},66 {x-20},40 {x-16},10Z", CORAL)
    s.flecha("M64,66H79", w=2.2); s.flecha("M136,66H121", w=2.2)
    for x in (62, 82, 118, 138):
        s.piquete(x, 46, 90 if x in (62, 118) else -90, 1, 6); s.piquete(x, 84, 90 if x in (62, 118) else -90, 1, 6)


@dib
def manga_globo(s):
    s.tela("M14,10H64C72,26 88,32 100,32C112,32 128,26 136,10H186V50C166,48 146,54 100,54C54,54 34,48 14,50Z", CORAL)
    c = "M52,62C62,56 80,54 100,54C120,54 138,56 148,62C176,72 180,104 152,120H48C20,104 24,72 52,62Z"; s.tela(c, CORAL); s.abre(c)
    for i in range(11): x = 56 + i * 8.8; s.l(f"M{num(x)},56C{num(x)},72 {num(100+(x-100)*1.35)},78 {num(100+(x-100)*1.4)},88", TINTA, 2, .22); s.l(f"M{num(x)},122C{num(x)},112 {num(100+(x-100)*1.25)},106 {num(100+(x-100)*1.3)},100", TINTA, 2, .22)
    s.cierra(); s.punt("M52,62C62,57 80,55 100,55C120,55 138,57 148,62", 5, 3, 2); s.tela("M50,120H150V134H50Z", CORAL, puntos=False); s.punt("M52,121H148", 5, 3, 1.8)


@dib
def olanes(s):
    for y, w, w2 in ((90, 74, 88), (48, 52, 66), (8, 34, 46)):
        n = 8; c = f"M{100-w},{y}H{100+w}L{100+w2},{y+42}" + "".join(f"C{num(100+w2-(i+.3)*w2*2/n)},{y+(50 if i%2 else 47)} {num(100+w2-(i+.7)*w2*2/n)},{y+(50 if i%2 else 47)} {num(100+w2-(i+1)*w2*2/n)},{y+42}" for i in range(n)) + "Z"
        s.tela(c, CORAL); s.abre(c)
        for i in range(int(w / 4.5)): x = -w + 5 + i * 9; s.l(f"M{num(100+x)},{y}C{num(100+x)},{y+8} {num(100+x*w2/w)},{y+14} {num(100+x*w2/w)},{y+(26 if i%2 else 18)}", TINTA, 1.9, .24)
        s.cierra()
        if y > 10: s.punt(f"M{100-w+2},{y+1}H{100+w-2}", 5, 3, 1.9)


@dib
def raglan(s):
    s.tela("M70,20H130C134,48 146,66 168,80V134H32V80C54,66 66,48 70,20Z", CORAL); s.tela("M22,12L66,20C62,48 50,66 28,80L6,70Z", CORAL, "r"); s.tela("M178,12L134,20C138,48 150,66 172,80L194,70Z", CORAL, "r")
    s.punt("M66,24C62,48 50,64 30,77", w=2.3); s.punt("M134,24C138,48 150,64 170,77", w=2.3)


@dib
def tablas(s):
    s.tela("M14,16H186V128H14Z", CORAL)
    for i in range(5): x = 17 + i * 34; s.tela(f"M{x},16H{x+26}V128H{x}Z", CORAL); s.f(f"M{x+26},16H{min(x+33,186)}V128H{x+26}Z", TINTA, .24); s.punt(f"M{x+23},18V52", 5, 3, 1.8)
    s.flecha("M60,90C66,78 78,78 84,86", BLANCO, 2.6, 8)


@dib
def bolsa_canguro(s):
    s.tela("M78,6C86,18 114,18 122,6L150,12V112H50V12Z", CORAL); s.f("M50,112H150V126H50Z", MOSTAZA[0]); s.l("".join(f"M{54+i*5.8:.1f},113V125" for i in range(17)), CB(MOSTAZA), 1.1); s.l("M50,112H150V126H50Z", CB(MOSTAZA), 1.3)
    p = "M78,56H122L138,82V106H62V82Z"; s.tela(p, CORAL, puntos=False); s.punt("M82,60H118M66,102H134M66,102V86M134,102V86", 5, 3.2, 1.9); s.punt("M76,66L68,79M124,66L132,79", 4, 3, 1.7)


@dib
def capucha(s):
    s.tela("M56,120C48,80 60,22 112,16C146,14 160,40 158,72L150,84L146,120Z", CORAL); c = "M48,124C40,84 52,24 104,18C138,16 152,42 150,74L142,86L138,124Z"; s.tela(c, CORAL, "r"); s.punt("M56,122C48,84 60,33 106,26C122,25 132,31 138,40", w=2.3)
    s.f(circ(133, 106, 5), ACERO); s.l(circ(133, 106, 5), TINTA, 1.3); s.f(circ(133, 106, 2), TINTA); s.l("M140,46V74L131,86V120", TINTA, 1, .45); s.flecha("M30,96C26,70 32,44 48,28")


@dib
def bordado(s):
    s.f(circ(96, 70, 60), MOSTAZA[0]); s.l(circ(96, 70, 60), TINTA, 1.5); s.f(circ(96, 70, 52), BLANCO); s.l(circ(96, 70, 52), TINTA, 1.2); s.f(caja(90, 2, 12, 10, 3), ACERO); s.l(caja(90, 2, 12, 10, 3), TINTA, 1.2)
    for k in range(6):
        a = math.pi / 3 * k; x, y = 92 + 15 * math.cos(a), 60 + 15 * math.sin(a); s.f(circ(x, y, 9), ROJO); s.l(f"M{num(92+8*math.cos(a))},{num(60+8*math.sin(a))}L{num(92+21*math.cos(a))},{num(60+21*math.sin(a))}", "#E8686A", 1.6)
    s.f(circ(92, 60, 7), HILO); s.l("M92,84C94,96 92,104 86,114", "#1F6F74", 3); s.f("M91,98C104,88 116,92 120,98C110,106 98,106 91,98Z", "#1F6F74"); s.f("M89,104C78,94 66,98 62,104C70,112 82,112 89,104Z", "#1F6F74")
    x, y = s.aguja(118, 96, 50, 60); s.hilo(f"M118,96C124,112 168,100 {num(x)},{num(y)}", 1.7, ROJO)


@dib
def colgar(s):
    s.l("M100,26C100,20 107,19 107,11.500A7,7 0 1 0 93,11.500", TINTA, 5); s.l("M100,26C100,20 107,19 107,11.500A7,7 0 1 0 93,11.500", ACERO, 2.8); s.l("M62,40L100,26L138,40", TINTA, 5); s.l("M62,40L100,26L138,40", ACERO, 2.8)
    s.tela("M66,40H134C140,70 152,98 160,114C150,124 140,112 128,120C116,130 106,116 94,124C82,132 72,118 60,124C52,128 46,122 40,116C48,98 60,70 66,40Z", CORAL); s.f("M66,40H134L136,49H64Z", TINTA, .18)
    s.l("M86,50C82,76 76,98 72,118M114,50C118,76 124,98 128,118", CB(CORAL), 1.3, .6); s.flecha("M180,56V100"); s.flecha("M20,56V100")


if __name__ == "__main__":
    F = ["#BCD3F2", "#D6C8F5", "#BFE3D3", "#FFCFB3", "#FBC0D2", "#FFD32E"]
    if sys.argv[1] == "hoja":
        ids = [k for k in D if len(sys.argv) < 4 or any(k.startswith(p) for p in sys.argv[3:])]; os.makedirs("/tmp/pp", exist_ok=True); fs = []
        for i, k in enumerate(ids):
            s = Lapiz(); D[k](s); open(f"/tmp/pp/{k}.svg", "w").write(s.svg(F[i % 5])); subprocess.run(["rsvg-convert", "-w", "480", f"/tmp/pp/{k}.svg", "-o", f"/tmp/pp/{k}.png"], check=True); fs += ["-label", k, f"/tmp/pp/{k}.png"]
        subprocess.run(["montage", "-pointsize", "18", *fs, "-tile", "4x", "-geometry", "+8+6", sys.argv[2]], check=True); print(len(ids))
    else:
        for k, f in D.items(): s = Lapiz(); f(s); open(f"{sys.argv[1]}/t_{k}.xml", "w").write(s.xml())
        print(len(D), "dibujos")
