# Dibujos de Costup

Todos los dibujos de la app se generan con estos programas (Python 3 con `numpy`, `scipy`, `shapely` y `Pillow`, más `rsvg-convert`).

| Qué | Cómo se genera |
| --- | --- |
| Figurines de los diseños, `d_<id>.webp` | `python3 exportar.py ../app/src/main/res [id ...]` |
| Dibujos de los tutoriales, `t_<id>.xml` | `python3 pasos.py ../app/src/main/res/drawable` |
| Icono de la app | `python3 icono_final.py ../app/src/main/res` |
| Iconos de la barra de abajo | `python3 iconos_barra.py ../app/src/main/res/drawable` |

Para revisarlos antes de exportar: `python3 mujer.py hoja.png [principio del id]`, `python3 hombre.py hoja.png` y `python3 pasos.py hoja hoja.png`.

## Agregar un diseño

1. Haz el molde en `app/src/main/java/com/rene/costup/pattern` y regístralo en `PatternRegistry`.
2. Dibuja el figurín en `mujer.py` o `hombre.py` con el mismo id, expórtalo y agrégalo con su color en `GarmentArt.kt`.
3. Escribe su ficha en `assets/disenos.json`. Si se arma distinto a los demás, escribe también su tutorial en `assets/tutoriales.json`.

La prueba `CatalogoTest` avisa si a un diseño le falta algo.
