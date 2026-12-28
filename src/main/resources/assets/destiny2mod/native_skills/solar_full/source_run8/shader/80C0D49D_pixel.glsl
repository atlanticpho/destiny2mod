#version 430
uniform vec4 C_cb0[40];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t5_s2;
uniform sampler2D C_t6_s3;

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}

void d2SourcePixel(vec4 v0,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v0).xyxx)*((C_cb0[6]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r1.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=fma((v0).xxxy,(C_cb0[6]).zzzw,-((C_cb0[33]).xxxy));r0.zw=nativeValue2.zw;
vec4 nativeValue3=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue3.zw;
vec4 nativeValue4=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue4.z;
vec4 nativeValue5=sqrt((r0).zzzz);r0.z=nativeValue5.z;
vec4 nativeValue6=((r0).zzzz)+(-((C_cb0[26]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=sourceSat(((r0).zzzz)*((C_cb0[28]).xxxx));r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue8.z;
vec4 nativeValue9=texture(C_t5_s2,((r0).xyxx).xy).yzwx;r0.w=nativeValue9.w;
vec4 nativeValue10=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[0]).yyyy);r2.x=nativeValue10.x;
vec4 nativeValue11=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue11.w;
vec4 nativeValue12=((r0).wwww)+(-((C_cb0[0]).xxxx));r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)*((r2).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).xyxx)*((C_cb0[32]).xyxx);r2.xy=nativeValue14.xy;
vec4 nativeValue15=((r2).yyyy)*((C_cb0[20]).xxyw);r2.yzw=nativeValue15.yzw;
vec4 nativeValue16=fma((C_cb0[19]).xywx,(r2).xxxx,(r2).yzwy);r2.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[21]).xywx,(r0).wwww,(r2).xyzx);r2.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r2).xyzx)+((C_cb0[22]).xywx);r2.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r2).xyxx)/((r2).zzzz);r2.xy=nativeValue19.xy;
vec4 nativeValue20=((r2).xyxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue20.xy;
vec4 nativeValue21=fma((r2).xyxx,(C_cb0[32]).zwzz,-((r0).xyxx));r2.xy=nativeValue21.xy;
vec4 nativeValue22=((r2).xyxx)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue22.xy;
vec4 nativeValue23=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r0.w=nativeValue23.w;
vec4 nativeValue24=sqrt((r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=sourceMin((r0).wwww,(C_cb0[25]).xxxx);r2.z=nativeValue25.z;
vec4 nativeValue26=(-((C_cb0[24]).xxxx))+((C_cb0[29]).xxxx);r2.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).zzzz,(r2).wwww,(C_cb0[24]).xxxx);r3.z=nativeValue27.z;
vec4 nativeValue28=((r2).zzzz)*((r3).zzzz);r4.z=nativeValue28.z;
vec4 nativeValue29=((r0).wwww)+(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue29.z;
vec4 nativeValue30=((r4).zzzz)/((r0).zzzz);r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*((r2).xyxx);r4.xy=nativeValue31.xy;
vec4 nativeValue32=fma(-((v0).xyxx),(C_cb0[6]).zwzz,(C_cb0[2]).xyxx);r2.xy=nativeValue32.xy;
vec4 nativeValue33=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r0.z=nativeValue33.z;
vec4 nativeValue34=sqrt((r0).zzzz);r2.z=nativeValue34.z;
vec4 nativeValue35=((r2).zzzz)+(-((C_cb0[3]).xxxx));r2.z=nativeValue35.z;
vec4 nativeValue36=sourceSat(((r2).zzzz)/((C_cb0[3]).xxxx));r2.z=nativeValue36.z;
vec4 nativeValue37=(-((r2).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue37.z;
vec4 nativeValue38=((r2).zzzz)*((C_cb0[5]).xxxx);r2.z=nativeValue38.z;
vec4 nativeValue39=inversesqrt((r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=((r0).zzzz)*((r2).xyxx);r3.xy=nativeValue40.xy;
vec4 nativeValue41=fma((r2).zzzz,(r3).xyzx,-((r4).xyzx));r2.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((C_cb0[4]).xxxx,(r2).xyzx,(r4).xyzx);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[4]).xxxx);r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).wwww)*(uintBitsToFloat(uvec4(0x43f9ffffu,0x43f9ffffu,0x43f9ffffu,0x43f9ffffu)));r0.w=nativeValue44.w;
vec4 nativeValue45=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue45.w;
vec4 nativeValue46=sourceSat((-((r0).wwww))+((r0).zzzz));r0.z=nativeValue46.z;
vec4 nativeValue47=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u))))*0xffffffffu);r0.w=nativeValue47.w;
vec4 nativeValue48=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.w=nativeValue48.w;
vec4 nativeValue49=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r2).zzzz)*(uintBitsToFloat(uvec4(0x43480000u,0x43480000u,0x43480000u,0x43480000u)));r3.x=nativeValue50.x;
vec4 nativeValue51=(r0).xxxy;r2.zw=nativeValue51.zw;
vec4 nativeValue52=(r1).xyzw;r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue53.w;
for(;;){
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt((r0).wwww),floatBitsToInt(uintBitsToFloat(uvec4(0x0000000au,0x0000000au,0x0000000au,0x0000000au)))))*0xffffffffu);r3.y=nativeValue54.y;
if(floatBitsToUint((r3).yyyy).x!=0u)break;
vec4 nativeValue55=fma((r2).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3dcccccdu,0x3dcccccdu)),(r2).zzzw);r2.zw=nativeValue55.zw;
vec4 nativeValue56=texture(C_t4_s1,((r2).zwzz).xy).xyzw;r5.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=sourceMax((r0).zzzz,(r5).wwww);r6.w=nativeValue57.w;
vec4 nativeValue58=((r5).xyzx)*((r6).wwww);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r6).xyzw)+((r4).xyzw);r4.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.w=nativeValue60.w;
}
vec4 nativeValue61=uintBitsToFloat(uvec4(equal((r4).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue61.x;
vec4 nativeValue62=mix((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.x=nativeValue62.x;
vec4 nativeValue63=((r4).xxyz)/((r0).xxxx);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3dba2e8cu,0x3dba2e8cu,0x3dba2e8cu,0x3dba2e8cu)));r0.x=nativeValue64.x;
vec4 nativeValue65=sourceSat((r3).xxxx);r3.x=nativeValue65.x;
vec4 nativeValue66=((r0).xxxx)*((r3).xxxx);r1.x=nativeValue66.x;
vec4 nativeValue67=((r0).yzwy)*((r1).xxxx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma(-((r0).xxxx),(r3).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue68.w;
vec4 nativeValue69=((r1).xyzw)*((C_cb0[34]).xyzw);r0.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((v0).xyxy,(C_cb0[36]).zwzw,(C_cb0[38]).wywz);r1.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=texture(C_t6_s3,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=texture(C_t6_s3,((r1).zwzz).xy).xyzw;r1.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r1).xyzw)*((C_cb0[37]).yyyy);r1.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((C_cb0[37]).xxxx,(r2).xyzw,(r1).xyzw);r1.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((v0).xyxx,(C_cb0[36]).zwzz,(C_cb0[39]).wxww);r2.xy=nativeValue75.xy;
vec4 nativeValue76=texture(C_t6_s3,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((C_cb0[37]).xxxx,(r2).xyzw,(r1).xyzw);r1.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((r1).wwww,(r0).xyzx,(r1).xyzx);o0.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r0).wwww)*((r1).wwww);o0.w=nativeValue79.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 o0;d2SourcePixel(gl_FragCoord,o0);Native_SV_TARGET0=o0;}
