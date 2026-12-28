# SPDX-License-Identifier: GPL-3.0-or-later
"""Report the actual compressed APK contents, reject mixed ABIs and size regressions."""
import sys
from pathlib import Path
from zipfile import ZipFile

BASELINE = 562_025_653
MAX_ARM64_BYTES = 250 * 1024 * 1024

def inspect(path, expected):
    apk = Path(path)
    with ZipFile(apk) as z:
        libs = [i for i in z.infolist() if i.filename.startswith("lib/") and i.filename.endswith(".so")]
        abis = {i.filename.split("/")[1] for i in libs}
        if abis != {expected}:
            raise SystemExit(f"{apk.name}: expected only {expected}, got {sorted(abis)}")
        if not any(i.filename.endswith("/libxul.so") for i in libs):
            raise SystemExit(f"{apk.name}: Gecko engine library missing")
        size = apk.stat().st_size
        print(f"{apk.name}: {size:,} bytes ({size/1_000_000:.1f} MB), ABI={expected}")
        print(f"Reduction versus universal public APK: {(1-size/BASELINE)*100:.1f}%")
        for entry in sorted(z.infolist(), key=lambda i: i.compress_size, reverse=True)[:12]:
            print(f"  {entry.compress_size:>12,} compressed | {entry.file_size:>12,} raw | {entry.filename}")
        if expected == "arm64-v8a" and size > MAX_ARM64_BYTES:
            raise SystemExit(f"ARM64 exceeds initial 250 MiB budget: {size}")
        return size

if __name__ == "__main__":
    if len(sys.argv) != 5:
        raise SystemExit("Expected two APK paths and matching ABIs")
    for path, abi in zip(sys.argv[1::2], sys.argv[2::2]):
        inspect(path, abi)
