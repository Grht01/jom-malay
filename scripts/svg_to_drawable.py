#!/usr/bin/env python3
"""Turn a Material Symbols SVG (viewBox "0 -960 960 960") into an Android vector drawable.

Usage: svg_to_drawable.py input.svg output.xml
"""
import re
import sys

source, target = sys.argv[1:3]
svg = open(source, encoding="utf-8").read()
paths = re.findall(r'<path d="([^"]+)"', svg)
if not paths or 'viewBox="0 -960 960 960"' not in svg:
    sys.exit(f"{source}: not a Material Symbols SVG")
body = "\n".join(
    f'        <path\n            android:fillColor="#FF000000"\n            android:pathData="{p}" />'
    for p in paths
)
open(target, "w", encoding="utf-8").write(f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="960"
    android:viewportHeight="960">
    <group android:translateY="960">
{body}
    </group>
</vector>
""")
