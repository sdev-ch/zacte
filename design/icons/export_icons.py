#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-or-later
"""Export canonical sprite symbols as standalone SVGs and validate inventory."""
import argparse
import copy
import json
from pathlib import Path
import xml.etree.ElementTree as ET

BASE = Path(__file__).resolve().parent
NS = "http://www.w3.org/2000/svg"
ET.register_namespace("", NS)
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--out", type=Path, required=True)
args = parser.parse_args()
root = ET.parse(BASE / "zacte-icons.svg").getroot()
manifest = json.loads((BASE / "manifest.json").read_text(encoding="utf-8"))
symbols = {el.attrib["id"]: el for el in root.findall(f"{{{NS}}}symbol")}
expected = {x["symbolId"] for x in manifest["icons"]}
expected.update("z-" + x + "-filled" for x in manifest["filledVariants"])
expected.update("z-" + x + "-small" for x in manifest.get("smallVariants", []))
assert len(manifest["icons"]) == manifest["count"]
assert len(symbols) == len(root.findall(f"{{{NS}}}symbol"))
assert set(symbols) == expected, (set(symbols) - expected, expected - set(symbols))
assert all(el.attrib["viewBox"] == manifest["viewBox"] for el in symbols.values())
args.out.mkdir(parents=True, exist_ok=True)
for name, symbol in sorted(symbols.items()):
    svg = ET.Element(f"{{{NS}}}svg", {
        "viewBox": symbol.attrib["viewBox"], "fill": "none",
        "stroke": "currentColor", "stroke-width": "2",
        "stroke-linecap": "round", "stroke-linejoin": "round",
    })
    for child in symbol:
        svg.append(copy.deepcopy(child))
    ET.ElementTree(svg).write(args.out / (name + ".svg"), encoding="utf-8", xml_declaration=True)
print(f"Exported {len(symbols)} SVG icons to {args.out}")
