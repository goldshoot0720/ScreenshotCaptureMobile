"""Prepare a version only when production Android inputs changed."""
import re
import subprocess
import sys
from pathlib import Path

build = Path("android/app/build.gradle.kts")


def git(*args):
    return subprocess.check_output(["git", *args], text=True).strip()


def version(source):
    name, = re.findall(r'^\s*versionName = "(\d+\.\d+\.\d+)"', source, re.M)
    code, = re.findall(r'^\s*versionCode = (\d+)', source, re.M)
    return tuple(map(int, name.split("."))), int(code)


tag = sys.argv[1]
if not re.fullmatch(r"v\d+\.\d+\.\d+", tag):
    sys.exit("Unexpected release tag")
previous, old_code = version(git("show", f"{tag}:{build}"))
if tag != "v" + ".".join(map(str, previous)):
    sys.exit("Release tag and Android version disagree")
source = build.read_text()
current, code = version(source)
if current < previous or code < old_code:
    sys.exit("Refusing version rollback")
if "--force-release" not in sys.argv[2:] and not git("diff", "--name-only", tag, "HEAD", "--", "android/app/src/main",
           str(build), "android/build.gradle.kts", "android/gradle",
           "android/settings.gradle.kts", "android/gradle.properties"):
    sys.exit(0)
if current == previous:
    major, minor, patch = current
    current = major, minor, patch + 1
name = ".".join(map(str, current))
source = re.sub(r'(?m)^(\s*versionName = )"[^"]+"', rf'\g<1>"{name}"', source)
source = re.sub(r'(?m)^(\s*versionCode = )\d+', rf'\g<1>{max(code, old_code + 1)}', source)
build.write_text(source)
print(f"TAG=v{name}")
