"""
Loads and installs a yt-dlp release newer than the one bundled in the APK.

Each release is extracted to <base>/<version>/, and <base>/current holds
"<version> <app version code>" for the release to load on the next start.
"""
import os
import re
import shutil
import sys
import zipfile

CURRENT = "current"

_activated = None
_done = False


def activate(base, app_version_code):
    """
    Puts the installed release ahead of the bundled yt-dlp on sys.path and deletes the others.
    The release is dropped if it was installed by another app version or fails to import.
    Must run before anything imports yt_dlp. Returns the active release version or None.
    """
    global _activated, _done
    if _done:
        return _activated
    _done = True

    version, code = _read_current(base)
    if version is not None and code != str(app_version_code):
        version = None
        _remove_current(base)

    if os.path.isdir(base):
        for name in os.listdir(base):
            path = os.path.join(base, name)
            if os.path.isdir(path) and name != version:
                shutil.rmtree(path, ignore_errors=True)

    if version is None:
        return None

    path = os.path.join(base, version)
    sys.path.insert(0, path)
    try:
        import yt_dlp  # noqa: F401
    except Exception as e:
        print("yt-dlp %s failed to load, using the bundled one: %s" % (version, e))
        sys.path.remove(path)
        for name in [m for m in sys.modules if m == "yt_dlp" or m.startswith("yt_dlp.")]:
            del sys.modules[name]
        _remove_current(base)
        shutil.rmtree(path, ignore_errors=True)
        return None

    _activated = version
    return version


def install(zip_path, base, app_version_code):
    """
    Extracts a yt-dlp release zip into <base>/<version>/ and marks it to load on the next start.
    Returns the installed version.
    """
    tmp = os.path.join(base, "tmp")
    shutil.rmtree(tmp, ignore_errors=True)
    try:
        with zipfile.ZipFile(zip_path) as z:
            z.extractall(tmp)
        version = _read_version(tmp)
        target = os.path.join(base, version)
        if not os.path.isdir(target):
            os.rename(tmp, target)
        _write_current(base, "%s %s" % (version, app_version_code))
        return version
    finally:
        shutil.rmtree(tmp, ignore_errors=True)
        if os.path.exists(zip_path):
            os.remove(zip_path)


def installed_version(base):
    """Returns the version of the release that loads on the next start, or None."""
    return _read_current(base)[0]


def loaded_version():
    """Returns the version of the yt-dlp loaded in this process."""
    from yt_dlp.version import __version__
    return __version__


def _read_version(root):
    path = os.path.join(root, "yt_dlp", "version.py")
    if not os.path.isfile(path):
        raise ValueError("Not a yt-dlp release")
    with open(path, encoding="utf-8") as f:
        match = re.search(r"""__version__\s*=\s*['"]([^'"]+)['"]""", f.read())
    if match is None:
        raise ValueError("yt-dlp version not found")
    return match.group(1)


def _read_current(base):
    try:
        with open(os.path.join(base, CURRENT), encoding="utf-8") as f:
            parts = f.read().split()
    except OSError:
        return None, None
    if len(parts) != 2:
        return None, None
    return parts[0], parts[1]


def _write_current(base, text):
    tmp = os.path.join(base, CURRENT + ".tmp")
    with open(tmp, "w", encoding="utf-8") as f:
        f.write(text)
    os.replace(tmp, os.path.join(base, CURRENT))


def _remove_current(base):
    try:
        os.remove(os.path.join(base, CURRENT))
    except OSError:
        pass
