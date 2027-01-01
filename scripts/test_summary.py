#!/usr/bin/env python3
"""Count the tests in JUnit XML reports and print the result.

Usage: test_summary.py "Title" folder [folder ...]
On GitHub Actions the same text is added to the run's summary page. Exits with an error if no
tests were found, so an empty test run can never look like a pass.
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET

title, folders = sys.argv[1], sys.argv[2:]
total = failed = skipped = 0
problems = []
for folder in folders:
    for path in glob.glob(f"{folder}/**/*.xml", recursive=True):
        for case in ET.parse(path).getroot().iter("testcase"):
            total += 1
            problem = case.find("failure")
            if problem is None:
                problem = case.find("error")
            if problem is not None:
                failed += 1
                reason = (problem.text or problem.get("message") or "").strip()[:1500]
                problems.append(f"{case.get('classname')}.{case.get('name')}\n{reason}")
            elif case.find("skipped") is not None:
                skipped += 1

text = f"{title}: {total} tests, {total - failed - skipped} passed, {failed} failed, {skipped} skipped"
print("\n".join([text, *problems]))
if os.environ.get("GITHUB_STEP_SUMMARY"):
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as out:
        out.write(f"**{text}**\n\n" + "".join(f"```\n{item}\n```\n" for item in problems))
if total == 0:
    sys.exit("No test results found")
