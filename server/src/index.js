'use strict';
const cfg = require('../config');
const { App } = require('./http');
const { mount } = require('./routes');
const { ensureAdmin } = require('./auth');

const first = ensureAdmin();
if (first) {
  console.log('\n=== Admin pertama dibuat ===');
  console.log('Username :', first.username);
  console.log('Password :', first.password, '(simpan, hanya tampil sekali. Ganti: npm run set-admin -- <user> <pass>)\n');
}
const app = new App();
mount(app);
if (cfg.siteUrl.startsWith('https://')) app.extraHeaders['Strict-Transport-Security'] = 'max-age=31536000; includeSubDomains';
if (/example\.com/.test(cfg.siteUrl)) console.warn('\n[PERINGATAN] siteUrl di config.js masih placeholder. Ganti dengan domain asli sebelum didaftarkan ke Google Search Console.\n');
const port = Number(process.env.ZEVORA_PORT) || cfg.port;
app.listen(port, () => console.log(`Zevora server berjalan di http://localhost:${port}`));
