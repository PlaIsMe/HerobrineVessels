#version 150
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 ViewRotation;
uniform vec3 FireOrigin;
uniform float Mirror;
uniform float FireHeight;
uniform float Glow;
uniform float SceneTime;
uniform float FirePhase;
out vec3 localPosition;
out vec2 texCoord;
void main() {
    vec3 p=Position;
    float sway=sin(p.y*3.14159265)*.018;
    p.x+=sin(SceneTime*2.1+FirePhase+p.y*7.0)*sway;
    p.z+=cos(SceneTime*1.7+FirePhase+p.y*6.0)*sway;
    localPosition=Glow>.5 ? (p-vec3(.5,0.0,.5))*vec3(1.10,1.015,1.10)+vec3(.5,0.0,.5) : p;
    texCoord=UV0;
    vec3 world=FireOrigin+localPosition*vec3(1.0,FireHeight*(Mirror>.5?-1.0:1.0),1.0);
    gl_Position=ProjMat*ModelViewMat*ViewRotation*vec4(world,1.0);
    if (Mirror>.5) {
        vec3 floorPoint=world*((FireOrigin.y+.008)/min(-.0001,world.y));
        vec4 floorClip=ProjMat*ModelViewMat*ViewRotation*vec4(floorPoint,1.0);
        gl_Position.z=floorClip.z/floorClip.w*gl_Position.w;
    }
}
