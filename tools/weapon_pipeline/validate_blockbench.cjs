/* Real installed Blockbench project codec QA, in an isolated browser context.
 * Run: node validate_blockbench.cjs [model.bbmodel ...]
 * No user Blockbench profile or source model is modified. An isolated hidden
 * Electron process loads the installed app.asar; external requests are blocked.
 */
'use strict';
const fs = require('node:fs');
const path = require('node:path');
const http = require('node:http');
const {spawn} = require('node:child_process');
const crypto = require('node:crypto');
const assert = require('node:assert/strict');
const base = process.env.BB_QA_BASE || 'E:/destiny2mod-workspace/research/runs/weapon-tools/bbqa';
const asarPath = process.env.BLOCKBENCH_ASAR || 'E:/Program Files/Blockbench/resources/app.asar';
const playwrightPath = process.env.PLAYWRIGHT_MODULE || 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright';
const { chromium } = require(playwrightPath);
const sharp = require(process.env.SHARP_MODULE || path.join(path.dirname(playwrightPath),'sharp'));
const hash = bytes => crypto.createHash('sha256').update(bytes).digest('hex');
const reportPath=process.env.NATIVE_BB_REPORT||path.join(base,'qa','native_blockbench_loader_report.json');
async function expectedTexturePixels(texture) {
  assert(texture.source?.startsWith('data:image/png;base64,'),`Texture ${texture.name} is not an embedded PNG`);
  const png=Buffer.from(texture.source.split(',')[1],'base64');
  const {data,info}=await sharp(png).toColourspace('srgb').ensureAlpha().raw().toBuffer({resolveWithObject:true});
  assert.equal(info.channels,4);
  // Premultiplied RGBA ignores invisible RGB and matches canvas alpha handling.
  for(let i=0;i<data.length;i+=4)for(let c=0;c<3;c++)data[i+c]=Math.round(data[i+c]*data[i+3]/255);
  return {name:texture.name,width:info.width,height:info.height,uv_width:texture.uv_width||texture.width,uv_height:texture.uv_height||texture.height,png_sha256:hash(png),pixel_sha256:hash(data),pixel_format:'premultiplied_srgb_rgba8'};
}
const asar = fs.readFileSync(asarPath);
const header = JSON.parse(asar.subarray(16, 16 + asar.readUInt32LE(12)).toString());
const dataOffset = 8 + asar.readUInt32LE(4);
function readEntry(name) {
  let entry = header;
  for (const segment of name.split('/').filter(Boolean)) entry = entry.files?.[segment];
  if (!entry || entry.files || entry.link || entry.unpacked) return null;
  return asar.subarray(dataOffset + Number(entry.offset), dataOffset + Number(entry.offset) + entry.size);
}
const packageInfo = JSON.parse(readEntry('package.json'));
function prepareElectron() {
  const install = path.dirname(path.dirname(asarPath));
  const runtime = path.join(base,'qa','bootstrap');
  const appdir = path.join(runtime,'resources','app');
  fs.mkdirSync(appdir,{recursive:true});
  fs.writeFileSync(path.join(appdir,'package.json'),JSON.stringify({name:'fallen-model-codec-qa',version:'1.0.0',main:'main.cjs'}));
  fs.writeFileSync(path.join(appdir,'main.cjs'),`
const {app,BrowserWindow,session}=require('electron');
const {pathToFileURL}=require('node:url');
const original=${JSON.stringify(asarPath)};
const profile=${JSON.stringify(path.join(base,'..','blockbench_rigged_weapons','qa','blockbench-profile'))};
app.setPath('userData',profile);
process.argv.push('--userData',profile,'--qa');
// Hidden windows still need the stock Vue/start-screen lifecycle to run.
// Without this Chromium may defer the mounted hook while document-ready runs.
app.commandLine.appendSwitch('disable-renderer-backgrounding');
app.commandLine.appendSwitch('disable-background-timer-throttling');
app.on('browser-window-created',(_event,win)=>win.webContents.setBackgroundThrottling(false));
// Keep all QA windows hidden, including the stock main.js final show().
BrowserWindow.prototype.show=function(){};
BrowserWindow.prototype.showInactive=function(){};
const updater=require(original+'/node_modules/electron-updater').autoUpdater;
updater.checkForUpdates=async()=>null;
updater.checkForUpdatesAndNotify=async()=>null;
updater.autoDownload=false;
app.on('ready',()=>session.defaultSession.webRequest.onBeforeRequest({urls:['http://*/*','https://*/*']},(details,callback)=>callback({cancel:true})));
import(pathToFileURL(original+'/electron/main.js').href).catch(e=>{console.error(e);app.exit(1)});
`);
  return require('E:/destiny2mod-template-1.21.10/tools/shared_blockbench.cjs').prepare(asarPath,path.join(appdir,'main.cjs'));
}
function modelFiles(directory) {
  if (!fs.existsSync(directory)) return [];
  return fs.readdirSync(directory, {withFileTypes:true}).flatMap(e => e.isDirectory() ? modelFiles(path.join(directory,e.name)) : e.name.endsWith('.bbmodel') ? [path.join(directory,e.name)] : []);
}
const files = process.argv.slice(2).filter(p=>!p.startsWith('--')).map(p=>path.resolve(p));
if (!files.length && !process.argv.includes('--probe')) files.push(...modelFiles(path.join(base,'models')));
const results = [];
const captureOnly = process.argv.includes('--capture-poses');
let child;
(async () => {
  const reserve=http.createServer();
  await new Promise(resolve=>reserve.listen(0,'127.0.0.1',resolve));
  const port=reserve.address().port;await new Promise(resolve=>reserve.close(resolve));
  const executable=prepareElectron();
  child=spawn(executable,[`--remote-debugging-port=${port}`,'--remote-allow-origins=*','--enable-unsafe-swiftshader','--no-first-run'],{windowsHide:true,stdio:['ignore','ignore','pipe']});
  let launchErrors='';child.stderr.on('data',b=>{launchErrors+=b.toString()});
  const origin=`http://127.0.0.1:${port}`;
  let connected=false;
  for(let i=0;i<100;i++) {try {if((await fetch(origin+'/json/version')).ok){connected=true;break}}catch{} await new Promise(r=>setTimeout(r,200));}
  assert(connected,`Electron debugger not ready: ${launchErrors}`);
  const browser = await chromium.connectOverCDP(origin);
  try {
    const context=browser.contexts()[0];
    let page;
    for(let i=0;i<100;i++){page=context.pages().find(p=>p.url().includes('index.html'));if(page)break;await new Promise(r=>setTimeout(r,100));}
    assert(page,`No hidden Blockbench renderer: ${launchErrors}`);
    const errors = [];
    const failedRequests=[];
    page.on('requestfailed',request=>failedRequests.push({url:request.url(),error:request.failure()?.errorText}));
    await page.evaluate(() => {
      window.__qaRejected=[];
      window.addEventListener('unhandledrejection',e=>{
        const r=e.reason;window.__qaRejected.push({type:typeof r,name:r?.name,message:r?.message,keys:r&&Object.keys(r),status:r?.status,statusText:r?.statusText,readyState:r?.readyState,stack:r?.stack});
      });
    });
    page.on('pageerror', err => {errors.push(String(err.stack||err));console.error('Blockbench page:',String(err.stack||err));});
    try { await page.waitForFunction(() => window.Blockbench?.setup_successful && window.Codecs?.project && document.readyState==='complete', null, {timeout:30000}); }
    catch(error) { console.error(await page.evaluate(()=>({body:document.body.innerText.slice(0,1200),errors:window.ErrorLog,blockbench:typeof Blockbench,codecs:typeof Codecs,setup:window.Blockbench?.setup_successful})));throw error; }


    if(process.argv.includes('--probe')){
      console.log(JSON.stringify(await page.evaluate(()=>({version:Blockbench.version,euler_order:Formats.free.euler_order}))));return;
    }
    for(const file of files){
    const model=JSON.parse(fs.readFileSync(file,'utf8'));
    const scopePath=path.join(path.dirname(file),'source_motion_report.json');
    const objectOnly=process.argv.includes('--object-only')||(fs.existsSync(scopePath)&&JSON.parse(fs.readFileSync(scopePath,'utf8')).motion_owner==='weapon');
    const expected=captureOnly?{}:JSON.parse(fs.readFileSync(file.replace('.bbmodel','_expected_poses.json'),'utf8'));
    const rigPath=path.join(path.dirname(file),'rig.json');
    const rig=fs.existsSync(rigPath)?JSON.parse(fs.readFileSync(rigPath,'utf8')):{};
    const selectorPath=path.join(path.dirname(file),'native',`${model.model_identifier}_player_selectors.json`);
    const selectors=fs.existsSync(selectorPath)?JSON.parse(fs.readFileSync(selectorPath,'utf8')):{};
    const sourceReload=(selectors.evaluations||[]).filter(a=>a.names?.includes('reload_full')).flatMap(a=>a.variants.flatMap(v=>(v.choices||[]).map(c=>'native.'+c.clip.toLowerCase()))).find(n=>model.animations.some(a=>a.name===n));
    const previewClips={idle:rig.reference_clip?'native.'+rig.reference_clip.toLowerCase():null,reload:sourceReload};
    const result=await page.evaluate(async({model,file,expected,objectOnly,previewClips,captureOnly})=>{
      Codecs.project.load(model,{path:file,no_file:true});
      const deadline=performance.now()+30000;
      const texturesReady=()=>Texture.all.length===model.textures.length&&Texture.all.every((t,i)=>t.img?.naturalWidth===model.textures[i].width&&t.img?.naturalHeight===model.textures[i].height&&!t.error);
      while(!texturesReady()&&performance.now()<deadline)await new Promise(r=>setTimeout(r,50));
      if(!texturesReady())throw Error('Texture load failed: '+JSON.stringify(Texture.all.map(t=>({width:t.img?.naturalWidth,height:t.img?.naturalHeight,error:t.error}))));
      Canvas.updateAll();Modes.options.animate.select();let pe=0,re=0,samples=0,handError=0,handSamples=0;const perClip={};
      let soundKeyframes=0;
      for(const source of model.animations){
        const wanted=source.animators?.effects?.keyframes?.filter(k=>k.channel==='sound')||[];
        if(!wanted.length)continue;
        const actual=Animation.all.find(a=>a.name===source.name)?.animators.effects?.sound||[];
        if(actual.length!==wanted.length)throw Error('Lost sound markers: '+source.name);
        for(const key of wanted){
          const loaded=actual.find(k=>k.uuid===key.uuid);
          if(!loaded||loaded.time!==key.time||loaded.data_points[0].file!==key.data_points[0].file)
            throw Error('Lost audio preview binding: '+source.name);
          soundKeyframes++;
        }
      }
      for(const [name,row] of Object.entries(expected)){
        Animation.all.forEach(a=>a.playing=false);
        const animation=Animation.all.find(a=>a.name===name);if(!animation)throw Error('Missing '+name);
        animation.select();animation.playing=true;let cp=0,cr=0;const debug=[];
        for(let f=0;f<row.times.length;f++){
          Timeline.setTime(row.times[f]);Animator.preview();Project.model_3d.updateMatrixWorld(true);
          for(const [hand,positions] of Object.entries(row.hand_contact_positions||row.hand_wrist_positions||{})){
            const point=row.hand_contact_local?.[hand]||[0,1,0];
            const wrist=Group.all.find(g=>g.name===hand).mesh.localToWorld(new THREE.Vector3(...point)).toArray();
            for(let i=0;i<3;i++)handError=Math.max(handError,Math.abs(wrist[i]-positions[f][i]));
            handSamples++;
          }
          for(let b=0;b<row.bone_uuids.length;b++){
            const bone=Group.all.find(g=>g.uuid===row.bone_uuids[b]).mesh;
            const p=bone.getWorldPosition(new THREE.Vector3()).toArray();
            const r=new THREE.Matrix4().makeRotationFromQuaternion(bone.getWorldQuaternion(new THREE.Quaternion())).toArray();
            for(let i=0;i<3;i++)cp=Math.max(cp,Math.abs(p[i]-row.positions[f][b][i]));
            for(let i=0;i<3;i++)for(let j=0;j<3;j++)cr=Math.max(cr,Math.abs(r[j*4+i]-row.rotation_matrices[f][b][i][j]));
            samples++;
          }
        }
        perClip[name]={position_error:cp,rotation_error:cr,debug};pe=Math.max(pe,cp);re=Math.max(re,cr);
      }
      if(objectOnly){
        const captures={},evaluatedPoses={};const preview=Preview.selected||Preview.all[0];
        for(const animation of Animation.all){
          Animation.all.forEach(a=>a.playing=false);animation.select();animation.playing=true;
          if(captureOnly){
            // Authoritative installed-codec transforms, including format migration.
            Timeline.setTime(0);Animator.preview();Project.model_3d.updateMatrixWorld(true);
            evaluatedPoses[animation.name]=Group.all.map(g=>({name:g.name,uuid:g.uuid,
              position:g.mesh.getWorldPosition(new THREE.Vector3()).toArray(),
              quaternion:g.mesh.getWorldQuaternion(new THREE.Quaternion()).toArray(),
              scale:g.mesh.getWorldScale(new THREE.Vector3()).toArray()}));
          }
          Timeline.setTime(animation.length*.5);Animator.preview();Project.model_3d.updateMatrixWorld(true);
          const box=new THREE.Box3().setFromObject(Project.model_3d),center=box.getCenter(new THREE.Vector3());
          const size=box.getSize(new THREE.Vector3()).length();
          preview.loadAnglePreset({projection:'perspective',position:center.clone().add(new THREE.Vector3(size,.5*size,size)).toArray(),target:center.toArray()});
          preview.resize(1000,700);preview.camera.fov=55;preview.camera.updateProjectionMatrix();preview.render();
          let root=Project.model_3d;while(root.parent)root=root.parent;preview.renderer.render(root,preview.camera);
          captures[animation.name]=preview.renderer.domElement.toDataURL('image/png');
        }
        return {version:Blockbench.version,euler_order:Format.euler_order,meshes:Mesh.all.length,cubes:Cube.all.length,groups:Group.all.length,
          animations:Animation.all.length,sound_keyframes:soundKeyframes,samples,hand_samples:handSamples,position_error:pe,rotation_error:re,perClip,captures,...(captureOnly?{evaluatedPoses}: {})};
      }
      Animation.all.forEach(a=>a.playing=false);const idle=Animation.all.find(a=>a.name===previewClips.idle)||Animation.all.find(a=>a.name==='native.80a8a10b')||Animation.all.find(a=>a.name==='native.80a8a125');if(!idle)throw Error('No source reference clip');idle.select();idle.playing=true;
      Timeline.setTime(0);Animator.preview();Project.model_3d.updateMatrixWorld(true);
      const captures={};const preview=Preview.selected||Preview.all[0];
      for(const view of ['idle_view','iron_view','iron_detail']){
        if(!Group.all.some(g=>g.name===(view==='iron_detail'?'iron_view':view)))continue;
        const bone=Group.all.find(g=>g.name===(view==='iron_detail'?'iron_view':view)).mesh;
        const pos=bone.getWorldPosition(new THREE.Vector3());const q=bone.getWorldQuaternion(new THREE.Quaternion());
        const target=pos.clone().add(new THREE.Vector3(0,0,-16).applyQuaternion(q));
        preview.loadAnglePreset({projection:'perspective',position:pos.toArray(),target:target.toArray()});
        preview.resize(1000,700);preview.camera.fov=view==='iron_detail'?15:70;preview.camera.near=.01;preview.camera.updateProjectionMatrix();preview.render();let root=Project.model_3d;while(root.parent)root=root.parent;preview.renderer.render(root,preview.camera);
        captures[view]=preview.renderer.domElement.toDataURL('image/png');
      }
      const armSamples={};
      Animation.all.forEach(a=>a.playing=false);
      const reload=Animation.all.find(a=>a.name===previewClips.reload)||Animation.all.find(a=>a.name==='native.80a8a126');if(!reload)throw Error('No decoded source reload for arm motion QA');reload.select();reload.playing=true;
      const armCubes=Cube.all.filter(c=>c.name.endsWith('hand_preview'));
      if(armCubes.length!==2)throw Error('Missing visible arm cubes');
      for(const time of [0,reload.length*.5,reload.length]){
        Timeline.setTime(time);Animator.preview();Project.model_3d.updateMatrixWorld(true);
        armSamples[time]=armCubes.map(c=>({name:c.name,parent:c.parent.name,visible:c.visibility,
          world:c.mesh.getWorldPosition(new THREE.Vector3()).toArray(),matrix:c.mesh.matrixWorld.toArray()}));
        const preview=Preview.selected||Preview.all[0];
        preview.loadAnglePreset({projection:'perspective',position:[35,22,42],target:[0,0,-5]});
        preview.camera.fov=55;preview.camera.updateProjectionMatrix();preview.render();
        let root=Project.model_3d;while(root.parent)root=root.parent;preview.renderer.render(root,preview.camera);
        captures['arms_reload_'+time.toFixed(2)]=preview.renderer.domElement.toDataURL('image/png');
      }
      return {version:Blockbench.version,euler_order:Format.euler_order,meshes:Mesh.all.length,cubes:Cube.all.length,armSamples,groups:Group.all.length,
        animations:Animation.all.length,sound_keyframes:soundKeyframes,samples,hand_samples:handSamples,hand_contact_error:handError,position_error:pe,rotation_error:re,perClip,captures,
        textures:Texture.all.map(t=>({width:t.img.naturalWidth,height:t.img.naturalHeight,error:t.error}))};
    },{model,file,expected,objectOnly,previewClips,captureOnly});
    const output=path.dirname(file);for(const [name,data] of Object.entries(result.captures))fs.writeFileSync(path.join(output,`${name}_blockbench.png`),Buffer.from(data.split(',')[1],'base64'));
    delete result.captures;fs.writeFileSync(path.join(output,'blockbench_validation.json'),JSON.stringify(result,null,2));
    console.log(JSON.stringify({...result,perClip:undefined,armSamples:undefined,evaluatedPoses:undefined}));
    if(!objectOnly){
    assert(result.hand_samples>0,'No native contact point samples were checked');
    assert(result.hand_contact_error<.012,'Arm terminal face moved away from the native contact point');
    for(let i=0;i<2;i++){
      const samples=Object.values(result.armSamples);assert(samples.every(s=>s[i].visible),'Invisible arm');
      assert(samples.some(s=>s[i].matrix.some((v,j)=>Math.abs(v-samples[0][i].matrix[j])>.01)),'Arm does not animate');
    }
    }
    assert.equal(result.meshes+result.cubes,model.elements.length);assert.equal(result.animations,model.animations.length);
    if(!captureOnly){
    assert(result.samples>0,'No source pose samples checked');
    // Native-vs-export includes the requested 0.01-pixel/degree quantization,
    // accumulated along the three-bone hierarchy (not decoder error).
    assert(result.position_error<.032,'Actual Blockbench position mismatch');assert(result.rotation_error<.001,'Actual Blockbench rotation mismatch');
    }
    results.push({file,source_sha256:hash(fs.readFileSync(file)),objectOnly,...result});
    }
    fs.mkdirSync(path.dirname(reportPath),{recursive:true});fs.writeFileSync(reportPath,JSON.stringify({passed:captureOnly?null:true,mode:captureOnly?'capture-only':'validate',results},null,2));
  } finally { await browser.close(); }
})().catch(e=>{console.error(e);process.exitCode=1;}).finally(()=>{if(child)child.kill();});
