
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys,json,base64,time
REPO=_project_path(Path(__file__)).resolve().parents[2];STAGE=_project_path(REPO/'art/npcs/tower_runtime_20261018')
sys.path.insert(0,str(_project_path(REPO/'art/npcs/tower_remaining_ten_revision_20261018')))
from mcp import call,plain

def load(ch):
    root=_project_path(REPO/'src/main/resources/assets/destiny2mod')
    code='''(async()=>{const fs=require('fs');for(const p of [...ModelProject.all]){p.saved=true;await p.close(true);}newProject(Formats.bedrock);
    Codecs.bedrock.parse(JSON.parse(fs.readFileSync(GEO,'utf8')));Formats.geckolib_model.select();
    new Texture({name:NAME}).fromDataURL('data:image/png;base64,'+fs.readFileSync(TEX).toString('base64')).add();
    for(const c of Cube.all)for(const f of Object.values(c.faces))if(f.texture!==null)f.texture=Texture.all[0].uuid;
    const list=AnimationCodec.codecs.bedrock.loadFile({path:ANIM,content:fs.readFileSync(ANIM,'utf8')});
    list[0].select();Modes.options.animate.select();Canvas.updateAll();Timeline.setTime(0);Animator.preview();
    return {cubes:Cube.all.length,animations:Animation.all.length,animation:list[0].uuid};})()'''
    for key,value in dict(GEO=str(_project_path(root/'geo/npc'/f'{ch}.geo.json')),TEX=str(_project_path(root/'textures/entity/npc'/f'{ch}.png')),ANIM=str(_project_path(root/'animations/npc'/f'{ch}.animation.json')),NAME=ch+'.png').items():code=code.replace(key,json.dumps(value))
    return plain(call('risky_eval',{'code':code}))

def main():
    try:call('create_offscreen_view',{'id':'npc_runtime','width':900,'height':1100,'antialias':True,'copy_view':'none'})
    except RuntimeError as error:
        if 'already exists' not in str(error):raise
    for ch in sys.argv[1:] or ['cayde6','shaxx','zavala','ada1']:
        print(ch,load(ch),flush=True)
        for name,pos in [('front',[0,18,-70]),('quarter',[38,26,-68]),('side',[-70,18,0])]:
            call('set_camera_angle',{'view':'npc_runtime','position':pos,'target':[0,17,0],'projection':'orthographic','zoom':.75})
            time.sleep(.15)
            for c in call('capture_screenshot',{'view':'npc_runtime'})['content']:
                if c['type']=='image':
                    out=STAGE/'native_runtime_preview'/f'{ch}_{name}.png';out.parent.mkdir(exist_ok=True);out.write_bytes(base64.b64decode(c['data']))

if __name__=='__main__':main()
