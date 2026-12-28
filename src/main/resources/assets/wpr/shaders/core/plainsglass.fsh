#version 150
// config
#define GRASS_TINT vec3(125., 200., 75.) / 255.0
#define SKY_HORIZON vec3(180., 215., 255.) / 255.0
#define SKY_TOP vec3(140., 190., 255.) / 255.0
#define FOG_DISTANCE 30.0
#define SUN_DIR normalize(vec3(0.5, 0.6, 0.3))

uniform sampler2D Sampler0;
uniform vec3 CamPos;
uniform float GroundY;
in vec3 worldPos;
out vec4 fragColor;

void main() {
    vec3 dir = normalize(worldPos - CamPos);
    vec3 col;
    if (dir.y < 0.0) {
        // ray hits the virtual grass plane
        float t = (GroundY - worldPos.y) / dir.y;
        vec3 hit = worldPos + dir * t;
        vec3 grass = texture(Sampler0, fract(hit.xz)).rgb * GRASS_TINT;
        float fog = clamp(t / FOG_DISTANCE, 0.0, 1.0);
        col = mix(grass, SKY_HORIZON, fog * fog);
    } else {
        col = mix(SKY_HORIZON, SKY_TOP, clamp(dir.y * 2.0 + 0.15, 0.0, 1.0));
    }
    fragColor = vec4(col, 1.0);
}
