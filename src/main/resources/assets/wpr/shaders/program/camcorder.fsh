#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 OutSize;
uniform float Time;

in vec2 texCoord;
out vec4 fragColor;

// jpeg dct math thing

const float BLOCK_PIXELS = 8.0;  // jpeg block size on screen (real jpeg: 8)
const float QUANT_SCALE = 2.0;    // quant multiplier
const float CHROMA_LEVELS = 40.0;  // color quant

// standard jpeg luminance quant table
const float QTABLE[64] = float[64](
    16.0, 11.0, 10.0, 16.0, 24.0, 40.0, 51.0, 61.0,
    12.0, 12.0, 14.0, 19.0, 26.0, 58.0, 60.0, 55.0,
    14.0, 13.0, 16.0, 24.0, 40.0, 57.0, 69.0, 56.0,
    14.0, 17.0, 22.0, 29.0, 51.0, 87.0, 80.0, 62.0,
    18.0, 22.0, 37.0, 56.0, 68.0, 109.0, 103.0, 77.0,
    24.0, 35.0, 55.0, 64.0, 81.0, 104.0, 113.0, 92.0,
    49.0, 64.0, 78.0, 87.0, 103.0, 121.0, 120.0, 101.0,
    72.0, 92.0, 95.0, 98.0, 112.0, 100.0, 103.0, 99.0
);

const float PI = 3.14159265359;

float dctBasis(int i, int u) {
    return cos((2.0 * float(i) + 1.0) * float(u) * PI / 16.0);
}

float alpha(int u) {
    return u == 0 ? 0.70710678 : 1.0;
}

vec3 rgb2ycbcr(vec3 c) {
    return vec3(
        dot(c, vec3(0.299, 0.587, 0.114)),
        dot(c, vec3(-0.168736, -0.331264, 0.5)) + 0.5,
        dot(c, vec3(0.5, -0.418688, -0.081312)) + 0.5
    );
}

vec3 ycbcr2rgb(vec3 c) {
    float cb = c.y - 0.5;
    float cr = c.z - 0.5;
    return vec3(
        c.x + 1.402 * cr,
        c.x - 0.344136 * cb - 0.714136 * cr,
        c.x + 1.772 * cb
    );
}

vec3 jpegColor(vec2 tc) {
    vec2 pixel = tc * OutSize;
    float step = BLOCK_PIXELS / 8.0;
    vec2 blockOrigin = floor(pixel / BLOCK_PIXELS) * BLOCK_PIXELS;
    ivec2 local = ivec2(floor((pixel - blockOrigin) / step));
    local = clamp(local, ivec2(0), ivec2(7));

    float samples[64];
    for (int y = 0; y < 8; y++) {
        for (int x = 0; x < 8; x++) {
            vec2 samplePos = blockOrigin + (vec2(float(x), float(y)) + 0.5) * step;
            vec3 c = texture(DiffuseSampler, samplePos / OutSize).rgb;
            samples[y * 8 + x] = dot(c, vec3(0.299, 0.587, 0.114)) * 255.0 - 128.0;
        }
    }

    float luma = 0.0;
    for (int v = 0; v < 8; v++) {
        for (int u = 0; u < 8; u++) {
            float coeff = 0.0;
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 8; x++) {
                    coeff += samples[y * 8 + x] * dctBasis(x, u) * dctBasis(y, v);
                }
            }
            coeff *= alpha(u) * alpha(v) * 0.25;

            float q = QTABLE[v * 8 + u] * QUANT_SCALE;
            coeff = floor(coeff / q + 0.5) * q;

            luma += alpha(u) * alpha(v) * 0.25 * coeff * dctBasis(local.x, u) * dctBasis(local.y, v);
        }
    }
    luma = (luma + 128.0) / 255.0;

    vec2 blockCenter = (blockOrigin + BLOCK_PIXELS * 0.5) / OutSize;
    vec3 chroma = rgb2ycbcr(texture(DiffuseSampler, blockCenter).rgb);
    chroma.y = floor((chroma.y - 0.5) * CHROMA_LEVELS + 0.5) / CHROMA_LEVELS + 0.5;
    chroma.z = floor((chroma.z - 0.5) * CHROMA_LEVELS + 0.5) / CHROMA_LEVELS + 0.5;

    vec3 color = ycbcr2rgb(vec3(luma, chroma.yz));
    return clamp(color, 0.0, 1.0);
}

#define DISTORTION 0.05
#define VIGNETTE 0.45
#define GRAIN 0.05
#define INTERLACE 0.06
#define SATURATION 0.85
#define PIXELATE 640.0
#define BLEED 0.002

float hash(vec2 p){ return fract(sin(dot(p, vec2(127.1,311.7))) * 43758.5453); }

void main(){
    vec2 uv = floor(texCoord * PIXELATE) / PIXELATE - 0.5;
    uv *= 1.0 + DISTORTION * dot(uv, uv) * 4.0;   // barrel distortion
    uv += 0.5;
    if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) { fragColor = vec4(0,0,0,1); return; }

    vec2 dir = uv - 0.5;
    vec3 col = jpegColor(uv);

    float gray = dot(col, vec3(0.299, 0.587, 0.114));
    col = mix(vec3(gray), col, SATURATION);
    col *= 1.0 - VIGNETTE * dot(dir, dir) * 4.0;
    col *= 1.0 - INTERLACE * step(0.5, fract(texCoord.y * OutSize.y * 0.5));
    col += (hash(texCoord * OutSize + Time) - 0.5) * GRAIN;
    fragColor = vec4(col, 1.0);
}
