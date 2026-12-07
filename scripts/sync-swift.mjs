// Copies the Swift package sources (../swift/Sources/M3EKit) into ios/M3EKit, so the React Native iOS
// module is built from the same SwiftUI code as the Swift package. ios/M3EKit is generated: edit the
// files under swift/Sources/M3EKit and run `npm run sync:swift` (also runs on `prepare`).
// `--check` exits non-zero if ios/M3EKit is out of date (for CI).
import fs from 'node:fs';
import path from 'node:path';

const src = new URL('../../swift/Sources/M3EKit/', import.meta.url).pathname;
const dst = new URL('../ios/M3EKit/', import.meta.url).pathname;
const check = process.argv.includes('--check');

if (!fs.existsSync(src)) {
  // Installed from npm: there is no swift/ folder, and ios/M3EKit ships pre-synced.
  console.log('sync-swift: no Swift package sources, keeping ios/M3EKit');
  process.exit(0);
}

function list(dir, base = dir) {
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap((e) => {
    const p = path.join(dir, e.name);
    return e.isDirectory() ? list(p, base) : e.name.endsWith('.swift') ? [path.relative(base, p)] : [];
  });
}

const want = list(src);
const have = fs.existsSync(dst) ? list(dst) : [];
let stale = false;
for (const f of want) {
  const a = fs.readFileSync(path.join(src, f));
  const target = path.join(dst, f);
  if (!fs.existsSync(target) || !a.equals(fs.readFileSync(target))) {
    stale = true;
    if (!check) {
      fs.mkdirSync(path.dirname(target), { recursive: true });
      fs.writeFileSync(target, a);
    }
  }
}
for (const f of have) {
  if (!want.includes(f)) {
    stale = true;
    if (!check) fs.rmSync(path.join(dst, f));
  }
}
if (check && stale) {
  console.error('sync-swift: ios/M3EKit is out of date. Run `npm run sync:swift`.');
  process.exit(1);
}
console.log(check ? 'sync-swift: up to date' : `sync-swift: ${want.length} files`);
