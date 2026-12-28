#version 150
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform sampler2D Sampler0;
uniform vec3 WardSheet;
in vec3 Position;
in vec2 UV0;
in vec4 Color;
out vec2 corner;
flat out vec3 center;
flat out vec2 radii;
flat out vec4 state;
flat out vec3 tone;
flat out vec3 shadow;
flat out vec4 limits;
flat out vec4 power;
vec3 table(int row,float t){
    return texelFetch(Sampler0,ivec2(WardSheet.xy)+ivec2(768+int(t*255.+.5),768+row),0).rgb;
}
void main(){
    int kind=int(Color.r*255.+.5);
    state=vec4(float(kind),Color.gba);
    center=(ModelViewMat*vec4(Position,1.)).xyz;
    radii=abs(UV0);
    corner=sign(UV0);
    gl_Position=ProjMat*vec4(center+vec3(UV0,0.),1.);
    limits=vec4(0.);
    power=vec4(1.);
    tone=vec3(1.);
    shadow=vec3(0.);
    if(kind>=17){
        corner=UV0;
        gl_Position=ProjMat*vec4(center,1.);
    }else if(kind<=3){
        float row=float(kind-1)/255.;
        tone=table(23,row);
        shadow=table(24,row);
        vec3 life=table(16,state.z);
        vec3 energy=table(17,state.z);
        vec3 impact=table(18,state.y);
        limits=vec4(life.x,impact.x*5.-4.,life.y*8.,-impact.y*100.);
        power=vec4(life.z,energy.x*75.,impact.z*table(19,state.w).x,energy.y*7.);
    }else if(kind==4){
        vec3 a=table(20,state.w);
        vec3 b=table(21,state.w);
        limits=vec4(-a.x*8.,a.y*8.,a.z*8.,-table(25,state.w).x*2.);
        power=vec4(b.x*20.,1.-b.y*20.,b.z*10.,1.);
        tone=table(22,fract(WardSheet.z*.8))*.2;
    }else if(kind>=7&&kind<=12){
        tone=table(23,float((kind-7)%3)/255.);
        if(kind<10){
            vec2 angle=state.zw*6.2831853;
            limits=vec4(cos(angle),sin(angle));
        }
    }
    if((kind>=10&&kind<=12)||kind==14||kind==15){
        int row=kind==14?29:kind==15?28:state.z>.5?26:27;
        vec3 envelope=table(row,state.y);
        power.x=envelope.y*envelope.z;
        radii*=envelope.x;
        gl_Position=ProjMat*vec4(center+vec3(corner*radii,0.),1.);
    }
}