
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,copy
r=_project_path(Path('.'));dest=r/'src/main/resources/assets/destiny2mod/guardian_effects';art=_project_path(r/'art/effects/snowstorm');art.mkdir(exist_ok=True)
template=json.loads((dest/'orb_of_power.particle.json').read_text())
def effect(name,texture,count,life,pos,size,color,rotation=0,flat=False):
 d=copy.deepcopy(template);e=d['particle_effect'];e['description']['identifier']='destiny2mod:'+name;e['description']['basic_render_parameters']['texture']='textures/particle/'+texture;c=e['components'];c['minecraft:emitter_rate_instant']['num_particles']=count;c['minecraft:emitter_lifetime_looping']['active_time']=life;c['minecraft:particle_lifetime_expression']['max_lifetime']=life;c['minecraft:particle_motion_parametric']={'relative_position':pos,'rotation':rotation};c['minecraft:particle_appearance_billboard']['size']=size;c['minecraft:particle_appearance_billboard']['facing_camera_mode']='emitter_transform_xz' if flat else 'lookat_xyz';c['minecraft:particle_appearance_tinting']['color']=color
 for folder in (dest,art):(folder/(name+'.particle.json')).write_text(json.dumps(d,indent=2),encoding='utf-8')
a='variable.particle_age';q='variable.particle_age/variable.particle_lifetime';rand='variable.particle_random_1';theta=rand+'*360';fade='1-'+q
# The light orb has one coherent breathing core rather than nine intersecting lightning cards.
effect('orb_of_power','light_core',1,1.6,[0,0,0],[.22,.22],[1,.97,.83,.95])
effect('orb_halo','energy_ring',1,1.6,[0,0,0],[.31,.31],[.7,.85,1,.35],a+'*22')
for name,color in [('healing_rift',[.65,.9,1]),('empowering_rift',[.7,.55,1])]:effect(name,'energy_ring',1,.6,[0,0,0],[3,3],color+[f'.65*(1-{q}*.5)'],0,True)
effect('combination_impact','impact_sparks',7,.5,[f'{a}*2*math.cos({theta})',f'{a}*2*(variable.particle_random_2-.5)',f'{a}*2*math.sin({theta})'],[.24,.24],[.65,.9,1,fade],theta)
effect('ball_lightning','light_core',1,.2,[0,0,0],[.3,.3],[.4,.8,1,1])
effect('arc_detonation','energy_ring',28,.9,[f'(0.1+{a}*4)*math.cos({theta})*math.sin(variable.particle_random_2*180)',f'(0.1+{a}*4)*math.cos(variable.particle_random_2*180)',f'(0.1+{a}*4)*math.sin({theta})*math.sin(variable.particle_random_2*180)'],[.22,.22],[.5,.83,1,fade],theta)
effect('storm_aura','lift_wisp',9,.4,[f'.45*math.cos({theta})',f'(variable.particle_random_2-.5)*1.5+{a}',f'.45*math.sin({theta})'],[.15,.35],[.45,.7,1,fade])
effect('glide_wisp','lift_wisp',5,.4,[f'.35*math.cos({theta})',f'-{a}*.9',f'.35*math.sin({theta})'],[.12,.35],[.65,.9,1,fade])
effect('storm_chain','impact_sparks',4,.5,['(variable.particle_random_1-.5)*.45','(variable.particle_random_2-.5)*.7','(variable.particle_random_3-.5)*.45'],[.23,.4],[.55,.7,1,fade],theta)
# Keep the established spherical spatial expression while giving the pulse a ring atlas.
for name,texture in [('pulse_shell','energy_ring'),('flash_burst','impact_sparks'),('kinetic_concussion','impact_sparks'),('rocket_trail','lift_wisp'),('thruster_trail','lift_wisp')]:
 p=dest/(name+'.particle.json');d=json.loads(p.read_text());d['particle_effect']['description']['basic_render_parameters']['texture']='textures/particle/'+texture;p.write_text(json.dumps(d,indent=2),encoding='utf-8');(art/p.name).write_text(p.read_text(),encoding='utf-8')
print('Authored 11 independent effect definitions and updated 6 existing emitters')
