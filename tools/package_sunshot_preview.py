"""Share the playable 2048 source atlas with the selection preview; retain mesh axes."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,shutil
import numpy as np
from PIL import Image
R=_project_path(Path(__file__)).resolve().parents[1];source=_project_path(Path('E:/命运2模型素材/sunshot/raw'))
out=_project_path(R/'src/main/resources/assets/destiny2mod/class_weapons');play=_project_path(R/'src/main/resources/assets/destiny2_gunpack/textures/gun/uv')
# Reapply the native 2048 plated-albedo bake while retaining the effect-shell alpha.
restored=_project_path(R/'build/sunshot-restored-2048.png')
if not restored.exists():raise RuntimeError('Run bake_sunshot_source_uv.py in Blender before packaging.')
color=Image.open(restored).convert('RGBA');color.putalpha(Image.open(play/'sunshot.png').convert('RGBA').getchannel('A'));color.save(play/'sunshot.png')
positions=[];uvs=[];normals=[];vertices=[]
for line in (source/'sunshot.obj').read_text().splitlines():
    a=line.split()
    if not a:continue
    if a[0]=='v':positions.append(list(map(float,a[1:4])))
    elif a[0]=='vt':uvs.append(list(map(float,a[1:3])))
    elif a[0]=='vn':normals.append(list(map(float,a[1:4])))
    elif a[0]=='f':
        for j in range(2,len(a)-1):
            for token in (a[1],a[j],a[j+1]):
                vi,ti,ni=map(int,token.split('/'));x,y,z=positions[vi-1];u,v=uvs[ti-1];nx,ny,nz=normals[ni-1]
                vertices.extend(round(n,6) for n in (x*1.2,-y*1.2,-z*1.2,u,1-v,nx,-ny,-nz))
(out/'sunshot.json').write_text(json.dumps({'vertices':vertices},separators=(',',':')))
shutil.copyfile(play/'sunshot.png',out/'sunshot_color.png')
shutil.copyfile(play/'sunshot.surface.json',out/'sunshot_color.surface.json')
for suffix in ('emissive','alpha'):shutil.copyfile(play/f'sunshot_{suffix}.png',out/f'sunshot_{suffix}.png')
# Analytic solar flash (not an official extracted VFX texture): white core, warm wisps.
n=2048;y,x=np.mgrid[:n,:n];x=(x-n/2)/(n/2);y=(y-n/2)/(n/2)
r=np.sqrt(x*x+y*y);angle=np.arctan2(y,x)
core=np.exp(-(r/.13)**2)
lobes=(np.maximum(0,np.cos(angle*7+.8))**18+np.maximum(0,np.cos(angle*11+1.1))**28)*np.exp(-(r/.44)**2)*.65
ring=np.exp(-((r-(.32+.045*np.sin(angle*9)))/.014)**2)*.35
strength=np.clip(core+lobes+ring,0,1)*np.clip((.92-r)/.1,0,1)
a=np.zeros((n,n,4),dtype=np.uint8);a[:,:,0]=np.uint8(255*strength);a[:,:,1]=np.uint8(255*np.clip(core+strength*.5,0,1));a[:,:,2]=np.uint8(255*np.clip(core+strength*.13,0,1));a[:,:,3]=np.uint8(255*np.sqrt(strength))
Image.fromarray(a).save(_project_path(R/'src/main/resources/assets/destiny2mod/textures/flash/sunshot_muzzle.png'))
print('Packaged preview with source UV, shared 2048 dynamic maps, and solar flash.')
