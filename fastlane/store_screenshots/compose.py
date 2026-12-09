#!/usr/bin/env python3
"""Compone capturas de tienda de Mesh Chat: fondo con los colores de la marca + titular + captura REAL en un marco.

uso: compose.py <captura> <salida> <ancho> <alto> <titular> <subtítulo> [--color green|teal] [--crop-top N]
Si ancho > alto se usa el diseño apaisado (texto a la izquierda, pantalla a la derecha).
"""
import argparse, os, subprocess, tempfile

S = os.path.dirname(os.path.abspath(__file__))
BOLD = "/System/Library/Fonts/Supplemental/Arial Bold.ttf"
REG = "/System/Library/Fonts/Supplemental/Arial.ttf"
COLORS = {"green": "#0F8A6E", "teal": "#0A6855"}


def run(*args):
    subprocess.run(["magick", *args], check=True)


def text_block(path, text, font, size, color, width, gravity="center"):
    # caption: ajusta el texto al ancho; interword-spacing por defecto.
    run("-background", "none", "-fill", color, "-font", font, "-pointsize", str(size),
        "-size", f"{width}x", "-gravity", gravity, f"caption:{text}", path)


def framed(src, out, target_w, crop_top, radius, bezel):
    tmp = out + ".inner.png"
    args = [src]
    if crop_top:
        args += ["-gravity", "North", "-chop", f"0x{crop_top}"]
    args += ["-resize", f"{target_w - 2 * bezel}x", tmp]
    run(*args)
    w, h = map(int, subprocess.check_output(["magick", "identify", "-format", "%w %h", tmp]).split())
    inner_r = max(radius - bezel, 4)
    # Esquinas redondeadas de la pantalla.
    run(tmp, "(", "-size", f"{w}x{h}", "xc:none", "-fill", "white", "-draw",
        f"roundrectangle 0,0,{w - 1},{h - 1},{inner_r},{inner_r}", ")",
        "-compose", "DstIn", "-composite", tmp)
    W, H = w + 2 * bezel, h + 2 * bezel
    # Marco oscuro tipo dispositivo + sombra suave.
    run("-size", f"{W}x{H}", "xc:none", "-fill", "#15171C", "-draw",
        f"roundrectangle 0,0,{W - 1},{H - 1},{radius},{radius}", tmp,
        "-gravity", "center", "-compose", "over", "-composite",
        "(", "+clone", "-background", "#064E3F", "-shadow", f"35x{max(W // 40, 8)}+0+{max(W // 60, 6)}", ")",
        "+swap", "-background", "none", "-layers", "merge", "+repage", out)
    os.remove(tmp)


def main():
    p = argparse.ArgumentParser()
    p.add_argument("src"); p.add_argument("out")
    p.add_argument("w", type=int); p.add_argument("h", type=int)
    p.add_argument("title"); p.add_argument("subtitle")
    p.add_argument("--color", default="green")
    p.add_argument("--crop-top", type=int, default=0)
    p.add_argument("--device", type=float, default=0.80, help="ancho del dispositivo / ancho del lienzo (apaisado: hasta ~0.61; el texto ocupa el 32 %% izquierdo)")
    a = p.parse_args()
    W, H = a.w, a.h
    landscape = W > H
    color = COLORS[a.color]
    with tempfile.TemporaryDirectory() as d:
        bg = os.path.join(d, "bg.png")
        run(os.path.join(S, "bg", "landscape.png" if landscape else "portrait.png"),
            "-resize", f"{W}x{H}^", "-gravity", "center", "-extent", f"{W}x{H}", bg)
        title, sub, dev = (os.path.join(d, n) for n in ("t.png", "s.png", "dev.png"))
        if not landscape:
            tw = int(W * 0.86)
            text_block(title, a.title, BOLD, int(W * 0.074), color, tw)
            text_block(sub, a.subtitle, REG, int(W * 0.040), "#2B3440", tw)
            framed(a.src, dev, int(W * a.device), a.crop_top, int(W * 0.065), max(int(W * 0.018), 10))
            th = int(subprocess.check_output(["magick", "identify", "-format", "%h", title]))
            top = int(H * 0.055)
            run(bg, title, "-gravity", "North", "-geometry", f"+0+{top}", "-composite",
                sub, "-gravity", "North", "-geometry", f"+0+{top + th + int(H * 0.012)}", "-composite",
                dev, "-gravity", "North", "-geometry", f"+0+{top + th + int(H * 0.085)}", "-composite",
                "-flatten", "-alpha", "off", a.out)
        else:
            tw = int(W * 0.27)
            text_block(title, a.title, BOLD, int(H * 0.064), color, tw, gravity="west")
            text_block(sub, a.subtitle, REG, int(H * 0.036), "#2B3440", tw, gravity="west")
            framed(a.src, dev, int(W * a.device), a.crop_top, int(H * 0.04), max(int(H * 0.014), 10))
            th = int(subprocess.check_output(["magick", "identify", "-format", "%h", title]))
            sh = int(subprocess.check_output(["magick", "identify", "-format", "%h", sub]))
            y0 = (H - th - sh - int(H * 0.03)) // 2
            run(bg, title, "-gravity", "NorthWest", "-geometry", f"+{int(W * 0.05)}+{y0}", "-composite",
                sub, "-gravity", "NorthWest", "-geometry", f"+{int(W * 0.05)}+{y0 + th + int(H * 0.03)}", "-composite",
                dev, "-gravity", "East", "-geometry", f"+{int(W * 0.03)}+0", "-composite",
                "-flatten", "-alpha", "off", a.out)
    print(a.out)


if __name__ == "__main__":
    main()
