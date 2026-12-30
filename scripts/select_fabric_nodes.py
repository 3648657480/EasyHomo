#!/usr/bin/env python3
"""Limit Stonecutter's generated Fabric projects to one CI build group.

This edits platforms/fabric/settings.gradle.kts and stonecutter.properties.toml
in place. GitHub Actions runners are ephemeral, so no restore step is needed
there. The active vcsVersion node is always kept so Stonecutter can configure
the selected projects.
"""

import argparse
import re
from pathlib import Path


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", default="platforms/fabric")
    parser.add_argument("--versions", required=True)
    args = parser.parse_args()
    root = Path(args.root)
    wanted = {value.strip() for value in args.versions.split(",") if value.strip()}
    if not wanted:
        raise SystemExit("No versions supplied")

    active_text = (root / "stonecutter.gradle.kts").read_text(encoding="utf-8")
    active = re.search(r'stonecutter\s+active\s+"([^"]+)"', active_text)
    if not active:
        raise SystemExit("Could not read stonecutter active version")
    active_version = active.group(1).split("-", 1)[0]
    wanted.add(active_version)

    settings_path = root / "settings.gradle.kts"
    kept_settings = []
    kept_nodes = set()
    for line in settings_path.read_text(encoding="utf-8").splitlines(keepends=True):
        match = re.match(r'^\s*match\("([^"]+)"', line)
        if match:
            if match.group(1) in wanted:
                kept_settings.append(line)
                kept_nodes.add(match.group(1))
        else:
            kept_settings.append(line)
    settings_path.write_text("".join(kept_settings), encoding="utf-8", newline="")

    properties_path = root / "stonecutter.properties.toml"
    blocks = re.split(r"(?m)(?=^\[)", properties_path.read_text(encoding="utf-8"))
    kept_blocks = []
    property_nodes = set()
    for block in blocks:
        header = re.match(r'^\[(?:fabric\.)?"([^"]+)"\]', block)
        if header:
            if header.group(1) in wanted:
                kept_blocks.append(block)
                property_nodes.add(header.group(1))
        else:
            kept_blocks.append(block)
    properties_path.write_text("".join(kept_blocks), encoding="utf-8", newline="")

    if kept_nodes != wanted or property_nodes != wanted:
        missing_settings = sorted(wanted - kept_nodes)
        missing_properties = sorted(wanted - property_nodes)
        raise SystemExit(
            f"Subset mismatch: settings missing={missing_settings}, properties missing={missing_properties}"
        )
    print(f"Selected {len(wanted)} Fabric nodes: {', '.join(sorted(wanted, key=lambda v: [int(x) for x in v.split('.')]))}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
