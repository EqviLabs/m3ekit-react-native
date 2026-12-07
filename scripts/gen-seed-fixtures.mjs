// Regenerates swift/Tests/M3EKitTests/SeedFixtures.swift from the JS color library, so the Swift
// port of Material Color Utilities is checked against it. Run after `npm run build`.
import { registerHooks, createRequire } from 'node:module';
import fs from 'node:fs';
registerHooks({
  resolve(specifier, context, next) {
    try { return next(specifier, context); } catch (e) {
      if (specifier.startsWith('.') && !specifier.endsWith('.js')) return next(specifier + '.js', context);
      throw e;
    }
  },
});
const root = new URL('..', import.meta.url).pathname.replace(/\/$/, '');
const mcu = await import(root + '/node_modules/@material/material-color-utilities/index.js');
const { Hct, MaterialDynamicColors, argbFromHex, hexFromArgb } = mcu;
const SCHEMES = { tonalSpot: mcu.SchemeTonalSpot, expressive: mcu.SchemeExpressive, vibrant: mcu.SchemeVibrant,
  fidelity: mcu.SchemeFidelity, content: mcu.SchemeContent, neutral: mcu.SchemeNeutral, monochrome: mcu.SchemeMonochrome,
  rainbow: mcu.SchemeRainbow, fruitSalad: mcu.SchemeFruitSalad };
const baseline = createRequire(import.meta.url)(root + '/build/tokens/baseline.js').baselineLightColors;
const roles = Object.keys(baseline).sort();
// Mirrors colorSchemeFromSeed in react-native/src/tokens/color.ts.
function scheme(seed, dark, variant, contrast) {
  const s = new SCHEMES[variant](Hct.fromInt(argbFromHex(seed)), dark, contrast, '2025', 'phone');
  const out = {};
  for (const r of roles) {
    const dyn = MaterialDynamicColors[r];
    out[r] = r === 'shadow' ? '#000000' : hexFromArgb(dyn.getArgb(s)).toUpperCase();
  }
  return out;
}
const seeds = ['#6750A4', '#006A6A', '#E8C400', '#00BCD4', '#1E3A8A', '#808080', '#B3261E'];
const variants = Object.keys(SCHEMES);
let out = '// AUTO-GENERATED from @material/material-color-utilities 0.4.0. Do not edit.\n';
out += 'let seedFixtureRoles: [String] = ' + JSON.stringify(roles) + '\n\n';
out += 'let seedFixtures: [(seed: UInt32, variant: String, dark: Bool, contrast: Double, colors: [UInt32])] = [\n';
let n = 0;
for (const seed of seeds) for (const variant of variants) for (const dark of [false, true]) {
  const contrasts = ['tonalSpot', 'expressive', 'content'].includes(variant) ? [0, -0.5, 0.5, 1] : [0];
  for (const contrast of contrasts) {
    const c = scheme(seed, dark, variant, contrast);
    out += `  (0x${seed.slice(1)}, "${variant}", ${dark}, ${contrast}, [${roles.map((r) => '0x' + c[r].slice(1)).join(', ')}]),\n`;
    n++;
  }
}
out += ']\n';
fs.writeFileSync(new URL('../../swift/Tests/M3EKitTests/SeedFixtures.swift', import.meta.url), out);
console.log(n, 'cases', roles.length, 'roles');
