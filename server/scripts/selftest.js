'use strict';
// Uji end-to-end alur lisensi & website. Jalankan: npm test
const { spawn } = require('child_process');
const fs = require('fs'); const os = require('os'); const path = require('path');
const PORT = 3999, BASE = `http://localhost:${PORT}`;
const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'zv-'));
let pass = 0, fail = 0;
const ok = (c, m) => { if (c) { pass++; console.log('  ok  ', m); } else { fail++; console.log('  FAIL', m); } };

async function call(method, p, body, token) {
  const r = await fetch(BASE + p, { method, redirect: 'manual', headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: 'Bearer ' + token } : {}) }, body: body ? JSON.stringify(body) : undefined });
  const t = await r.text(); let j = null; try { j = JSON.parse(t); } catch {}
  return { s: r.status, j, t, h: r.headers };
}
(async () => {
  const child = spawn('node', [path.join(__dirname, '..', 'src', 'index.js')], { env: { ...process.env, ZEVORA_DATA: dir, ZEVORA_PORT: String(PORT) } });
  let out = ''; child.stdout.on('data', (d) => (out += d)); child.stderr.on('data', (d) => (out += d));
  for (let i = 0; i < 50 && !out.includes('berjalan'); i++) await new Promise((r) => setTimeout(r, 100));
  const pw = (out.match(/Password\s*:\s*(\S+)/) || [])[1];
  try {
    console.log('Server & admin');
    ok(!!pw, 'password admin awal dibuat');
    ok((await call('POST', '/admin/api/login', { username: 'admin', password: 'salah' })).s === 401, 'login salah ditolak');
    const tok = (await call('POST', '/admin/api/login', { username: 'admin', password: pw })).j.token; ok(!!tok, 'login benar');
    ok((await call('GET', '/admin/api/keys')).s === 401, 'API admin butuh token');

    console.log('Aturan role');
    ok((await call('POST', '/admin/api/keys', { role: 'basic', months: 'permanent' }, tok)).s === 400, 'Basic tidak boleh permanen');
    ok((await call('POST', '/admin/api/keys', { role: 'premium', months: 2 }, tok)).s === 400, 'Durasi selain 1/3/9 ditolak');
    const kb = (await call('POST', '/admin/api/keys', { role: 'basic', months: 1 }, tok)).j.keys[0];

    console.log('Alur lisensi Basic');
    const A = 'dev-a', B = 'dev-b';
    let r = (await call('POST', '/api/license/activate', { key: kb.key, deviceId: A, deviceName: 'HP A' })).j;
    ok(r.status === 'pending', 'memasukkan key -> pending (belum langsung aktif)');
    ok((await call('POST', '/api/energy/consume', { key: kb.key, deviceId: A, mode: 'direct' })).s === 403, 'pending tidak bisa meluncurkan game');
    await call('POST', `/admin/api/keys/${kb.id}/accept`, null, tok);
    r = (await call('POST', '/api/license/status', { key: kb.key, deviceId: A })).j;
    ok(r.status === 'active' && r.remaining === 240 && !r.permanent && r.expiresAt > Date.now(), 'setelah accept -> aktif, 240 Energi, ada expired');
    r = (await call('POST', '/api/license/activate', { key: kb.key, deviceId: B, deviceName: 'HP B' })).j;
    ok(r.error === 'device_limit', '1 key = 1 device');
    r = (await call('POST', '/api/energy/consume', { key: kb.key, deviceId: A, mode: 'gamespace' })).j; ok(r.remaining === 160, 'Game Space -80 Energi');
    await call('POST', '/api/energy/consume', { key: kb.key, deviceId: A, mode: 'gamespace' });
    await call('POST', '/api/energy/consume', { key: kb.key, deviceId: A, mode: 'gamespace' });
    r = await call('POST', '/api/energy/consume', { key: kb.key, deviceId: A, mode: 'direct' }); ok(r.s === 402 && r.j.error === 'no_energy', 'Energi habis ditolak');

    console.log('Iklan reward');
    r = (await call('POST', '/api/energy/reward', { key: kb.key, deviceId: A })).j; ok(r.ok && r.remaining === 40, 'iklan +40 Energi');
    r = await call('POST', '/api/energy/reward', { key: kb.key, deviceId: A }); ok(r.s === 429 && r.j.error === 'cooldown', 'klaim berikutnya kena cooldown');
    r = await call('POST', '/api/energy/consume', { key: kb.key, deviceId: A, mode: 'direct' }); ok(r.j.remaining === 0, 'Energi hasil iklan bisa dipakai');

    console.log('Ganti device');
    const kd = (await call('DELETE', `/admin/api/keys/${kb.id}/devices/${A}`, null, tok)).j.key; ok(kd.devices.length === 0, 'admin menghapus device lama');
    r = (await call('POST', '/api/license/activate', { key: kb.key, deviceId: B, deviceName: 'HP B' })).j; ok(r.status === 'active', 'device baru bisa dipakai setelah dihapus');
    ok((await call('POST', '/api/license/status', { key: kb.key, deviceId: A })).j.status === 'unbound', 'device lama tidak lagi aktif');

    console.log('Premium, Founder, Custom');
    const kp = (await call('POST', '/admin/api/keys', { role: 'premium', months: 3 }, tok)).j.keys[0];
    await call('POST', '/api/license/activate', { key: kp.key, deviceId: A }); await call('POST', `/admin/api/keys/${kp.id}/accept`, null, tok);
    r = (await call('POST', '/api/energy/consume', { key: kp.key, deviceId: A, mode: 'gamespace' })).j; ok(r.remaining === -1, 'Premium Energi unlimited');
    ok((await call('POST', '/api/energy/reward', { key: kp.key, deviceId: A })).s === 400, 'Premium tidak perlu iklan');
    const kf = (await call('POST', '/admin/api/keys', { role: 'founder', months: 'permanent' }, tok)).j.keys[0];
    for (const d of ['f1', 'f2', 'f3']) await call('POST', '/api/license/activate', { key: kf.key, deviceId: d });
    await call('POST', `/admin/api/keys/${kf.id}/accept`, null, tok);
    r = (await call('POST', '/api/license/status', { key: kf.key, deviceId: 'f2' })).j; ok(r.status === 'active' && r.permanent, 'Founder permanen & multi-device');
    const kc = (await call('POST', '/admin/api/keys', { role: 'custom', months: 'permanent', custom: { energyPerDay: 100, maxDevices: 2, permissions: ['launch_direct'] } }, tok)).j.keys[0];
    await call('POST', '/api/license/activate', { key: kc.key, deviceId: 'c1' }); await call('POST', `/admin/api/keys/${kc.id}/accept`, null, tok);
    ok((await call('POST', '/api/energy/consume', { key: kc.key, deviceId: 'c1', mode: 'gamespace' })).s === 403, 'Custom: izin Game Space tidak diberikan');
    ok((await call('POST', '/api/energy/consume', { key: kc.key, deviceId: 'c1', mode: 'direct' })).j.remaining === 60, 'Custom: Energi sesuai pengaturan');
    ok((await call('POST', '/api/license/activate', { key: kc.key, deviceId: 'c2' })).j.status === 'active', 'Custom: device kedua diizinkan');
    await call('POST', `/admin/api/keys/${kc.id}/revoke`, null, tok);
    ok((await call('POST', '/api/license/status', { key: kc.key, deviceId: 'c1' })).j.status === 'revoked', 'key yang dicabut tidak aktif');

    console.log('Website & SEO');
    r = await call('GET', '/'); ok(r.s === 200 && r.t.includes('<title>Zevora') && r.t.includes('rel="canonical"') && r.t.includes('application/ld+json'), 'beranda: title, canonical, JSON-LD');
    ok(!/\{\{\w+\}\}/.test(r.t), 'tidak ada placeholder tersisa di beranda');
    for (const p of ['/download', '/roles', '/privacy', '/terms']) { r = await call('GET', p); ok(r.s === 200 && !/\{\{\w+\}\}/.test(r.t), 'halaman ' + p); }
    r = await call('GET', '/sitemap.xml'); ok(r.s === 200 && r.t.includes('<loc>') && r.t.includes('/download'), 'sitemap.xml');
    r = await call('GET', '/robots.txt'); ok(r.t.includes('Sitemap:') && r.t.includes('Disallow: /admin'), 'robots.txt');
    r = await call('GET', '/favicon.svg'); ok(r.s === 200, 'favicon.svg');
    r = await call('GET', '/css/style.css'); ok(r.s === 200, 'css statis');
    r = await call('GET', '/img/og.png'); ok(r.s === 200, 'og.png');
    r = await call('GET', '/tidak-ada'); ok(r.s === 404 && r.t.includes('noindex'), '404 noindex');
    r = await call('GET', '/../config.js'); ok(r.s === 404, 'path traversal ditolak');
    r = await call('GET', '/download/apk'); ok(r.s === 302 && /github\.com/.test(r.h.get('location')), '/download/apk mengarah ke GitHub Releases');
    console.log('Kesiapan Google Search');
    const cfgm = require('../config'); const base = cfgm.siteUrl.replace(/\/$/, '');
    const sm = (await call('GET', '/sitemap.xml')).t; const locs = [...sm.matchAll(/<loc>([^<]+)<\/loc>/g)].map((m) => m[1]);
    ok(locs.length === 5 && locs.every((u) => u.startsWith(base)), 'sitemap berisi 5 URL absolut dengan domain siteUrl');
    for (const p of ['/', '/download', '/roles', '/privacy', '/terms']) {
      const t = (await call('GET', p)).t;
      const title = (t.match(/<title>([^<]*)<\/title>/) || [])[1] || '';
      const desc = (t.match(/name="description" content="([^"]*)"/) || [])[1] || '';
      const canon = (t.match(/rel="canonical" href="([^"]*)"/) || [])[1] || '';
      const h1 = (t.match(/<h1[ >]/g) || []).length;
      const ld = [...t.matchAll(/application\/ld\+json">([^<]+)<\/script>/g)].every((m) => { try { JSON.parse(m[1]); return true; } catch { return false; } });
      ok(title.length >= 15 && title.length <= 70, `${p}: title ${title.length} karakter`);
      ok(desc.length >= 50 && desc.length <= 160, `${p}: description ${desc.length} karakter`);
      ok(canon === base + (p === '/' ? '/' : p), `${p}: canonical benar`);
      ok(h1 === 1, `${p}: tepat satu h1`);
      ok(ld, `${p}: JSON-LD valid`);
    }
    r = await fetch(BASE + '/', { headers: { 'Accept-Encoding': 'gzip' } }); ok(r.headers.get('content-encoding') === 'gzip', 'respons dikompresi gzip');
    r = await call('GET', '/admin'); ok(r.t.includes('noindex'), 'Admin Console noindex');
  } catch (e) { fail++; console.log('  ERROR', e); }
  child.kill(); fs.rmSync(dir, { recursive: true, force: true });
  console.log(`\n${pass} lulus, ${fail} gagal`); process.exit(fail ? 1 : 0);
})();
