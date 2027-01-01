#!/usr/bin/env python3
"""Draws the app's original artwork: Tapi the Malayan tapir and the profile pictures.

Run from the repository root to write the vector drawables. Pass a folder to also write SVG previews.
"""
import math
import sys

DARK, DARKER, GRAY, BODY = "#374151", "#111827", "#4B5563", "#F8FAFC"
PINK, GREEN, DEEP, YELLOW, CREAM = "#FDA4AF", "#10B981", "#065F46", "#FACC15", "#FFFDF5"


def ellipse(cx, cy, rx, ry, turn=0):
    a = math.radians(turn)
    x1, y1 = cx - rx * math.cos(a), cy - rx * math.sin(a)
    x2, y2 = cx + rx * math.cos(a), cy + rx * math.sin(a)
    return f"M{x1:.1f},{y1:.1f} A{rx},{ry} {turn} 1,1 {x2:.1f},{y2:.1f} A{rx},{ry} {turn} 1,1 {x1:.1f},{y1:.1f} Z"


def fill(path, color, alpha=1.0):
    return dict(d=path, fill=color, alpha=alpha)


def line(path, color, width):
    return dict(d=path, stroke=color, width=width)


def tapir(eyes="open", mouth="smile", arms="down"):
    shapes = [fill(ellipse(100, 150, 50, 42), BODY), fill(ellipse(100, 158, 50, 34), "#E5E7EB", .5)]
    shapes += [fill(ellipse(70, 188, 21, 11), DARK), fill(ellipse(130, 188, 21, 11), DARK)]
    if arms == "up":
        shapes += [fill(ellipse(42, 108, 11, 28, -38), DARK), fill(ellipse(158, 108, 11, 28, 38), DARK)]
    elif arms == "wave":
        shapes += [fill(ellipse(57, 146, 11, 26, 18), DARK), fill(ellipse(160, 110, 11, 28, 36), DARK)]
    else:
        shapes += [fill(ellipse(57, 146, 11, 26, 18), DARK), fill(ellipse(143, 146, 11, 26, -18), DARK)]
    for side in (-1, 1):
        x = 100 + side * 37
        shapes += [fill(ellipse(x, 47, 14, 17, side * 20), DARK), fill(ellipse(x, 48, 8, 11, side * 20), "#9CA3AF"),
                   fill(ellipse(x + side * 5, 33, 7, 4, side * 20), BODY)]
    shapes.append(fill(ellipse(100, 82, 50, 42), DARK))
    shapes.append(fill("M76,92 C76,76 124,76 124,92 C125,112 118,128 100,128 C82,128 75,112 76,92 Z", GRAY))
    shapes += [fill(ellipse(91, 116, 4, 5), DARKER), fill(ellipse(109, 116, 4, 5), DARKER)]
    for x in (76, 124):
        if eyes == "open":
            shapes += [fill(ellipse(x, 74, 10, 11), "#FFFFFF"), fill(ellipse(x + 1, 76, 6, 7), DARKER), fill(ellipse(x + 3, 73, 2.2, 2.2), "#FFFFFF")]
        elif eyes == "happy":
            shapes.append(line(f"M{x - 9},77 Q{x},64 {x + 9},77", "#FFFFFF", 4.5))
        else:
            shapes += [fill(ellipse(x, 76, 10, 9), "#FFFFFF"), fill(ellipse(x, 80, 6, 5), DARKER)]
            inner = 8 if x < 100 else -8
            shapes.append(line(f"M{x - inner},66 L{x + inner},60", "#FFFFFF", 3.5))
    shapes += [fill(ellipse(62, 94, 8, 5), PINK, .75), fill(ellipse(138, 94, 8, 5), PINK, .75)]
    if mouth == "smile":
        shapes.append(line("M88,130 Q100,140 112,130", DARKER, 3.5))
    elif mouth == "open":
        shapes.append(fill("M86,129 Q100,133 114,129 Q112,146 100,146 Q88,146 86,129 Z", "#991B1B"))
        shapes.append(fill("M92,141 Q100,136 108,141 Q105,146 100,146 Q95,146 92,141 Z", "#FB7185"))
    else:
        shapes.append(line("M90,137 Q100,130 110,137", DARKER, 3.5))
    # A small hibiscus behind the ear
    for i in range(5):
        a = math.radians(72 * i - 90)
        shapes.append(fill(ellipse(66 + 6.5 * math.cos(a), 40 + 6.5 * math.sin(a), 5.5, 5.5), "#EF4444"))
    shapes.append(fill(ellipse(66, 40, 3, 3), YELLOW))
    return shapes


