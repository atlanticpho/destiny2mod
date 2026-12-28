// Source material reference evaluator, also checked headlessly by Node.
function evaluateReticle(e, inputs) {
 const op=e.op;
 if(op==='input') {
  const key=e.kind==='object_channel'?e.key:`${e.extern}:${e.index}:${e.kind}`;
  if(!(key in inputs))throw Error(`缺少运行输入 ${key}`);
  return e.kind==='float'?Array(4).fill(inputs[key]):inputs[key];
 }
 if(op==='constant')return e.value;
 if(e.args) {
  const [a,b]=e.args.map(x=>evaluateReticle(x,inputs));
  const fn={add:(x,y)=>x+y,subtract:(x,y)=>x-y,multiply:(x,y)=>x*y,divide:(x,y)=>x/y,min:Math.min,max:Math.max}[op];
  if(!fn)throw Error(`不支持 ${op}`);return a.map((x,i)=>fn(x,b[i]));
 }
 const v=evaluateReticle(e.arg,inputs);
 if(op==='swizzle')return e.components.map(i=>v[i]);
 if(op==='saturate')return v.map(x=>Math.max(0,Math.min(1,x)));
 if(op==='spline4') {
  const [c3,c2,c1,c0,t]=e.constants,s=v.map((x,i)=>Number(x>=t[i]));
  const w=[s[0]^s[1],s[1]^s[2],s[2]^s[3],s[3]];
  return Array(4).fill(v.reduce((sum,x,i)=>sum+((c3[i]*x+c2[i])*x*x+c1[i]*x+c0[i])*w[i],0));
 }
 throw Error(`不支持 ${op}`);
}
function reticlePixel(p, sample, control, visible) {
 if((visible&7)<4)return [0,0,0,0];
 if(p.program==='d2_reticle_rgb_affine_v1') {
  const sat=x=>Math.max(0,Math.min(1,x)),a=p.affine;
  const coverage=sat(a[2]+a[3]*sat(sample[2]))*control[3];
  if(coverage<1e-6)return [0,0,0,0];
  return p.red_tint.map((x,i)=>(a[0]+a[1]*sample[0]+x+p.green_tint[i]*sat(sample[1]))*control[i]*p.gain*coverage).concat(coverage);
 }
 const coverage=sample[2]*control[3];
 return p.red_tint.map((x,i)=>(x*sample[0]+p.green_tint[i]*sample[1])*control[i]*p.gain*coverage)
  .concat(coverage*Math.max(0,Math.min(1,p.opacity)));
}
if(typeof module!=='undefined')module.exports={evaluateReticle,reticlePixel};
if(typeof document!=='undefined') {
 const loaded=[], aim=document.getElementById('aim'), visible=document.getElementById('visible');
 const srgb=x=>x<=.04045?x/12.92:((x+.055)/1.055)**2.4;
 function draw() {
  document.getElementById('value').textContent=Number(aim.value).toFixed(3);
  for(const item of loaded) {
   const p=item.recipe,c=evaluateReticle(p.control,{'79FD498A':Array(4).fill(Number(aim.value))});
   const output=item.context.createImageData(item.width,item.height);
   for(let j=0;j<output.data.length;j+=4) {
    const sample=Array.from(item.pixels.slice(j,j+4),x=>x/255);
    if(p.srgb)for(let k=0;k<3;k++)sample[k]=srgb(sample[k]);
    const rgba=reticlePixel(p,sample,c,visible.checked?4:0);
    // Original premultiplied blend on an opaque test background.
    for(let k=0;k<3;k++)output.data[j+k]=Math.round(Math.max(0,Math.min(1,rgba[k]+[32,40,51][k]/255*(1-rgba[3])))*255);
    output.data[j+3]=255;
   }
   item.context.putImageData(output,0,0);item.label.textContent=`${item.material} · 控制值 ${c[0].toFixed(4)}`;
  }
 }
 aim.oninput=draw;visible.onchange=draw;
 document.querySelectorAll('[data-aim]').forEach(b=>b.onclick=()=>{aim.value=b.dataset.aim;draw();});
 if(!reticleItems.length)document.getElementById('error').textContent='没有已解码的准星材质；未知 shader 未套用其他武器的配置。';
 for(const item of reticleItems) {
  const section=document.createElement('section'),canvas=document.createElement('canvas'),label=document.createElement('p');
  section.append(canvas,label);document.getElementById('surfaces').append(section);
  const image=new Image();image.onload=()=>{
   try {
    canvas.width=image.width;canvas.height=image.height;const context=canvas.getContext('2d',{willReadFrequently:true});
    context.drawImage(image,0,0);const pixels=context.getImageData(0,0,image.width,image.height).data;
    loaded.push({...item,context,pixels,label,width:image.width,height:image.height});draw();
   } catch(e){document.getElementById('error').textContent='浏览器阻止读取本地贴图，请通过工作台打开预览。'+e.message;}
  };
  image.onerror=()=>document.getElementById('error').textContent='共享贴图未加载，请检查共享资源路径。';
  image.src=location.protocol==='file:'?item.file:item.http;
 }
}
