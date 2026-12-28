// Static native mesh inspection. Runtime animation/hand validation stays in MC/BB.
const mul=(a,b)=>{let c=new Float32Array(16);for(let j=0;j<4;j++)for(let i=0;i<4;i++)for(let k=0;k<4;k++)c[j*4+i]+=a[k*4+i]*b[j*4+k];return c;};
const ident=()=>new Float32Array([1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1]);
export class Viewer{
 constructor(canvas,message){this.canvas=canvas;this.message=message;this.gl=canvas.getContext('webgl2',{alpha:false,antialias:true});this.yaw=1.2;this.pitch=-.15;this.zoom=1.65;this.loaded=false;this.generation=0;
  if(!this.gl){message.textContent='浏览器未提供 WebGL2；仍可导出并在 Blockbench 查看。';return;}
  let gl=this.gl;const shader=(type,src)=>{const s=gl.createShader(type);gl.shaderSource(s,src);gl.compileShader(s);if(!gl.getShaderParameter(s,gl.COMPILE_STATUS))throw Error(gl.getShaderInfoLog(s));return s;};
  this.program=gl.createProgram();gl.attachShader(this.program,shader(gl.VERTEX_SHADER,`#version 300 es\nin vec3 p;in vec3 n;in vec2 uv;uniform mat4 mvp;out vec3 normal;out vec2 texcoord;void main(){gl_Position=mvp*vec4(p,1.);normal=n;texcoord=uv;}`));
  gl.attachShader(this.program,shader(gl.FRAGMENT_SHADER,`#version 300 es\nprecision highp float;in vec3 normal;in vec2 texcoord;uniform sampler2D atlas;uniform bool channels;out vec4 frag;void main(){vec4 c=texture(atlas,texcoord);if(!channels&&c.a<.12)discard;float light=channels?1.:(.48+.52*abs(dot(normalize(normal),normalize(vec3(.4,.8,.6)))));frag=vec4(c.rgb*light,1.);}`));
  gl.linkProgram(this.program);if(!gl.getProgramParameter(this.program,gl.LINK_STATUS))throw Error(gl.getProgramInfoLog(this.program));
  this.buffer=gl.createBuffer();this.texture=gl.createTexture();gl.bindTexture(gl.TEXTURE_2D,this.texture);gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,1,1,0,gl.RGBA,gl.UNSIGNED_BYTE,new Uint8Array([180,180,180,255]));
  canvas.addEventListener('pointerdown',e=>{this.drag=[e.clientX,e.clientY];canvas.setPointerCapture(e.pointerId);});
  canvas.addEventListener('pointermove',e=>{if(this.drag){this.yaw+=(e.clientX-this.drag[0])*.008;this.pitch+=(e.clientY-this.drag[1])*.008;this.drag=[e.clientX,e.clientY];this.draw();}});
  canvas.addEventListener('pointerup',()=>this.drag=null);canvas.addEventListener('pointercancel',()=>this.drag=null);
  canvas.addEventListener('wheel',e=>{e.preventDefault();this.zoom=Math.max(1.15,Math.min(12,this.zoom*Math.exp(e.deltaY*.001)));this.draw();},{passive:false});new ResizeObserver(()=>this.draw()).observe(canvas);
 }
 reset(){this.yaw=1.2;this.pitch=-.15;this.zoom=1.65;this.draw();}
 clear(text='尚未导出模型。先分析资源或导出基础资源。'){this.generation++;this.loaded=false;this.message.textContent=text;if(this.gl){this.gl.clearColor(.07,.10,.14,1);this.gl.clear(this.gl.COLOR_BUFFER_BIT);}}
 async load(url,texture){if(!this.gl)return;this.clear('正在加载 mesh…');const gen=this.generation;const response=await fetch(url);if(!response.ok)throw Error('模型加载失败');const data=await response.json();if(gen!==this.generation)return;
  const meshes=data['minecraft:geometry'][0].bones.filter(b=>b.poly_mesh).map(b=>b.poly_mesh);let min=[Infinity,Infinity,Infinity],max=[-Infinity,-Infinity,-Infinity];
  for(const m of meshes)for(const p of m.positions)for(let i=0;i<3;i++){min[i]=Math.min(min[i],p[i]);max[i]=Math.max(max[i],p[i]);}
  if(!meshes.length)throw Error('模型没有 poly_mesh');let center=min.map((v,i)=>(v+max[i])/2),radius=Math.hypot(...min.map((v,i)=>(max[i]-v)/2));if(!radius)throw Error('模型尺寸无效');
  let packed=[];for(const m of meshes)for(const tri of m.polys){if(tri.length!==3)continue;for(const v of tri){let p=m.positions[v[0]],n=m.normals[v[1]],uv=m.uvs[v[2]];packed.push(...p.map((x,i)=>(x-center[i])/radius),...n,...uv);}}
  let gl=this.gl;gl.bindBuffer(gl.ARRAY_BUFFER,this.buffer);gl.bufferData(gl.ARRAY_BUFFER,new Float32Array(packed),gl.STATIC_DRAW);this.count=packed.length/8;this.loaded=true;this.message.textContent='';this.reset();await this.setTexture(texture,false,gen);return{triangles:this.count/3,meshes:meshes.length};
 }
 async setTexture(url,channels,gen=this.generation){if(!this.gl)return;const img=new Image();img.src=url;await img.decode();if(gen!==this.generation)return;let gl=this.gl;gl.bindTexture(gl.TEXTURE_2D,this.texture);gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL,true);gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,gl.RGBA,gl.UNSIGNED_BYTE,img);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MIN_FILTER,gl.LINEAR);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MAG_FILTER,gl.LINEAR);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_WRAP_S,gl.CLAMP_TO_EDGE);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_WRAP_T,gl.CLAMP_TO_EDGE);this.channels=channels;this.draw();}
 draw(){const gl=this.gl;if(!gl)return;const c=this.canvas;const w=Math.max(1,c.clientWidth),h=Math.max(1,c.clientHeight);const d=Math.min(devicePixelRatio,2);if(c.width!==Math.round(w*d)||c.height!==Math.round(h*d)){c.width=Math.round(w*d);c.height=Math.round(h*d);}gl.viewport(0,0,c.width,c.height);gl.clearColor(.08,.11,.15,1);gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);if(!this.loaded)return;
  gl.enable(gl.DEPTH_TEST);gl.disable(gl.CULL_FACE);gl.useProgram(this.program);let perspective=new Float32Array([1.9*h/w,0,0,0,0,1.9,0,0,0,0,-1.002,-1,0,0,-.1001,0]);let move=ident();move[14]=-this.zoom;
  let x=ident(),y=ident();x[5]=x[10]=Math.cos(this.pitch);x[6]=Math.sin(this.pitch);x[9]=-x[6];y[0]=y[10]=Math.cos(this.yaw);y[8]=Math.sin(this.yaw);y[2]=-y[8];gl.uniformMatrix4fv(gl.getUniformLocation(this.program,'mvp'),false,mul(perspective,mul(move,mul(x,y))));gl.uniform1i(gl.getUniformLocation(this.program,'channels'),this.channels?1:0);gl.activeTexture(gl.TEXTURE0);gl.bindTexture(gl.TEXTURE_2D,this.texture);gl.uniform1i(gl.getUniformLocation(this.program,'atlas'),0);gl.bindBuffer(gl.ARRAY_BUFFER,this.buffer);
  for(const [name,size,offset] of [['p',3,0],['n',3,12],['uv',2,24]]){let a=gl.getAttribLocation(this.program,name);gl.enableVertexAttribArray(a);gl.vertexAttribPointer(a,size,gl.FLOAT,false,32,offset);}gl.drawArrays(gl.TRIANGLES,0,this.count);
 }
}
