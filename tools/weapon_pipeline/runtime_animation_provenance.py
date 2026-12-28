"""Keep offline runtime provenance attached to the bytes actually written."""
import copy
from pathlib import Path
from source_motion import sha


def synchronize(runtime, animation_path):
    """Change only animation_sha256 after this copy's native file is written."""
    animation_path = Path(animation_path)
    previous = copy.deepcopy(runtime)
    digest = sha(animation_path.read_bytes())
    runtime['animation_sha256'] = digest
    expected = copy.deepcopy(previous)
    expected['animation_sha256'] = digest
    if runtime != expected:
        raise AssertionError('Animation provenance changed another runtime field')
    return dict(animation_path=str(animation_path.resolve()),
                before_animation_sha256=previous.get('animation_sha256'),
                animation_sha256=digest,
                reason='Hash the actual native animation bytes after this copy is written')