def shifted(shapes, scale, dx, dy):
    return [dict(s, group=(scale, dx, dy)) for s in shapes]


def avatar(background, shapes):
    return [fill(ellipse(60, 60, 60, 60), background), *shapes]


def cat():
    o, d = "#F59E0B", "#B45309"
    s = [fill("M28,50 L31,20 L54,36 Z", o), fill("M92,50 L89,20 L66,36 Z", o), fill("M34,42 L35,28 L47,37 Z", PINK), fill("M86,42 L85,28 L73,37 Z", PINK),
         fill(ellipse(60, 64, 36, 32), o), fill(ellipse(60, 76, 17, 13), "#FEF3C7")]
    s += [line("M60,34 V45", d, 4), line("M49,36 V44", d, 4), line("M71,36 V44", d, 4)]
    for x in (46, 74):
        s += [fill(ellipse(x, 60, 7, 8), "#FFFFFF"), fill(ellipse(x, 61, 4.2, 6), DARKER), fill(ellipse(x + 1.5, 58.5, 1.5, 1.5), "#FFFFFF")]
    s += [fill("M55,70 H65 L60,76 Z", "#9F1239"), line("M60,76 Q54,84 49,79", d, 2.5), line("M60,76 Q66,84 71,79", d, 2.5)]
    return avatar("#DBEAFE", s)


def hornbill():
    s = [fill(ellipse(50, 92, 30, 32), "#1F2937"), fill(ellipse(48, 102, 16, 20), "#FFFFFF"), fill(ellipse(50, 52, 24, 23), "#1F2937"),
         fill("M58,42 C84,32 108,48 110,74 C98,62 80,62 60,64 Z", "#FBBF24"), fill("M52,36 C60,14 88,14 96,32 C84,28 70,34 64,44 Z", "#F97316"),
         fill(ellipse(52, 48, 9, 9), "#FFFFFF"), fill(ellipse(54, 49, 5, 5), DARKER), fill(ellipse(55.5, 47, 1.7, 1.7), "#FFFFFF"), line("M60,57 C80,54 96,58 108,71", "#B45309", 2)]
    return avatar("#D1FAE5", s)


def hibiscus():
    s = []
    for i in range(5):
        a = math.radians(72 * i - 90)
        s.append(fill(ellipse(60 + 21 * math.cos(a), 62 + 21 * math.sin(a), 19, 15, 72 * i - 90), "#EF4444"))
        s.append(line(f"M{60 + 8 * math.cos(a):.1f},{62 + 8 * math.sin(a):.1f} L{60 + 28 * math.cos(a):.1f},{62 + 28 * math.sin(a):.1f}", "#B91C1C", 2))
    s += [fill(ellipse(60, 62, 8, 8), "#991B1B"), line("M60,62 C68,58 76,48 80,36", "#FDE68A", 4)]
    s += [fill(ellipse(x, y, 3, 3), YELLOW) for x, y in ((80, 33), (75, 38), (85, 39), (76, 45), (83, 46))]
    return avatar("#FEF3C7", s)


def kite():
    s = [fill("M60,14 C78,26 96,30 108,46 C92,58 74,56 60,52 C46,56 28,58 12,46 C24,30 42,26 60,14 Z", "#EF4444"),
         fill("M60,22 C72,31 84,34 94,44 C82,50 70,48 60,45 C50,48 38,50 26,44 C36,34 48,31 60,22 Z", YELLOW),
         line("M60,16 V92", "#7C2D12", 3), fill("M24,78 C34,104 86,104 96,78 C84,90 72,88 60,82 C48,88 36,90 24,78 Z", "#2563EB"),
         fill(ellipse(60, 90, 4, 4), YELLOW), fill(ellipse(44, 89, 3, 3), YELLOW), fill(ellipse(76, 89, 3, 3), YELLOW), fill(ellipse(60, 36, 5, 5), "#2563EB"),
         line("M60,94 C64,102 56,108 60,116", "#7C2D12", 2)]
    return avatar("#E0F2FE", s)


