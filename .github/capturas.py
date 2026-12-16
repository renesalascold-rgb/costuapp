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
sh('install', '-r', 'app/build/outputs/apk/debug/app-debug.apk')
sh('logcat', '-c')
sh('shell', 'am', 'start', '-W', '-n', 'com.rene.costup/.MainActivity'); time.sleep(6)
shot('tutoriales'); open('out/arbol.xml','wb').write(sh('exec-out','cat','/sdcard/u.xml')) if nodes() else None
tap('Moldes')
shot('moldes_vacio')
if not find('Tomar medidas'): open('out/log.txt','wb').write(sh('logcat','-d')[-60000:]); raise SystemExit(0)
tap('Tomar medidas'); shot('guia_preparacion')
tap('Empezar a medir')
vals = [('80','80.5'),('98','98'),('20','20'),('56','58'),('38','38'),('106','106'),('79','79'),('27','27'),('26','26')]
for i, (a, b) in enumerate(vals):
    if i in (0, 5, 7, 8): shot(f'guia_{i}')
    up(900) ; tap('Primera toma en centímetros' if i != 8 else 'Ancho extendido en centímetros'); typ(a)
    tap('Segunda toma en centímetros'); typ(b)
    if i in (0, 3): shot(f'guia_teclado_{i}')
    hide(); tap('Siguiente' if i < 8 else 'Ver resumen')
shot('resumen'); up(); shot('resumen_2'); tap('Guardar medidas'); shot('perfil_sin_nombre')
b = find('Nombre')
tap('Nombre'); typ('Rene'); hide(); shot('perfil'); up(); shot('perfil_2'); tap('Guardar perfil')
tap('Moldes'); shot('moldes_1'); up(); shot('moldes_2'); up(); shot('moldes_3'); up(); shot('moldes_4')
for _ in range(4): sh('shell', 'input', 'swipe', '500', '600', '500', '1900', '200')
time.sleep(1); tap('Pantalón barril'); shot('barril')
sh('shell', 'input', 'swipe', '900', '600', '100', '600', '300'); time.sleep(1); tap('Chaleco clásico'); shot('chaleco_falta'); tap('Medir lo que falta')
tap('Empezar a medir')
for i, (a, bb) in enumerate([('96','96'),(None,None),('44','44'),('45','45'),('38','38')]):
    if i in (0, 2, 3): shot(f'chaleco_{i}')
    if a: up(900); tap('Primera toma en centímetros'); typ(a); tap('Segunda toma en centímetros'); typ(bb); hide()
    tap('Siguiente' if i < 4 else 'Ver resumen')
tap('Guardar medidas'); shot('chaleco_molde'); up(700); shot('chaleco_molde_2')
tap('Trucos'); shot('trucos'); up(); shot('trucos_2')
sh('shell', 'cmd', 'uimode', 'night', 'yes'); time.sleep(3); tap('Moldes'); shot('oscuro_moldes'); tap('Medidas'); shot('oscuro_medidas')
log = sh('logcat', '-d', '-b', 'crash').decode('utf8', 'ignore'); open('out/crash.txt', 'w').write(log or 'sin fallos')
