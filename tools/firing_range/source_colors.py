"""Recover opaque source base colour from the actual PS dataflow and source UVs.

This is an albedo audit, not a reimplementation of Destiny's lighting/forward
effects. Unsupported dataflow fails explicitly; it never becomes a guessed hue.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,re,hashlib
import numpy as np
from PIL import Image

ROOT=_project_path(Path(__file__)).resolve().parents[2]
SRC=_project_path(ROOT/'art/firing_range/source_24238629')
MAT=SRC/'all_color_materials/materials'
OUT=_project_path(ROOT/'art/firing_range/block_kit_v2')
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
ROWS={r['material']:r for r in read(MAT/'materials.json')}
def linear(a):return np.where(a<=.04045,a/12.92,((a+.055)/1.055)**2.4)
def srgb(a):
    a=np.maximum(a,0)
    return np.clip(np.where(a<=.0031308,a*12.92,1.055*a**(1/2.4)-.055),0,1)
def sw(a,mask):return np.asarray(a)[...,["xyzw".index(c) for c in mask]]
REF=re.compile(r'\b([rvo]\d+)\.([xyzw]+)')
ASSIGN=re.compile(r'^\s*([ro]\d+)\.([xyzw]+) = (.*);\s*$')

class Albedo:
    def __init__(self,tag):
        self.tag=tag;self.stage=ROWS[tag]['stages']['Pixel'];self.textures={};self.used=set()
        self.code=(MAT/f'{tag}_Pixel.hlsl').read_text(encoding='utf-8-sig')
        if 'SV_TARGET2' not in self.code:raise ValueError('forward/emissive pass: not opaque albedo')
        code=self.code;self.normal_view='cb12[7].xyz + -v4.xyz' in code
        if self.normal_view:
            code=code.replace('cb12[7].xyz + -v4.xyz','float3(0,0,1)')
        # At normal incidence the parallax displacement is zero. Remove only
        # this known branch (including its loop), retaining the base UV above it.
        if tag=='80B02BD5':
            start=code.index('  if (r1.w != 0) {');end=start;depth=0
            for end in range(code.index('{',start),len(code)):
                depth+=(code[end]=='{')-(code[end]=='}')
                if depth==0:break
            code=code[:start]+code[end+1:]
        if tag=='80CACC5F':
            start=code.index('  while (true) {');end=code.index('  r0.xyz = r2.yzw / r0.zzz;',start)
            count=int(self.stage['cbuffer'][4][0])*4;decay=self.stage['cbuffer'][3][0]
            factor=sum(decay**i for i in range(count))
            code=code[:start]+f'  r2.yzw = t0.Sample(s1_s, r0.xy).xyz * {factor};\n'+code[end:]
        if tag!='80B02BD5' and 'if (' in code[:code.index('  o0.xyz =')]:
            raise ValueError('conditional decal/compositing pass; not a standalone opaque colour')
        seq=[]
        for line in code.splitlines():
            m=ASSIGN.match(line)
            if m:seq.append(m.groups())
            if m and m[1]=='o0' and m[2]=='xyz':break
        needed={('o0',c) for c in 'xyz'};kept=[]
        for var,mask,expr in reversed(seq):
            writes={(var,c) for c in mask}
            if not writes&needed:continue
            needed-=writes
            for v,s in REF.findall(expr):needed.update((v,c) for c in s)
            kept.append((var,mask,expr))
        self.steps=list(reversed(kept))
        if any(v not in ['v0','v1','v2','v3','v4'] for v,c in needed):raise ValueError(f'additional vertex inputs: {needed}')
        self.cb=np.array(self.stage['cbuffer'],dtype=float)
    def sample(self,slot,sampler,uv):
        if slot not in self.textures:
            row=next(t for t in self.stage['textures'] if t['slot']==slot)
            im=Image.open(row['file']).convert('RGBA')
            # Full mip 0, with filtering in linear space after SRGB decode.
            a=np.asarray(im,dtype=np.float32)/255
            if row['srgb']:a[:,:,:3]=linear(a[:,:,:3])
            self.textures[slot]=a
        self.used.add(slot);a=self.textures[slot];h,w=a.shape[:2]
        mode=next((s for s in self.stage['samplers'] if s['index']==sampler-1),{'address_u':1,'address_v':1})
        uv=np.atleast_2d(uv).copy();border=np.zeros(len(uv),bool)
        for k,key in enumerate(['address_u','address_v']):
            if mode[key]==1:uv[:,k]%=1
            elif mode[key] in (3,4):
                if mode[key]==4:border|=(uv[:,k]<0)|(uv[:,k]>1)
                uv[:,k]=np.clip(uv[:,k],0,1)
            else:raise ValueError('unsupported sampler address mode')
        xy=uv[:,:2]*[w,h]-.5;ij=np.floor(xy).astype(int);f=xy-ij
        def fetch(dx,dy):
            x=ij[:,0]+dx;y=ij[:,1]+dy
            x=x%w if mode['address_u']==1 else np.clip(x,0,w-1)
            y=y%h if mode['address_v']==1 else np.clip(y,0,h-1)
            return a[y,x]
        fx=f[:,0,None];fy=f[:,1,None]
        out=(fetch(0,0)*(1-fx)+fetch(1,0)*fx)*(1-fy)+(fetch(0,1)*(1-fx)+fetch(1,1)*fx)*fy
        out[border]=0;return out
    def __call__(self,uv,positions=None):
        n=len(uv);env={f'{v}{i}':np.zeros((n,4)) for v in 'rvo' for i in range(32)}
        env['v3'][:,:2]=uv
        env['v0'][:,2]=1;env['v1'][:,0]=1;env['v2'][:,1]=1
        if positions is not None:env['v4'][:,:3]=positions
        env.update(sw=sw,cb0=self.cb,tex=self.sample,saturate=lambda x:np.clip(x,0,1),
                   cmp=lambda x:x,min=np.minimum,max=np.maximum,sqrt=np.sqrt,rsqrt=lambda x:1/np.sqrt(x),
                   log2=np.log2,exp2=np.exp2,abs=np.abs,dot=lambda a,b:np.sum(a*b,axis=-1,keepdims=True),
                   where=np.where,vec=lambda *a:np.array(a,dtype=float)[None,:])
        for var,mask,raw in self.steps:
            expr=re.sub(r't(\d+)\.Sample\(s(\d+)_s, ([^()]+)\)\.([xyzw]+)',r"sw(tex(\1,\2,\3),'\4')",raw)
            expr=re.sub(r'\b(cb\d+\[\d+\]|[rvo]\d+)\.([xyzw]+)',r"sw(\1,'\2')",expr)
            expr=re.sub(r'float[234]\(', 'vec(',expr)
            if '?' in expr:
                c,rest=expr.split('?',1);yes,no=rest.split(':',1);expr=f'where({c},{yes},{no})'
            # Only internally translated arithmetic expressions are executed.
            with np.errstate(divide='ignore',invalid='ignore'):
                value=eval(expr,{'__builtins__':{}},env)
            env[var][:,["xyzw".index(c) for c in mask]]=value
        return env['o0'][:,:3]

def mesh_path(tag):
    return next(p for d in ['color_entities','meshes','entities_review'] if (p:=SRC/d/f'{tag}.json').exists())

def sample_part(part,count=4096):
    xyz=np.array(part['positions']);uv=np.array(part['uv']);ids={v:i for i,v in enumerate(part['vertex_indices'])}
    tri=np.array([[ids[v] for v in t] for t in part['triangles']]);pts=xyz[tri]
    area=np.linalg.norm(np.cross(pts[:,1]-pts[:,0],pts[:,2]-pts[:,0]),axis=1)/2
    rng=np.random.default_rng(24238629);choices=rng.choice(len(tri),count,p=area/area.sum())
    r=rng.random((count,2));a=np.sqrt(r[:,0]);weights=np.column_stack([1-a,a*(1-r[:,1]),a*r[:,1]])
    sampled_uv=np.sum(uv[tri[choices]]*weights[:,:,None],axis=1)
    # Tiger's exported UVs use Blender V. Reverse that conversion before
    # evaluating HLSL (including its unwrapped U/V material selectors).
    sampled_uv[:,1]=1-sampled_uv[:,1]
    positions=np.sum(pts[choices]*weights[:,:,None],axis=1)
    return sampled_uv,positions,float(area.sum())

def main():
    manifest=read(OUT/'manifest.json');tags=sorted({r['source'].split()[0] for r in manifest['model_templates'].values()})
    report={'source_build':'24238629','method':'Area-weighted source mesh UV samples; reverse Charm V flip before evaluating PS selectors; backward slice of opaque PS o0.xyz; actual texture slots, SRGB decode, linear bilinear sampling, material cb0; linear colour averaged then encoded to SRGB. View-dependent materials use normal incidence; world noise uses local positions. Runtime TFX, decals and scene lighting are not reproduced.','meshes':{},'materials':{}}
    for tag in tags:
        parts=read(mesh_path(tag))['parts'];rows=[]
        for i,p in enumerate(parts):
            row={'part':i,'material':p['material']}
            try:
                shader=Albedo(p['material']);uv,pos,area=sample_part(p);rgb=shader(uv,pos)
                if not np.isfinite(rgb).all():raise ValueError('nonfinite shader output')
                row.update(status='opaque_albedo',normal_incidence=shader.normal_view,area=area,srgb=np.rint(srgb(rgb.mean(axis=0))*255).astype(int).tolist(),
                           linear_mean=rgb.mean(axis=0).tolist(),source_bounds=[pos.min(axis=0).tolist(),pos.max(axis=0).tolist()],
                           uv_bounds=[uv.min(axis=0).tolist(),uv.max(axis=0).tolist()])
                # Keep actual region colours separately, especially the rail's paint vs metal.
                row['uv_regions']=[]
                for label,mask in [('negative_u',uv[:,0]<0),('positive_u',uv[:,0]>=0),('upper_v',uv[:,1]>1)]:
                    if mask.sum()>32:row['uv_regions'].append({'region':label,'samples':int(mask.sum()),'srgb':np.rint(srgb(rgb[mask].mean(axis=0))*255).astype(int).tolist()})
                report['materials'][p['material']]={'shader':shader.stage['shader'],'hlsl_sha256':hashlib.sha256(shader.code.encode()).hexdigest(),'albedo_instructions':shader.steps,'texture_slots':sorted(shader.used),'cbuffer_scope':'saved source defaults; runtime TFX and scene lighting not evaluated'}
            except Exception as e:row.update(status='unresolved',reason=str(e))
            rows.append(row);print(tag,i,p['material'],row.get('srgb',row.get('reason')),flush=True)
        report['meshes'][tag]=rows
    (OUT/'source_color_audit.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
    asset=OUT/'palette_assets';asset.mkdir(exist_ok=True)
    cloth=next(t for t in ROWS['80CA34C5']['stages']['Pixel']['textures'] if t['slot']==0)
    Image.open(cloth['file']).convert('RGB').resize((13,28),Image.Resampling.BOX).save(asset/'banner_cloth.png')

if __name__=='__main__':main()
