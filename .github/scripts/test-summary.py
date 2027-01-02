#!/usr/bin/env python3
"""Writes a short test summary (passed, failed, skipped, time, and the failed tests by name) from
JUnit XML reports, for the run's page on GitHub ($GITHUB_STEP_SUMMARY) or the terminal.

Usage: python3 .github/scripts/test-summary.py "<title>" <report folder or glob> [...]
Example: python3 .github/scripts/test-summary.py "Tests on ubuntu" target/surefire-reports
It never fails the job: the test step already did that if a test failed.
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET


def report_files(patterns):
    for pattern in patterns:
        if os.path.isdir(pattern):
            pattern = os.path.join(pattern, "**", "*.xml")
        yield from sorted(glob.glob(pattern, recursive=True))


def main():
    title, patterns = sys.argv[1], sys.argv[2:]
    total = failed = skipped = 0
    seconds = 0.0
    failures = []
    for path in report_files(patterns):
        try:
            root = ET.parse(path).getroot()
        except ET.ParseError:
            continue
        for case in root.iter("testcase"):
            total += 1
            seconds += float(case.get("time") or 0)
            name = f"{case.get('classname', '')}.{case.get('name', '')}".strip(".")
            if case.find("failure") is not None or case.find("error") is not None:
                failed += 1
                problem = case.find("failure") if case.find("failure") is not None else case.find("error")
                message = (problem.get("message") or problem.get("type") or "").splitlines()
                failures.append((name, message[0][:200] if message else ""))
            elif case.find("skipped") is not None:
                skipped += 1
    passed = total - failed - skipped
    status = "No test reports found" if total == 0 else ("All tests passed" if failed == 0 else f"{failed} failed")
    lines = [
        f"### {title}: {status}",
        "",
        "| Passed | Failed | Skipped | Total | Time |",
        "| ---: | ---: | ---: | ---: | ---: |",
        f"| {passed} | {failed} | {skipped} | {total} | {seconds / 60:.1f} min |",
    ]
    if failures:
        lines += ["", "| Failed test | Message |", "| --- | --- |"]
        lines += [f"| `{name}` | {message.replace('|', '/')} |" for name, message in failures[:50]]
        if len(failures) > 50:
            lines.append(f"| ... and {len(failures) - 50} more | see the report artifact |")
    text = "\n".join(lines) + "\n\n"
    target = os.environ.get("GITHUB_STEP_SUMMARY")
    if target:
        with open(target, "a", encoding="utf-8") as f:
            f.write(text)
    print(text)
    return 0


if __name__ == "__main__":
    sys.exit(main())
