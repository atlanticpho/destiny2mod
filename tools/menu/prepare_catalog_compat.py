"""Prepare an isolated 1.21.1 KubeJS/FTB test client; never touch the user's instance."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib
import shutil
import urllib.request

ROOT = _project_path(Path(__file__)).resolve().parents[2]
DEST = _project_path(ROOT / "build/catalog-compat")
ARTIFACTS = [
    ("https://maven.architectury.dev/dev/architectury/architectury-neoforge/13.0.8/architectury-neoforge-13.0.8.jar", "2eb06668281be9c57ed6ba8b2ca39b155567063c3096aa94a1c2140694f787df"),
    ("https://maven.ftb.dev/releases/dev/ftb/mods/ftb-library-neoforge/2101.1.36/ftb-library-neoforge-2101.1.36.jar", "5122579e4d55d77057e98a1403b6006dde95d397976fc3c2ee7dd066747c696f"),
    ("https://maven.ftb.dev/releases/dev/ftb/mods/ftb-quests-neoforge/2101.1.36/ftb-quests-neoforge-2101.1.36.jar", "6a39982c4b3afc00b1e788041a4f0d394e1659e3b3a6e5d078cd790bc36d0018"),
    ("https://maven.ftb.dev/releases/dev/ftb/mods/ftb-teams-neoforge/2101.1.9/ftb-teams-neoforge-2101.1.9.jar", "c0e4fcb2e349dd24dd3bddb1bcda6c61dad3c1db38e3bf1100e5da9c2753e571"),
    ("https://cdn.modrinth.com/data/umyGl7zF/versions/THIGFPwf/kubejs-neoforge-2101.7.2-build.377.jar", "df9a8458b1f83fed06ba54684977911795a5153a462b81a610895f5b1f2f0cbf"),
    ("https://maven.latvian.dev/releases/dev/latvian/mods/rhino/2101.2.7-build.81/rhino-2101.2.7-build.81.jar", "a02abde402b5cea16f31dea4026d630f95a3369134d891a196c014d1daf492c3"),
]

def main():
    mods = DEST / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    for url, expected in ARTIFACTS:
        path = mods / url.rsplit("/", 1)[1]
        if not path.exists():
            req = urllib.request.Request(url, headers={"User-Agent": "Destiny2Mod-compat-verification/1.0"})
            with urllib.request.urlopen(req, timeout=60) as response:
                data = response.read()
            if hashlib.sha256(data).hexdigest() != expected:
                raise ValueError(f"Downloaded artifact checksum mismatch: {path.name}")
            path.write_bytes(data)
        if hashlib.sha256(path.read_bytes()).hexdigest() != expected:
            raise ValueError(f"Existing artifact checksum mismatch: {path.name}")
    client = DEST / "client"
    world = client / "saves/ghost-preview"
    if not world.exists():
        shutil.copytree(_project_path(ROOT / "build/ghost-client-smoke/saves/ghost-preview"), world,
                        ignore=shutil.ignore_patterns("session.lock"))
    options = _project_path(ROOT / "build/ghost-client-smoke/options.txt")
    if options.exists() and not (client / "options.txt").exists():
        shutil.copy2(options, client / "options.txt")
    script = client / "kubejs/server_scripts/catalog_sources.js"
    script.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(_project_path(ROOT / "src/catalogCompat/kubejs/catalog_sources.js"), script)
    print("Ready: runGuardianMenuSmoke -PgameTests -PcatalogCompat (run clients serially)")

if __name__ == "__main__":
    main()
