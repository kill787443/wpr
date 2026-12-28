#version 150
in vec3 Position;
uniform mat4 ModelViewMat; uniform mat4 ProjMat; uniform vec3 CamPos; uniform vec3 BlockPos;
out vec3 worldPos;
void main(){ worldPos = CamPos + Position; gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0); }
