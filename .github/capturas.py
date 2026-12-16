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
sh('install', '-r', '/tmp/old.apk')
sh('shell', 'am', 'start', '-W', '-n', 'com.rene.costup/.MainActivity'); time.sleep(6)
tap('Medidas'); time.sleep(1); sh('shell','input','tap','816','1869'); time.sleep(2); shot('viejo_nuevo'); tap('Nombre'); typ('Viejo')
for a, b in [('Cintura (cm)', '80'), ('Cadera (cm)', '98')]: tap(a); typ(b)
sh('shell', 'input', 'keyevent', '4'); time.sleep(1); shot('viejo_form')
for _ in range(3): up(1400)
tap('Guardar perfil'); shot('viejo_lista')
r = sh('install', '-r', 'app/build/outputs/apk/debug/app-debug.apk'); open('out/instalar.txt', 'wb').write(r)
sh('logcat', '-c'); sh('shell', 'am', 'start', '-W', '-n', 'com.rene.costup/.MainActivity'); time.sleep(6)
for _ in range(6):
    tap('Medidas'); time.sleep(1)
    if find('Viejo'): break
shot('migrado')
if not find('Viejo'): raise SystemExit(0)
tap('Viejo'); shot('migrado_form')
D = {'Tiro (altura de asiento)': '27', 'Largo de pierna exterior': '106', 'Bajo (contorno del bajo deseado)': '52', 'Pecho': '96', 'Talle de espalda (nuca a cintura)': '44', 'Espalda (hombro a hombro)': '45'}
for k, v in D.items():
    for _ in range(8):
        b = find(k)
        if b and b[3] < 1900: break
        up(500)
    if tap(k): typ(v); sh('shell', 'input', 'keyevent', '4'); time.sleep(.8)
shot('llenado'); tap('Guardar perfil'); tap('Moldes'); shot('moldes')
def pdf(chip):
    for _ in range(4): up(1300)
    tap(chip); tap('Guardar PDF a tamaño real'); time.sleep(3); shot('guardar')
    for k in range(6):
        b = find('SAVE')
        if not b: break
        x, y = str((b[0] + b[2]) // 2), str((b[1] + b[3]) // 2)
        if k % 2 == 0: sh('shell', 'input', 'swipe', x, y, x, y, '120')
        else: sh('shell', 'input', 'tap', '560', y); time.sleep(1); sh('shell', 'input', 'keyevent', '66')
        time.sleep(4)
    time.sleep(4); shot('guardado')
    for _ in range(5): sh('shell', 'input', 'swipe', '500', '600', '500', '1900', '200')
pdf('Hojas carta'); pdf('Plóter, un pliego')
sh('shell', 'input', 'swipe', '900', '600', '100', '600', '300'); time.sleep(1); tap('Chaleco clásico'); shot('chaleco'); pdf('Hojas carta'); pdf('Plóter, un pliego')
open('out/archivos.txt', 'wb').write(sh('shell', 'ls', '-laR', '/sdcard/Download', '/sdcard/Documents'))
subprocess.run(['adb', 'pull', '/sdcard/Download', 'out/pdf'])
log = sh('logcat', '-d', '-b', 'crash').decode('utf8', 'ignore'); open('out/crash.txt', 'w').write(log or 'sin fallos')
