#!/usr/bin/env python3
"""Checks the Markdown files of this repository for broken relative links and missing anchors.

Every link such as [text](docs/learning/README.md#quiz) must point to a file or folder that exists,
and the part after # must be a heading in that file (as GitHub turns headings into anchors).
Links to web sites (http, https, mailto) are not checked here: they go down and come back, and a
pull request should not fail because someone else's site is slow.

Usage: python3 .github/scripts/check-docs.py [folder]   (default: the current folder)
Exits with 1 and lists every problem when something is broken.
"""
import os
import re
import sys
import unicodedata

SKIP_DIRS = {".git", "target", "node_modules", "build", "bin", "obj", ".gradle", ".idea", "vendor"}
LINK = re.compile(r"(?<!!)\[(?:[^\]\[]|\[[^\]]*\])*\]\(([^)\s]+)(?:\s+\"[^\"]*\")?\)")
IMAGE = re.compile(r"!\[[^\]]*\]\(([^)\s]+)\)")
HTML_LINK = re.compile(r"<a\s+[^>]*href=\"([^\"]+)\"", re.IGNORECASE)
FENCE = re.compile(r"^\s*(```|~~~)")
HEADING = re.compile(r"^(#{1,6})\s+(.*?)\s*#*\s*$")
HTML_ID = re.compile(r"<a\s+(?:name|id)=\"([^\"]+)\"", re.IGNORECASE)


def slug(heading):
    """GitHub's anchor for a heading: lower case, punctuation dropped, spaces to hyphens."""
    text = re.sub(r"`([^`]*)`", r"\1", heading)
    text = re.sub(r"\[([^\]]*)\]\([^)]*\)", r"\1", text)
    text = re.sub(r"<[^>]+>", "", text)
    text = text.strip().lower()
    out = []
    for ch in text:
        if ch in " -_" or ch.isalnum() or unicodedata.category(ch).startswith("M"):
            out.append("-" if ch == " " else ch)
    return "".join(out)


def lines_outside_code(path):
    in_fence = False
    with open(path, encoding="utf-8") as f:
        for number, line in enumerate(f, 1):
            if FENCE.match(line):
                in_fence = not in_fence
                continue
            if not in_fence:
                yield number, re.sub(r"`[^`]*`", "", line)


def anchors(path, cache={}):
    if path not in cache:
        found, seen = set(), {}
        for _, line in lines_outside_code(path):
            m = HEADING.match(line)
            if m:
                base = slug(m.group(2))
                n = seen.get(base, 0)
                seen[base] = n + 1
                found.add(base if n == 0 else f"{base}-{n}")
            found.update(HTML_ID.findall(line))
        cache[path] = found
    return cache[path]


def markdown_files(root):
    for folder, dirs, files in os.walk(root):
        dirs[:] = [d for d in dirs if d not in SKIP_DIRS]
        for name in files:
            if name.lower().endswith(".md"):
                yield os.path.join(folder, name)


def main():
    root = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else ".")
    problems, checked = [], 0
    for md in sorted(markdown_files(root)):
        for number, line in lines_outside_code(md):
            for target in LINK.findall(line) + IMAGE.findall(line) + HTML_LINK.findall(line):
                if re.match(r"^[a-z][a-z0-9+.-]*:", target, re.IGNORECASE):
                    continue  # http:, https:, mailto: and the like
                checked += 1
                path_part, _, anchor = target.partition("#")
                path_part = path_part.split("?")[0]
                dest = md if not path_part else os.path.normpath(os.path.join(os.path.dirname(md), path_part))
                where = f"{os.path.relpath(md, root)}:{number}"
                if not os.path.exists(dest):
                    problems.append(f"{where}: {target} -> no such file")
                elif anchor and dest.lower().endswith(".md") and anchor.lower() not in anchors(dest):
                    problems.append(f"{where}: {target} -> no heading '#{anchor}' in {os.path.relpath(dest, root)}")
    for problem in problems:
        print(problem)
    print(f"{checked} relative links checked, {len(problems)} broken.")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
