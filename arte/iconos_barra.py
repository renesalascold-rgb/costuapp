"""Iconos de la barra de abajo: gancho, cinta, aguja y tijeras. Trazo de 2 sobre 24 × 24."""
import subprocess, sys
I = {
 "ic_gancho": ["M12,9.2V8.7C12,7.7 12.7,7.2 13.3,6.7C14,6.2 14.4,5.5 14.4,4.700A2.400,2.400 0 1 0 9.600,4.700", "M12,9.200L20.800,15.600C22,16.500 21.400,18.300 19.900,18.300H4.100C2.600,18.300 2,16.500 3.200,15.600Z"],
 "ic_cinta": ["M9,17.500A6.500,6.500 0 1 1 15.500,11V17.500", "M9,17.500H21.500V13H15.500", "M9,12.800A1.800,1.800 0 1 0 9,9.200A1.800,1.800 0 1 0 9,12.800Z"],
 "ic_aguja": ["M3.500,20.500L13.200,10.800", "M13.200,10.800C12.300,8.400 13.600,6 15.300,4.700C17,3.400 18.700,3.300 19.700,4.300C20.700,5.300 20.600,7 19.300,8.700C18,10.400 15.600,11.700 13.200,10.800Z", "M17.200,6.900C20.800,9.600 21.600,12.600 19.200,14.200C16.800,15.800 13.400,15.200 13.400,17.800C13.400,20.200 16.600,20.800 19.500,20.300"],
 "ic_tijeras": ["M6.300,3.500L16.300,16.100", "M17.700,3.500L7.700,16.100", "M3.700,18.200A2.500,2.500 0 1 0 8.700,18.200A2.500,2.500 0 1 0 3.700,18.200Z", "M15.300,18.200A2.500,2.500 0 1 0 20.300,18.200A2.500,2.500 0 1 0 15.300,18.200Z"],
}
def xml(ps): return '<?xml version="1.0" encoding="utf-8"?>\n<!-- Se genera con arte/iconos_barra.py. -->\n<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">\n' + "".join(f'    <path android:pathData="{p}" android:strokeColor="#FF000000" android:strokeWidth="2" android:strokeLineCap="round" android:strokeLineJoin="round"/>\n' for p in ps) + "</vector>\n"
if sys.argv[1] == "hoja":
    o = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 136 64"><rect width="136" height="64" fill="#fff"/><rect y="32" width="136" height="32" fill="#1D1113"/>'
    for j, c in enumerate(("#241314", "#FBEEEA")):
        for i, ps in enumerate(I.values()): o += f'<g transform="translate({8+i*32} {4+j*32})" fill="none" stroke="{c}" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">' + "".join(f'<path d="{p}"/>' for p in ps) + "</g>"
    open("/tmp/pp/ib.svg", "w").write(o + "</svg>"); subprocess.run(["rsvg-convert", "-w", "1088", "/tmp/pp/ib.svg", "-o", sys.argv[2]], check=True)
else:
    for k, p in I.items(): open(f"{sys.argv[1]}/{k}.xml", "w").write(xml(p))
