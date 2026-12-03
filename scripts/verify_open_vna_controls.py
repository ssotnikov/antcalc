"""Prepare and independently check pinned one-port traces for local JVM tests."""
import argparse
import hashlib
import json
from pathlib import Path
from urllib.request import urlopen

MAX_FILE_BYTES = 2 * 1024 * 1024
AIGA = "https://raw.githubusercontent.com/pepassaco/FIDtennas/d52c7e3d92effbce6ec1c81c6a71d65cbc843699/Antennae/Satellite/Aiga/results"
IOANNIDIS = "https://raw.githubusercontent.com/ioannidisphysics/dipole-sim-vs-measurement/2d12b65461a3dd95f214e61825a53b2ae559e01a/data"
SIRIO = "https://raw.githubusercontent.com/SA6HBR/Sirio-antenna-SD68-dipole/e2f7c277d9ed4bd0b2dc0c7f022ed7113ca5204c/Sirio-antenna-SD68-dipole/measurements"
SOURCES = {
    "aiga-vhf": AIGA + "/VHF.s1p",
    "ioannidis-a": IOANNIDIS + "/A_meas_1.s1p",
    "ioannidis-b": IOANNIDIS + "/B_meas_1.s1p",
    "sirio-384-30": SIRIO + "/SD68_384_30.s1p",
    "sirio-384-40": SIRIO + "/SD68_384_40.s1p",
}

SHA256 = {
    "aiga-vhf": "994724eab4d7f0a540688fdadd993f48305bff4ed9da45aaa4c63ec42baa06c0",
    "ioannidis-a": "2785ceffd25d28192128a5169d5087475d2bdf05826a166d8ad299599bdffdfb",
    "ioannidis-b": "b7d7c575fb503031203f2e8768faf55fe83db6b0ef10ab31aba456ee6e690003",
    "sirio-384-30": "49bcb85f33280d0ac356d241f57a2370743924dbc1ee0b6c177a8e3a9734cc91",
    "sirio-384-40": "bb96b1e0ee566237657f5d9ec8c0126b3d062fa498a8ea453c7c1aac0aff1d80"
}

def load(root, key, address, fetch):
    original = root / "original" / f"{key}.s1p"
    downloading = fetch and not original.exists()
    if downloading:
        with urlopen(address, timeout=25) as response:
            raw = response.read(MAX_FILE_BYTES + 1)
    else:
        with original.open("rb") as stream:
            raw = stream.read(MAX_FILE_BYTES + 1)
    digest = hashlib.sha256(raw).hexdigest()
    if len(raw) > MAX_FILE_BYTES or digest != SHA256[key]:
        raise ValueError(f"{key}: unexpected source SHA-256 {digest}")
    if downloading:
        original.parent.mkdir(parents=True, exist_ok=True)
        original.write_bytes(raw)

    lines = raw.decode("utf-8").splitlines()
    header_index = next(i for i, line in enumerate(lines) if line.startswith("#"))
    header = lines[header_index]
    if header.upper().split() != ["#", "HZ", "S", "RI", "R", "50"]:
        raise ValueError(f"{key}: unexpected option line {header}")
    records = []
    normalize_sirio = key.startswith("sirio-")
    for line in lines[header_index + 1:]:
        tokens = line.split("!", 1)[0].split()
        if not tokens:
            continue
        if len(tokens) != 3:
            raise ValueError(f"{key}: expected three numeric fields")
        record = [token.replace(",", ".") for token in tokens] if normalize_sirio else tokens
        records.append(record)

    prepared = raw
    if normalize_sirio:
        prepared = (header + "\n" + "".join(" ".join(record) + "\n" for record in records)).encode("ascii")
    (root / f"{key}.s1p").write_bytes(prepared)
    rows = {}
    for f, re, im in records:
        frequency = float(f)
        assert frequency.is_integer() and frequency not in rows
        gamma = complex(float(re), float(im))
        z = 50 * (1 + gamma) / (1 - gamma)
        g = abs(gamma)
        rows[int(frequency)] = [z.real, z.imag, (1 + g) / (1 - g)]
    frequencies = list(rows)
    assert frequencies == sorted(frequencies)
    return {
        "source": address,
        "raw_sha256": digest,
        "prepared_sha256": hashlib.sha256(prepared).hexdigest(),
        "samples": len(rows),
        "first_hz": frequencies[0],
        "last_hz": frequencies[-1],
    }, rows

def peak(rows, grid):
    f = max(sorted(grid), key=lambda hz: rows[hz][2])
    return f, rows[f][2]

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path, help="Directory with a local original/ subdirectory")
    parser.add_argument("--fetch", action="store_true", help="Download missing pinned originals")
    args = parser.parse_args()
    root = args.directory
    originals, data = {}, {}
    for key, address in SOURCES.items():
        originals[key], data[key] = load(root, key, address, args.fetch)
    summary = {"originals": originals}
    for name, a, b, lo, hi in [
        ("aiga", "aiga-vhf", "aiga-vhf", 143000000, 147000000),
        ("ioannidis", "ioannidis-a", "ioannidis-b", 163000000, 190000000),
        ("sirio", "sirio-384-30", "sirio-384-40", 68000000, 78000000),
    ]:
        left, right = data[a], data[b]
        grid = [hz for hz in left.keys() & right.keys() if lo <= hz <= hi]
        summary[name] = {
            "points": len(grid),
            "first": min(grid),
            "last": max(grid),
            "max_a": peak(left, grid),
            "max_b": peak(right, grid),
        }
    summary["aiga_145"] = data["aiga-vhf"][145000000]
    summary["ioannidis_172"] = [data[key][172000000] for key in ("ioannidis-a", "ioannidis-b")]
    (root / "reference.json").write_text(json.dumps(summary, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
