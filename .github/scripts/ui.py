"""Tiny uiautomator helper for the screenshot script.

Usage:
  ui.py tap <regex>          Tap the first node whose text or content-desc matches.
  ui.py bounds <resource-id> Print "left top right bottom" of the first matching node.
"""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET


def dump():
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/ui.xml"],
                   check=True, capture_output=True)
    xml = subprocess.run(["adb", "exec-out", "cat", "/sdcard/ui.xml"],
                         check=True, capture_output=True).stdout
    return ET.fromstring(xml)


def parse_bounds(node):
    return [int(v) for v in re.findall(r"\d+", node.get("bounds"))]


def find(predicate, timeout=30):
    deadline = time.time() + timeout
    while time.time() < deadline:
        try:
            for node in dump().iter("node"):
                if predicate(node):
                    return node
        except (subprocess.CalledProcessError, ET.ParseError):
            pass
        time.sleep(1)
    sys.exit(f"UI node not found: {sys.argv[1:]}")


def main():
    cmd, arg = sys.argv[1], sys.argv[2]
    if cmd == "tap":
        pattern = re.compile(arg, re.IGNORECASE)
        node = find(lambda n: n.get("clickable") == "true" and (
            pattern.search(n.get("text", "")) or pattern.search(n.get("content-desc", ""))))
        l, t, r, b = parse_bounds(node)
        subprocess.run(["adb", "shell", "input", "tap", str((l + r) // 2), str((t + b) // 2)], check=True)
    elif cmd == "bounds":
        node = find(lambda n: n.get("resource-id") == arg)
        print(*parse_bounds(node))


if __name__ == "__main__":
    main()
