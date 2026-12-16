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
def right(): sh('shell', 'input', 'swipe', '900', '650', '150', '650', '300'); time.sleep(1.2)
def top():
    for _ in range(5): sh('shell', 'input', 'swipe', '500', '700', '500', '1900', '200')
    time.sleep(1)
tap('Moldes'); shot('galeria'); right(); shot('galeria_2')
tap('Camisas y playeras'); shot('camisas'); tap('Tomar medidas')
tap('¿De quién son las medidas?') or (up(900), tap('¿De quién son las medidas?')); typ('Rene'); tap('Empezar a medir')
for i, v in enumerate(['38','45','96','80','98','62','32','72']):
    tap('Primera toma en centímetros'); typ(v); tap('Segunda toma en centímetros'); typ(v)
    tap('Siguiente' if i < 7 else 'Ver resumen')
shot('resumen'); tap('Guardar medidas'); shot('playera'); up(900); shot('playera_2'); top()
tap('Camisa cubana'); shot('cubana'); up(900); shot('cubana_2'); top()
tap('Camisa de manga larga'); up(500); shot('larga'); up(900); shot('larga_2')
for _ in range(3): up(1300)
tap('Guardar PDF a tamaño real'); time.sleep(3); sh('shell', 'input', 'tap', '919', '2140'); time.sleep(8); shot('pdf'); top()
tap('Chalecos'); shot('chalecos'); right(); tap('Chaleco de trabajo'); shot('chaleco_trabajo')
tap('Pantalones'); right(); right(); shot('pantalones_fin'); tap('Bermuda con pinza'); shot('bermuda')
tap('Trucos'); shot('trucos')
subprocess.run(['adb', 'pull', '/sdcard/Download', 'out/pdf'])
log = sh('logcat', '-d', '-b', 'crash').decode('utf8', 'ignore'); open('out/crash.txt', 'w').write(log or 'sin fallos')
