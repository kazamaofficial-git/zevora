'use strict';
// Render halaman website dari views/ + SEO (sitemap, robots, meta, JSON-LD).
const fs = require('fs');
const path = require('path');
const cfg = require('../config');

const VIEWS = path.join(__dirname, '..', 'views');
const read = (f) => fs.readFileSync(path.join(VIEWS, f), 'utf8');
const esc = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

const pages = {
  '/': { file: 'home', nav: 'home', priority: '1.0', title: 'Zevora — Next Generation Gaming Space', desc: 'Zevora adalah game booster dan launcher Android dengan Game Space, Game-Labs, dan sistem Energi. Play beyond limits.' },
  '/download': { file: 'download', nav: 'download', priority: '0.9', title: 'Download Zevora untuk Android (APK Universal)', desc: 'Unduh APK Zevora versi terbaru langsung dari GitHub Releases. Universal untuk semua perangkat Android.' },
  '/roles': { file: 'roles', nav: 'roles', priority: '0.8', title: 'Role & License Key Zevora — Basic, Premium, Founder, Custom', desc: 'Bandingkan role Zevora, masa berlaku 1, 3, atau 9 bulan, dan cara membeli license key lewat Telegram.' },
  '/privacy': { file: 'privacy', nav: '', priority: '0.3', title: 'Kebijakan Privasi — Zevora', desc: 'Data apa yang diproses aplikasi dan website Zevora.' },
  '/terms': { file: 'terms', nav: '', priority: '0.3', title: 'Ketentuan Layanan — Zevora', desc: 'Ketentuan penggunaan aplikasi Zevora dan license key.' },
};

const canonical = (p) => cfg.siteUrl.replace(/\/$/, '') + (p === '/' ? '/' : p);

function jsonLd(p) {
  const base = cfg.siteUrl.replace(/\/$/, '');
  const org = { '@type': 'Organization', name: 'Kazama Tech', url: 'https://github.com/' + cfg.github.owner };
  if (p === '/') {
    return [
      { '@context': 'https://schema.org', '@type': 'WebSite', name: 'Zevora', url: base + '/', description: pages['/'].desc, inLanguage: 'id' },
      { '@context': 'https://schema.org', '@type': 'SoftwareApplication', name: 'Zevora', operatingSystem: 'Android', applicationCategory: 'GameApplication', description: pages['/'].desc, url: base + '/download', publisher: org, offers: { '@type': 'Offer', price: '0', priceCurrency: 'IDR' } },
    ];
  }
  if (p === '/download') {
    return [{ '@context': 'https://schema.org', '@type': 'SoftwareApplication', name: 'Zevora', operatingSystem: 'Android', applicationCategory: 'GameApplication', downloadUrl: base + '/download/apk', publisher: org }];
  }
  return [];
}

function render(p) {
  const layout = read('layout.html');
  const is404 = p === '404';
  const meta = is404 ? { file: '404', nav: '', title: 'Halaman tidak ditemukan — Zevora', desc: 'Halaman yang kamu cari tidak ada.' } : pages[p];
  const content = read(meta.file + '.html');
  const ld = jsonLd(p).map((o) => `<script type="application/ld+json">${JSON.stringify(o)}</script>`).join('\n');
  const vars = {
    title: esc(meta.title), description: esc(meta.desc), canonical: esc(canonical(is404 ? '/' : p)),
    robots: is404 ? 'noindex,follow' : 'index,follow,max-image-preview:large', ogimage: esc(cfg.siteUrl.replace(/\/$/, '') + '/img/og.png'),
    verify: cfg.googleSiteVerification ? `<meta name="google-site-verification" content="${esc(cfg.googleSiteVerification)}">` : '',
    jsonld: ld, telegram: `https://t.me/${cfg.telegram.username}`, channel: `https://t.me/${cfg.telegram.channel}`,
    github: `https://github.com/${cfg.github.owner}/${cfg.github.repo}`, year: new Date().getFullYear(),
    ['nav_' + meta.nav]: 'aria-current="page"',
  };
  return fill(layout, { ...vars, content: fill(content, vars) });
}
function fill(t, vars) { return t.replace(/\{\{(\w+)\}\}/g, (_, k) => (k in vars ? vars[k] : '')); }

function robots() {
  return `User-agent: *\nAllow: /\nDisallow: /admin\nDisallow: /api/\n\nSitemap: ${cfg.siteUrl.replace(/\/$/, '')}/sitemap.xml\n`;
}
function sitemap() {
  const rows = Object.entries(pages).map(([p, m]) => {
    const mt = fs.statSync(path.join(VIEWS, m.file + '.html')).mtime.toISOString().slice(0, 10);
    return `  <url>\n    <loc>${esc(canonical(p))}</loc>\n    <lastmod>${mt}</lastmod>\n    <priority>${m.priority}</priority>\n  </url>`;
  });
  return `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${rows.join('\n')}\n</urlset>\n`;
}
function serveStatic(res, dir, file) {
  const full = path.join(dir, file);
  res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8', 'Cache-Control': 'no-cache', ...htmlHeaders });
  res.end(fs.readFileSync(full));
}
const htmlHeaders = {
  'Content-Security-Policy': "default-src 'self'; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; font-src https://fonts.gstatic.com; img-src 'self' data: https:; script-src 'self'; connect-src 'self'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'",
  'Cache-Control': 'no-cache',
};

module.exports = { pages, render, robots, sitemap, serveStatic, htmlHeaders };
