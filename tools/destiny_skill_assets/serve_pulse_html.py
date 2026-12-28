"""Serve only the local pulse source preview, bound to loopback.

No Minecraft/game process, network download or external service is used.
The browser preview can also run from its saved local files when all assets
are embedded. This server gives repeatable browser inspection and MIME types.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
PREVIEW = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis/html_repro')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--port', type=int, default=8766)
    args = parser.parse_args()
    if not (PREVIEW / 'index.html').is_file():
        parser.error('Build the preview before starting its server')
    if not 0 <= args.port <= 65535:
        parser.error('Port must be 0..65535; 0 chooses a free port')
    handler = partial(SimpleHTTPRequestHandler, directory=str(PREVIEW))
    with ThreadingHTTPServer(('127.0.0.1', args.port), handler) as server:
        print(f'Pulse source preview: http://127.0.0.1:{server.server_port}/index.html', flush=True)
        print('Ctrl+C stops this local server.', flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass


if __name__ == '__main__':
    main()
