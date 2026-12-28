"""Native Snowstorm/Bedrock emitters. No raster drawing; uses Pixel Composer's export."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy,json,shutil,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[1]
OUT=_project_path(ROOT/'art/effects/snowstorm');OUT.mkdir(parents=True,exist_ok=True)
RES=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
def effect(name,count,life,size,position,period=1):
    existing=OUT/(name+'.particle.json')
    if existing.exists() and '--reset' not in sys.argv:return json.loads(existing.read_text())
    d={'format_version':'1.10.0','particle_effect':{'description':{'identifier':'destiny2mod:'+name,'basic_render_parameters':{'material':'particles_blend','texture':'textures/particle/guardian_arc'}},'components':{
      'minecraft:emitter_local_space':{'position':True,'rotation':True},
      'minecraft:emitter_rate_instant':{'num_particles':count},
      'minecraft:emitter_lifetime_looping':{'active_time':period,'sleep_time':0},
      'minecraft:emitter_shape_point':{},
      'minecraft:particle_lifetime_expression':{'max_lifetime':life},
      'minecraft:particle_motion_parametric':{'relative_position':position,'rotation':'variable.particle_random_3 * 360'},
      'minecraft:particle_appearance_billboard':{'size':size,'facing_camera_mode':'lookat_xyz','uv':{'texture_width':256,'texture_height':128,'flipbook':{'base_UV':[0,0],'size_UV':[64,64],'step_UV':[64,0],'frames_per_second':24,'max_frame':8,'stretch_to_lifetime':False,'loop':True}}},
      'minecraft:particle_appearance_tinting':{'color':[.62,.82,1,'math.max(0, 1-variable.particle_age/variable.particle_lifetime)']}
    }}}
    (OUT/(name+'.particle.json')).write_text(json.dumps(d,indent=2)+'\n',encoding='utf-8')
    return d
az='(variable.particle_random_1*360)';el='(variable.particle_random_2*90)'
for name,radius,count,life,size in [('pulse_shell',3,220,.65,.45),('super_slam',5,210,.8,.7),('shoulder_impact',1.2,48,.35,.3)]:
    r=f'({radius} * math.sqrt(math.min(1,variable.particle_age/variable.particle_lifetime)))'
    effect(name,count,life,[size,size*.55],[f'{r}*math.cos({az})*math.cos({el})',f'{r}*math.sin({el})',f'{r}*math.sin({az})*math.cos({el})'])
effect('arc_body',40,.4,[.26,.2],['(variable.particle_random_1-.5)*.75','variable.particle_random_2*1.8','(variable.particle_random_3-.5)*.5'],.4)
effect('rocket_trail',16,.35,[.2,.12],['(variable.particle_random_1-.5)*.3','-variable.particle_age*2','(variable.particle_random_2-.5)*.3'],.18)
c=f'math.cos({az})';s=f'math.sin({az})';den=f'math.max(math.abs({c}),math.abs({s}))'
effect('barrier_edge',24,.4,[.14,.12],[f'1.48*{c}/{den}',f'1+0.98*{s}/{den}',0],.4)
effect('grenade_core',14,.35,[.18,.1],[f'.12*math.cos({az})',f'.12*math.sin({az})','(variable.particle_random_2-.5)*.2'],.35)
for p in OUT.glob('*.particle.json'):
    dest=RES/'guardian_effects'/p.name;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,dest)
tex=RES/'textures/particle/guardian_arc.png';tex.parent.mkdir(parents=True,exist_ok=True)
shutil.copy2(_project_path(ROOT/'art/effects/pixel_composer/guardian_arc.png'),tex)
shutil.copy2(tex,OUT/'guardian_arc.png')
# Generated atlases that are not part of the Pixel Composer project:
#   rift_field  -> tool/make_rift_field.ps1
#   storm_bolt  -> tools/make_storm_bolt.py
#   storm_burst -> tools/make_storm_burst.py
for name in ('rift_field','storm_bolt','storm_burst'):
    src=_project_path(ROOT/f'art/effects/pixel_composer/{name}.png')
    shutil.copy2(src,tex.parent/f'{name}.png');shutil.copy2(src,OUT/f'{name}.png')
print('Wrote 7 editable Snowstorm emitters and copied Pixel Composer output')
