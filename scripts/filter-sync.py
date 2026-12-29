#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-or-later
"""Mirror unmodified, attributed rule data. No remote code execution or rule interpretation."""
import argparse
import concurrent.futures
import hashlib
import json
from pathlib import Path
import re
import tempfile
import urllib.parse
import urllib.request

ROOT = Path(__file__).resolve().parents[1]
MAX_BYTES = 12 * 1024 * 1024
HOSTS = {"easylist.to", "raw.githubusercontent.com", "secure.fanboy.co.nz",
         "ublockorigin.github.io", "www.gnu.org"}
LICENSE = "https://www.gnu.org/licenses/gpl-3.0.txt"

def check_url(url):
    u = urllib.parse.urlsplit(url)
    if u.scheme != "https" or u.hostname not in HOSTS or u.username or u.password or u.port not in (None, 443):
        raise ValueError("unapproved upstream URL")

class SafeRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        check_url(newurl)
        return super().redirect_request(req, fp, code, msg, headers, newurl)

def fetch(url):
    check_url(url)
    opener = urllib.request.build_opener(SafeRedirect())
    req = urllib.request.Request(url, headers={"User-Agent": "Zacte-Filter-Data/1.0", "Accept-Encoding": "identity"})
    with opener.open(req, timeout=30) as response:
        check_url(response.geturl())
        if response.status != 200:
            raise ValueError("unexpected HTTP status")
        data = response.read(MAX_BYTES + 1)
    if len(data) > MAX_BYTES:
        raise ValueError("oversize upstream")
    return data

def validate(source, data):
    if not data or len(data) > MAX_BYTES or b"\x00" in data:
        raise ValueError("invalid list bytes")
    raw = data.decode("utf-8-sig")
    lines = raw.splitlines()
    head = "\n".join(lines[:30])
    if raw.lstrip().startswith("<") or not (lines[0].startswith("[Adblock") or re.search(r"(?im)^!\s*Title:", head)):
        raise ValueError("missing filter list header")
    count = sum(bool(line.strip()) and not line.lstrip().startswith(("!", "[", "# ")) for line in lines)
    if count < source["min_rules"]:
        raise ValueError("truncated list: " + source["id"])
    # The exact upstream file is retained, including exceptions, checksums,
    # conditionals, and metadata. This is not an assertion of engine compatibility.
    fields = {}
    for line in lines[:40]:
        m = re.match(r"^!\s*(Title|Version|Last modified|Expires|Commit):\s*(.*)$", line, re.I)
        if m:
            fields[m.group(1).lower().replace(" ", "_")] = m.group(2)
    return {"file": source["id"] + ".txt", "sha256": hashlib.sha256(data).hexdigest(),
            "bytes": len(data), "rule_lines": count, "upstream_headers": fields, **source}

def get_list(source):
    data = fetch(source["url"])
    return validate(source, data), data

def sync(output):
    config = json.loads((ROOT / "filter-sources.json").read_text())
    sources = config["sources"]
    ids = [s["id"] for s in sources]
    if config["schema"] != 1 or len(ids) != len(set(ids)) or not all(re.fullmatch(r"[a-z0-9-]+", i) for i in ids):
        raise ValueError("invalid source catalog")
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
        results = list(pool.map(get_list, sources))
    gpl = fetch(LICENSE)
    if b"GNU GENERAL PUBLIC LICENSE" not in gpl or b"Version 3" not in gpl:
        raise ValueError("missing GPL license")
    # Stage all lists only after every upstream passes. The Git commit is the
    # atomic publication boundary; an upstream failure never updates the branch.
    output.mkdir(parents=True, exist_ok=False)
    for entry, data in results:
        (output / entry["file"]).write_bytes(data)
    (output / "GPL-3.0.txt").write_bytes(gpl)
    notices = ["Zacte filter data: unmodified upstream subscriptions.",
               "No runtime engine is included in this data snapshot.", ""]
    for s in sources:
        notices.extend([s["id"] + ": " + s["attribution"], s["project"],
                        s["license"] + " — " + s["license_url"], ""])
    (output / "NOTICE.txt").write_text("\n".join(notices), encoding="utf-8")
    manifest = {"schema": 1, "lists": [entry for entry, _ in results],
                "license_files": [{"file": "GPL-3.0.txt", "sha256": hashlib.sha256(gpl).hexdigest()}]}
    (output / "manifest.json").write_text(json.dumps(manifest, indent=2, ensure_ascii=False, sort_keys=True) + "\n", encoding="utf-8")
    print("Validated", sum(e["rule_lines"] for e, _ in results), "rule lines across", len(results), "lists")

def self_test():
    sample = {"id": "fixture", "min_rules": 2}
    good = b"[Adblock Plus 2.0]\n! Title: Fixture\n||ads.example^\n@@||ads.example/allowed\n"
    row = validate(sample, good)
    assert row["rule_lines"] == 2 and row["sha256"] == hashlib.sha256(good).hexdigest()
    for bad in (b"", b"<html>oops</html>", b"[Adblock Plus 2.0]\n||one.example^\n", b"! Title: bad\x00\n"):
        try:
            validate(sample, bad)
        except ValueError:
            pass
        else:
            raise AssertionError("invalid upstream accepted")
    for bad in ("http://easylist.to/list", "https://evil.example/list", "https://u:p@easylist.to/list"):
        try:
            check_url(bad)
        except ValueError:
            pass
        else:
            raise AssertionError("unapproved URL accepted")
    print("PASS: filter snapshot integrity, truncation and origin validation")

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    if args.self_test:
        self_test()
    elif args.output:
        sync(args.output)
    else:
        parser.error("select --self-test or --output")
