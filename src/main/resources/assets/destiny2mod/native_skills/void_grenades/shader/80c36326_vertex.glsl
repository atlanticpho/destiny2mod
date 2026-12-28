#version 430
uniform vec4 C_cb0[136];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v3).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v3).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v3).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=((v4).wwww)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.z=nativeValue8.z;
vec4 nativeValue9=fract((r0).zzzz);r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((C_cb0[101]).xxxx);r0.w=nativeValue10.w;
vec4 nativeValue11=(-((r0).zzzz))+((C_cb0[107]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.z=nativeValue13.z;
vec4 nativeValue14=fma(-((r0).wwww),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf400000u,0xbf400000u,0xbf400000u,0xbf400000u)));r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),(r0).wwww);r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(sourceMin((r0).yyyy,(r0).xxxx));r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)*((C_cb0[9]).yyyy);r0.x=nativeValue18.x;
vec4 nativeValue19=((r0).xxxx)*((C_cb0[135]).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r0.y=nativeValue20.y;
vec4 nativeValue21=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue21.x;
vec4 nativeValue22=(r0).xxxx;o0.z=nativeValue22.z;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue23.w;
vec4 nativeValue24=fma((v10).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r0).yyzw)*((v4).xxyz);r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r0).yyzw)+((r0).yyzw);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((v3).wwww)+(uintBitsToFloat(uvec4(0x3fc90625u,0x3fc90625u,0x3fc90625u,0x3fc90625u)));r2.x=nativeValue27.x;
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue28.x;
vec4 nativeAngle29=(r2).xxxx;
vec4 nativeValue29=sin(nativeAngle29);r2.x=nativeValue29.x;
vec4 nativeValue30=cos(nativeAngle29);r3.x=nativeValue30.x;
vec4 nativeValue31=((r0).yzwy)*((r3).xxxx);r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r2).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).zwyz)*(-((r2).zzyy));r4.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=fma(-((r0).wyzw),-((r2).yzzy),(r4).xyzx);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=-((r4).wwww);r5.w=nativeValue35.w;
vec4 nativeValue36=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r1).yyzx)*((r2).zzzy);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((r2).yyzz,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r3).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=fma((r1).wwww,(r2).zzyz,(r0).yyzw);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r0).yyzw)+((v3).xxyz);r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb1[2]).xxyz,(r0).wwww,(r1).xxyz);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).zzzz)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((C_cb12[0]).xyzw,(r0).yyyy,(r1).xyzw);r1.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=fma((C_cb12[2]).xyzw,(r0).wwww,(r1).xyzw);r1.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=(-((r0).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r1).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=(r1).wwww;o0.w=nativeValue51.w;
vec4 nativeValue52=fma((v11).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue52.xy;
vec4 nativeValue53=(v12).xyzx;r4.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue54.w;
vec4 nativeValue55=(-((r2).zzyy))*((v12).yzxy);r5.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma(-((v12).zxyz),-((r2).yzzy),(r5).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=-((r5).wwww);r6.w=nativeValue57.w;
vec4 nativeValue58=fma((r3).xxxx,(r4).xyzw,(r6).xyzw);r4.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r2).zzzy)*((r4).yyzx);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r2).yyzz,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r3).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=fma((r4).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue65.xyz;
vec4 nativeValue66=(v0).xyzw;o3.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(v1).xyzw;o4.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=(v5).xyzw;o5.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(v6).xyzw;o6.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=(v7).xyzw;o7.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=(v8).xyxx;o8.xy=nativeValue71.xy;
vec4 nativeValue72=((v7).wwww)+((v8).xxxx);r0.y=nativeValue72.y;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))))*0xffffffffu);r0.xy=nativeValue73.xy;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue74.x;
vec4 nativeValue75=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o9.xyzw=nativeValue75.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
in vec4 Attribute_TEXCOORD7;
in vec4 Attribute_TEXCOORD8;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD8;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v10.xyz=(Attribute_POSITION0).xyz;v11.xy=(Attribute_POSITION1).xy;v12.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xy=o8.xy;gl_Position=vec4(o9.x,-o9.y,2.0*o9.z-o9.w,o9.w);}
