"""Read immutable historical regression inputs without restoring large reports.

The pinned source commit precedes generated-documentation cleanup. Historical
consumers already require full Git history for their source comparisons.
Never recreate an expected pose fixture from the current implementation.
"""
from pathlib import Path
import hashlib
import subprocess

ARCHIVE = "9f2bfd1d5654c9f30ce184a04836fa476e1fb7f8"
BLOBS = {
    "docs/implementation/cursed-volkolak-55/before-native.json.gz": "beeb031b49990cc529422a2564b09ea4ec9a1a8e",
    "docs/implementation/grey-wolf-54/before-native.json.gz": "f093c1e034786da7bf751b32225749550a7c672c",
    "docs/implementation/tugarin-56/before-native.json.gz": "99f504e86c02e7c39871849bd860ce045a5b29f3",
    "docs/implementation/nightingale-57/before-native.json.gz": "f439941bdcd556f39cbfdda4ec2b46a921f95dc2",
}


def read_frozen(root, relative):
    root = Path(root)
    expected = BLOBS[relative]
    path = root / relative
    if path.is_file():
        data = path.read_bytes()
    else:
        try:
            data = subprocess.check_output(
                ["git", "-C", str(root), "show", ARCHIVE + ":" + relative],
                stderr=subprocess.PIPE)
        except subprocess.CalledProcessError as error:
            raise RuntimeError(
                "Missing frozen fixture " + relative +
                "; fetch full history containing " + ARCHIVE
            ) from error
    actual = hashlib.sha1(b"blob " + str(len(data)).encode("ascii") + b"\0" + data).hexdigest()
    if actual != expected:
        raise ValueError("Frozen fixture changed: " + relative +
                         "; expected " + expected + ", got " + actual)
    return data
