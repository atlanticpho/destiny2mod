"""Restore original mips only for identity, single-texture source plates.

Charm's composed plate PNG remains the UV/mip-zero authority. A resized or
multi-texture plate is not replaced by one constituent's unrelated mip chain.
"""
from pathlib import Path
import subprocess
from source_motion import read
from shared_textures import image_content


def extract(root,entities,game,charm,powershell):
    folder=Path(root)/'source/entity_plate_mips';folder.mkdir(parents=True,exist_ok=True)
    request=folder/'entities.txt';request.write_text('\n'.join(sorted(set(entities)))+'\n')
    subprocess.run([powershell,'-NoProfile','-File',str(Path(__file__).with_name('charm_bridge.ps1')),
        '-Action','entity-plate-mips','-TagList',str(request),'-OutputDirectory',str(folder),
        '-GameDirectory',game,'-CharmDirectory',charm],check=True)


def reference(root,entity,kind,shared):
    path=Path(root)/'source/entity_plate_mips/source-plate-mips.json'
    if not path.exists():raise ValueError('Original entity plate mips not exported')
    source=read(path)
    if source['schema']!=1 or source['strategy']!='DESTINY2_LATEST':raise ValueError('Unverified plate source schema')
    owners=[e for e in source['entities'] if e['entity']==entity]
    if len(owners)!=1:raise ValueError('Missing or ambiguous original plate owner')
    owner=owners[0];plates=[p for p in owner['rows'] if p['kind']==kind]
    if len(plates)!=1:raise ValueError('Missing or ambiguous original texture plate')
    plate=plates[0];transforms=plate['transforms']
    if len(transforms)!=1:raise ValueError('Composite texture plate requires native composition semantics')
    texture=transforms[0];size=[plate['width'],plate['height']]
    if (texture['translation']!=[0,0] or texture['scale']!=size
            or [texture['width'],texture['height']]!=size):
        raise ValueError('Resized or translated plate is not an identity mip chain')
    suffix={'AlbedoPlate':'albedo','NormalPlate':'normal','GStackPlate':'gstack'}[kind]
    original=Path(root)/'source/textures'/f'{entity}_{suffix}.png'
    mip0=texture['native_mips']['levels'][0]['file']
    if image_content(original)[1]!=image_content(mip0)[1]:raise ValueError('Original plate mip0 differs from converted source image')
    from source_lens_assets import native_mips
    mips=native_mips(texture,shared)
    if not mips:raise ValueError('Empty original texture mip chain')
    ref=dict(mips[0],mips=mips)
    proof=dict(entity=entity,model_parent=owner['model_parent'],model_parent_sha256=owner['model_parent_sha256'],
        texture_plates=owner['texture_plates'],plate=plate['plate'],texture=texture['texture'],
        source_bytes_sha256=texture['native_mips']['source_sha256'],translation=texture['translation'],scale=texture['scale'],
        mip_count=len(mips),mip0_content_sha256=mips[0]['content_sha256'],mip0_matches_composed_plate=True,srgb=texture['srgb'])
    return ref,proof
