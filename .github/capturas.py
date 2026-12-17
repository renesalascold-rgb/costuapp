import subprocess, time, re, os, xml.etree.ElementTree as ET
os.makedirs('out', exist_ok=True)
def sh(*a): return subprocess.run(['adb', *a], capture_output=True).stdout
def dump():
    for _ in range(3):
        sh('shell', 'uiautomator', 'dump', '/sdcard/u.xml')
        t = sh('exec-out', 'cat', '/sdcard/u.xml').decode('utf8', 'ignore')
        try: return ET.fromstring(t[t.index('<?xml'):])
        except Exception: time.sleep(.5)
    return None
def find(txt, exact=True, last=False):
    root = dump()
    if root is None: return None
    up_ = {c: p for p in root.iter() for c in p}; hit = None
    for n in root.iter('node'):
        if any((n.get(k) or '') == txt or (not exact and txt in (n.get(k) or '')) for k in ('text', 'content-desc')):
            while n is not None and n.get('bounds'):
                r = list(map(int, re.findall(r'\d+', n.get('bounds'))))
                if r[2] > r[0] and r[3] > r[1]:
                    hit = r; break
                n = up_.get(n)
            if hit and not last: return hit
    return hit
def tap(txt, exact=True, tries=3, wait=1.0, last=False):
    for _ in range(tries):
        b = find(txt, exact, last)
        if b:
            sh('shell', 'input', 'tap', str((b[0]+b[2])//2), str((b[1]+b[3])//2)); time.sleep(wait); return True
        time.sleep(.8)
    open('out/faltantes.txt', 'a').write(txt + '\n'); return False
n = [0]
def shot(name, wait=.9):
    time.sleep(wait); n[0] += 1
    open(f'out/{n[0]:02d}_{name}.png', 'wb').write(sh('exec-out', 'screencap', '-p'))
def typ(t): sh('shell', 'input', 'text', t); time.sleep(.5)
def up(d=1200, t=400): sh('shell', 'input', 'swipe', '500', '1700', '500', str(1700-d), str(t)); time.sleep(.9)
def back(): sh('shell', 'input', 'keyevent', '4'); time.sleep(.9)
def chips(): sh('shell', 'input', 'swipe', '900', '330', '200', '330', '300'); time.sleep(.7)
def start(wait=5): sh('shell', 'am', 'start', '-W', '-n', 'com.rene.costup/.MainActivity'); time.sleep(wait)
def stop(): sh('shell', 'am', 'force-stop', 'com.rene.costup'); time.sleep(1)
def reach(txt, n=8, exact=True):
    for _ in range(n):
        if find(txt, exact): return True
        up(900)
    return False
def measure(vals, snaps=()):
    for i, v in enumerate(vals):
        if v:
            tap('Primera toma en centímetros', wait=.4); typ(v); tap('Segunda toma en centímetros', wait=.4); typ(v)
        if i in snaps: shot(f'medida_{i}')
        tap('Siguiente' if i < len(vals) - 1 else 'Ver resumen', wait=.7)

sh('install', '-r', 'app/build/outputs/apk/debug/app-debug.apk'); sh('logcat', '-c')
# primer arranque para que el sistema compile, y luego el inicio en ráfaga
start(8); stop(); sh('shell', 'input', 'keyevent', '3'); time.sleep(2)
p = subprocess.Popen(['adb', 'shell', 'am start -n com.rene.costup/.MainActivity; for i in 1 2 3 4 5 6 7 8; do screencap /sdcard/i$i.raw; done; for i in 1 2 3 4 5 6 7 8; do screencap -p /dev/null; done'])
p.wait(); time.sleep(3)
from PIL import Image
for i in range(1, 9):
    raw = sh('exec-out', 'cat', f'/sdcard/i{i}.raw')
    if len(raw) > 16:
        w, h = int.from_bytes(raw[:4], 'little'), int.from_bytes(raw[4:8], 'little')
        Image.frombytes('RGBA', (w, h), raw[len(raw) - w * h * 4:]).convert('RGB').resize((w // 3, h // 3)).save(f'out/00_inicio_{i}.png')
try:
    shot('mujer'); up(1300); shot('mujer_2'); up(1300); up(1300); shot('mujer_3')
    tap('Fáciles'); shot('faciles')
    tap('Hombre'); shot('hombre_faciles'); tap('Todos'); shot('hombre'); up(1400); shot('hombre_2')
    tap('Mujer'); tap('Vestidos'); tap('Vestido cruzado'); shot('cruzado_sin_medidas')
    tap('Cortar'); shot('cruzado_cortar_ejemplo'); tap('Coser'); shot('cruzado_coser_ejemplo')
    tap('Tomar medidas'); shot('guia'); up(900); tap('¿De quién son las medidas?'); typ('Ana'); back(); tap('Empezar a medir')
    measure(['92', '72', '98', '20', '38', '41', '44', '27', '18', None, None, '58', '62'], (0, 5, 11, 12))
    shot('resumen'); tap('Guardar medidas', wait=2)
    shot('cruzado'); tap('Comprar'); shot('cruzado_comprar'); tap('1 broche de presión'); up(900); shot('cruzado_comprar_2')
    tap('Cortar'); shot('cruzado_cortar'); up(1200); shot('cruzado_cortar_2'); up(1300); shot('cruzado_cortar_3'); up(1300); up(1300); shot('cruzado_cortar_4')
    tap('Guardar PDF', exact=False, wait=4)
    for _ in range(3):
        if not find('SAVE'): break
        sh('shell', 'input', 'tap', '919', '2140'); time.sleep(5)
    shot('pdf_guardado'); tap('Abrir', wait=2.5); shot('pdf_abrir')
    if not find('Cortar'): back()
    tap('Coser'); shot('cruzado_coser'); up(1200); shot('cruzado_coser_2')
    tap('Empezar a coser', wait=1.6); shot('tutorial_intro'); tap('Empezar', wait=1.4); shot('paso_1'); tap('Listo, siguiente', wait=1.4); shot('paso_2'); tap('Listo, siguiente', wait=1.4); tap('Listo, siguiente', wait=1.4); shot('paso_4')
    back(); shot('cruzado_avance'); tap('Cortar'); up(500); tap('Plóter, un pliego'); reach('Plóter, un pliego', 5); tap('Plóter, un pliego'); shot('ploter'); back(); shot('catalogo_ana'); tap('Cambiar'); shot('cambiar'); back()
    tap('Tutoriales'); shot('tutoriales'); up(1300); shot('tutoriales_2'); chips(); tap('Hombre', last=True, wait=1.8); shot('tutoriales_hombre')
    tap('Medidas'); shot('medidas'); tap('Ana'); shot('persona'); up(1300); shot('persona_2'); back()
    tap('Medir a alguien más'); tap('¿De quién son las medidas?'); typ('Rene'); back(); tap('Camisa'); tap('Empezar a medir') or (up(900), tap('Empezar a medir'))
    measure(['38', '45', '98', '84', '100', '62', '32', '72'], (1, 7)); shot('resumen_rene'); tap('Guardar medidas', wait=2); shot('medidas_dos')
    tap('Trucos'); shot('trucos_tela'); up(900); shot('trucos_tela_2'); tap('Convertir'); shot('convertir'); sh('shell', 'input', 'swipe', '800', '760', '300', '760', '500'); shot('convertir_2')
    tap('Glosario'); shot('glosario'); tap('Consejos'); shot('consejos')
    tap('Diseños'); tap('Todos')
    tap('Cambiar'); tap('Ana')
    for d, g in (('Falda de olanes', 'Faldas'), ('Pantalón acampanado', 'Pantalones'), ('Camisa de mujer', 'Blusas')):
        tap(g) or (chips(), tap(g)); reach(d, 4); tap(d); shot(d.split()[0].lower() + '_' + d.split()[-1]); 
        if d == 'Falda de olanes': tap('Cortar'); shot('olanes_cortar')
        back()
    tap('Hombre'); tap('Todos') or (sh('shell', 'input', 'swipe', '200', '330', '900', '330', '300'), tap('Todos'))
    tap('Guayabera'); shot('guayabera'); tap('Cortar'); up(500); shot('guayabera_cortar'); back()
    for d in ('Sudadera con capucha',):
        tap('Sudaderas y chamarras') or (chips(), tap('Sudaderas y chamarras')); tap(d); shot('capucha'); back()
    # icono en el cajón de apps
    sh('shell', 'input', 'keyevent', '3'); time.sleep(1.5); sh('shell', 'input', 'swipe', '540', '1900', '540', '500', '250'); shot('icono', 2)
    # modo oscuro
    sh('shell', 'cmd', 'uimode', 'night', 'yes'); stop(); start(4); tap('Mujer'); tap('Todos') ; shot('oscuro_mujer')
    tap('Vestido con vuelo'); shot('oscuro_detalle'); tap('Cortar'); up(700); shot('oscuro_cortar'); back(); tap('Tutoriales'); shot('oscuro_tutoriales'); tap('Medidas'); shot('oscuro_medidas'); tap('Trucos'); tap('Convertir'); shot('oscuro_convertir')
    # pantalla chica y letra grande
    sh('shell', 'cmd', 'uimode', 'night', 'no'); sh('shell', 'wm', 'size', '720x1280'); sh('shell', 'wm', 'density', '320'); sh('shell', 'settings', 'put', 'system', 'font_scale', '1.3'); stop(); start(5)
    shot('chico_catalogo'); tap('Vestido de manga globo') or tap('Vestido con vuelo'); shot('chico_detalle')
except Exception as e:
    open('out/fallo.txt', 'w').write(repr(e))
subprocess.run(['adb', 'pull', '/sdcard/Download', 'out/pdf'])
log = sh('logcat', '-d', '-b', 'crash').decode('utf8', 'ignore'); open('out/crash.txt', 'w').write(log or 'sin fallos')
