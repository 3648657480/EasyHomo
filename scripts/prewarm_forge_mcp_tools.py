#!/usr/bin/env python3
"""Prefetch ForgeGradle MCP tool jars from reachable mirrors.

ForgeGradle's MCP config hard-codes files.minecraftforge.net/maven and
maven.minecraftforge.net for these tools. Those hosts are unreliable from
GitHub-hosted runners. MCMaven only looks in its own cache, so populate and
SHA-1-check the exact cache layout before starting Gradle.
"""

import argparse
import hashlib
import os
import tempfile
import urllib.request
from pathlib import Path


FORGE_TOOLS = {
    "1.16.5": [
        ("net.minecraftforge", "forgeflower", "1.5.478.16", None),
        ("de.oceanlabs.mcp", "mcinjector", "3.8.0", "fatjar"),
        ("net.minecraftforge", "mergetool", "1.1.1", "fatjar"),
        ("net.md-5", "SpecialSource", "1.8.3", "shaded"),
    ],
    "1.18.2": [
        ("net.minecraftforge", "forgeflower", "1.5.498.29", None),
        ("net.minecraftforge", "mergetool", "1.1.3", "fatjar"),
        ("net.minecraftforge", "ForgeAutoRenamingTool", "0.1.17", "all"),
        ("net.minecraftforge", "installertools", "1.2.0", "fatjar"),
        ("net.minecraftforge", "installertools", "1.2.10", "fatjar"),
    ],
    "1.19.2": [
        ("net.minecraftforge", "forgeflower", "1.5.605.9", None),
        ("net.minecraftforge", "mergetool", "1.1.5", "fatjar"),
        ("net.minecraftforge", "ForgeAutoRenamingTool", "0.1.22", "all"),
        ("net.minecraftforge", "installertools", "1.2.0", "fatjar"),
        ("net.minecraftforge", "installertools", "1.3.0", "fatjar"),
    ],
    "1.19.4": [
        ("net.minecraftforge", "forgeflower", "2.0.627.2", None),
        ("net.minecraftforge", "mergetool", "1.1.5", "fatjar"),
        ("net.minecraftforge", "ForgeAutoRenamingTool", "0.1.22", "all"),
        ("net.minecraftforge", "installertools", "1.2.0", "fatjar"),
        ("net.minecraftforge", "installertools", "1.3.0", "fatjar"),
    ],
    "1.20.1": [
        ("net.minecraftforge", "forgeflower", "2.0.629.0", None),
        ("net.minecraftforge", "mergetool", "1.1.7", "fatjar"),
        ("net.minecraftforge", "ForgeAutoRenamingTool", "1.0.2", "all"),
        ("net.minecraftforge", "installertools", "1.2.0", "fatjar"),
        ("net.minecraftforge", "installertools", "1.3.2", "fatjar"),
    ],
}

REPOSITORY = "https://maven.creeperhost.net/"


def artifact_path(group: str, name: str, version: str, classifier: str | None) -> str:
    filename = f"{name}-{version}" + (f"-{classifier}" if classifier else "") + ".jar"
    return f"{group.replace('.', '/')}/{name}/{version}/{filename}"


def fetch(url: str, timeout: float) -> bytes:
    request = urllib.request.Request(url, headers={"User-Agent": "EasyHomo-CI/0.1"})
    with urllib.request.urlopen(request, timeout=timeout) as response:
        return response.read()


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--version", required=True, choices=sorted(FORGE_TOOLS))
    parser.add_argument("--gradle-user-home", default=os.environ.get("GRADLE_USER_HOME") or str(Path.home() / ".gradle"))
    parser.add_argument("--timeout", type=float, default=60.0)
    args = parser.parse_args()
    cache = Path(args.gradle_user_home) / "caches/minecraftforge/forgegradle/mavenizer/caches/maven/mcp-tools"
    for group, name, version, classifier in FORGE_TOOLS[args.version]:
        relative = artifact_path(group, name, version, classifier)
        target = cache / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        url = REPOSITORY + relative
        payload = fetch(url, args.timeout)
        expected = fetch(url + ".sha1", args.timeout).decode("ascii").strip().split()[0].lower()
        actual = hashlib.sha1(payload).hexdigest()
        if actual != expected:
            raise SystemExit(f"SHA-1 mismatch for {url}: {actual} != {expected}")
        with tempfile.NamedTemporaryFile(dir=target.parent, prefix=target.name, delete=False) as handle:
            handle.write(payload)
            temporary = Path(handle.name)
        temporary.replace(target)
        target.with_name(target.name + ".sha1").write_text(expected + "\n", encoding="ascii")
        print(f"cached {group}:{name}:{version}" + (f":{classifier}" if classifier else ""))
    print(f"Forge {args.version}: prefetched {len(FORGE_TOOLS[args.version])} MCP tools")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
