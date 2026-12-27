"""Validate the optional `base` credit: a GitHub owner/repo slug or an empty string."""
import re

_GITHUB_REPO = re.compile(r"[A-Za-z0-9][A-Za-z0-9-]{0,38}/[A-Za-z0-9._-]{1,100}")


def validate_base(value: object) -> str:
    if not isinstance(value, str):
        raise ValueError("base must be a GitHub owner/repo string (empty string means no base)")
    if value == "":
        return value
    if not _GITHUB_REPO.fullmatch(value) or value.lower().endswith(".git"):
        raise ValueError(f"base must be a GitHub owner/repo slug such as arkits/road-rash, got {value!r}")
    repo = value.split("/", 1)[1]
    if repo in (".", ".."):
        raise ValueError(f"base must be a GitHub owner/repo slug such as arkits/road-rash, got {value!r}")
    return value
