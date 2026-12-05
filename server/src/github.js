'use strict';
// Mengambil rilis terbaru dari GitHub Releases (dengan cache).
const cfg = require('../config');
let cache = { at: 0, data: null };

async function latest() {
  const ttl = cfg.github.cacheMinutes * 60000;
  if (cache.data && Date.now() - cache.at < ttl) return cache.data;
  const { owner, repo, token } = cfg.github;
  const headers = { Accept: 'application/vnd.github+json', 'User-Agent': 'zevora-site' };
  if (token) headers.Authorization = 'Bearer ' + token;
  try {
    // /releases (bukan /latest) agar rilis beta/prerelease ikut terbaca
    const r = await fetch(`https://api.github.com/repos/${owner}/${repo}/releases?per_page=5`, { headers });
    if (!r.ok) throw new Error('GitHub ' + r.status);
    const list = (await r.json()).filter((x) => !x.draft);
    const rel = list[0];
    if (!rel) return (cache = { at: Date.now(), data: { ok: false, error: 'no_release' } }).data;
    const apk = (rel.assets || []).find((a) => /\.apk$/i.test(a.name));
    const data = {
      ok: true, version: rel.tag_name, name: rel.name || rel.tag_name, prerelease: !!rel.prerelease,
      publishedAt: rel.published_at, notes: (rel.body || '').slice(0, 2000), pageUrl: rel.html_url,
      asset: apk ? { name: apk.name, size: apk.size, url: apk.browser_download_url, downloads: apk.download_count } : null,
    };
    cache = { at: Date.now(), data };
    return data;
  } catch (e) {
    if (cache.data) return cache.data;
    return { ok: false, error: 'github_unreachable' };
  }
}
module.exports = { latest };
