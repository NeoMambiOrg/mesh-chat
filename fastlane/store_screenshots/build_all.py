#!/usr/bin/env python3
"""Compone las capturas de tienda de Mesh Chat a partir de las capturas REALES de `raw/`.

uso: build_all.py <carpeta raw>

La carpeta raw tiene una subcarpeta por dispositivo con las capturas sin marco
(ver README.md para cómo se capturan):

    iphone/          iPhone 6,9" (1320 × 2868)              -> fastlane/screenshots/es-MX/
    ipad/            iPad Pro 13" (2064 × 2752)             -> fastlane/screenshots/es-MX/
    duo_interior/    iPhone Duo abierto, horizontal (2853 × 2007) -> fastlane/screenshots/es-MX/APP_IPHONE_DUO/
    duo_exterior/    iPhone Duo, pantalla exterior          -> fastlane/screenshots/es-MX/APP_IPHONE_DUO/
    android_phone/   teléfono Android                       -> metadata/android/es-US/images/phoneScreenshots/
    android_fold/    plegable abierto (≈7")                 -> .../sevenInchScreenshots/
    android_tablet/  tablet horizontal (10")                -> .../tenInchScreenshots/
"""
import os, subprocess, sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
COMPOSE = os.path.join(HERE, "compose.py")

# nombre de la captura -> (titular, subtítulo). "{dev}" se cambia por el dispositivo.
TEXTS = {
    "01_chats": ("Chatea sin internet", "Mensajes cifrados entre teléfonos cercanos, por Bluetooth."),
    "02_chat": ("Nadie en el medio", "Cifrado de extremo a extremo: sólo tú y la otra persona leen tus mensajes."),
    "03_cercanos": ("Encuentra a quien está cerca", "La mesh salta de teléfono en teléfono para llegar más lejos."),
    "04_ajustes": ("Sin cuenta ni número", "Tu identidad vive en tu {dev}. Verifica contactos con su QR."),
}

# dispositivo -> (destino, ancho, alto, palabra para «tu …», fracción del dispositivo, colores)
TARGETS = {
    "iphone": ("fastlane/screenshots/es-MX", 1320, 2868, "iPhone", 0.80),
    "ipad": ("fastlane/screenshots/es-MX", 2064, 2752, "iPad", 0.80),
    "duo_interior": ("fastlane/screenshots/es-MX/APP_IPHONE_DUO", 2853, 2007, "iPhone Duo", 0.60),
    "duo_exterior": ("fastlane/screenshots/es-MX/APP_IPHONE_DUO", 1398, 2034, "iPhone", 0.62),
    "android_phone": ("fastlane/metadata/android/es-US/images/phoneScreenshots", 1290, 2580, "teléfono", 0.80),
    "android_fold": ("fastlane/metadata/android/es-US/images/sevenInchScreenshots", 1800, 2400, "plegable", 0.86),
    "android_tablet": ("fastlane/metadata/android/es-US/images/tenInchScreenshots", 2560, 1600, "tablet", 0.60),
}

PREFIX = {"iphone": "", "ipad": "ipad_", "duo_interior": "duo_1_interior_", "duo_exterior": "duo_2_exterior_"}


def main():
    raw = os.path.abspath(sys.argv[1])
    for device, (dest, w, h, word, frac) in TARGETS.items():
        src_dir = os.path.join(raw, device)
        if not os.path.isdir(src_dir):
            print(f"(sin {device})")
            continue
        out_dir = os.path.join(ROOT, dest)
        os.makedirs(out_dir, exist_ok=True)
        # Sólo se reemplazan las de este dispositivo.
        prefix = PREFIX.get(device, "")
        for f in os.listdir(out_dir):
            if f.endswith(".png") and (f.startswith(prefix) if prefix else not f.startswith(("ipad_", "duo_"))):
                os.remove(os.path.join(out_dir, f))
        for i, name in enumerate(sorted(n[:-4] for n in os.listdir(src_dir) if n.endswith(".png") and n[:-4] in TEXTS)):
            title, sub = TEXTS[name]
            out = os.path.join(out_dir, f"{prefix}{name}.png")
            color = "green" if i % 2 == 0 else "teal"
            subprocess.run([sys.executable, COMPOSE, os.path.join(src_dir, name + ".png"), out, str(w), str(h),
                            title, sub.format(dev=word), "--color", color, "--device", str(frac)], check=True)


if __name__ == "__main__":
    main()
