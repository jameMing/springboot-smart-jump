# -*- coding: utf-8 -*-
"""Generate JetBrains META-INF pluginIcon.svg from pluginIcon.jpg."""
import base64
import os

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "META-INF")
SRC = os.path.join(ROOT, "pluginIcon.jpg")


def main():
    with open(SRC, "rb") as handle:
        encoded = base64.b64encode(handle.read()).decode("ascii")
    svg = (
        '<svg xmlns="http://www.w3.org/2000/svg" '
        'xmlns:xlink="http://www.w3.org/1999/xlink" '
        'width="40" height="40" viewBox="0 0 40 40">\n'
        '  <image width="40" height="40" preserveAspectRatio="xMidYMid slice" '
        'xlink:href="data:image/jpeg;base64,' + encoded + '"/>\n'
        "</svg>\n"
    )
    for name in ("pluginIcon.svg", "pluginIcon_dark.svg"):
        path = os.path.join(ROOT, name)
        with open(path, "w", encoding="utf-8") as out:
            out.write(svg)
        print("wrote", path)


if __name__ == "__main__":
    main()