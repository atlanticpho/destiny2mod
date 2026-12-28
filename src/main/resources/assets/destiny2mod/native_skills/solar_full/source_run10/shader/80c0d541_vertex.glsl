#version 430
uniform vec4 C_cb0[15];
uniform vec4 C_cb12[6];

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}
uint sourceFtou(float a){if(isnan(a)||a<=0.0)return 0u;if(a>=4294967296.0)return 0xffffffffu;return uint(a);}
uvec4 sourceFtou(vec4 a){return uvec4(sourceFtou(a.x),sourceFtou(a.y),sourceFtou(a.z),sourceFtou(a.w));}
uint sourceUdiv(uint a,uint b){return b==0u?0xffffffffu:a/b;}
uint sourceUrem(uint a,uint b){return b==0u?0xffffffffu:a%b;}
uvec4 sourceUdiv(uvec4 a,uvec4 b){return uvec4(sourceUdiv(a.x,b.x),sourceUdiv(a.y,b.y),sourceUdiv(a.z,b.z),sourceUdiv(a.w,b.w));}
uvec4 sourceUrem(uvec4 a,uvec4 b){return uvec4(sourceUrem(a.x,b.x),sourceUrem(a.y,b.y),sourceUrem(a.z,b.z),sourceUrem(a.w,b.w));}
uint sourceBfi(uint width,uint offset,uint insertValue,uint original){width&=31u;offset&=31u;uint mask=width==0u?0u:((1u<<width)-1u)<<offset;return (original&~mask)|((insertValue<<offset)&mask);}
uvec4 sourceBfi(uvec4 w,uvec4 o,uvec4 i,uvec4 b){return uvec4(sourceBfi(w.x,o.x,i.x,b.x),sourceBfi(w.y,o.y,i.y,b.y),sourceBfi(w.z,o.z,i.z,b.z),sourceBfi(w.w,o.w,i.w,b.w));}

void d2SourceVertex(vec4 v0,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=((v0).yyyy)*((C_cb0[14]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)*((C_cb12[5]).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=((v0).xxxx)*((C_cb0[13]).xxxx);r0.w=nativeValue2.w;
vec4 nativeValue3=fma((C_cb12[4]).xyzx,(r0).wwww,(r0).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=((r0).xyzx)+((C_cb0[5]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=((r0).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue5.xyzw;
vec4 nativeValue6=fma((C_cb12[0]).xyzw,(r0).xxxx,(r1).xyzw);r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=fma((C_cb12[2]).xyzw,(r0).zzzz,(r1).xyzw);r0.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=((r0).xyzw)+((C_cb12[3]).xyzw);o0.xyzw=nativeValue8.xyzw;
return;
}

in vec4 Attribute_POSITION0;
void main(){vec4 v0;vec4 o0;v0.xyz=(Attribute_POSITION0).xyz;d2SourceVertex(v0,o0);gl_Position=vec4(o0.x,-o0.y,2.0*o0.z-o0.w,o0.w);}
