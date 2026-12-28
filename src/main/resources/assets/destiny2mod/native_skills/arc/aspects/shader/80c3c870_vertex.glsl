#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[7];
uniform sampler3D C_t3_s1;
uniform sampler2D C_t2_s1;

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=fma((v8).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r1.xyz=nativeValue1.xyz;
vec4 nativeValue2=((r1).xyzx)*((C_cb0[15]).zzzz);r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=fma((v6).zzzz,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v1).wwww);r1.w=nativeValue3.w;
vec4 nativeValue4=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue4.w;
vec4 nativeAngle5=(r1).wwww;
vec4 nativeValue5=sin(nativeAngle5);r2.x=nativeValue5.x;
vec4 nativeValue6=cos(nativeAngle5);r3.x=nativeValue6.x;
vec4 nativeValue7=((r1).xyzx)*((r3).xxxx);r0.xyz=nativeValue7.xyz;
vec4 nativeValue8=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=((r1).yzxx)*(-((r2).zxzx));r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=fma(-((r1).zxyz),-((r2).zzxz),(r4).xyzx);r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=-((r4).wwww);r1.w=nativeValue11.w;
vec4 nativeValue12=((r0).xyzw)+((r1).xyzw);r0.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=((r0).yzxy)*((r2).zxzz);r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r2).zzxz,(r0).zxyz,-((r1).xyzx));r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((r3).xxxx,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((r0).wwww,(r2).xzzx,(r0).xyzx);r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).xyzx)+((v1).xyzx);r0.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((C_cb1[0]).xyxz,(r0).xxxx,(r1).xyxz);r0.xyw=nativeValue19.xyw;
vec4 nativeValue20=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=vec4(dot(((C_cb1[0]).xyzx).xyz,((r0).xyzx).xyz));r1.x=nativeValue21.x;
vec4 nativeValue22=vec4(dot(((C_cb1[1]).xyzx).xyz,((r0).xyzx).xyz));r1.y=nativeValue22.y;
vec4 nativeValue23=vec4(dot(((C_cb1[2]).xyzx).xyz,((r0).xyzx).xyz));r1.z=nativeValue23.z;
vec4 nativeValue24=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r1).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),(C_cb0[9]).xxyz);r3.yzw=nativeValue25.yzw;
vec4 nativeValue26=(r1).xyzx;o7.xyz=nativeValue26.xyz;
vec4 nativeValue27=textureLod(C_t3_s1,((r3).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.w=nativeValue28.w;
vec4 nativeValue29=fma((v9).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);r1.xy=nativeValue29.xy;
vec4 nativeValue30=vec4(dot(((C_cb0[12]).xyxx).xy,((r1).xyxx).xy));r1.w=nativeValue30.w;
vec4 nativeValue31=((r1).wwww)+((C_cb0[12]).zzzz);r4.x=nativeValue31.x;
vec4 nativeValue32=vec4(dot(((C_cb0[11]).xyxx).xy,((r1).xyxx).xy));r1.w=nativeValue32.w;
vec4 nativeValue33=((r1).wwww)+((C_cb0[11]).zzzz);r4.y=nativeValue33.y;
vec4 nativeValue34=textureLod(C_t2_s1,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r1.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)*((r1).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=((r1).yxyx)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r4.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=fma((r1).xyxy,uintBitsToFloat(uvec4(0x3fe5feb7u,0x40170b3du,0x4183d63bu,0x408ab12du)),(r4).xyzw);r4.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=fract((r4).xyzw);r4.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r4).xyzw)*((r4).xyzw);r4.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=vec4(dot(((r4).xyzw).xyzw,(uintBitsToFloat(uvec4(0x437b0000u,0x437b0000u,0x437b0000u,0x437b0000u))).xyzw));r1.w=nativeValue40.w;
vec4 nativeValue41=fract((r1).wwww);r1.w=nativeValue41.w;
vec4 nativeValue42=fma((r1).wwww,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)));r1.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)*((r1).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)*((v2).yyyy);r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)*(uintBitsToFloat(uvec4(0x3dba5e35u,0x3dba5e35u,0x3dba5e35u,0x3dba5e35u)));r0.w=nativeValue45.w;
vec4 nativeValue46=(v10).xyzx;r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue47.w;
vec4 nativeValue48=(-((r2).zxzx))*((v10).yzxx);r5.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma(-((v10).zxyz),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=-((r5).wwww);r6.w=nativeValue50.w;
vec4 nativeValue51=fma((r3).xxxx,(r4).xyzw,(r6).xyzw);r4.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r2).zzxz)*((r4).yyzx);r3.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((r2).zzzx,(r4).zzxy,-((r3).yyzw));r3.yzw=nativeValue53.yzw;
vec4 nativeValue54=fma((r3).xxxx,(r4).xyzx,(r3).yzwy);r3.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r4).wwww,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((C_cb1[0]).xyxz,(r2).xxxx,(r3).xyxz);r2.xyw=nativeValue57.xyw;
vec4 nativeValue58=fma((C_cb1[2]).xyzx,(r2).zzzz,(r2).xywx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r0).wwww,(r2).xyzx,(r0).xyzx);r0.xyz=nativeValue59.xyz;
vec4 nativeValue60=(r2).xyzx;o1.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r0).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((C_cb12[0]).xyzw,(r0).xxxx,(r2).xyzw);r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((C_cb12[2]).xyzw,(r0).zzzz,(r2).xyzw);r2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r2).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(r0).wwww;o0.w=nativeValue66.w;
vec4 nativeValue67=((C_cb0[10]).wwww)*((C_cb0[123]).xxxx);r1.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r2.x=nativeValue68.x;
vec4 nativeValue69=mix((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r1.z=nativeValue69.z;
vec4 nativeValue70=(r1).xyzx;o0.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue71.x;
vec4 nativeValue72=(v6).yyyy;o1.w=nativeValue72.w;
vec4 nativeValue73=(v2).yzwy;o3.xyz=nativeValue73.xyz;
vec4 nativeValue74=(v3).xxxx;o3.w=nativeValue74.w;
vec4 nativeValue75=(v3).yzwy;o4.xyz=nativeValue75.xyz;
vec4 nativeValue76=(v4).xxxx;o4.w=nativeValue76.w;
vec4 nativeValue77=(v4).yzwy;o5.xyz=nativeValue77.xyz;
vec4 nativeValue78=(v5).xxxx;o5.w=nativeValue78.w;
vec4 nativeValue79=(v5).yzwy;o6.xyz=nativeValue79.xyz;
vec4 nativeValue80=(v6).xxxx;o6.w=nativeValue80.w;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan((C_cb0[15]).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.y=nativeValue81.y;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r1.x=nativeValue82.x;
vec4 nativeValue83=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o8.xyzw=nativeValue83.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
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
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD23;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v8.xyz=(Attribute_POSITION0).xyz;v9.xy=(Attribute_POSITION1).xy;v10.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0,o1,o2,o3,o4,o5,o6,o7,o8);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD7.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD23.xyz=o7.xyz;gl_Position=vec4(o8.x,-o8.y,2.0*o8.z-o8.w,o8.w);}
