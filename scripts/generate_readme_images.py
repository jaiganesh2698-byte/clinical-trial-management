#!/usr/bin/env python3
"""Capture a scripted CTMS session and render terminal-style PNGs for README / faculty submission."""

from __future__ import annotations

import argparse
import os
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
IMAGES = DOCS / "images"
SAMPLE = DOCS / "sample_output.txt"

# Reproducible session: in-memory H2 via CTMS_JDBC_URL (see JdbcConfig).
DEMO_INPUT = """2
NCT-2026-DEMO-001
Adjuvant therapy safety study (demo)
Phase II
ACTIVE
2026-01-15

5
1
City Teaching Hospital
India
6
1
Dr. Ananya Rao
ananya.rao@campus.edu
8
1
1
SUB-001
2026-02-01
ENROLLED
11
1
Screening
2026-02-05
Vitals and screening labs
1
4
1
7
1
9
1
12
1
13
1
2026-02-05
12
1
0
"""


def _load_font(size: int):
    from PIL import ImageFont

    candidates = [
        "/System/Library/Fonts/Supplemental/Menlo.ttc",
        "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf",
        "C:\\Windows\\Fonts\\consola.ttf",
    ]
    for path in candidates:
        p = Path(path)
        if p.exists():
            try:
                return ImageFont.truetype(str(p), size, index=0)
            except OSError:
                continue
    return ImageFont.load_default()


def _wrap_line(line: str, max_chars: int) -> list[str]:
    if max_chars <= 0 or len(line) <= max_chars:
        return [line]
    parts: list[str] = []
    rest = line
    while len(rest) > max_chars:
        split_at = rest.rfind(" ", 0, max_chars)
        if split_at <= 0:
            split_at = max_chars
        parts.append(rest[:split_at].rstrip())
        rest = rest[split_at:].lstrip()
    if rest:
        parts.append(rest)
    return parts


def render_terminal_png(
    lines: list[str],
    out_path: Path,
    *,
    title: str,
    header_command: str,
) -> None:
    from PIL import Image, ImageDraw

    bg = (30, 30, 30)
    fg = (220, 245, 220)
    accent = (180, 200, 255)
    margin = 20
    font_size = 13
    line_gap = 4
    max_chars = 110

    font = _load_font(font_size)
    draw_tmp = ImageDraw.Draw(Image.new("RGB", (10, 10)))
    wrapped: list[tuple[str, bool]] = []
    wrapped.append((header_command, True))
    wrapped.append(("", False))
    for raw in lines:
        for seg in _wrap_line(raw, max_chars):
            wrapped.append((seg, False))

    line_heights: list[int] = []
    max_width = 400
    for text, is_title in wrapped:
        if not text and not is_title:
            bbox = draw_tmp.textbbox((0, 0), " ", font=font)
            line_heights.append(bbox[3] - bbox[1] + line_gap)
            continue
        fill = accent if is_title else fg
        bbox = draw_tmp.textbbox((0, 0), text or " ", font=font)
        h = bbox[3] - bbox[1] + line_gap
        line_heights.append(h)
        w = bbox[2] - bbox[0] + 2 * margin
        max_width = max(max_width, w)

    width = min(1280, max_width + 2 * margin)
    height = min(9000, sum(line_heights) + 2 * margin + 28)
    img = Image.new("RGB", (width, height), bg)
    draw = ImageDraw.Draw(img)
    header = title
    hb = draw.textbbox((0, 0), header, font=font)
    draw.text((margin, margin // 2), header, font=font, fill=accent)

    y = margin + (hb[3] - hb[1]) + 8
    for (text, is_title), lh in zip(wrapped, line_heights):
        fill = accent if is_title else fg
        if text or is_title:
            draw.text((margin, y), text, font=font, fill=fill)
        y += lh

    out_path.parent.mkdir(parents=True, exist_ok=True)
    img.save(out_path, "PNG", optimize=True)


def capture_session() -> str:
    env = {
        **os.environ,
        "CTMS_JDBC_URL": "jdbc:h2:mem:readme_capture;DB_CLOSE_DELAY=-1",
    }
    proc = subprocess.run(
        ["bash", str(ROOT / "run.sh")],
        cwd=str(ROOT),
        input=DEMO_INPUT,
        capture_output=True,
        text=True,
        env=env,
        timeout=180,
    )
    out = (proc.stdout or "") + (proc.stderr or "")
    if proc.returncode != 0:
        print(out, file=sys.stderr)
        raise SystemExit(f"run.sh exited {proc.returncode}")
    return out


def _slice_after(lines: list[str], start_substr: str) -> int:
    for i, ln in enumerate(lines):
        if start_substr in ln:
            return i
    return 0


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--capture-only", action="store_true", help="Only write docs/sample_output.txt")
    args = parser.parse_args()

    text = capture_session()
    DOCS.mkdir(parents=True, exist_ok=True)
    SAMPLE.write_text(text, encoding="utf-8")
    print(f"Wrote {SAMPLE}")
    if args.capture_only:
        return

    lines = [ln.rstrip("\n") for ln in text.strip().splitlines()]

    hdr = "$ CTMS_JDBC_URL=jdbc:h2:mem:readme_capture;DB_CLOSE_DELAY=-1 ./run.sh  # scripted demo input"
    render_terminal_png(
        lines,
        IMAGES / "terminal-output-full.png",
        title="Sample session — full console output",
        header_command=hdr,
    )

    # Part 1: startup through site + investigator creation
    idx = _slice_after(lines, "Created investigator id=")
    part1 = lines[: idx + 3] if idx else lines[:40]
    render_terminal_png(
        part1,
        IMAGES / "output-trial-site-investigator.png",
        title="Register trial, add site, add investigator (JDBC inserts)",
        header_command=hdr,
    )

    # Part 2: enrollment, visits, listings, complete visit
    idx_p = _slice_after(lines, "Created participant id=")
    part2 = lines[max(0, idx_p - 8) :] if idx_p else lines
    render_terminal_png(
        part2,
        IMAGES / "output-participants-visits.png",
        title="Enroll participant, schedule / complete visit, list entities",
        header_command=hdr,
    )

    print(
        f"Wrote:\n  {IMAGES / 'terminal-output-full.png'}\n"
        f"  {IMAGES / 'output-trial-site-investigator.png'}\n"
        f"  {IMAGES / 'output-participants-visits.png'}"
    )


if __name__ == "__main__":
    main()
