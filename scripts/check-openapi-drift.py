#!/usr/bin/env python3

import difflib
import json
from pathlib import Path
import sys


GENERATED_DOCUMENT = Path("target/generated-openapi.json")
COMMITTED_DOCUMENT = Path("openapi.json")


def canonical_json(path: Path) -> str:
    document = json.loads(path.read_text(encoding="utf-8"))
    return json.dumps(
        document,
        indent=2,
        sort_keys=True,
        ensure_ascii=False,
    ) + "\n"


def main() -> int:
    if not GENERATED_DOCUMENT.is_file():
        print(f"Generated OpenAPI document not found: {GENERATED_DOCUMENT}", file=sys.stderr)
        return 1
    if not COMMITTED_DOCUMENT.is_file():
        print(f"Committed OpenAPI document not found: {COMMITTED_DOCUMENT}", file=sys.stderr)
        return 1

    generated = canonical_json(GENERATED_DOCUMENT)
    committed = canonical_json(COMMITTED_DOCUMENT)
    if generated == committed:
        print("OpenAPI contract is up to date.")
        return 0

    sys.stderr.writelines(
        difflib.unified_diff(
            committed.splitlines(keepends=True),
            generated.splitlines(keepends=True),
            fromfile=str(COMMITTED_DOCUMENT),
            tofile=str(GENERATED_DOCUMENT),
        )
    )
    return 1


if __name__ == "__main__":
    raise SystemExit(main())
