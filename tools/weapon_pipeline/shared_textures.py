"""Content-addressed PNG storage shared by every weapon/resource consumer.

Identity is the complete decoded RGBA image and its dimensions, not filename,
weapon ID, crop, tint or PNG compression. Usage and source identities stay in
the consumer manifest. Textures are immutable; imports never delete consumers.
"""
import hashlib
import io
import json
import os
from pathlib import Path
import struct
import tempfile
from PIL import Image


def image_content(path):
    with Image.open(path) as source:
        if getattr(source,'n_frames',1)!=1:raise ValueError('Animated images require a separate contract')
        image=source.convert('RGBA');pixels=image.tobytes()
        digest=hashlib.sha256(b'D2_SHARED_RGBA8_V1\0'+struct.pack('<II',*image.size)+pixels).hexdigest()
        return image,digest


def import_texture(path,shared_root):
    image,digest=image_content(path)
    relative=Path('assets/destiny2_shared/textures/by_content')/(digest+'.png')
    target=Path(shared_root)/relative;target.parent.mkdir(parents=True,exist_ok=True)
    if target.exists():
        if image_content(target)[1]!=digest:raise ValueError('Corrupt shared texture: '+str(target))
    else:
        # Complete temp file -> atomic replacement. Concurrent imports produce
        # the exact same canonical bytes at the same immutable address.
        buf=io.BytesIO();image.save(buf,format='PNG',compress_level=9)
        fd,tmp=tempfile.mkstemp(dir=target.parent,suffix='.tmp')
        try:
            with os.fdopen(fd,'wb') as stream:stream.write(buf.getvalue())
            os.replace(tmp,target)
        finally:
            if os.path.exists(tmp):os.unlink(tmp)
    return dict(texture='destiny2_shared:by_content/'+digest,content_sha256=digest,
                width=image.width,height=image.height,asset=str(relative).replace('\\','/'))


def install_references(references,shared_root,resource_root):
    """Install only referenced immutable images; each exists once across guns."""
    import shutil
    installed=[]
    for digest in sorted({r['content_sha256'] for r in references}):
        if len(digest)!=64 or any(c not in '0123456789abcdef' for c in digest):raise ValueError('Invalid texture digest')
        relative=Path('assets/destiny2_shared/textures/by_content')/(digest+'.png')
        src=Path(shared_root)/relative;dest=Path(resource_root)/relative
        if src.exists():
            if image_content(src)[1]!=digest:raise ValueError('Shared content changed')
        elif not dest.exists():
            raise FileNotFoundError(src)
        if dest.exists():
            if image_content(dest)[1]!=digest:raise ValueError('Installed content conflicts')
        else:
            dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(src,dest)
        installed.append(str(relative))
    return installed
