"""Check the live Nomor Polisi field on one USB-connected Android device.

Run after installing the debug APK and opening the cashier screen. This replaces
only the transient contents of the visible Nomor Polisi field with test input.
No app storage or transaction is changed. Requires Python and adb on PATH.
"""

import os
import re
import subprocess
import xml.etree.ElementTree as ET


def adb(*args):
    env = dict(os.environ, MSYS_NO_PATHCONV="1")
    return subprocess.check_output(["adb", "-d", *args], env=env, text=True)


def plate_field():
    path = "/data/local/tmp/otonota-plate-cursor.xml"
    adb("shell", "uiautomator", "dump", path)
    root = ET.fromstring(adb("shell", "cat", path))
    for parent in root.iter("node"):
        children = list(parent)
        for index, node in enumerate(children):
            if node.get("text") == "Nomor Polisi":
                for candidate in children[index + 1:]:
                    if candidate.get("class") == "android.widget.EditText":
                        return candidate
    raise AssertionError("Open the cashier screen with Nomor Polisi visible first")


field = plate_field()
x1, y1, x2, y2 = map(int, re.findall(r"\d+", field.get("bounds")))
adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
adb("shell", "input", "keyevent", "KEYCODE_MOVE_END")
adb("shell", "input", "keyevent", *(["KEYCODE_DEL"] * 20))

for char in "b12":
    adb("shell", "input", "text", char)
actual = plate_field().get("text")
print(f"Letter-to-digit boundary: expected 'B 12', actual {actual!r}", flush=True)
assert actual == "B 12", "Cursor moved before the previous digit"

for char in "34xy":
    adb("shell", "input", "text", char)
actual = plate_field().get("text")
print(f"Digit-to-letter boundary: expected 'B 1234 XY', actual {actual!r}", flush=True)
assert actual == "B 1234 XY", "Cursor moved before the previous suffix letter"

adb("shell", "input", "keyevent", "KEYCODE_DPAD_LEFT")
adb("shell", "input", "text", "z")
actual = plate_field().get("text")
print(f"Middle insertion: expected 'B 1234 XZY', actual {actual!r}", flush=True)
assert actual == "B 1234 XZY", "Middle insertion moved the cursor or reordered letters"
print("PASS: both formatting boundaries and middle insertion preserve input order")
