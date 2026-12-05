'use strict';
const path = require('path');
const cfg = require('../config');
const lic = require('./license');
const gh = require('./github');
const auth = require('./auth');
const db = require('./db');
const site = require('./site');
const { json, send, httpError, rateLimit } = require('./http');

const ADMIN_DIR = path.join(__dirname, '..', 'admin');
const PUBLIC_DIR = path.join(__dirname, '..', 'public');

function mount(app) {
  // ---------- API untuk aplikasi ----------
  app.get('/api/app/meta', (c) => json(c.res, 200, {
    ok: true, costs: cfg.costs,
    ads: { reward: cfg.ads.rewardEnergy, maxPerDay: cfg.ads.maxPerDay, cooldown: cfg.ads.cooldownSeconds },
    telegram: cfg.telegram, durations: cfg.durations,
  }));
  app.post('/api/license/activate', (c) => {
    rateLimit(c, 'activate', 20);
    json(c.res, 200, lic.activate(c.body.key, c.body.deviceId, c.body.deviceName));
  });
  app.post('/api/license/status', (c) => {
    rateLimit(c, 'status', 90);
    json(c.res, 200, lic.status(c.body.key, c.body.deviceId));
  });
  app.post('/api/energy/consume', (c) => {
    rateLimit(c, 'consume', 60);
    json(c.res, 200, lic.consume(c.body.key, c.body.deviceId, c.body.mode));
  });
  app.post('/api/energy/reward', (c) => {
    rateLimit(c, 'reward', 30);
    json(c.res, 200, lic.reward(c.body.key, c.body.deviceId));
  });
  app.get('/api/release/latest', async (c) => json(c.res, 200, await gh.latest()));
  app.get('/download/apk', async (c) => {
    const r = await gh.latest();
    const to = r.ok && r.asset ? r.asset.url : `https://github.com/${cfg.github.owner}/${cfg.github.repo}/releases`;
    send(c.res, 302, '', 'text/plain', { Location: to });
  });

  // ---------- Admin Console ----------
  app.get('/admin', (c) => { site.serveStatic(c.res, ADMIN_DIR, 'index.html'); });
  app.static('/admin/', ADMIN_DIR);

  app.post('/admin/api/login', (c) => {
    rateLimit(c, 'login', 8);
    const a = db.getAdmin();
    const { username, password } = c.body;
    if (!a || username !== a.username || !auth.checkPassword(String(password || ''), a)) {
      throw httpError(401, 'bad_login', 'Username atau password salah');
    }
    json(c.res, 200, { ok: true, token: auth.sign({ role: 'admin', u: a.username }) });
  });
  const guard = (fn) => (c) => { auth.requireAdmin(c); return fn(c); };
  app.get('/admin/api/config', guard((c) => json(c.res, 200, {
    ok: true, roles: cfg.roles, permissions: cfg.permissions, durations: cfg.durations,
    costs: cfg.costs, ads: cfg.ads, telegram: cfg.telegram,
  })));
  app.get('/admin/api/overview', guard((c) => json(c.res, 200, { ok: true, ...lic.overview() })));
  app.get('/admin/api/keys', guard((c) => json(c.res, 200, { ok: true, keys: lic.list() })));
  app.post('/admin/api/keys', guard((c) => json(c.res, 200, { ok: true, keys: lic.createKeys(c.body) })));
  app.post('/admin/api/keys/:id/accept', guard((c) => json(c.res, 200, { ok: true, key: lic.accept(c.params.id) })));
  app.post('/admin/api/keys/:id/reject', guard((c) => json(c.res, 200, { ok: true, key: lic.reject(c.params.id) })));
  app.post('/admin/api/keys/:id/revoke', guard((c) => json(c.res, 200, { ok: true, key: lic.revoke(c.params.id) })));
  app.post('/admin/api/keys/:id/restore', guard((c) => json(c.res, 200, { ok: true, key: lic.restore(c.params.id) })));
  app.post('/admin/api/keys/:id/extend', guard((c) => json(c.res, 200, { ok: true, key: lic.extend(c.params.id, c.body.months) })));
  app.patch('/admin/api/keys/:id', guard((c) => json(c.res, 200, { ok: true, key: lic.update(c.params.id, c.body) })));
  app.delete('/admin/api/keys/:id', guard((c) => { lic.remove(c.params.id); json(c.res, 200, { ok: true }); }));
  app.delete('/admin/api/keys/:id/devices/:deviceId', guard((c) => json(c.res, 200, { ok: true, key: lic.removeDevice(c.params.id, c.params.deviceId) })));

  // ---------- Website & SEO ----------
  app.get('/robots.txt', (c) => send(c.res, 200, site.robots(), 'text/plain; charset=utf-8'));
  app.get('/sitemap.xml', (c) => send(c.res, 200, site.sitemap(), 'application/xml; charset=utf-8'));
  for (const p of Object.keys(site.pages)) app.get(p, (c) => send(c.res, 200, site.render(p), 'text/html; charset=utf-8', site.htmlHeaders));
  app.static('/', PUBLIC_DIR);
  app.notFound = (c) => {
    if (c.url.pathname.startsWith('/api/') || c.url.pathname.startsWith('/admin/api/')) return json(c.res, 404, { ok: false, error: 'not_found', message: 'Endpoint tidak ada' });
    send(c.res, 404, site.render('404'), 'text/html; charset=utf-8', site.htmlHeaders);
  };
}
module.exports = { mount };
