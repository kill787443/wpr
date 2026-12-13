#version 150

uniform sampler2D DiffuseSampler;
uniform float Time;

in vec2 texCoord;
out vec4 fragColor;

const float SATURATION = 1.5;
const float NOISE_STRENGTH = 0.04;

float random(vec2 coords) {
    return fract(sin(dot(coords.xy, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec4 baseColor = texture(DiffuseSampler, texCoord);

    float luminance = dot(baseColor.rgb, vec3(0.2126, 0.7152, 0.0722));
    vec3 saturatedColor = mix(vec3(luminance), baseColor.rgb, SATURATION);

    float grain = (random(texCoord + Time) - 0.5) * NOISE_STRENGTH;
    vec3 finalColor = clamp(saturatedColor + vec3(grain), 0.0, 1.0);

    fragColor = vec4(finalColor, baseColor.a);
}
