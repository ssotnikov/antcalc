"""Read Palace one-port results and optionally compare with an OpenNEC sweep."""

import argparse
import cmath
import csv
import math
from pathlib import Path

from verify_opennec import read_points, swr


def palace_points(path):
    with path.open(newline="", encoding="utf-8") as stream:
        rows = csv.reader(stream, skipinitialspace=True)
        header = [column.strip() for column in next(rows, ())]
        if header != ["f (GHz)", "|S[1][1]| (dB)", "arg(S[1][1]) (deg.)"]:
            raise ValueError(f"Expected a Palace single-port CSV in {path}")
        points = []
        for index, row in enumerate(rows, start=2):
            frequency, db, phase = map(float, row)
            if not (math.isfinite(frequency) and frequency > 0 and db < 0):
                raise ValueError(f"Invalid passive one-port result in {path}:{index}")
            magnitude = 10 ** (db / 20)
            if magnitude >= 1 or (magnitude and not math.isfinite(phase)):
                raise ValueError(f"Invalid reflection coefficient in {path}:{index}")
            reflection = cmath.rect(magnitude, math.radians(phase)) if magnitude else 0j
            impedance = 50 * (1 + reflection) / (1 - reflection)
            points.append((frequency * 1000, impedance, (1 + magnitude) / (1 - magnitude)))
    if not points or any(left[0] >= right[0] for left, right in zip(points, points[1:])):
        raise ValueError(f"Expected a nonempty, increasing frequency grid in {path}")
    return points


def comparison(points, nec_path):
    frequencies = [round(frequency, 9) for frequency, _, _ in points]
    for (frequency, impedance, palace_swr), nec in zip(points, read_points(nec_path, frequencies), strict=True):
        reference = complex(nec["r"], nec["x"])
        yield (f"{frequency:g} MHz: delta Z = {impedance - reference:+.5f} ohm, "
               f"delta SWR = {palace_swr - swr(nec):+.5f} (Palace - OpenNEC)")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("port_csv", type=Path)
    parser.add_argument("--opennec", type=Path)
    args = parser.parse_args()
    points = palace_points(args.port_csv)
    for frequency, impedance, palace_swr in points:
        print(f"{frequency:g} MHz: Z = {impedance:.5f} ohm, SWR = {palace_swr:.5f}")
    if args.opennec:
        print("\n".join(comparison(points, args.opennec)))


if __name__ == "__main__":
    main()
