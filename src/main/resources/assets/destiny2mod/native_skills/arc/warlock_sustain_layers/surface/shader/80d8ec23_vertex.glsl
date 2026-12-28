#version 430
uniform vec4 C_cb0[112];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[7];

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,vec4 v16,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=fma((v12).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r1.xyz=nativeValue1.xyz;
vec4 nativeValue2=((r1).xyzx)*((v6).xxxx);r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r1).xyzx)*((v4).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=fma((v6).wwww,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v4).wwww);r1.w=nativeValue4.w;
vec4 nativeValue5=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue5.w;
vec4 nativeAngle6=(r1).wwww;
vec4 nativeValue6=sin(nativeAngle6);r2.x=nativeValue6.x;
vec4 nativeValue7=cos(nativeAngle6);r3.x=nativeValue7.x;
vec4 nativeValue8=((r1).xyzx)*((r3).xxxx);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((v3).xyzx).xyz,((v3).xyzx).xyz));r1.w=nativeValue9.w;
vec4 nativeValue10=inversesqrt((r1).wwww);r1.w=nativeValue10.w;
vec4 nativeValue11=((r1).wwww)*((v3).xxyz);r2.yzw=nativeValue11.yzw;
vec4 nativeValue12=((r2).yzwy)*((r2).xxxx);r2.xyz=nativeValue12.xyz;
vec4 nativeValue13=((r1).zzxy)*(-((r2).yyzx));r3.yzw=nativeValue13.yzw;
vec4 nativeValue14=fma((r1).yzxy,-((r2).zxyz),-((r3).yzwy));r4.xyz=nativeValue14.xyz;
vec4 nativeValue15=vec4(dot(((r1).xyzx).xyz,(-((r2).xyzx)).xyz));r1.x=nativeValue15.x;
vec4 nativeValue16=-((r1).xxxx);r4.w=nativeValue16.w;
vec4 nativeValue17=((r0).xyzw)+((r4).xyzw);r0.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).yzxy)*((r2).zxyz);r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r2).yzxy,(r0).zxyz,-((r1).xyzx));r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r3).xxxx,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r0).wwww,(r2).xyzx,(r0).xyzx);r0.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r0).xyzx)+((v2).xyzx);r0.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb1[0]).xyxz,(r0).xxxx,(r1).xyxz);r0.xyw=nativeValue24.xyw;
vec4 nativeValue25=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=fma((C_cb12[0]).xyzw,(r0).xxxx,(r1).xyzw);r1.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((C_cb12[2]).xyzw,(r0).zzzz,(r1).xyzw);r1.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r1).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=(r0).wwww;o0.w=nativeValue32.w;
vec4 nativeValue33=((C_cb0[1]).zzzz)*((C_cb0[111]).xxxx);r1.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r1.y=nativeValue34.y;
vec4 nativeValue35=mix((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r1.x=nativeValue35.x;
vec4 nativeValue36=(r1).xxxx;o0.z=nativeValue36.z;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue37.x;
vec4 nativeValue38=fma((v13).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue38.xy;
vec4 nativeValue39=(-((r2).yyzx))*((v14).zzxy);r1.yzw=nativeValue39.yzw;
vec4 nativeValue40=fma((v14).yzxy,-((r2).zxyz),-((r1).yzwy));r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=(v14).xyzx;r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue42.w;
vec4 nativeValue43=vec4(dot(((v14).xyzx).xyz,(-((r2).xyzx)).xyz));r1.y=nativeValue43.y;
vec4 nativeValue44=-((r1).yyyy);r4.w=nativeValue44.w;
vec4 nativeValue45=fma((r3).xxxx,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r2).zzxy)*((r4).yyzx);r1.yzw=nativeValue46.yzw;
vec4 nativeValue47=fma((r2).yyzx,(r4).zzxy,-((r1).yyzw));r1.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((r3).xxxx,(r4).xxyz,(r1).yyzw);r1.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma((r4).wwww,(r2).xxyz,(r1).yyzw);r1.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r1).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((C_cb1[0]).xyzx,(r1).yyyy,(r2).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((C_cb1[2]).xyzx,(r1).wwww,(r2).xyzx);o1.xyz=nativeValue52.xyz;
vec4 nativeValue53=(v6).yyyy;o1.w=nativeValue53.w;
vec4 nativeValue54=(v0).xyzw;o3.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=(v5).xyzx;o4.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.w=nativeValue56.w;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.xyz=nativeValue57.xyz;
vec4 nativeValue58=(v6).xxxx;o5.w=nativeValue58.w;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan((v6).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.y=nativeValue59.y;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r1.x=nativeValue60.x;
vec4 nativeValue61=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o6.xyzw=nativeValue61.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 v16;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v12.xyz=(Attribute_POSITION0).xyz;v13.xy=(Attribute_POSITION1).xy;v14.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,v16,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD6.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
