"""Package the source preview as one offline HTML file without changing its inputs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import re
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
DEST = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis/html_repro')


def main():
    source = DEST / 'index.html'
    html = source.read_text(encoding='utf-8-sig')
    inputs = []

    def inline(match):
        name = match.group(1)
        path = (DEST / name).resolve()
        assert path.is_relative_to(DEST.resolve()), name
        raw = path.read_bytes()
        inputs.append(dict(path=name,sha256=hashlib.sha256(raw).hexdigest(),bytes=len(raw)))
        script = raw.decode('utf-8-sig')
        # JSON shader strings must not terminate their containing HTML script.
        script = re.sub(r'</script',r'<\\/script',script,flags=re.I)
        return '<script>\n'+script+'\n</script>'

    html = re.sub(r'<script\s+src=[\"\']([^\"\']+)[\"\']\s*>\s*</script>',inline,html,flags=re.I)
    assert inputs and not re.search(r'<script[^>]+src=',html,re.I)
    assert not re.search(r'(?:src|href)=[\"\']https?://',html,re.I)
    output = DEST / 'pulse-preview.html'
    output.write_text(html,encoding='utf-8',newline='\n')
    result = dict(source='index.html',inputs=inputs,output=output.name,
                  output_bytes=output.stat().st_size,output_sha256=hashlib.sha256(output.read_bytes()).hexdigest(),
                  analysis_script_sha256=hashlib.sha256(_project_path(Path(__file__)).read_bytes()).hexdigest(),
                  self_contained_scripts=True,external_network_required=False,
                  actual_skill_dispatch_verified=False,ready_to_port=False)
    (DEST/'package_manifest.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(result))


if __name__ == '__main__':
    main()