def durian():
    g, points = "#84CC16", []
    for i in range(36):
        a, r = math.radians(10 * i), 38 if i % 2 == 0 else 31
        points.append(f"{60 + r * math.cos(a):.1f},{66 + r * .95 * math.sin(a):.1f}")
    s = [line("M60,32 C59,24 62,20 67,16", "#78350F", 6), fill("M" + " L".join(points) + " Z", g), fill(ellipse(60, 66, 28, 26), "#A3E635")]
    s += [fill(f"M{x},{y} L{x + 4},{y - 7} L{x + 8},{y} Z", "#65A30D") for x, y in ((40, 52), (56, 47), (72, 52), (36, 84), (76, 84))]
    for x in (49, 71):
        s += [fill(ellipse(x, 65, 5, 6), DARKER), fill(ellipse(x + 1.5, 63, 1.6, 1.6), "#FFFFFF")]
    s += [line("M53,76 Q60,83 67,76", DARKER, 3), fill(ellipse(41, 74, 4, 2.6), "#FB923C", .7), fill(ellipse(79, 74, 4, 2.6), "#FB923C", .7)]
    return avatar("#FFEDD5", s)


ART = {
    "art_tapi_happy": (200, tapir(arms="wave")),
    "art_tapi_cheer": (200, tapir("happy", "open", "up")),
    "art_tapi_sad": (200, tapir("sad", "frown")),
    "avatar_tapir": (120, avatar("#CCFBF1", shifted(tapir(), .72, -12, 4))),
    "avatar_cat": (120, cat()),
    "avatar_hornbill": (120, hornbill()),
    "avatar_hibiscus": (120, hibiscus()),
    "avatar_kite": (120, kite()),
    "avatar_durian": (120, durian()),
}


def drawable(size, shapes):
    out = ['<?xml version="1.0" encoding="utf-8"?>', "<!-- Generated by scripts/make_artwork.py -->",
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"', f'    android:width="{size}dp"', f'    android:height="{size}dp"',
           f'    android:viewportWidth="{size}"', f'    android:viewportHeight="{size}">']
    for s in shapes:
        attributes = [f'android:pathData="{s["d"]}"']
        if "fill" in s:
            attributes.append(f'android:fillColor="{s["fill"]}"')
            if s["alpha"] < 1:
                attributes.append(f'android:fillAlpha="{s["alpha"]}"')
        else:
            attributes += [f'android:strokeColor="{s["stroke"]}"', f'android:strokeWidth="{s["width"]}"', 'android:strokeLineCap="round"']
        path = "    <path\n        " + "\n        ".join(attributes) + " />"
        if "group" in s:
            scale, dx, dy = s["group"]
            path = f'    <group\n        android:scaleX="{scale}"\n        android:scaleY="{scale}"\n        android:translateX="{dx}"\n        android:translateY="{dy}">\n{path}\n    </group>'
        out.append(path)
    return "\n".join(out) + "\n</vector>\n"


def svg(size, shapes):
    body = ""
    for s in shapes:
        look = f'fill="{s["fill"]}" fill-opacity="{s["alpha"]}"' if "fill" in s else f'fill="none" stroke="{s["stroke"]}" stroke-width="{s["width"]}" stroke-linecap="round"'
        place = 'transform="translate({1} {2}) scale({0})"'.format(*s["group"]) if "group" in s else ""
        body += f'<path d="{s["d"]}" {look} {place}/>'
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {size} {size}" width="260" height="260">{body}</svg>'


for name, (size, shapes) in ART.items():
    open(f"app/src/main/res/drawable/{name}.xml", "w", encoding="utf-8").write(drawable(size, shapes))
    if len(sys.argv) > 1:
        open(f"{sys.argv[1]}/{name}.svg", "w", encoding="utf-8").write(svg(size, shapes))
