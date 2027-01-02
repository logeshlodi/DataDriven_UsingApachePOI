#!/usr/bin/env python3
"""Renders every Mermaid diagram in the Markdown files, so a diagram with a syntax error fails the
docs check instead of showing as an error box on GitHub.

It writes each ```mermaid block to target/mermaid/<file>-<n>.mmd and runs the Mermaid CLI (mmdc)
on it. CI installs mmdc (see .github/workflows/docs.yml); locally: npm install -g @mermaid-js/mermaid-cli.

Usage: python3 .github/scripts/check-mermaid.py [folder]
"""
import os
import re
import subprocess
import sys

SKIP_DIRS = {".git", "target", "node_modules", "build", "bin", "obj", ".gradle", ".idea", "vendor"}


def blocks(path):
    text = open(path, encoding="utf-8").read()
    return re.findall(r"^```mermaid\s*\n(.*?)^```", text, re.MULTILINE | re.DOTALL)


def main():
    root = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else ".")
    out = os.path.join(root, "target", "mermaid")
    os.makedirs(out, exist_ok=True)
    config = os.environ.get("MERMAID_PUPPETEER_CONFIG")
    failed, count = [], 0
    for folder, dirs, files in os.walk(root):
        dirs[:] = [d for d in dirs if d not in SKIP_DIRS]
        for name in sorted(files):
            if not name.lower().endswith(".md"):
                continue
            path = os.path.join(folder, name)
            for n, code in enumerate(blocks(path), 1):
                count += 1
                rel = os.path.relpath(path, root)
                base = os.path.join(out, re.sub(r"[^A-Za-z0-9]+", "-", rel) + f"-{n}")
                with open(base + ".mmd", "w", encoding="utf-8") as f:
                    f.write(code)
                cmd = ["mmdc", "--quiet", "-i", base + ".mmd", "-o", base + ".svg"]
                if config:
                    cmd += ["-p", config]
                result = subprocess.run(cmd, capture_output=True, text=True)
                if result.returncode != 0:
                    failed.append(f"{rel}, diagram {n}:\n{(result.stderr or result.stdout).strip()}")
    for failure in failed:
        print(failure, end="\n\n")
    print(f"{count} Mermaid diagrams rendered, {len(failed)} failed.")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
