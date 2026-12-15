"""Writes the coverage badges shown in the README.

CI downloads the coverage reports of the test jobs into one folder and runs:

    python .github/scripts/coverage_badges.py <reports folder> <badges folder>

- Backend: JaCoCo's jacoco.csv (line coverage).
- Python services: one coverage.xml per service from pytest-cov, added together.

A badge with no report says "unknown".
"""

from __future__ import annotations

import csv
import sys
import xml.etree.ElementTree as ET
from pathlib import Path


def backend_lines(reports: Path) -> tuple[int, int] | None:
    covered = total = 0
    files = list(reports.rglob("jacoco.csv"))
    for file in files:
        with file.open() as f:
            for row in csv.DictReader(f):
                missed = int(row["LINE_MISSED"])
                hit = int(row["LINE_COVERED"])
                covered += hit
                total += missed + hit
    return (covered, total) if files else None


def python_lines(reports: Path) -> tuple[int, int] | None:
    covered = total = 0
    files = list(reports.rglob("coverage.xml"))
    for file in files:
        root = ET.parse(file).getroot()
        covered += int(root.get("lines-covered", 0))
        total += int(root.get("lines-valid", 0))
    return (covered, total) if files else None


def colour(percent: float) -> str:
    if percent >= 80:
        return "#4c1"  # green
    if percent >= 60:
        return "#dfb317"  # yellow
    return "#e05d44"  # red


def badge(label: str, value: str, fill: str) -> str:
    # Same look as a shields.io "flat" badge. Text width is estimated at about 7px per character.
    left = 10 + 7 * len(label)
    right = 10 + 7 * len(value)
    width = left + right
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="20" role="img" aria-label="{label}: {value}">
  <linearGradient id="s" x2="0" y2="100%"><stop offset="0" stop-color="#bbb" stop-opacity=".1"/><stop offset="1" stop-opacity=".1"/></linearGradient>
  <clipPath id="r"><rect width="{width}" height="20" rx="3" fill="#fff"/></clipPath>
  <g clip-path="url(#r)">
    <rect width="{left}" height="20" fill="#555"/>
    <rect x="{left}" width="{right}" height="20" fill="{fill}"/>
    <rect width="{width}" height="20" fill="url(#s)"/>
  </g>
  <g fill="#fff" text-anchor="middle" font-family="Verdana,Geneva,DejaVu Sans,sans-serif" font-size="11">
    <text x="{left / 2}" y="14">{label}</text>
    <text x="{left + right / 2}" y="14">{value}</text>
  </g>
</svg>
"""


def write_badge(path: Path, label: str, lines: tuple[int, int] | None) -> None:
    if lines is None or lines[1] == 0:
        svg = badge(label, "unknown", "#9f9f9f")
        print(f"{label}: unknown")
    else:
        percent = 100 * lines[0] / lines[1]
        svg = badge(label, f"{percent:.0f}%", colour(percent))
        print(f"{label}: {percent:.1f}% ({lines[0]} of {lines[1]} lines)")
    path.write_text(svg)


def main() -> None:
    reports = Path(sys.argv[1])
    badges = Path(sys.argv[2])
    badges.mkdir(parents=True, exist_ok=True)
    write_badge(badges / "backend-coverage.svg", "backend coverage", backend_lines(reports))
    write_badge(badges / "python-coverage.svg", "python coverage", python_lines(reports))


if __name__ == "__main__":
    main()
