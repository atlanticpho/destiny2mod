"""Resolve exact historical bytes from an explicitly SHA-pinned research archive.

This reads data only. It never imports archived tools, restores files, changes
hash expectations, or substitutes current bytes for a recorded older version.
"""
import hashlib
import json
from pathlib import Path, PurePosixPath
import re


HEX64 = re.compile(r'^[0-9a-f]{64}$')


def sha(path):
    digest = hashlib.sha256()
    with Path(path).open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            digest.update(block)
    return digest.hexdigest()


class FrozenEvidence:
    def __init__(self, manifest, expected_sha256, project):
        self.manifest_path = Path(manifest).resolve()
        self.project = Path(project).resolve()
        self.manifest_sha256 = expected_sha256
        if not HEX64.fullmatch(expected_sha256) or sha(self.manifest_path) != expected_sha256:
            raise ValueError('Explicit prior archive manifest SHA differs')
        data = json.loads(self.manifest_path.read_text('utf-8'))
        if (data['schema'] != 1 or Path(data['project']).resolve() != self.project
                or data['native_skill_sample_verified'] or data['runtime_cache_constructed']):
            raise ValueError('Prior archive scope/project differs')
        self.bundle = self.manifest_path.parent
        self.records = {}
        self.verified = {}
        for row in data['files']:
            relative = PurePosixPath(row['repo_relative'])
            if relative.is_absolute() or '..' in relative.parts or not relative.parts:
                raise ValueError('Prior archive has an invalid project-relative path')
            original = (self.project / Path(*relative.parts)).resolve()
            if (not original.is_relative_to(self.project)
                    or original != Path(row['original_path']).resolve()
                    or not HEX64.fullmatch(row['sha256'])):
                raise ValueError('Prior archive original path/hash differs')
            object_path = (self.bundle / row['object']).resolve()
            if (not object_path.is_relative_to(self.bundle / 'objects')
                    or object_path.name != row['sha256']):
                raise ValueError('Prior archive content object escapes its bounded directory')
            key = (str(original).casefold(), row['sha256'])
            value = dict(row, object_path=object_path)
            if key in self.records and self.records[key] != value:
                raise ValueError('Prior archive has conflicting exact content records')
            self.records[key] = value

    def has(self, original, digest):
        return (str(Path(original).resolve()).casefold(), digest) in self.records

    def resolve(self, original, digest):
        key = (str(Path(original).resolve()).casefold(), digest)
        if key not in self.records:
            raise ValueError('Prior archive has no exact path plus SHA: ' + str(original))
        row = self.records[key]
        obj = row['object_path']
        if obj not in self.verified:
            before = obj.stat()
            actual = sha(obj)
            after = obj.stat()
            if ((before.st_size, before.st_mtime_ns) != (after.st_size, after.st_mtime_ns)
                    or actual != digest or after.st_size != row['bytes']):
                raise ValueError('Prior archive object bytes/size changed: ' + str(original))
            self.verified[obj] = digest
        return obj

    def receipt(self):
        return dict(path=str(self.manifest_path), sha256=self.manifest_sha256,
                    exact_content_objects_verified=len(self.verified),
                    archived_code_executed=False, files_restored=False)
