package com.asciidv.glass

/**
 * The AGSL source of the Liquid Glass material.
 *
 * It is a 1:1 port of the NumPy reference implementation that lives in
 * `tools/glass_preview.py`, so the optics can be validated offline before
 * they ever reach a GPU.
 *
 * The shader is executed as the second node of a RenderEffect chain:
 *
 *   blur (RenderEffect.createBlurEffect)  ->  lens (this shader)
 *
 * so `content` is the already frosted backdrop, and every `content.eval()`
 * samples the blurred scene through a displaced coordinate.
 */
const val GLASS_SHADER_SOURCE: String = """
uniform shader content;

uniform float2 uSize;          // size of the glass surface in pixels
uniform float uRadius;         // corner radius of the shape, in pixels
uniform float uBevel;          // width of the lens bevel, in pixels
uniform float uRefraction;     // strength of the refraction, in pixels
uniform float uEta;            // ratio of refractive indices (1 / 1.5 for glass)
uniform float uDispersion;     // per channel spread of the refractive index
uniform float uTintAmount;     // 0 = no tint, 1 = full tint
uniform float4 uTint;          // tint colour
uniform float uThickness;      // optical thickness of the slab
uniform float uRim;            // rim light intensity
uniform float4 uRimColor;      // rim light colour
uniform float2 uLight;         // direction of the key light
uniform float uSaturation;     // saturation boost (blur washes colour out)
uniform float uGrain;          // film grain amplitude

// Signed distance to a rounded box centred on the origin.
float sdRoundBox(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + r;
    return length(max(q, float2(0.0, 0.0))) + min(max(q.x, q.y), 0.0) - r;
}

// Snell's law. The incident ray points at the surface, the normal points back
// at the viewer, so dot(n, i) is negative for a valid hit.
float3 refractRay(float3 i, float3 n, float eta) {
    float d = dot(n, i);
    float k = 1.0 - eta * eta * (1.0 - d * d);
    if (k < 0.0) {
        return float3(0.0, 0.0, 0.0);
    }
    return eta * i - (eta * d + sqrt(k)) * n;
}

float hash12(float2 p) {
    float3 p3 = fract(float3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

half4 main(float2 fragCoord) {
    float2 halfSize = uSize * 0.5;
    float2 p = fragCoord - halfSize;

    float radius = min(uRadius, min(halfSize.x, halfSize.y));
    float d = sdRoundBox(p, halfSize, radius);

    // Outward normal of the shape, in 2D.
    float2 grad = float2(
        sdRoundBox(p + float2(1.0, 0.0), halfSize, radius) - d,
        sdRoundBox(p + float2(0.0, 1.0), halfSize, radius) - d
    );
    grad = grad / max(length(grad), 0.0001);

    // Profile of the bevel: the surface is vertical on the rim (full
    // refraction) and flat in the middle (no refraction at all).
    float bevel = max(uBevel, 0.001);
    float s = clamp(-d, 0.0, bevel);
    float sinT = 1.0 - s / bevel;
    float cosT = sqrt(max(1.0 - sinT * sinT, 0.0001));
    float3 n = float3(grad * sinT, cosT);

    // One refraction per colour channel: the index of refraction differs
    // slightly for red and blue, which splits the light into a fringe.
    float3 ir = refractRay(float3(0.0, 0.0, -1.0), n, uEta * (1.0 - uDispersion));
    float3 ig = refractRay(float3(0.0, 0.0, -1.0), n, uEta);
    float3 ib = refractRay(float3(0.0, 0.0, -1.0), n, uEta * (1.0 + uDispersion));

    float3 rgb = float3(
        content.eval(fragCoord + ir.xy * uRefraction).r,
        content.eval(fragCoord + ig.xy * uRefraction).g,
        content.eval(fragCoord + ib.xy * uRefraction).b
    );

    // Beer-Lambert absorption: the optical path through the slab is longer
    // near the rim, so the tint is denser there.
    float path = uThickness * (1.0 + (1.0 - cosT) * 2.0);
    float3 absorb = pow(max(uTint.rgb, float3(0.0001)), float3(path));
    rgb = mix(rgb, rgb * absorb, uTintAmount);

    // Blur eats saturation, so it is pushed back.
    float lum = dot(rgb, float3(0.2126, 0.7152, 0.0722));
    rgb = float3(lum) + (rgb - float3(lum)) * uSaturation;

    // Rim light: a Fresnel term plus a directional specular lobe.
    float3 l = normalize(float3(uLight.x, uLight.y, 0.7));
    float3 hv = normalize(l + float3(0.0, 0.0, 1.0));
    float ndh = max(dot(n, hv), 0.0);
    float fresnel = pow(clamp(1.0 - n.z, 0.0, 1.0), 5.0);
    float spec = pow(ndh, 48.0);
    rgb += uRimColor.rgb * (uRim * fresnel + uRim * spec * 0.8);

    // A little grain keeps the material from looking like flat plastic.
    rgb += (hash12(fragCoord) - 0.5) * uGrain;

    // Antialiased mask of the shape.
    float alpha = clamp(0.5 - d, 0.0, 1.0);
    return half4(float4(rgb, alpha));
}
"""
