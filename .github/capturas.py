import subprocess, time, re, os, xml.etree.ElementTree as ET
os.makedirs('out', exist_ok=True)
def sh(*a): return subprocess.run(['adb', *a], capture_output=True).stdout
def nodes():
    sh('shell', 'uiautomator', 'dump', '/sdcard/u.xml')
    t = sh('exec-out', 'cat', '/sdcard/u.xml').decode('utf8', 'ignore')
    try: return list(ET.fromstring(t[t.index('<?xml'):]).iter('node'))
    except Exception: return []
def find(txt, exact=True):
    root = None
    sh('shell', 'uiautomator', 'dump', '/sdcard/u.xml')
    t = sh('exec-out', 'cat', '/sdcard/u.xml').decode('utf8', 'ignore')
    try: root = ET.fromstring(t[t.index('<?xml'):])
    except Exception: return None
    up_ = {c: p for p in root.iter() for c in p}
    for n in root.iter('node'):
        for k in ('text', 'content-desc'):
            v = n.get(k) or ''
            if v == txt or (not exact and txt in v):
                while n is not None and n.get('bounds'):
                    r = list(map(int, re.findall(r'\d+', n.get('bounds'))))
                    if r[2] > r[0] and r[3] > r[1]: return r
                    n = up_.get(n)
    return None
def tap(txt, exact=True, tries=3):
    for _ in range(tries):
        b = find(txt, exact)
        if b:
            open('out/toques.txt', 'a').write(f'{txt} {b}\n')
            sh('shell', 'input', 'tap', str((b[0]+b[2])//2), str((b[1]+b[3])//2)); time.sleep(1.2); return True
        time.sleep(1)
    print('NO ENCONTRADO', txt); open('out/faltantes.txt', 'a').write(txt + '\n'); return False
n = [0]
def shot(name):
    time.sleep(1.4); n[0] += 1
    open(f'out/{n[0]:02d}_{name}.png', 'wb').write(sh('exec-out', 'screencap', '-p'))
def typ(t): sh('shell', 'input', 'text', t); time.sleep(.6)
def up(d=1200): sh('shell', 'input', 'swipe', '500', '1700', '500', str(1700-d), '400'); time.sleep(1)
def hide(): sh('shell', 'input', 'keyevent', '111'); time.sleep(.6)
def right(): sh('shell', 'input', 'swipe', '900', '800', '150', '800', '300'); time.sleep(1.2)
def top():
    for _ in range(5): sh('shell', 'input', 'swipe', '500', '900', '500', '1900', '200')
    time.sleep(1)
def start(): sh('shell', 'am', 'start', '-W', '-n', 'com.rene.costup/.MainActivity'); time.sleep(6)
def measure(vals, snaps=()):
    for i, v in enumerate(vals):
        if i in snaps: shot(f'medida_{i}')
        if v:
            tap('Primera toma en centímetros'); typ(v); tap('Segunda toma en centímetros'); typ(v)
        tap('Siguiente' if i < len(vals) - 1 else 'Ver resumen')
# versión anterior: deja un perfil para comprobar la migración
sh('install', '-r', '/tmp/old.apk'); start()
tap('Moldes'); time.sleep(1); tap('Camisas'); tap('Tomar medidas')
tap('¿De quién son las medidas?') or (up(900), tap('¿De quién son las medidas?')); typ('Vieja'); tap('Empezar a medir')
measure(['36', '38', None, None, None, None, '29', None]); tap('Guardar medidas'); time.sleep(1)
r = sh('install', '-r', 'app/build/outputs/apk/debug/app-debug.apk'); open('out/instalar.txt', 'wb').write(r)
sh('logcat', '-c'); start()
tap('Moldes'); time.sleep(1); shot('hombre'); tap('Mujer'); shot('mujer'); tap('Medir lo que falta'); shot('prep'); tap('Empezar a medir')
measure(['92', '72', '98', '20', None, '41', '44', '27', '18', None, None, '60'], (0, 1, 3, 4, 5, 6, 7, 8, 11))
shot('resumen'); up(); shot('resumen_2'); tap('Guardar medidas'); time.sleep(1); shot('vestido_a'); up(800); shot('vestido_a2'); top()
tap('Vestido entallado'); up(700); shot('vestido_ent'); top()
tap('Blusas'); shot('blusas'); tap('Blusa de manga corta'); up(700); shot('blusa_corta'); top()
tap('Faldas'); shot('faldas'); right(); shot('faldas_2'); tap('Falda media campana'); up(700); shot('campana'); top()
tap('Pantalones'); shot('pantalones_m'); right(); shot('pantalones_m2'); tap('Hombre'); right(); right(); right(); shot('pantalones_h')
tap('Mujer'); tap('Faldas'); tap('Falda línea A')
for _ in range(4): up(1300)
tap('Guardar PDF a tamaño real'); time.sleep(3); sh('shell', 'input', 'tap', '919', '2140'); time.sleep(8); shot('pdf')
tap('Medidas'); tap('Vieja', False); shot('perfil'); sh('shell', 'input', 'keyevent', '4'); time.sleep(1)
tap('Trucos'); up(); shot('trucos')
subprocess.run(['adb', 'pull', '/sdcard/Download', 'out/pdf'])
log = sh('logcat', '-d', '-b', 'crash').decode('utf8', 'ignore'); open('out/crash.txt', 'w').write(log or 'sin fallos')
